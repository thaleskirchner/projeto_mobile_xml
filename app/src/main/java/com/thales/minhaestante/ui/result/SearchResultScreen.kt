package com.thales.minhaestante.ui.result

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.thales.minhaestante.R
import com.thales.minhaestante.ui.common.UserMessageEffect
import com.thales.minhaestante.ui.components.BookCover
import com.thales.minhaestante.ui.components.BookHeader
import com.thales.minhaestante.ui.components.BookInfoRow
import com.thales.minhaestante.ui.components.DetailSection
import com.thales.minhaestante.ui.components.GenreRow

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchResultScreen(
    viewModel: SearchResultViewModel,
    onBack: () -> Unit,
    onOpenOnShelf: (String) -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val userMessage by viewModel.userMessage.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    UserMessageEffect(userMessage, snackbarHostState, viewModel::messageShown)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.result_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.action_back),
                        )
                    }
                },
            )
        },
        bottomBar = {
            ShelfActionBar(
                isOnShelf = uiState.isOnShelf,
                isSaving = uiState.isSaving,
                onAddClick = viewModel::addToShelf,
                onOpenClick = { onOpenOnShelf(uiState.result.workId) },
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        val result = uiState.result
        Column(
            modifier = Modifier
                .padding(innerPadding)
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
                    title = result.title,
                    localCover = null,
                    coverUrl = result.coverUrl,
                    contentDescription = stringResource(R.string.cover_content_description, result.title),
                    iconSize = 72.dp,
                    modifier = Modifier.size(width = 136.dp, height = 200.dp),
                )
            }
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                BookHeader(title = result.title, subtitle = result.subtitle, author = result.author)
                BookInfoRow(
                    publicationYear = result.firstPublishYear,
                    pageCount = result.pageCount,
                    publisher = null,
                )
                WorkDetailsSection(state = uiState.details, onRetry = viewModel::loadDetails)
            }
        }
    }
}

@Composable
private fun WorkDetailsSection(state: WorkDetailsState, onRetry: () -> Unit) {
    when (state) {
        WorkDetailsState.Loading -> DetailSection(title = stringResource(R.string.label_synopsis)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.semantics(mergeDescendants = true) {
                    liveRegion = LiveRegionMode.Polite
                },
            ) {
                CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 3.dp)
                Text(
                    text = stringResource(R.string.details_loading),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        is WorkDetailsState.Error -> DetailSection(title = stringResource(R.string.label_synopsis)) {
            Text(
                text = stringResource(R.string.details_error, stringResource(state.messageRes)),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
            )
            TextButton(onClick = onRetry) {
                Text(stringResource(R.string.action_retry))
            }
        }
        is WorkDetailsState.Success -> {
            val subjects = state.details.subjects
            if (subjects.isNotEmpty()) {
                DetailSection(title = stringResource(R.string.label_subjects)) {
                    GenreRow(subjects)
                }
            }
            DetailSection(title = stringResource(R.string.label_synopsis)) {
                Text(
                    text = state.details.description ?: stringResource(R.string.no_synopsis),
                    style = MaterialTheme.typography.bodyLarge,
                )
            }
        }
    }
}

@Composable
private fun ShelfActionBar(
    isOnShelf: Boolean,
    isSaving: Boolean,
    onAddClick: () -> Unit,
    onOpenClick: () -> Unit,
) {
    Surface(tonalElevation = 3.dp) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
        ) {
            if (isOnShelf) {
                FilledTonalButton(onClick = onOpenClick, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Filled.CheckCircle, contentDescription = null)
                    Text(
                        text = stringResource(R.string.action_open_on_shelf),
                        modifier = Modifier.padding(start = ButtonDefaults.IconSpacing),
                    )
                }
            } else {
                Button(
                    onClick = onAddClick,
                    enabled = !isSaving,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    if (isSaving) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(ButtonDefaults.IconSize),
                            strokeWidth = 2.dp,
                        )
                    } else {
                        Icon(Icons.Filled.Add, contentDescription = null)
                    }
                    Text(
                        text = stringResource(R.string.action_add_to_shelf),
                        modifier = Modifier.padding(start = ButtonDefaults.IconSpacing),
                    )
                }
            }
        }
    }
}
