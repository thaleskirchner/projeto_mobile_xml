package com.thales.minhaestante.testing

import com.thales.minhaestante.data.local.ShelfStorage
import com.thales.minhaestante.data.model.Book
import com.thales.minhaestante.data.model.ReadingStatus
import com.thales.minhaestante.data.remote.OpenLibraryApi
import com.thales.minhaestante.data.remote.SearchDocDto
import com.thales.minhaestante.data.remote.SearchResponseDto
import com.thales.minhaestante.data.remote.WorkDto
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.rules.TestWatcher
import org.junit.runner.Description
import java.io.IOException

class FakeShelfStorage(var stored: List<Book>? = null) : ShelfStorage {
    var readError: Exception? = null
    var writeError: Exception? = null
    var writeCount = 0

    override suspend fun read(): List<Book>? {
        readError?.let { throw it }
        return stored
    }

    override suspend fun write(books: List<Book>) {
        writeError?.let { throw it }
        writeCount++
        stored = books
    }
}

class FakeOpenLibraryApi : OpenLibraryApi {
    var docs: List<SearchDocDto> = emptyList()
    var work: WorkDto = WorkDto()
    var error: Exception? = null
    var lastQuery: String? = null

    override suspend fun search(query: String, fields: String, limit: Int): SearchResponseDto {
        lastQuery = query
        error?.let { throw it }
        return SearchResponseDto(numFound = docs.size, docs = docs)
    }

    override suspend fun getWork(workId: String): WorkDto {
        error?.let { throw it }
        return work
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class MainDispatcherRule(
    private val dispatcher: TestDispatcher = UnconfinedTestDispatcher(),
) : TestWatcher() {
    override fun starting(description: Description) = Dispatchers.setMain(dispatcher)
    override fun finished(description: Description) = Dispatchers.resetMain()
}

fun testBook(
    id: String,
    status: ReadingStatus = ReadingStatus.WANT_TO_READ,
    rating: Int? = null,
) = Book(id = id, title = "Livro $id", author = "Autor $id", status = status, rating = rating)

fun offlineError() = IOException("sem rede")
