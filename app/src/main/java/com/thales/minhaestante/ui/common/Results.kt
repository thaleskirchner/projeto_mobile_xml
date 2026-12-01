package com.thales.minhaestante.ui.common

import androidx.annotation.StringRes
import com.thales.minhaestante.R
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.SerializationException
import retrofit2.HttpException
import java.io.IOException

suspend fun <T> runCatchingCancellable(block: suspend () -> T): Result<T> =
    try {
        Result.success(block())
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

@StringRes
fun Throwable.toNetworkMessageRes(): Int = when (this) {
    is IOException -> R.string.error_no_connection
    is HttpException -> R.string.error_server
    is SerializationException -> R.string.error_invalid_response
    else -> R.string.error_unexpected
}
