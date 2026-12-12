package com.danandrum.despensa_al_dia.ui.registro

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Notifications
import com.danandrum.despensa_al_dia.ui.theme.Beige
import com.danandrum.despensa_al_dia.ui.theme.TextoPrincipal
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.danandrum.despensa_al_dia.data.HOY_DE_EJEMPLO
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
import com.danandrum.despensa_al_dia.ui.components.leerFecha
import com.danandrum.despensa_al_dia.ui.theme.DespensaaldiaTheme
import com.danandrum.despensa_al_dia.ui.theme.OkFondo
import com.danandrum.despensa_al_dia.ui.theme.OkTexto
import com.danandrum.despensa_al_dia.ui.theme.ProductoEncontradoFondo
import com.danandrum.despensa_al_dia.ui.theme.ProductoEncontradoTexto
import com.danandrum.despensa_al_dia.ui.theme.VerdeOliva
import java.time.LocalDate

@Composable
fun RegistrarLoteScreen(
    nombre: String,
    codigo: String?,
    marca: String?,
    cantidadEmpaque: String?,
    imagenUrl: String?, // se usará cuando carguemos la foto con Coil
    hoy: LocalDate,
    onVolver: () -> Unit,
    onGuardar: (LocalDate, Int) -> Unit,
    // true = al guardar se va a pedir el permiso de notificaciones (primer lote, Android 13+)
    vaAPedirPermiso: Boolean = false,
) {
    // Lo que el tendero va escribiendo. Es texto; al guardar se convierte a LocalDate.
    var textoFecha by rememberSaveable { mutableStateOf("") }
    // Las unidades del lote. Empieza en 1: un lote con 0 unidades no tiene sentido.
    var unidades by rememberSaveable { mutableStateOf(1) }
    // El mensaje de error de la fecha. null = no hay error.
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
                titulo = "Registrar lote",
                subtitulo = "Un producto, una fecha, un lote.",
                onVolver = onVolver, // el aviso que recibe la pantalla, pasado a la flecha
            )
            TarjetaProducto(
                nombre = nombre,
                marca = marca,
                cantidadEmpaque = cantidadEmpaque,
                codigo = codigo,
            ) {
                EtiquetaTexto(
                    texto = "PRODUCTO ENCONTRADO",
                    fondo = ProductoEncontradoFondo,
                    colorTexto = ProductoEncontradoTexto,
                )
            }
            TituloSeccion(
                titulo = "Datos de esta llegada",
                subtitulo = "Si llegaron unidades con fechas distintas, registra un lote por cada fecha.",
            )
            CampoFecha(
                texto = textoFecha,
                error = errorFecha,
                onTextoChange = {
                    textoFecha = it   // guarda lo nuevo para que el campo lo muestre
                    errorFecha = null // si está corrigiendo, el error viejo se quita
                },
            )
            SelectorCantidad(
                unidades = unidades,             // casilla "unidades" ← tu variable unidades
                onCambiar = { unidades = it },   // casilla "onCambiar" ← guarda el número nuevo
            )
            AvisoCaja(
                texto = "Se guardará como Disponible. Podrás editarlo cuando lo necesites.",
                icono = Icons.Default.Check,
                fondo = OkFondo,
                colorTexto = OkTexto,
                colorIcono = VerdeOliva,
            )
            // explicamos para qué es el permiso antes de que salga el diálogo del sistema
            if (vaAPedirPermiso) {
                AvisoCaja(
                    texto = "Al guardar te pediremos permiso para avisarte cada mañana qué se va a vencer. " +
                        "Si no lo das, igual verás las alertas en Por vencer.",
                    icono = Icons.Default.Notifications,
                    fondo = Beige,
                    colorTexto = TextoPrincipal,
                    colorIcono = VerdeOliva,
                )
            }
            BotonPrincipal(
                texto = "Guardar lote",
                icono = Icons.Default.Check,
                nota = "Te avisaremos antes de que se venza.",
                onClick = {
                    val fecha = leerFecha(textoFecha)
                    when {
                        // 1. No es una fecha: mal escrita o no existe (32/13/2026)
                        fecha == null -> errorFecha = MENSAJE_FECHA_MAL_ESCRITA
                        // 2. Regla 1: vence hoy o ya venció
                        !validarFechaVencimiento(fecha, hoy) -> errorFecha = Mensaje_Fecha_Vencida
                        // 3. Todo bien: se entrega a quien llamó la pantalla
                        else -> onGuardar(fecha, unidades)
                    }
                },
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun RegistrarLoteScreenPreview() {
    DespensaaldiaTheme {
        RegistrarLoteScreen(
            nombre = "Leche",
            codigo = "7702129006132",
            marca = "Colanta",
            cantidadEmpaque = "1100 ml",
            imagenUrl = null,
            hoy = HOY_DE_EJEMPLO,
            onVolver = {},
            onGuardar = { _, _ -> },
        )
    }
}
