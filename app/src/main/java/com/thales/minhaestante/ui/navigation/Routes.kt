package com.thales.minhaestante.ui.navigation

import androidx.navigation3.runtime.NavKey
import com.thales.minhaestante.data.model.SearchResult
import kotlinx.serialization.Serializable

@Serializable
data object ShelfRoute : NavKey

@Serializable
data class BookDetailRoute(val bookId: String) : NavKey

@Serializable
data object SearchRoute : NavKey

@Serializable
data class SearchResultRoute(val result: SearchResult) : NavKey
