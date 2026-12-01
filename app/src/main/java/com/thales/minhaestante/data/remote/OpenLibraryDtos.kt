package com.thales.minhaestante.data.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonTransformingSerializer

@Serializable
data class SearchResponseDto(
    val numFound: Int = 0,
    val docs: List<SearchDocDto> = emptyList(),
)

@Serializable
data class SearchDocDto(
    val key: String? = null,
    val title: String? = null,
    val subtitle: String? = null,
    @SerialName("author_name") val authorNames: List<String>? = null,
    @SerialName("first_publish_year") val firstPublishYear: Int? = null,
    @SerialName("number_of_pages_median") val pagesMedian: Int? = null,
    @SerialName("cover_i") val coverId: Long? = null,
)

@Serializable
data class WorkDto(
    val title: String? = null,
    @Serializable(with = OpenLibraryTextSerializer::class)
    val description: String? = null,
    val subjects: List<String> = emptyList(),
)

object OpenLibraryTextSerializer : JsonTransformingSerializer<String>(String.serializer()) {
    override fun transformDeserialize(element: JsonElement): JsonElement =
        if (element is JsonObject) element["value"] ?: JsonNull else element
}
