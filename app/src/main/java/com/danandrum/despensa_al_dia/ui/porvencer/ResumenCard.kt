package com.danandrum.despensa_al_dia.ui.porvencer

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.danandrum.despensa_al_dia.ui.theme.ProntoTexto
import com.danandrum.despensa_al_dia.ui.theme.VencidoTexto

/** Recibe los números ya calculados: no sabe nada de lotes ni de fechas. */
@Composable
fun ResumenCard(
    vencidos: Int,
    estaSemana: Int,
    modifier: Modifier = Modifier,
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(modifier = Modifier.padding(20.dp)) {
            Indicador(
                numero = vencidos,
                texto = if (vencidos == 1) "lote vencido" else "lotes vencidos",
                color = VencidoTexto,
                modifier = Modifier.weight(1f),
            )
            Indicador(
                numero = estaSemana,
                texto = if (estaSemana == 1) "vence esta semana" else "vencen esta semana",
                color = ProntoTexto,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun Indicador(numero: Int, texto: String, color: Color, modifier: Modifier = Modifier) {
    // mergeDescendants: TalkBack lee "2, vencen esta semana" de una vez, no en dos pedazos
    Column(modifier = modifier.semantics(mergeDescendants = true) {}) {
        Text(
            text = numero.toString(),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = color,
        )
        Text(
            text = texto,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
