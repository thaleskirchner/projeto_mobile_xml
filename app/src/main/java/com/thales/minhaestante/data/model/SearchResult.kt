package com.thales.minhaestante.data.model

import kotlinx.serialization.Serializable

@Serializable
data class SearchResult(
    val workId: String,
    val title: String,
    val subtitle: String? = null,
    val author: String? = null,
    val firstPublishYear: Int? = null,
    val pageCount: Int? = null,
    val coverUrl: String? = null,
)

data class WorkDetails(
    val description: String?,
    val subjects: List<String>,
)

fun SearchResult.toBook(details: WorkDetails? = null): Book = Book(
    id = workId,
    title = title,
    subtitle = subtitle,
    author = author,
    publicationYear = firstPublishYear,
    pageCount = pageCount,
    genres = details?.subjects.orEmpty(),
    synopsis = details?.description,
    coverUrl = coverUrl,
)
