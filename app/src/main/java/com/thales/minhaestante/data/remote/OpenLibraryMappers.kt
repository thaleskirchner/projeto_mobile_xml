package com.thales.minhaestante.data.remote

import com.thales.minhaestante.data.model.SearchResult
import com.thales.minhaestante.data.model.WorkDetails

private const val MAX_SUBJECTS = 6
private const val DESCRIPTION_SEPARATOR = "----------"

fun SearchDocDto.toSearchResult(): SearchResult? {
    val workId = key?.substringAfterLast('/')?.takeIf { it.isNotBlank() } ?: return null
    val cleanTitle = title.cleaned() ?: return null
    return SearchResult(
        workId = workId,
        title = cleanTitle,
        subtitle = subtitle.cleaned(),
        author = authorNames
            ?.mapNotNull { it.cleaned() }
            ?.distinct()
            ?.takeIf { it.isNotEmpty() }
            ?.joinToString(separator = ", "),
        firstPublishYear = firstPublishYear,
        pageCount = pagesMedian?.takeIf { it > 0 },
        coverUrl = coverId?.takeIf { it > 0 }?.let(OpenLibraryApi::coverUrl),
    )
}

fun WorkDto.toWorkDetails(): WorkDetails = WorkDetails(
    description = description?.substringBefore(DESCRIPTION_SEPARATOR).cleaned(),
    subjects = subjects.mapNotNull { it.cleaned() }.distinct().take(MAX_SUBJECTS),
)

private fun String?.cleaned(): String? = this?.trim()?.takeIf { it.isNotEmpty() }
