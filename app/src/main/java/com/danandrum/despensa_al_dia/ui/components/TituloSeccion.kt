package com.danandrum.despensa_al_dia.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.danandrum.despensa_al_dia.ui.theme.DespensaaldiaTheme

/**
 * Título de una sección dentro de la pantalla, con una explicación opcional debajo.
 * Ej.: "Datos de esta llegada" (Registrar, Editar) o "¿Qué pasó con este lote?" (Detalle).
 */
@Composable
fun TituloSeccion(
    titulo: String,
    modifier: Modifier = Modifier,
    subtitulo: String? = null, // null = sin texto de ayuda
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(4.dp),
        modifier = modifier.padding(top = 12.dp),
    ) {
        Text(
            text = titulo,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold, // igual que "Tus lotes disponibles" en Por vencer
            modifier = Modifier.semantics { heading() },
        )
        if (subtitulo != null) {
            Text(
                text = subtitulo,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun TituloSeccionPreview() {
    DespensaaldiaTheme {
        Column {
            TituloSeccion(
                titulo = "Datos de esta llegada",
                subtitulo = "Si llegaron unidades con fechas distintas, registra un lote por cada fecha.",
            )
            TituloSeccion(titulo = "¿Qué pasó con este lote?")
        }
    }
}
