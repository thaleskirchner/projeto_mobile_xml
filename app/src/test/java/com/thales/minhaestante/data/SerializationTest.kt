package com.thales.minhaestante.data

import com.thales.minhaestante.data.local.SeedBooks
import com.thales.minhaestante.data.local.ShelfFile
import com.thales.minhaestante.data.model.Book
import com.thales.minhaestante.data.model.ReadingStatus
import com.thales.minhaestante.data.remote.SearchResponseDto
import com.thales.minhaestante.data.remote.WorkDto
import com.thales.minhaestante.data.remote.toSearchResult
import com.thales.minhaestante.data.remote.toWorkDetails
import kotlinx.serialization.SerializationException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SerializationTest {

    @Test
    fun `estante faz ida e volta em JSON sem perder dados`() {
        val file = ShelfFile(books = SeedBooks.books)

        val decoded = AppJson.decodeFromString<ShelfFile>(AppJson.encodeToString(file))

        assertEquals(file, decoded)
    }

    @Test
    fun `campos opcionais ausentes viram null e chaves desconhecidas sao ignoradas`() {
        val json = """
            {"books":[{"id":"1","title":"Livro","campoNovo":true,"status":"STATUS_FUTURO"}]}
        """.trimIndent()

        val book = AppJson.decodeFromString<ShelfFile>(json).books.single()

        assertEquals(Book(id = "1", title = "Livro"), book)
        assertNull(book.author)
        assertNull(book.pageCount)
        assertEquals(ReadingStatus.WANT_TO_READ, book.status)
    }

    @Test(expected = SerializationException::class)
    fun `arquivo corrompido gera erro de serializacao`() {
        AppJson.decodeFromString<ShelfFile>("{\"books\": [")
    }

    @Test
    fun `resposta de busca usa os nomes da API`() {
        val json = """
            {"numFound":1,"docs":[{"key":"/works/OL1003040W","title":"Dom Casmurro",
            "author_name":["Machado de Assis"],"first_publish_year":1899,
            "number_of_pages_median":269,"cover_i":647501}]}
        """.trimIndent()

        val result = AppJson.decodeFromString<SearchResponseDto>(json).docs.single().toSearchResult()

        assertEquals("OL1003040W", result?.workId)
        assertEquals("Machado de Assis", result?.author)
        assertEquals(1899, result?.firstPublishYear)
        assertEquals(269, result?.pageCount)
        assertEquals("https://covers.openlibrary.org/b/id/647501-M.jpg", result?.coverUrl)
    }

    @Test
    fun `descricao da obra aceita texto simples`() {
        val work = AppJson.decodeFromString<WorkDto>("""{"description":"Uma história."}""")

        assertEquals("Uma história.", work.toWorkDetails().description)
    }

    @Test
    fun `descricao da obra aceita objeto com value`() {
        val json = """{"description":{"type":"/type/text","value":"Outra história."},"subjects":["A","A","B"]}"""

        val details = AppJson.decodeFromString<WorkDto>(json).toWorkDetails()

        assertEquals("Outra história.", details.description)
        assertEquals(listOf("A", "B"), details.subjects)
    }

    @Test
    fun `descricao ausente ou nula vira null`() {
        assertNull(AppJson.decodeFromString<WorkDto>("""{"title":"X"}""").description)
        assertNull(AppJson.decodeFromString<WorkDto>("""{"description":null}""").description)
    }
}
