package com.danandrum.despensa_al_dia.ui.porvencer

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.danandrum.despensa_al_dia.data.HOY_DE_EJEMPLO
import com.danandrum.despensa_al_dia.data.lotesDeEjemplo
import com.danandrum.despensa_al_dia.domain.EstadoLote
import com.danandrum.despensa_al_dia.domain.Lote
import com.danandrum.despensa_al_dia.domain.Vencimiento
import com.danandrum.despensa_al_dia.domain.mensajeDeAlerta
import com.danandrum.despensa_al_dia.domain.vencimiento
import com.danandrum.despensa_al_dia.ui.components.AvisoCaja
import com.danandrum.despensa_al_dia.ui.theme.DespensaaldiaTheme
import com.danandrum.despensa_al_dia.ui.theme.ProntoFondo
import com.danandrum.despensa_al_dia.ui.theme.ProntoTexto
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private val FORMATO_FECHA_LARGA = DateTimeFormatter.ofPattern("d MMM yyyy", Locale.forLanguageTag("es-CO"))

/**
 * Pantalla de inicio. Es la DUEÑA del estado del filtro; los componentes de adentro
 * solo reciben datos y avisan eventos.
 *
 * Flujo de un evento:
 * tap en "Vencidos" -> FiltroChips llama onSeleccionar(VENCIDOS) -> filtro = VENCIDOS
 * -> Compose recompone -> `visibles` se recalcula -> la lista cambia.
 */
@Composable
fun PorVencerScreen(
    lotes: List<Lote>,
    hoy: LocalDate,
    onLoteClick: (Lote) -> Unit,
    onRegistrarClick: () -> Unit,
) {
    // rememberSaveable: el filtro sobrevive al girar el celular
    var filtro by rememberSaveable { mutableStateOf(Filtro.TODOS) }

    val disponibles = lotes.filter { it.estado == EstadoLote.DISPONIBLE }
    val vencidos = disponibles.count { it.vencimiento(hoy) == Vencimiento.Vencido }
    val estaSemana = disponibles.count { it.vencimiento(hoy) is Vencimiento.Pronto }
    val alerta = mensajeDeAlerta(lotes, hoy)
    val visibles = disponibles
        .filter { lote ->
            when (filtro) {
                Filtro.TODOS -> true
                Filtro.POR_VENCER -> lote.vencimiento(hoy) is Vencimiento.Pronto
                Filtro.VENCIDOS -> lote.vencimiento(hoy) == Vencimiento.Vencido
            }
        }
        .sortedBy { it.fechaVencimiento }

    Scaffold(
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onRegistrarClick,
                icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                text = { Text("Registrar llegada") },
            )
        },
    ) { padding ->
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(
                start = 24.dp,
                end = 24.dp,
                top = padding.calculateTopPadding() + 16.dp,
                // espacio extra para que el botón flotante no tape la última tarjeta
                bottom = padding.calculateBottomPadding() + 96.dp,
            ),
            modifier = Modifier.fillMaxSize(),
        ) {
            item { Encabezado() }

            if(alerta !=null){
                item {
                    AvisoCaja(
                        texto = alerta,
                        icono = Icons.Default.Warning,
                        fondo = ProntoFondo,
                        colorTexto = ProntoTexto,
                    )
                }
            }

            item { ResumenCard(vencidos = vencidos, estaSemana = estaSemana) }
            item { FiltroChips(seleccionado = filtro, onSeleccionar = { filtro = it }) }
            item { TituloLista(hoy = hoy) }

            if (visibles.isEmpty()) {
                item { EstadoVacio(hayLotes = disponibles.isNotEmpty()) }
            } else {
                items(visibles, key = { it.id }) { lote ->
                    LoteCard(lote = lote, hoy = hoy, onClick = { onLoteClick(lote) })
                }
            }
        }
    }
}

@Composable
private fun Encabezado() {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = "DESPENSA AL DÍA",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
        )
        Text(
            text = "Por vencer",
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.semantics { heading() }, // TalkBack lo anuncia como título
        )
        Text(
            text = "Lo urgente primero. Tu tienda, al día.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun TituloLista(hoy: LocalDate) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(
            text = "Tus lotes disponibles",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = hoy.format(FORMATO_FECHA_LARGA).uppercase(),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/** Dos casos distintos: la tienda no tiene lotes, o el filtro no encontró ninguno. */
@Composable
private fun EstadoVacio(hayLotes: Boolean) {
    val mensaje = if (hayLotes) {
        "No hay lotes con este filtro."
    } else {
        "Aún no tienes lotes registrados. Toca \"Registrar llegada\" cuando recibas un pedido."
    }
    Text(
        text = mensaje,
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(vertical = 32.dp),
    )
}

@Preview(showBackground = true, heightDp = 1000)
@Composable
private fun PorVencerScreenPreview() {
    DespensaaldiaTheme {
        PorVencerScreen(
            lotes = lotesDeEjemplo,
            hoy = HOY_DE_EJEMPLO,
            onLoteClick = {},
            onRegistrarClick = {},
        )
    }
}

@Preview(showBackground = true, name = "Sin lotes (01b)")
@Composable
private fun PorVencerScreenVaciaPreview() {
    DespensaaldiaTheme {
        PorVencerScreen(
            lotes = emptyList(),
            hoy = HOY_DE_EJEMPLO,
            onLoteClick = {},
            onRegistrarClick = {},
        )
    }
}
