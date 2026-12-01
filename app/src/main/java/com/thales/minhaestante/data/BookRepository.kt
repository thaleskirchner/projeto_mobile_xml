package com.thales.minhaestante.data

import com.thales.minhaestante.data.local.ShelfStorage
import com.thales.minhaestante.data.model.Book
import com.thales.minhaestante.data.model.ReadingStatus
import com.thales.minhaestante.data.model.SearchResult
import com.thales.minhaestante.data.model.WorkDetails
import com.thales.minhaestante.data.remote.OpenLibraryApi
import com.thales.minhaestante.data.remote.toSearchResult
import com.thales.minhaestante.data.remote.toWorkDetails
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class BookRepository(
    private val storage: ShelfStorage,
    private val api: OpenLibraryApi,
    private val seedBooks: List<Book>,
) {

    private val mutex = Mutex()
    private val _books = MutableStateFlow<List<Book>?>(null)

    val books: StateFlow<List<Book>?> = _books.asStateFlow()

    suspend fun loadShelf() {
        mutex.withLock {
            if (_books.value != null) return
            val stored = storage.read()
            if (stored == null) storage.write(seedBooks)
            _books.value = stored ?: seedBooks
        }
    }

    suspend fun addBook(book: Book) = updateBooks { books ->
        if (books.any { it.id == book.id }) books else listOf(book) + books
    }

    suspend fun updateStatus(id: String, status: ReadingStatus) = updateBooks { books ->
        books.map { if (it.id == id) it.copy(status = status) else it }
    }

    suspend fun updateRating(id: String, rating: Int?) = updateBooks { books ->
        books.map { if (it.id == id) it.copy(rating = rating) else it }
    }

    suspend fun removeBook(id: String) = updateBooks { books ->
        books.filterNot { it.id == id }
    }

    suspend fun search(query: String): List<SearchResult> =
        api.search(query.trim()).docs
            .mapNotNull { it.toSearchResult() }
            .distinctBy { it.workId }

    suspend fun getWorkDetails(workId: String): WorkDetails =
        api.getWork(workId).toWorkDetails()

    private suspend fun updateBooks(transform: (List<Book>) -> List<Book>) {
        mutex.withLock {
            val current = checkNotNull(_books.value) { "A estante ainda não foi carregada" }
            val updated = transform(current)
            if (updated == current) return
            storage.write(updated)
            _books.value = updated
        }
    }
}
