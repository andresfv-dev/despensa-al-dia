package com.danandrum.despensa_al_dia.ui.porvencer

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.danandrum.despensa_al_dia.data.HOY_DE_EJEMPLO
import com.danandrum.despensa_al_dia.data.lotesDeEjemplo
import com.danandrum.despensa_al_dia.domain.Lote
import com.danandrum.despensa_al_dia.domain.vencimiento
import com.danandrum.despensa_al_dia.ui.components.EtiquetaVencimiento
import com.danandrum.despensa_al_dia.ui.theme.DespensaaldiaTheme
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private val FORMATO_FECHA_CORTA = DateTimeFormatter.ofPattern("d MMM", Locale.forLanguageTag("es-CO"))
// Con año: para fechas de otro año, así "15 dic 2027" no se confunde con el 15 dic de este año
private val FORMATO_FECHA_CON_ANIO = DateTimeFormatter.ofPattern("d MMM yyyy", Locale.forLanguageTag("es-CO"))

@Composable
fun LoteCard(
    lote: Lote,
    hoy: LocalDate,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    OutlinedCard(onClick = onClick, modifier = modifier.fillMaxWidth()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(12.dp),
        ) {
            FotoProvisional(nombre = lote.nombre)
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = lote.nombre,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f),
                    )
                    EtiquetaVencimiento(lote.vencimiento(hoy))
                }
                // marca y cantidad son opcionales: listOfNotNull descarta las que vengan en null
                val detalle = listOfNotNull(lote.marca, lote.cantidadEmpaque).joinToString(" - ")
                if (detalle.isNotEmpty()) {
                    Text(
                        text = detalle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                // Si vence este año basta "15 dic"; si es de otro año se agrega el año
                val formato = if (lote.fechaVencimiento.year == hoy.year) FORMATO_FECHA_CORTA else FORMATO_FECHA_CON_ANIO
                Text(
                    text = "${lote.fechaVencimiento.format(formato)} - ${textoUnidades(lote.unidades)}",
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null, // decorativo: la tarjeta completa es el botón
            )
        }
    }
}

/** Función para mostrar las unidades del lote */
private fun textoUnidades(unidades: Int) = if (unidades == 1) "1 unidad" else "$unidades unidades"

/** Cuadro con la inicial del producto, hasta tener las fotos de la API (etapa 4 dice la IA). */
@Composable
private fun FotoProvisional(nombre: String) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(64.dp)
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

@Preview(showBackground = true)
@Composable
private fun LoteCardPreview() {
    DespensaaldiaTheme {
        LoteCard(lote = lotesDeEjemplo[1], hoy = HOY_DE_EJEMPLO, onClick = {})
    }
}
