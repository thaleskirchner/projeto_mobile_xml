package com.thales.minhaestante.data

import com.thales.minhaestante.data.model.ReadingStatus
import com.thales.minhaestante.data.remote.SearchDocDto
import com.thales.minhaestante.testing.FakeOpenLibraryApi
import com.thales.minhaestante.testing.FakeShelfStorage
import com.thales.minhaestante.testing.testBook
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

class BookRepositoryTest {

    private val seed = listOf(testBook("a"), testBook("b", ReadingStatus.READING))
    private val storage = FakeShelfStorage()
    private val api = FakeOpenLibraryApi()
    private val repository = BookRepository(storage, api, seed)

    @Test
    fun `primeira carga usa os livros iniciais e salva no armazenamento`() = runTest {
        assertNull(repository.books.value)

        repository.loadShelf()

        assertEquals(seed, repository.books.value)
        assertEquals(seed, storage.stored)
    }

    @Test
    fun `carga usa os livros salvos quando existem`() = runTest {
        val saved = listOf(testBook("x"))
        storage.stored = saved

        repository.loadShelf()

        assertEquals(saved, repository.books.value)
        assertEquals(0, storage.writeCount)
    }

    @Test
    fun `carga repetida nao le o armazenamento de novo`() = runTest {
        repository.loadShelf()
        storage.stored = emptyList()

        repository.loadShelf()

        assertEquals(seed, repository.books.value)
    }

    @Test
    fun `alterar status e nota persiste uma copia atualizada`() = runTest {
        repository.loadShelf()
        val original = repository.books.value!!.first { it.id == "a" }

        repository.updateStatus("a", ReadingStatus.READ)
        repository.updateRating("a", 4)

        val updated = repository.books.value!!.first { it.id == "a" }
        assertEquals(ReadingStatus.READ, updated.status)
        assertEquals(4, updated.rating)
        assertEquals(ReadingStatus.WANT_TO_READ, original.status)
        assertEquals(repository.books.value, storage.stored)
    }

    @Test
    fun `adicionar livro repetido nao duplica`() = runTest {
        repository.loadShelf()

        repository.addBook(testBook("c"))
        repository.addBook(testBook("c"))

        assertEquals(listOf("c", "a", "b"), repository.books.value!!.map { it.id })
    }

    @Test
    fun `remover livro tira da estante`() = runTest {
        repository.loadShelf()

        repository.removeBook("a")

        assertEquals(listOf("b"), repository.books.value!!.map { it.id })
    }

    @Test
    fun `falha ao salvar mantem o estado anterior`() = runTest {
        repository.loadShelf()
        storage.writeError = IOException("disco cheio")

        val result = runCatching { repository.updateStatus("a", ReadingStatus.READ) }

        assertTrue(result.exceptionOrNull() is IOException)
        assertEquals(seed, repository.books.value)
    }

    @Test(expected = IllegalStateException::class)
    fun `alterar antes de carregar falha`() = runTest {
        repository.updateStatus("a", ReadingStatus.READ)
    }

    @Test
    fun `busca descarta resultados invalidos e duplicados`() = runTest {
        api.docs = listOf(
            SearchDocDto(key = "/works/OL1W", title = "Válido", coverId = 10),
            SearchDocDto(key = "/works/OL1W", title = "Duplicado"),
            SearchDocDto(key = null, title = "Sem chave"),
            SearchDocDto(key = "/works/OL2W", title = "   "),
        )

        val results = repository.search("  machado  ")

        assertEquals("machado", api.lastQuery)
        assertEquals(listOf("OL1W"), results.map { it.workId })
        assertEquals("https://covers.openlibrary.org/b/id/10-M.jpg", results.single().coverUrl)
    }
}
