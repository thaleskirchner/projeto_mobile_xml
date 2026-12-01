package com.thales.minhaestante.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.thales.minhaestante.R
import com.thales.minhaestante.ui.theme.CoverColors

@DrawableRes
fun localCoverRes(key: String?): Int? = when (key) {
    "dom_casmurro" -> R.drawable.cover_dom_casmurro
    "torto_arado" -> R.drawable.cover_torto_arado
    "o_hobbit" -> R.drawable.cover_o_hobbit
    "codigo_limpo" -> R.drawable.cover_codigo_limpo
    "vidas_secas" -> R.drawable.cover_vidas_secas
    "sapiens" -> R.drawable.cover_sapiens
    "a_hora_da_estrela" -> R.drawable.cover_a_hora_da_estrela
    "o_programador_pragmatico" -> R.drawable.cover_o_programador_pragmatico
    else -> null
}

@Composable
fun BookCover(
    title: String,
    localCover: String?,
    coverUrl: String?,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    iconSize: Dp = 28.dp,
) {
    val background = CoverColors[title.hashCode().mod(CoverColors.size)]
    val localRes = localCoverRes(localCover)

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(background),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = AppIcons.Book,
            contentDescription = null,
            tint = Color.White.copy(alpha = 0.85f),
            modifier = Modifier.size(iconSize),
        )
        when {
            localRes != null -> Image(
                painter = painterResource(localRes),
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            coverUrl != null -> AsyncImage(
                model = coverUrl,
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}
