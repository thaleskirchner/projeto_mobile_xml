package com.thales.minhaestante.ui.shelf

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.thales.minhaestante.R
import com.thales.minhaestante.data.model.Book
import com.thales.minhaestante.data.model.ReadingStatus
import com.thales.minhaestante.ui.components.AppIcons
import com.thales.minhaestante.ui.components.BookCover
import com.thales.minhaestante.ui.components.LoadingContent
import com.thales.minhaestante.ui.components.MessageContent
import com.thales.minhaestante.ui.components.RatingLabel
import com.thales.minhaestante.ui.components.StatusBadge
import com.thales.minhaestante.ui.components.bookMetaLine
import com.thales.minhaestante.ui.components.labelRes

@Composable
fun ShelfScreen(
    viewModel: ShelfViewModel,
    onBookClick: (String) -> Unit,
    onSearchClick: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    ShelfContent(
        uiState = uiState,
        onFilterSelected = viewModel::selectFilter,
        onRetry = viewModel::loadShelf,
        onBookClick = onBookClick,
        onSearchClick = onSearchClick,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ShelfContent(
    uiState: ShelfUiState,
    onFilterSelected: (ReadingStatus?) -> Unit,
    onRetry: () -> Unit,
    onBookClick: (String) -> Unit,
    onSearchClick: () -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(stringResource(R.string.app_name))
                        shelfSummary(uiState)?.let { summary ->
                            Text(
                                text = summary,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                },
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onSearchClick,
                icon = { Icon(Icons.Filled.Search, contentDescription = null) },
                text = { Text(stringResource(R.string.action_search_books)) },
            )
        },
    ) { innerPadding ->
        val layoutDirection = LocalLayoutDirection.current
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    start = innerPadding.calculateStartPadding(layoutDirection),
                    top = innerPadding.calculateTopPadding(),
                    end = innerPadding.calculateEndPadding(layoutDirection),
                ),
        ) {
            val listBottomPadding = innerPadding.calculateBottomPadding() + FAB_SPACE
            when (uiState) {
                ShelfUiState.Loading -> LoadingContent(stringResource(R.string.shelf_loading))
                ShelfUiState.Error -> MessageContent(
                    icon = AppIcons.Book,
                    title = stringResource(R.string.shelf_error_title),
                    message = stringResource(R.string.shelf_error_message),
                    actionLabel = stringResource(R.string.action_retry),
                    onAction = onRetry,
                )
                is ShelfUiState.Empty -> {
                    FilterRow(uiState.filters, onFilterSelected)
                    ShelfEmptyContent(
                        filters = uiState.filters,
                        onShowAll = { onFilterSelected(null) },
                        onSearchClick = onSearchClick,
                    )
                }
                is ShelfUiState.Success -> {
                    FilterRow(uiState.filters, onFilterSelected)
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(
                            start = 16.dp,
                            top = 8.dp,
                            end = 16.dp,
                            bottom = listBottomPadding,
                        ),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        items(uiState.books, key = { it.id }) { book ->
                            BookListItem(
                                book = book,
                                onClick = { onBookClick(book.id) },
                                modifier = Modifier.animateItem(),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun shelfSummary(uiState: ShelfUiState): String? {
    val filters = when (uiState) {
        is ShelfUiState.Empty -> uiState.filters
        is ShelfUiState.Success -> uiState.filters
        else -> return null
    }
    val selected = filters.selected ?: return pluralStringResource(
        R.plurals.books_total,
        filters.totalCount,
        filters.totalCount,
    )
    val visible = filters.countByStatus[selected] ?: 0
    return stringResource(R.string.books_filtered, visible, filters.totalCount)
}

@Composable
private fun FilterRow(filters: ShelfFilters, onFilterSelected: (ReadingStatus?) -> Unit) {
    val options = listOf<ReadingStatus?>(null) + ReadingStatus.entries
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(options, key = { it?.name ?: "ALL" }) { status ->
            val selected = filters.selected == status
            val count = if (status == null) filters.totalCount else filters.countByStatus[status] ?: 0
            val label = if (status == null) {
                stringResource(R.string.filter_all)
            } else {
                stringResource(status.labelRes)
            }
            FilterChip(
                selected = selected,
                onClick = { onFilterSelected(status) },
                label = { Text(stringResource(R.string.filter_label_with_count, label, count)) },
                leadingIcon = if (selected) {
                    {
                        Icon(
                            imageVector = Icons.Filled.Check,
                            contentDescription = null,
                            modifier = Modifier.size(FilterChipDefaults.IconSize),
                        )
                    }
                } else {
                    null
                },
            )
        }
    }
}

@Composable
private fun ShelfEmptyContent(
    filters: ShelfFilters,
    onShowAll: () -> Unit,
    onSearchClick: () -> Unit,
) {
    val selected = filters.selected
    if (selected == null) {
        MessageContent(
            icon = AppIcons.Book,
            title = stringResource(R.string.empty_title),
            message = stringResource(R.string.empty_message_all),
            actionLabel = stringResource(R.string.action_search_books),
            onAction = onSearchClick,
        )
    } else {
        MessageContent(
            icon = AppIcons.Book,
            title = stringResource(R.string.empty_title),
            message = stringResource(R.string.empty_message_filtered, stringResource(selected.labelRes)),
            actionLabel = stringResource(R.string.action_show_all),
            onAction = onShowAll,
        )
    }
}

@Composable
private fun BookListItem(book: Book, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Card(onClick = onClick, modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            BookCover(
                title = book.title,
                localCover = book.localCover,
                coverUrl = book.coverUrl,
                contentDescription = null,
                modifier = Modifier.size(width = 56.dp, height = 80.dp),
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = book.title,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = book.author ?: stringResource(R.string.unknown_author),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                bookMetaLine(book.publicationYear, book.pageCount)?.let { meta ->
                    Text(
                        text = meta,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    StatusBadge(book.status)
                    book.rating?.let { RatingLabel(it) }
                }
            }
        }
    }
}

private val FAB_SPACE = 88.dp
