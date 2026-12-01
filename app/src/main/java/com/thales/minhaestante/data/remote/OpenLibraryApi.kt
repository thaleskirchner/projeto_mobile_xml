package com.thales.minhaestante.data.remote

import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface OpenLibraryApi {

    @GET("search.json")
    suspend fun search(
        @Query("q") query: String,
        @Query("fields") fields: String = SEARCH_FIELDS,
        @Query("limit") limit: Int = SEARCH_LIMIT,
    ): SearchResponseDto

    @GET("works/{workId}.json")
    suspend fun getWork(@Path("workId") workId: String): WorkDto

    companion object {
        const val BASE_URL = "https://openlibrary.org/"
        const val SEARCH_FIELDS =
            "key,title,subtitle,author_name,first_publish_year,number_of_pages_median,cover_i"
        const val SEARCH_LIMIT = 20

        fun coverUrl(coverId: Long): String = "https://covers.openlibrary.org/b/id/$coverId-M.jpg"
    }
}
