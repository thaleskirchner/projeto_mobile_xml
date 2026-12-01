package com.thales.minhaestante.data.model

import kotlinx.serialization.Serializable

@Serializable
enum class ReadingStatus {
    WANT_TO_READ,
    READING,
    READ,
}
