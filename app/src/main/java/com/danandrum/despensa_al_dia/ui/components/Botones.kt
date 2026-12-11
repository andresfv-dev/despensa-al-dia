package com.danandrum.despensa_al_dia.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.danandrum.despensa_al_dia.ui.theme.DespensaaldiaTheme

/**
 * Botón verde grande de cada pantalla: "Guardar lote", "Guardar estado", "Guardar cambios"…
 * [nota] es el texto pequeño de abajo ("Te avisaremos antes de que se venza."); null = sin nota.
 */
@Composable
fun BotonPrincipal(
    texto: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icono: ImageVector? = null,  // null = solo texto
    enabled: Boolean = true,     // false = gris y no se puede tocar (ej. "Buscando…")
    nota: String? = null,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally, // centra la nota
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 8.dp),
    ) {
        Button(
            onClick = onClick,
            enabled = enabled,
            shape = RoundedCornerShape(16.dp), // igual que el botón flotante "Registrar llegada"
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
        ) {
            if (icono != null) {
                Icon(imageVector = icono, contentDescription = null) // el texto ya dice qué hace
                Spacer(Modifier.width(12.dp))
            }
            Text(texto)
        }
        if (nota != null) {
            Text(
                text = nota,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/**
 * Botón blanco con borde, para la acción secundaria debajo del principal.
 * Ej.: "Editar fecha y cantidad" (Detalle) o "Ver mis lotes guardados" (Sin conexión).
 */
@Composable
fun BotonSecundario(
    texto: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    OutlinedButton(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp),
    ) {
        Text(texto, color = MaterialTheme.colorScheme.onSurface)
    }
}

@Preview(showBackground = true)
@Composable
private fun BotonesPreview() {
    DespensaaldiaTheme {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            BotonPrincipal(
                texto = "Guardar lote",
                icono = Icons.Default.Check,
                nota = "Te avisaremos antes de que se venza.",
                onClick = {},
            )
            BotonPrincipal(texto = "Buscando…", enabled = false, onClick = {})
            BotonSecundario(texto = "Editar fecha y cantidad", onClick = {})
        }
    }
}
