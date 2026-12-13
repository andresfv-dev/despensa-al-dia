package com.danandrum.despensa_al_dia.ui.editar

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.danandrum.despensa_al_dia.data.HOY_DE_EJEMPLO
import com.danandrum.despensa_al_dia.data.lotesDeEjemplo
import com.danandrum.despensa_al_dia.domain.Lote
import com.danandrum.despensa_al_dia.domain.Mensaje_Fecha_Vencida
import com.danandrum.despensa_al_dia.domain.validarFechaVencimiento
import com.danandrum.despensa_al_dia.ui.components.AvisoCaja
import com.danandrum.despensa_al_dia.ui.components.BotonPrincipal
import com.danandrum.despensa_al_dia.ui.components.CampoFecha
import com.danandrum.despensa_al_dia.ui.components.Encabezado
import com.danandrum.despensa_al_dia.ui.components.EtiquetaTexto
import com.danandrum.despensa_al_dia.ui.components.MENSAJE_FECHA_MAL_ESCRITA
import com.danandrum.despensa_al_dia.ui.components.SelectorCantidad
import com.danandrum.despensa_al_dia.ui.components.TarjetaProducto
import com.danandrum.despensa_al_dia.ui.components.TituloSeccion
import com.danandrum.despensa_al_dia.ui.components.escribirFecha
import com.danandrum.despensa_al_dia.ui.components.leerFecha
import com.danandrum.despensa_al_dia.ui.theme.Beige
import com.danandrum.despensa_al_dia.ui.theme.DespensaaldiaTheme
import com.danandrum.despensa_al_dia.ui.theme.OkFondo
import com.danandrum.despensa_al_dia.ui.theme.OkTexto
import com.danandrum.despensa_al_dia.ui.theme.TextoPrincipal
import com.danandrum.despensa_al_dia.ui.theme.VerdeOliva
import java.time.LocalDate

/**
 * Editar fecha y cantidad de un lote ya registrado (Figma 10).
 * Es como Registrar, pero los campos empiezan llenos con los datos actuales del lote.
 */
@Composable
fun EditarLoteScreen(
    lote: Lote?,                            // null = el id no existe
    hoy: LocalDate,
    onVolver: () -> Unit,
    onGuardar: (LocalDate, Int) -> Unit,    // botón "Guardar cambios"
) {
    // Los campos arrancan con lo que el lote ya tiene. escribirFecha: LocalDate -> "15/11/2026".
    // rememberSaveable(lote?.id): si cambia el lote, los campos se vuelven a llenar.
    var textoFecha by rememberSaveable(lote?.id) {
        mutableStateOf(lote?.let { escribirFecha(it.fechaVencimiento) } ?: "")
    }
    var unidades by rememberSaveable(lote?.id) { mutableStateOf(lote?.unidades ?: 1) }
    var errorFecha by rememberSaveable { mutableStateOf<String?>(null) }

    Scaffold { padding ->
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 16.dp),
        ) {
            Encabezado(
                titulo = "Editar lote",
                subtitulo = "Actualiza la fecha y las unidades.",
                onVolver = onVolver,
            )

            if (lote == null) {
                Text("Lote no disponible", style = MaterialTheme.typography.bodyLarge)
                return@Column
            }

            TarjetaProducto(
                nombre = lote.nombre,
                marca = lote.marca,
                cantidadEmpaque = lote.cantidadEmpaque,
                codigo = lote.codigo,
                imagenUrl = lote.imagenUrl,
            ) {
                EtiquetaTexto(texto = "EDITANDO LOTE", fondo = Beige, colorTexto = TextoPrincipal)
            }
            TituloSeccion(
                titulo = "Datos de esta llegada",
                subtitulo = "Cada fecha de vencimiento es un lote distinto.",
            )
            CampoFecha(
                texto = textoFecha,
                error = errorFecha,
                onTextoChange = {
                    textoFecha = it
                    errorFecha = null
                },
            )
            SelectorCantidad(unidades = unidades, onCambiar = { unidades = it })
            AvisoCaja(
                texto = "Los cambios se aplicarán a este lote.",
                icono = Icons.Default.Check,
                fondo = OkFondo,
                colorTexto = OkTexto,
                colorIcono = VerdeOliva,
            )
            BotonPrincipal(
                texto = "Guardar cambios",
                icono = Icons.Default.Check,
                nota = "Te avisaremos antes de que se venza.",
                onClick = {
                    // Misma validación que Registrar: la Regla 1 también aplica al editar
                    val fecha = leerFecha(textoFecha)
                    when {
                        fecha == null -> errorFecha = MENSAJE_FECHA_MAL_ESCRITA
                        !validarFechaVencimiento(fecha, hoy) -> errorFecha = Mensaje_Fecha_Vencida
                        else -> onGuardar(fecha, unidades)
                    }
                },
            )
        }
    }
}

@Preview(showBackground = true, heightDp = 1000)
@Composable
private fun EditarLoteScreenPreview() {
    DespensaaldiaTheme {
        EditarLoteScreen(
            lote = lotesDeEjemplo[1],
            hoy = HOY_DE_EJEMPLO,
            onVolver = {},
            onGuardar = { _, _ -> },
        )
    }
}
