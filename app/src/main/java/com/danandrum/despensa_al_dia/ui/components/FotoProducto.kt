package com.danandrum.despensa_al_dia.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import coil.compose.SubcomposeAsyncImage
import com.danandrum.despensa_al_dia.data.remote.ClienteOpenFoodFacts

/**
 * Foto del producto que viene de Open Food Facts.
 * Si no hay foto (registro manual), está cargando o falla la descarga, se ve la inicial.
 */
@Composable
fun FotoProducto(
    nombre: String,
    imagenUrl: String?,
    tamano: Dp,
) {
    if (imagenUrl == null) {
        Inicial(nombre, tamano)
    } else {
        SubcomposeAsyncImage(
            model = imagenUrl,
            imageLoader = ClienteOpenFoodFacts.cargadorDeFotos(LocalContext.current),
            contentDescription = "Foto de $nombre",
            contentScale = ContentScale.Crop,
            loading = { Inicial(nombre, tamano) },
            error = { Inicial(nombre, tamano) },
            modifier = Modifier
                .size(tamano)
                .clip(RoundedCornerShape(8.dp)),
        )
    }
}

@Composable
private fun Inicial(nombre: String, tamano: Dp) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(tamano)
            .clip(RoundedCornerShape(8.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Text(
            text = nombre.take(1).uppercase(),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
