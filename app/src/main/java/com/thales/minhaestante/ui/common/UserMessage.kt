package com.thales.minhaestante.ui.common

import androidx.annotation.StringRes
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalResources

data class UserMessage(
    @param:StringRes val textRes: Int,
    val args: List<String> = emptyList(),
    val id: Long = System.nanoTime(),
)

@Composable
fun UserMessageEffect(
    message: UserMessage?,
    snackbarHostState: SnackbarHostState,
    onMessageShown: () -> Unit,
) {
    val resources = LocalResources.current
    val currentOnMessageShown by rememberUpdatedState(onMessageShown)
    LaunchedEffect(message) {
        if (message == null) return@LaunchedEffect
        val text = resources.getString(message.textRes, *message.args.toTypedArray())
        snackbarHostState.showSnackbar(text)
        currentOnMessageShown()
    }
}
