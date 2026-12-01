package com.thales.minhaestante.ui.search

import androidx.annotation.StringRes
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.thales.minhaestante.R
import com.thales.minhaestante.data.BookRepository
import com.thales.minhaestante.data.model.SearchResult
import com.thales.minhaestante.data.model.toBook
import com.thales.minhaestante.ui.common.UserMessage
import com.thales.minhaestante.ui.common.runCatchingCancellable
import com.thales.minhaestante.ui.common.toNetworkMessageRes
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface SearchResultsState {
    data object Idle : SearchResultsState
    data object Loading : SearchResultsState
    data class Error(@param:StringRes val messageRes: Int) : SearchResultsState
    data class Empty(val query: String) : SearchResultsState
    data class Success(val results: List<SearchResult>) : SearchResultsState
}

data class SearchUiState(
    val results: SearchResultsState = SearchResultsState.Idle,
    val shelfIds: Set<String> = emptySet(),
)

class SearchViewModel(private val repository: BookRepository) : ViewModel() {

    var query by mutableStateOf("")
        private set

    private val results = MutableStateFlow<SearchResultsState>(SearchResultsState.Idle)
    private val _userMessage = MutableStateFlow<UserMessage?>(null)
    private var searchJob: Job? = null
    private var lastQuery: String? = null

    val userMessage: StateFlow<UserMessage?> = _userMessage.asStateFlow()

    val uiState: StateFlow<SearchUiState> =
        combine(results, repository.books) { results, books ->
            SearchUiState(
                results = results,
                shelfIds = books.orEmpty().mapTo(HashSet()) { it.id },
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = SearchUiState(),
        )

    init {
        viewModelScope.launch {
            runCatchingCancellable { repository.loadShelf() }
        }
    }

    fun onQueryChange(value: String) {
        query = value
    }

    fun search() {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return
        lastQuery = trimmed
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            results.value = SearchResultsState.Loading
            results.value = runCatchingCancellable { repository.search(trimmed) }.fold(
                onSuccess = { found ->
                    if (found.isEmpty()) {
                        SearchResultsState.Empty(trimmed)
                    } else {
                        SearchResultsState.Success(found)
                    }
                },
                onFailure = { error -> SearchResultsState.Error(error.toNetworkMessageRes()) },
            )
        }
    }

    fun retry() {
        val previous = lastQuery ?: return
        query = previous
        search()
    }

    fun addToShelf(result: SearchResult) {
        viewModelScope.launch {
            runCatchingCancellable {
                repository.loadShelf()
                repository.addBook(result.toBook())
            }.fold(
                onSuccess = { _userMessage.value = UserMessage(R.string.book_added, listOf(result.title)) },
                onFailure = { _userMessage.value = UserMessage(R.string.error_save) },
            )
        }
    }

    fun messageShown() {
        _userMessage.value = null
    }

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}
