package com.thales.minhaestante.data.local

import com.thales.minhaestante.data.model.Book

interface ShelfStorage {
    suspend fun read(): List<Book>?
    suspend fun write(books: List<Book>)
}
