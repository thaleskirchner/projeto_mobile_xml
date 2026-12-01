package com.thales.minhaestante.ui.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.thales.minhaestante.R
import com.thales.minhaestante.data.model.Book
import com.thales.minhaestante.data.model.ReadingStatus
import com.thales.minhaestante.ui.common.UserMessageEffect
import com.thales.minhaestante.ui.components.AppIcons
import com.thales.minhaestante.ui.components.BookCover
import com.thales.minhaestante.ui.components.BookHeader
import com.thales.minhaestante.ui.components.BookInfoRow
import com.thales.minhaestante.ui.components.DetailSection
import com.thales.minhaestante.ui.components.GenreRow
import com.thales.minhaestante.ui.components.LoadingContent
import com.thales.minhaestante.ui.components.MessageContent
import com.thales.minhaestante.ui.components.RatingBar
import com.thales.minhaestante.ui.components.hintRes
import com.thales.minhaestante.ui.components.labelRes

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookDetailScreen(
    viewModel: BookDetailViewModel,
    onBack: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val userMessage by viewModel.userMessage.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var showRemoveDialog by rememberSaveable { mutableStateOf(false) }

    UserMessageEffect(userMessage, snackbarHostState, viewModel::messageShown)

    LaunchedEffect(uiState) {
        if (uiState == BookDetailUiState.Removed) onBack()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.detail_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.action_back),
                        )
                    }
                },
                actions = {
                    if (uiState is BookDetailUiState.Success) {
                        IconButton(onClick = { showRemoveDialog = true }) {
                            Icon(
                                imageVector = Icons.Filled.Delete,
                                contentDescription = stringResource(R.string.action_remove),
                            )
                        }
                    }
                },
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        val modifier = Modifier.padding(innerPadding)
        when (val state = uiState) {
            BookDetailUiState.Loading, BookDetailUiState.Removed ->
                LoadingContent(stringResource(R.string.shelf_loading), modifier)
            BookDetailUiState.Error -> MessageContent(
                icon = AppIcons.Book,
                title = stringResource(R.string.shelf_error_title),
                message = stringResource(R.string.shelf_error_message),
                actionLabel = stringResource(R.string.action_retry),
                onAction = viewModel::loadShelf,
                modifier = modifier,
            )
            BookDetailUiState.NotFound -> MessageContent(
                icon = AppIcons.Book,
                title = stringResource(R.string.book_not_found_title),
                message = stringResource(R.string.book_not_found_message),
                actionLabel = stringResource(R.string.action_back),
                onAction = onBack,
                modifier = modifier,
            )
            is BookDetailUiState.Success -> BookDetailContent(
                book = state.book,
                onStatusChange = viewModel::updateStatus,
                onRatingChange = viewModel::updateRating,
                modifier = modifier,
            )
        }
    }

    val successState = uiState as? BookDetailUiState.Success
    if (showRemoveDialog && successState != null) {
        AlertDialog(
            onDismissRequest = { showRemoveDialog = false },
            title = { Text(stringResource(R.string.remove_dialog_title)) },
            text = { Text(stringResource(R.string.remove_dialog_message, successState.book.title)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showRemoveDialog = false
                        viewModel.removeBook()
                    },
                ) {
                    Text(stringResource(R.string.action_remove))
                }
            },
            dismissButton = {
                TextButton(onClick = { showRemoveDialog = false }) {
                    Text(stringResource(R.string.action_cancel))
                }
            },
        )
    }
}

@Composable
private fun BookDetailContent(
    book: Book,
    onStatusChange: (ReadingStatus) -> Unit,
    onRatingChange: (Int?) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surfaceContainer)
                .padding(vertical = 24.dp),
            contentAlignment = Alignment.Center,
        ) {
            BookCover(
                title = book.title,
                localCover = book.localCover,
                coverUrl = book.coverUrl,
                contentDescription = stringResource(R.string.cover_content_description, book.title),
                iconSize = 72.dp,
                modifier = Modifier.size(width = 136.dp, height = 200.dp),
            )
        }

        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            BookHeader(title = book.title, subtitle = book.subtitle, author = book.author)

            BookInfoRow(
                publicationYear = book.publicationYear,
                pageCount = book.pageCount,
                publisher = book.publisher,
            )

            DetailSection(title = stringResource(R.string.label_status)) {
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    ReadingStatus.entries.forEachIndexed { index, status ->
                        SegmentedButton(
                            selected = book.status == status,
                            onClick = { onStatusChange(status) },
                            shape = SegmentedButtonDefaults.itemShape(index, ReadingStatus.entries.size),
                        ) {
                            Text(stringResource(status.labelRes))
                        }
                    }
                }
                Text(
                    text = stringResource(book.status.hintRes),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            DetailSection(title = stringResource(R.string.label_rating)) {
                RatingBar(rating = book.rating, onRatingChange = onRatingChange)
                Text(
                    text = book.rating?.let { stringResource(R.string.rating_value, it, Book.MAX_RATING) }
                        ?: stringResource(R.string.no_rating),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            if (book.genres.isNotEmpty()) {
                DetailSection(title = stringResource(R.string.label_genres)) {
                    GenreRow(book.genres)
                }
            }

            DetailSection(title = stringResource(R.string.label_synopsis)) {
                Text(
                    text = book.synopsis ?: stringResource(R.string.no_synopsis),
                    style = MaterialTheme.typography.bodyLarge,
                )
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}
