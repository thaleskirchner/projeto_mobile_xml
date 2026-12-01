package com.thales.minhaestante.ui.components

import androidx.compose.foundation.layout.Row
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import com.thales.minhaestante.R
import com.thales.minhaestante.data.model.Book

@Composable
fun RatingBar(
    rating: Int?,
    onRatingChange: (Int?) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    Row(modifier = modifier) {
        for (value in 1..Book.MAX_RATING) {
            val filled = rating != null && value <= rating
            IconButton(
                onClick = { onRatingChange(if (value == rating) null else value) },
                enabled = enabled,
                modifier = Modifier.semantics { selected = value == rating },
            ) {
                Icon(
                    imageVector = if (filled) Icons.Filled.Star else AppIcons.StarBorder,
                    contentDescription = stringResource(R.string.rate_action, value, Book.MAX_RATING),
                    tint = MaterialTheme.colorScheme.primary,
                )
            }
        }
    }
}
