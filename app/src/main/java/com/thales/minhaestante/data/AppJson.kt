package com.thales.minhaestante.data

import kotlinx.serialization.json.Json

val AppJson: Json = Json {
    ignoreUnknownKeys = true
    coerceInputValues = true
}
