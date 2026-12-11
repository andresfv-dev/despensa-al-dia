package com.danandrum.despensa_al_dia.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.danandrum.despensa_al_dia.ui.theme.DespensaaldiaTheme

/**
 * Selector "−  12  +" de las unidades del lote. Lo usan Registrar, Registro manual y Editar.
 * No guarda el número: muestra [unidades] y avisa el número nuevo con [onCambiar].
 */
@Composable
fun SelectorCantidad(
    unidades: Int,
    onCambiar: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = modifier) {
        Text(
            text = "Cantidad del lote",
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
        )
        OutlinedCard(
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                TextButton(
                    onClick = { onCambiar(unidades - 1) },
                    enabled = unidades > 1, // en 1 se apaga: no deja bajar a 0
                    // TalkBack leería "menos" a secas; así dice qué hace el botón
                    modifier = Modifier.semantics { contentDescription = "Quitar una unidad" },
                ) {
                    Text("−", style = MaterialTheme.typography.titleLarge)
                }
                Text(
                    text = "$unidades",
                    style = MaterialTheme.typography.titleLarge,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f), // ocupa el centro y empuja los botones a los lados
                )
                TextButton(
                    onClick = { onCambiar(unidades + 1) },
                    modifier = Modifier.semantics { contentDescription = "Agregar una unidad" },
                ) {
                    Text("+", style = MaterialTheme.typography.titleLarge)
                }
            }
        }
        Text(
            text = "Unidades recibidas, no mililitros ni gramos.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun SelectorCantidadPreview() {
    DespensaaldiaTheme {
        SelectorCantidad(unidades = 12, onCambiar = {})
    }
}
