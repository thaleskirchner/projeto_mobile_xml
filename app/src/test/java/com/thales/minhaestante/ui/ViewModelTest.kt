package com.thales.minhaestante.ui

import com.thales.minhaestante.R
import com.thales.minhaestante.data.BookRepository
import com.thales.minhaestante.data.model.ReadingStatus
import com.thales.minhaestante.data.remote.SearchDocDto
import com.thales.minhaestante.data.remote.WorkDto
import com.thales.minhaestante.testing.FakeOpenLibraryApi
import com.thales.minhaestante.testing.FakeShelfStorage
import com.thales.minhaestante.testing.MainDispatcherRule
import com.thales.minhaestante.testing.offlineError
import com.thales.minhaestante.testing.testBook
import com.thales.minhaestante.ui.detail.BookDetailUiState
import com.thales.minhaestante.ui.detail.BookDetailViewModel
import com.thales.minhaestante.ui.result.SearchResultViewModel
import com.thales.minhaestante.ui.result.WorkDetailsState
import com.thales.minhaestante.ui.search.SearchResultsState
import com.thales.minhaestante.ui.search.SearchViewModel
import com.thales.minhaestante.ui.shelf.ShelfUiState
import com.thales.minhaestante.ui.shelf.ShelfViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class ViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val storage = FakeShelfStorage()
    private val api = FakeOpenLibraryApi()
    private val repository = BookRepository(
        storage = storage,
        api = api,
        seedBooks = listOf(testBook("a"), testBook("b", ReadingStatus.READING)),
    )

    private fun <T> TestScope.collect(flow: StateFlow<T>) {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { flow.collect {} }
    }

    @Test
    fun `estante carrega e filtra por status`() = runTest {
        val viewModel = ShelfViewModel(repository)
        collect(viewModel.uiState)

        val loaded = viewModel.uiState.value as ShelfUiState.Success
        assertEquals(2, loaded.books.size)

        viewModel.selectFilter(ReadingStatus.READING)
        assertEquals(listOf("b"), (viewModel.uiState.value as ShelfUiState.Success).books.map { it.id })

        viewModel.selectFilter(ReadingStatus.READ)
        val empty = viewModel.uiState.value as ShelfUiState.Empty
        assertEquals(ReadingStatus.READ, empty.filters.selected)
        assertEquals(2, empty.filters.totalCount)
    }

    @Test
    fun `estante mostra erro e se recupera ao tentar de novo`() = runTest {
        storage.readError = IOException("falha de leitura")
        val viewModel = ShelfViewModel(repository)
        collect(viewModel.uiState)

        assertEquals(ShelfUiState.Error, viewModel.uiState.value)

        storage.readError = null
        viewModel.loadShelf()

        assertTrue(viewModel.uiState.value is ShelfUiState.Success)
    }

    @Test
    fun `estante vazia gera estado vazio`() = runTest {
        storage.stored = emptyList()
        val viewModel = ShelfViewModel(repository)
        collect(viewModel.uiState)

        val empty = viewModel.uiState.value as ShelfUiState.Empty
        assertEquals(null, empty.filters.selected)
        assertEquals(0, empty.filters.totalCount)
    }

    @Test
    fun `detalhe atualiza status e trata livro inexistente`() = runTest {
        val viewModel = BookDetailViewModel("a", repository)
        collect(viewModel.uiState)

        viewModel.updateStatus(ReadingStatus.READ)
        viewModel.updateRating(5)

        val book = (viewModel.uiState.value as BookDetailUiState.Success).book
        assertEquals(ReadingStatus.READ, book.status)
        assertEquals(5, book.rating)

        val missing = BookDetailViewModel("nao-existe", repository)
        collect(missing.uiState)
        assertEquals(BookDetailUiState.NotFound, missing.uiState.value)
    }

    @Test
    fun `detalhe avisa quando nao consegue salvar`() = runTest {
        val viewModel = BookDetailViewModel("a", repository)
        collect(viewModel.uiState)
        storage.writeError = IOException("disco cheio")

        viewModel.updateStatus(ReadingStatus.READ)

        assertEquals(R.string.error_save, viewModel.userMessage.value?.textRes)
        viewModel.messageShown()
        assertEquals(null, viewModel.userMessage.value)
    }

    @Test
    fun `remover livro leva ao estado removido`() = runTest {
        val viewModel = BookDetailViewModel("a", repository)
        collect(viewModel.uiState)

        viewModel.removeBook()

        assertEquals(BookDetailUiState.Removed, viewModel.uiState.value)
    }

    @Test
    fun `busca passa por sucesso, vazio e erro`() = runTest {
        val viewModel = SearchViewModel(repository)
        collect(viewModel.uiState)
        assertEquals(SearchResultsState.Idle, viewModel.uiState.value.results)

        api.docs = listOf(SearchDocDto(key = "/works/a", title = "Livro a"))
        viewModel.onQueryChange("livro")
        viewModel.search()
        val success = viewModel.uiState.value
        assertEquals(listOf("a"), (success.results as SearchResultsState.Success).results.map { it.workId })
        assertTrue("a" in success.shelfIds)

        api.docs = emptyList()
        viewModel.search()
        assertEquals(SearchResultsState.Empty("livro"), viewModel.uiState.value.results)

        api.error = offlineError()
        viewModel.search()
        assertEquals(SearchResultsState.Error(R.string.error_no_connection), viewModel.uiState.value.results)

        api.error = HttpException(Response.error<Any>(503, "".toResponseBody()))
        viewModel.retry()
        assertEquals(SearchResultsState.Error(R.string.error_server), viewModel.uiState.value.results)
    }

    @Test
    fun `busca ignora texto em branco`() = runTest {
        val viewModel = SearchViewModel(repository)
        collect(viewModel.uiState)

        viewModel.onQueryChange("   ")
        viewModel.search()

        assertEquals(SearchResultsState.Idle, viewModel.uiState.value.results)
        assertEquals(null, api.lastQuery)
    }

    @Test
    fun `resultado carrega detalhes e adiciona a estante`() = runTest {
        api.docs = listOf(SearchDocDto(key = "/works/OL9W", title = "Novo livro"))
        api.work = WorkDto(description = "Sinopse da obra", subjects = listOf("Fantasia"))
        val result = repository.search("novo").single()
        val viewModel = SearchResultViewModel(result, repository)
        collect(viewModel.uiState)

        val details = viewModel.uiState.value.details as WorkDetailsState.Success
        assertEquals("Sinopse da obra", details.details.description)
        assertEquals(false, viewModel.uiState.value.isOnShelf)

        viewModel.addToShelf()

        assertEquals(true, viewModel.uiState.value.isOnShelf)
        assertEquals(R.string.book_added, viewModel.userMessage.value?.textRes)
        val saved = repository.books.value!!.first { it.id == "OL9W" }
        assertEquals("Sinopse da obra", saved.synopsis)
        assertEquals(listOf("Fantasia"), saved.genres)
    }

    @Test
    fun `resultado mostra erro quando os detalhes falham`() = runTest {
        api.docs = listOf(SearchDocDto(key = "/works/OL9W", title = "Novo livro"))
        val result = repository.search("novo").single()
        api.error = offlineError()

        val viewModel = SearchResultViewModel(result, repository)
        collect(viewModel.uiState)

        assertEquals(WorkDetailsState.Error(R.string.error_no_connection), viewModel.uiState.value.details)

        api.error = null
        viewModel.loadDetails()
        assertTrue(viewModel.uiState.value.details is WorkDetailsState.Success)
    }
}
