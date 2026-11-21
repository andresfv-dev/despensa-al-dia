package com.danandrum.despensa_al_dia.ui.components

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.danandrum.despensa_al_dia.domain.Vencimiento
import com.danandrum.despensa_al_dia.ui.theme.DespensaaldiaTheme
import com.danandrum.despensa_al_dia.ui.theme.OkFondo
import com.danandrum.despensa_al_dia.ui.theme.OkTexto
import com.danandrum.despensa_al_dia.ui.theme.ProntoFondo
import com.danandrum.despensa_al_dia.ui.theme.ProntoTexto
import com.danandrum.despensa_al_dia.ui.theme.VencidoFondo
import com.danandrum.despensa_al_dia.ui.theme.VencidoTexto

/**
 * Etiqueta reutilizable (Por vencer y Detalle del lote).
 * El estado se entiende por el TEXTO, no solo por el color (accesibilidad).
 */
@Composable
fun EtiquetaVencimiento(vencimiento: Vencimiento, modifier: Modifier = Modifier) {
    val (texto, fondo, color) = when (vencimiento) {
        Vencimiento.Vencido -> Triple("VENCIDO", VencidoFondo, VencidoTexto)
        is Vencimiento.Pronto -> Triple(textoPronto(vencimiento.dias), ProntoFondo, ProntoTexto)
        Vencimiento.Ok -> Triple("OK", OkFondo, OkTexto)
    }
    Surface(color = fondo, shape = RoundedCornerShape(6.dp), modifier = modifier) {
        Text(
            text = texto,
            color = color,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
        )
    }
}

// Pronto siempre tiene 1 día o más: el día 0 (hoy) ya cuenta como VENCIDO.
private fun textoPronto(dias: Long): String = when (dias) {
    1L -> "Vence mañana"
    else -> "Vence en $dias días"
}

@Preview(showBackground = true)
@Composable
private fun EtiquetaVencimientoPreview() {
    DespensaaldiaTheme(dynamicColor = false) {
        EtiquetaVencimiento(Vencimiento.Pronto(dias = 2))
    }
}
