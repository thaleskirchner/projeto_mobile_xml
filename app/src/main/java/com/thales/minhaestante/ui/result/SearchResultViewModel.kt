package com.thales.minhaestante.ui.result

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.thales.minhaestante.R
import com.thales.minhaestante.data.BookRepository
import com.thales.minhaestante.data.model.SearchResult
import com.thales.minhaestante.data.model.WorkDetails
import com.thales.minhaestante.data.model.toBook
import com.thales.minhaestante.ui.common.UserMessage
import com.thales.minhaestante.ui.common.runCatchingCancellable
import com.thales.minhaestante.ui.common.toNetworkMessageRes
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface WorkDetailsState {
    data object Loading : WorkDetailsState
    data class Error(@param:StringRes val messageRes: Int) : WorkDetailsState
    data class Success(val details: WorkDetails) : WorkDetailsState
}

data class SearchResultUiState(
    val result: SearchResult,
    val details: WorkDetailsState = WorkDetailsState.Loading,
    val isOnShelf: Boolean = false,
    val isSaving: Boolean = false,
)

class SearchResultViewModel(
    private val result: SearchResult,
    private val repository: BookRepository,
) : ViewModel() {

    private val details = MutableStateFlow<WorkDetailsState>(WorkDetailsState.Loading)
    private val isSaving = MutableStateFlow(false)
    private val _userMessage = MutableStateFlow<UserMessage?>(null)

    val userMessage: StateFlow<UserMessage?> = _userMessage.asStateFlow()

    val uiState: StateFlow<SearchResultUiState> =
        combine(details, repository.books, isSaving) { details, books, saving ->
            SearchResultUiState(
                result = result,
                details = details,
                isOnShelf = books.orEmpty().any { it.id == result.workId },
                isSaving = saving,
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = SearchResultUiState(result),
        )

    init {
        loadDetails()
        viewModelScope.launch {
            runCatchingCancellable { repository.loadShelf() }
        }
    }

    fun loadDetails() {
        viewModelScope.launch {
            details.value = WorkDetailsState.Loading
            details.value = runCatchingCancellable { repository.getWorkDetails(result.workId) }.fold(
                onSuccess = { WorkDetailsState.Success(it) },
                onFailure = { WorkDetailsState.Error(it.toNetworkMessageRes()) },
            )
        }
    }

    fun addToShelf() {
        if (isSaving.value) return
        isSaving.value = true
        val loadedDetails = (details.value as? WorkDetailsState.Success)?.details
        viewModelScope.launch {
            runCatchingCancellable {
                repository.loadShelf()
                repository.addBook(result.toBook(loadedDetails))
            }.fold(
                onSuccess = { _userMessage.value = UserMessage(R.string.book_added, listOf(result.title)) },
                onFailure = { _userMessage.value = UserMessage(R.string.error_save) },
            )
            isSaving.value = false
        }
    }

    fun messageShown() {
        _userMessage.value = null
    }

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}
