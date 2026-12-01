package com.thales.minhaestante.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.thales.minhaestante.data.BookRepository
import com.thales.minhaestante.ui.detail.BookDetailScreen
import com.thales.minhaestante.ui.detail.BookDetailViewModel
import com.thales.minhaestante.ui.result.SearchResultScreen
import com.thales.minhaestante.ui.result.SearchResultViewModel
import com.thales.minhaestante.ui.search.SearchScreen
import com.thales.minhaestante.ui.search.SearchViewModel
import com.thales.minhaestante.ui.shelf.ShelfScreen
import com.thales.minhaestante.ui.shelf.ShelfViewModel

@Composable
fun MinhaEstanteNavDisplay(
    repository: BookRepository,
    modifier: Modifier = Modifier,
) {
    val backStack = rememberNavBackStack(ShelfRoute)
    val goBack: () -> Unit = { backStack.removeLastOrNull() }
    val navigateTo: (NavKey) -> Unit = { route ->
        if (backStack.lastOrNull() != route) backStack.add(route)
    }

    NavDisplay(
        backStack = backStack,
        modifier = modifier,
        onBack = goBack,
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator(),
        ),
        entryProvider = entryProvider {
            entry<ShelfRoute> {
                ShelfScreen(
                    viewModel = viewModel { ShelfViewModel(repository) },
                    onBookClick = { bookId -> navigateTo(BookDetailRoute(bookId)) },
                    onSearchClick = { navigateTo(SearchRoute) },
                )
            }
            entry<BookDetailRoute> { route ->
                BookDetailScreen(
                    viewModel = viewModel { BookDetailViewModel(route.bookId, repository) },
                    onBack = goBack,
                )
            }
            entry<SearchRoute> {
                SearchScreen(
                    viewModel = viewModel { SearchViewModel(repository) },
                    onBack = goBack,
                    onResultClick = { result -> navigateTo(SearchResultRoute(result)) },
                )
            }
            entry<SearchResultRoute> { route ->
                SearchResultScreen(
                    viewModel = viewModel { SearchResultViewModel(route.result, repository) },
                    onBack = goBack,
                    onOpenOnShelf = { bookId -> navigateTo(BookDetailRoute(bookId)) },
                )
            }
        },
    )
}
