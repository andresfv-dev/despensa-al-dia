package com.danandrum.despensa_al_dia.ui.registro

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Notifications
import com.danandrum.despensa_al_dia.ui.theme.Beige
import com.danandrum.despensa_al_dia.ui.theme.TextoPrincipal
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.danandrum.despensa_al_dia.data.HOY_DE_EJEMPLO
import com.danandrum.despensa_al_dia.domain.Mensaje_Fecha_Vencida
import com.danandrum.despensa_al_dia.domain.validarFechaVencimiento
import com.danandrum.despensa_al_dia.ui.components.AvisoCaja
import com.danandrum.despensa_al_dia.ui.components.BotonPrincipal
import com.danandrum.despensa_al_dia.ui.components.CampoFecha
import com.danandrum.despensa_al_dia.ui.components.Encabezado
import com.danandrum.despensa_al_dia.ui.components.MENSAJE_FECHA_MAL_ESCRITA
import com.danandrum.despensa_al_dia.ui.components.SelectorCantidad
import com.danandrum.despensa_al_dia.ui.components.TituloSeccion
import com.danandrum.despensa_al_dia.ui.components.leerFecha
import com.danandrum.despensa_al_dia.ui.theme.DespensaaldiaTheme
import com.danandrum.despensa_al_dia.ui.theme.OkFondo
import com.danandrum.despensa_al_dia.ui.theme.OkTexto
import com.danandrum.despensa_al_dia.ui.theme.VerdeOliva
import java.time.LocalDate

const val MENSAJE_NOMBRE_VACIO = "Escribe el nombre del producto."

/**
 * Registro manual: para productos que Open Food Facts no tiene,
 * como el pan de panadería. El tendero escribe el nombre y, si quiere, la marca.
 */
@Composable
fun RegistroManualScreen(
    hoy: LocalDate,
    onVolver: () -> Unit,
    // nombre, marca (opcional), fecha de vencimiento, unidades
    onGuardar: (String, String?, LocalDate, Int) -> Unit,
    // true = al guardar se va a pedir el permiso de notificaciones
    vaAPedirPermiso: Boolean = false,
) {
    var nombre by rememberSaveable { mutableStateOf("") }
    var marca by rememberSaveable { mutableStateOf("") }
    var textoFecha by rememberSaveable { mutableStateOf("") }
    var unidades by rememberSaveable { mutableStateOf(1) }
    var errorNombre by rememberSaveable { mutableStateOf<String?>(null) }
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
                subtitulo = "Completa el producto y los datos del lote.",
                onVolver = onVolver,
            )
            TituloSeccion(
                titulo = "Producto escrito a mano",
                subtitulo = "No se añadirá a Open Food Facts. Se guardará solo en este celular.",
            )
            CampoTexto(
                etiqueta = "Nombre del producto",
                texto = nombre,
                ayuda = "Obligatorio. Usa un nombre fácil de reconocer.",
                error = errorNombre,
                onTextoChange = {
                    nombre = it
                    errorNombre = null
                },
            )
            CampoTexto(
                etiqueta = "Marca (opcional)",
                texto = marca,
                ayuda = "Si no tiene marca, puedes dejarla vacía.",
                error = null,
                onTextoChange = { marca = it },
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
                    // Se revisan los dos campos a la vez, para mostrar todos los errores de una
                    errorNombre = if (nombre.isBlank()) MENSAJE_NOMBRE_VACIO else null
                    errorFecha = when {
                        fecha == null -> MENSAJE_FECHA_MAL_ESCRITA
                        !validarFechaVencimiento(fecha, hoy) -> Mensaje_Fecha_Vencida // Regla 1
                        else -> null
                    }
                    if (errorNombre == null && errorFecha == null && fecha != null) {
                        // trim quita espacios sobrantes; una marca vacía se guarda como null
                        onGuardar(nombre.trim(), marca.trim().ifBlank { null }, fecha, unidades)
                    }
                },
            )
        }
    }
}

/** Campo de texto con etiqueta arriba y ayuda (o error) abajo, con el mismo estilo de CampoFecha. */
@Composable
private fun CampoTexto(
    etiqueta: String,
    texto: String,
    ayuda: String,
    error: String?,
    onTextoChange: (String) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = etiqueta,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
        )
        OutlinedTextField(
            value = texto,
            onValueChange = onTextoChange,
            supportingText = { Text(error ?: ayuda) },
            isError = error != null,
            singleLine = true,
            // La primera letra en mayúscula: "Pan de panadería"
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
            ),
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Preview(showBackground = true, heightDp = 1100)
@Composable
private fun RegistroManualScreenPreview() {
    DespensaaldiaTheme {
        RegistroManualScreen(
            hoy = HOY_DE_EJEMPLO,
            onVolver = {},
            onGuardar = { _, _, _, _ -> },
        )
    }
}
