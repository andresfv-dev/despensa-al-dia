package com.danandrum.despensa_al_dia.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.danandrum.despensa_al_dia.ui.theme.DespensaaldiaTheme
import com.danandrum.despensa_al_dia.ui.theme.OkFondo
import com.danandrum.despensa_al_dia.ui.theme.OkTexto
import com.danandrum.despensa_al_dia.ui.theme.ProntoFondo
import com.danandrum.despensa_al_dia.ui.theme.ProntoTexto
import com.danandrum.despensa_al_dia.ui.theme.VencidoFondo
import com.danandrum.despensa_al_dia.ui.theme.VencidoTexto
import com.danandrum.despensa_al_dia.ui.theme.VerdeOliva

/**
 * Caja de aviso con ícono y texto. Los colores cambian según el tipo de aviso:
 * - ✓ verde: "Se guardará como Disponible…" (Registrar, Editar)
 * - ⚠ naranja: "Vence en 2 días…" (Detalle)
 * - ⚠ rojo: "Este producto ya venció…" (Lote vencido)
 * El ícono es decorativo: el texto ya dice todo, así el aviso no depende solo del color.
 */
@Composable
fun AvisoCaja(
    texto: String,
    icono: ImageVector,
    fondo: Color,
    colorTexto: Color,
    modifier: Modifier = Modifier,
    colorIcono: Color = colorTexto, // casi siempre es igual al texto; en el verde es oliva
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))   // 1. redondea
            .background(fondo)                 // 2. pinta el fondo
            .padding(12.dp),                   // 3. espacio adentro
    ) {
        Icon(
            imageVector = icono,
            contentDescription = null, // decorativo: el texto ya dice todo
            tint = colorIcono,
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = texto,
            style = MaterialTheme.typography.bodySmall,
            color = colorTexto,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun AvisoCajaPreview() {
    DespensaaldiaTheme {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            AvisoCaja(
                texto = "Se guardará como Disponible. Podrás editarlo cuando lo necesites.",
                icono = Icons.Default.Check,
                fondo = OkFondo,
                colorTexto = OkTexto,
                colorIcono = VerdeOliva,
            )
            AvisoCaja(
                texto = "Vence en 2 días. Dale prioridad en el estante.",
                icono = Icons.Default.Warning,
                fondo = ProntoFondo,
                colorTexto = ProntoTexto,
            )
            AvisoCaja(
                texto = "Este producto ya venció; no debería venderse.",
                icono = Icons.Default.Warning,
                fondo = VencidoFondo,
                colorTexto = VencidoTexto,
            )
        }
    }
}
