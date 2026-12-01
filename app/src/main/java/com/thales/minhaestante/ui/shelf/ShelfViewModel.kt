package com.thales.minhaestante.ui.shelf

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.thales.minhaestante.data.BookRepository
import com.thales.minhaestante.data.model.Book
import com.thales.minhaestante.data.model.ReadingStatus
import com.thales.minhaestante.ui.common.runCatchingCancellable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ShelfFilters(
    val selected: ReadingStatus?,
    val totalCount: Int,
    val countByStatus: Map<ReadingStatus, Int>,
)

sealed interface ShelfUiState {
    data object Loading : ShelfUiState
    data object Error : ShelfUiState
    data class Empty(val filters: ShelfFilters) : ShelfUiState
    data class Success(val books: List<Book>, val filters: ShelfFilters) : ShelfUiState
}

class ShelfViewModel(private val repository: BookRepository) : ViewModel() {

    private val selectedFilter = MutableStateFlow<ReadingStatus?>(null)
    private val loadFailed = MutableStateFlow(false)

    val uiState: StateFlow<ShelfUiState> =
        combine(repository.books, selectedFilter, loadFailed) { books, filter, failed ->
            when {
                books == null && failed -> ShelfUiState.Error
                books == null -> ShelfUiState.Loading
                else -> buildState(books, filter)
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = ShelfUiState.Loading,
        )

    init {
        loadShelf()
    }

    fun loadShelf() {
        viewModelScope.launch {
            loadFailed.value = false
            runCatchingCancellable { repository.loadShelf() }
                .onFailure { loadFailed.value = true }
        }
    }

    fun selectFilter(status: ReadingStatus?) {
        selectedFilter.value = status
    }

    private fun buildState(books: List<Book>, filter: ReadingStatus?): ShelfUiState {
        val filters = ShelfFilters(
            selected = filter,
            totalCount = books.size,
            countByStatus = books.groupingBy { it.status }.eachCount(),
        )
        val visibleBooks = if (filter == null) books else books.filter { it.status == filter }
        return if (visibleBooks.isEmpty()) {
            ShelfUiState.Empty(filters)
        } else {
            ShelfUiState.Success(visibleBooks, filters)
        }
    }

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}
