package com.thales.minhaestante

import android.content.Context
import com.thales.minhaestante.data.AppJson
import com.thales.minhaestante.data.BookRepository
import com.thales.minhaestante.data.local.JsonFileShelfStorage
import com.thales.minhaestante.data.local.SeedBooks
import com.thales.minhaestante.data.remote.OpenLibraryApi
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.io.File
import java.util.concurrent.TimeUnit

class AppContainer(context: Context) {

    private val json: Json = AppJson

    val okHttpClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .readTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .addInterceptor { chain ->
            chain.proceed(chain.request().newBuilder().header("User-Agent", USER_AGENT).build())
        }
        .build()

    private val openLibraryApi: OpenLibraryApi = Retrofit.Builder()
        .baseUrl(OpenLibraryApi.BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()
        .create(OpenLibraryApi::class.java)

    val bookRepository = BookRepository(
        storage = JsonFileShelfStorage(File(context.filesDir, SHELF_FILE_NAME), json),
        api = openLibraryApi,
        seedBooks = SeedBooks.books,
    )

    private companion object {
        const val SHELF_FILE_NAME = "estante.json"
        const val TIMEOUT_SECONDS = 15L
        const val USER_AGENT = "MinhaEstante/2.0 (Android)"
    }
}
