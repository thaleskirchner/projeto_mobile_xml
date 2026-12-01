package com.thales.minhaestante.data.model

import com.thales.minhaestante.data.local.SeedBooks
import com.thales.minhaestante.ui.components.localCoverRes
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

class ModelTest {

    @Test(expected = IllegalArgumentException::class)
    fun `nota fora do intervalo e rejeitada`() {
        Book(id = "1", title = "Livro", rating = 6)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `titulo vazio e rejeitado`() {
        Book(id = "1", title = " ")
    }

    @Test
    fun `livros iniciais possuem ids unicos`() {
        val ids = SeedBooks.books.map { it.id }
        assertEquals(ids.size, ids.toSet().size)
    }

    @Test
    fun `livros iniciais possuem capas locais distintas e mapeadas`() {
        val keys = SeedBooks.books.map { it.localCover }
        assertEquals(SeedBooks.books.size, keys.toSet().size)
        keys.forEach { assertNotNull(localCoverRes(it)) }
    }

    @Test
    fun `resultado de busca vira livro com dados da obra`() {
        val result = SearchResult(workId = "OL1W", title = "Livro", author = null, coverUrl = "url")
        val details = WorkDetails(description = "Sinopse", subjects = listOf("Romance"))

        val book = result.toBook(details)

        assertEquals("OL1W", book.id)
        assertEquals("Sinopse", book.synopsis)
        assertEquals(listOf("Romance"), book.genres)
        assertEquals(ReadingStatus.WANT_TO_READ, book.status)
        assertEquals(null, book.author)
    }
}
