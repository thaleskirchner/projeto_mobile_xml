package com.thales.minhaestante.ui.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.thales.minhaestante.R
import com.thales.minhaestante.data.BookRepository
import com.thales.minhaestante.data.model.Book
import com.thales.minhaestante.data.model.ReadingStatus
import com.thales.minhaestante.ui.common.UserMessage
import com.thales.minhaestante.ui.common.runCatchingCancellable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface BookDetailUiState {
    data object Loading : BookDetailUiState
    data object Error : BookDetailUiState
    data object NotFound : BookDetailUiState
    data object Removed : BookDetailUiState
    data class Success(val book: Book) : BookDetailUiState
}

class BookDetailViewModel(
    private val bookId: String,
    private val repository: BookRepository,
) : ViewModel() {

    private val loadFailed = MutableStateFlow(false)
    private val removing = MutableStateFlow(false)
    private val _userMessage = MutableStateFlow<UserMessage?>(null)

    val userMessage: StateFlow<UserMessage?> = _userMessage.asStateFlow()

    val uiState: StateFlow<BookDetailUiState> =
        combine(repository.books, loadFailed, removing) { books, failed, isRemoving ->
            val book = books?.firstOrNull { it.id == bookId }
            when {
                books == null && failed -> BookDetailUiState.Error
                books == null -> BookDetailUiState.Loading
                book != null -> BookDetailUiState.Success(book)
                isRemoving -> BookDetailUiState.Removed
                else -> BookDetailUiState.NotFound
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = BookDetailUiState.Loading,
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

    fun updateStatus(status: ReadingStatus) {
        save { repository.updateStatus(bookId, status) }
    }

    fun updateRating(rating: Int?) {
        save { repository.updateRating(bookId, rating) }
    }

    fun removeBook() {
        if (removing.value) return
        removing.value = true
        viewModelScope.launch {
            runCatchingCancellable { repository.removeBook(bookId) }
                .onFailure {
                    removing.value = false
                    _userMessage.value = UserMessage(R.string.error_save)
                }
        }
    }

    fun messageShown() {
        _userMessage.value = null
    }

    private fun save(operation: suspend () -> Unit) {
        viewModelScope.launch {
            runCatchingCancellable { operation() }
                .onFailure { _userMessage.value = UserMessage(R.string.error_save) }
        }
    }

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}
