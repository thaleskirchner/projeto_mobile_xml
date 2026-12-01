package com.thales.minhaestante.data.model

import kotlinx.serialization.Serializable

@Serializable
data class Book(
    val id: String,
    val title: String,
    val subtitle: String? = null,
    val author: String? = null,
    val publisher: String? = null,
    val publicationYear: Int? = null,
    val pageCount: Int? = null,
    val genres: List<String> = emptyList(),
    val synopsis: String? = null,
    val rating: Int? = null,
    val status: ReadingStatus = ReadingStatus.WANT_TO_READ,
    val coverUrl: String? = null,
    val localCover: String? = null,
) {
    init {
        require(id.isNotBlank()) { "O id do livro não pode ser vazio" }
        require(title.isNotBlank()) { "O título do livro não pode ser vazio" }
        require(rating == null || rating in 1..MAX_RATING) { "A nota deve estar entre 1 e $MAX_RATING" }
        require(pageCount == null || pageCount > 0) { "O número de páginas deve ser positivo" }
    }

    companion object {
        const val MAX_RATING = 5
    }
}
