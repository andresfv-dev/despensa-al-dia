package com.danandrum.despensa_al_dia.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.danandrum.despensa_al_dia.ui.theme.Beige
import com.danandrum.despensa_al_dia.ui.theme.DespensaaldiaTheme
import com.danandrum.despensa_al_dia.ui.theme.ProductoEncontradoFondo
import com.danandrum.despensa_al_dia.ui.theme.ProductoEncontradoTexto
import com.danandrum.despensa_al_dia.ui.theme.TextoPrincipal

/**
 * Tarjeta con los datos del producto. La usan Registrar, Detalle y Editar.
 * Cada pantalla pone su propia etiqueta en [etiqueta] (el "hueco" o slot).
 */
@Composable
fun TarjetaProducto(
    nombre: String,
    marca: String?,
    cantidadEmpaque: String?,
    codigo: String?,
    modifier: Modifier = Modifier,
    etiqueta: @Composable () -> Unit = {}, //Función para que cada pantalla coloque su etiqueta con su texto y colores
) {
    OutlinedCard(modifier = modifier.fillMaxWidth()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(16.dp),
        ) {
            FotoProducto(nombre = nombre)
            Spacer(Modifier.width(16.dp))
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                etiqueta()
                Text(
                    text = nombre,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                )
                // marca y cantidad son opcionales: listOfNotNull descarta las que vengan en null
                val detalle = listOfNotNull(marca, cantidadEmpaque).joinToString(" - ")
                if (detalle.isNotEmpty()) {
                    Text(
                        text = detalle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                if (codigo != null) {
                    Text(
                        text = codigo,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

/** Cuadro con la inicial, hasta que carguemos la foto real con Coil **/
@Composable
private fun FotoProducto(nombre: String) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(72.dp)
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

/** Etiqueta pequeña con fondo de color, como "PRODUCTO ENCONTRADO" o "EDITANDO LOTE". */
@Composable
fun EtiquetaTexto(texto: String, fondo: Color, colorTexto: Color, modifier: Modifier = Modifier) {
    Text(
        text = texto,
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.Bold,
        color = colorTexto,
        modifier = modifier
            .clip(RoundedCornerShape(4.dp))               // 1. redondea las esquinas
            .background(fondo)                            // 2. pinta el fondo
            .padding(horizontal = 8.dp, vertical = 2.dp), // 3. espacio alrededor de las letras
    )
}

@Preview(showBackground = true)
@Composable
private fun TarjetaProductoPreview() {
    DespensaaldiaTheme {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            TarjetaProducto("Leche", "Colanta", "1100 ml", "7702129006132") {
                EtiquetaTexto("PRODUCTO ENCONTRADO", ProductoEncontradoFondo, ProductoEncontradoTexto)
            }
            TarjetaProducto("Leche", "Colanta", "1100 ml", "7702129006132") {
                EtiquetaTexto("EDITANDO LOTE", Beige, TextoPrincipal)
            }
        }
    }
}
