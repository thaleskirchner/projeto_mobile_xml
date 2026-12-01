package com.thales.minhaestante.data.local

import android.util.AtomicFile
import androidx.core.util.readText
import androidx.core.util.writeText
import com.thales.minhaestante.data.model.Book
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.io.File
import java.io.FileNotFoundException

@Serializable
data class ShelfFile(
    val version: Int = CURRENT_VERSION,
    val books: List<Book> = emptyList(),
) {
    companion object {
        const val CURRENT_VERSION = 1
    }
}

class JsonFileShelfStorage(
    file: File,
    private val json: Json,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : ShelfStorage {

    private val atomicFile = AtomicFile(file)

    override suspend fun read(): List<Book>? = withContext(ioDispatcher) {
        val content = try {
            atomicFile.readText()
        } catch (_: FileNotFoundException) {
            return@withContext null
        }
        json.decodeFromString<ShelfFile>(content).books
    }

    override suspend fun write(books: List<Book>) = withContext(ioDispatcher) {
        atomicFile.writeText(json.encodeToString(ShelfFile(books = books)))
    }
}
