package com.danandrum.despensa_al_dia.ui.porvencer

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

enum class Filtro(val texto: String) {
    TODOS("Todos"),
    POR_VENCER("Por vencer"),
    VENCIDOS("Vencidos"),
}

/**
 * State hoisting: este componente NO guarda cuál filtro está activo.
 * Lo recibe en `seleccionado` y avisa los cambios con `onSeleccionar`.
 */
@Composable
fun FiltroChips(
    seleccionado: Filtro,
    onSeleccionar: (Filtro) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier,
    ) {
        Filtro.entries.forEach { filtro ->
            FilterChip(
                selected = filtro == seleccionado,
                onClick = { onSeleccionar(filtro) },
                label = { Text(filtro.texto) },
            )
        }
    }
}
