package com.danandrum.despensa_al_dia.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.danandrum.despensa_al_dia.domain.Mensaje_Fecha_Vencida
import com.danandrum.despensa_al_dia.ui.theme.DespensaaldiaTheme
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.time.format.ResolverStyle

const val MENSAJE_FECHA_MAL_ESCRITA = "Escribe la fecha así: dd/mm/aaaa, por ejemplo 15/11/2026."

// "uuuu" + STRICT: rechaza fechas que no existen, como el 31/02.
// (Con el modo normal, Java "corrige" el 31/02 a 28/02 sin avisar.)
private val FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/uuuu")
    .withResolverStyle(ResolverStyle.STRICT)

/**
 * Convierte lo que escribe el tendero ("15/11/2026") en una fecha.
 * Devuelve null si el texto no es una fecha real (mal escrita o que no existe).
 * Es `internal` y no `private` para poder probarla.
 */
internal fun leerFecha(texto: String): LocalDate? =
    try {
        LocalDate.parse(texto.trim(), FORMATO_FECHA)
    } catch (e: DateTimeParseException) {
        null
    }

/**
 * Lo contrario de [leerFecha]: convierte una fecha en el texto del campo ("15/11/2026").
 * La usa Editar para que el campo aparezca lleno con la fecha actual del lote.
 * Las dos usan el mismo FORMATO_FECHA, así que lo que escribe una siempre lo puede leer la otra.
 */
internal fun escribirFecha(fecha: LocalDate): String = fecha.format(FORMATO_FECHA)

/**
 * Campo donde el tendero escribe la fecha de vencimiento. Lo usan Registrar, Registro manual y Editar.
 * No guarda nada: muestra [texto] y avisa con [onTextoChange] cada vez que el usuario teclea.
 */
@Composable
fun CampoFecha(
    texto: String,
    error: String?, // null = sin error; si trae texto, el campo se pone en rojo y lo muestra
    onTextoChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = modifier) {
        Text(
            text = "Fecha de vencimiento",
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
        )
        OutlinedTextField(
            value = texto,                  // lo que se muestra
            onValueChange = onTextoChange,  // qué hacer cuando el usuario escribe
            placeholder = { Text("dd/mm/aaaa") },
            // Debajo del campo: el error si lo hay; si no, la ayuda de siempre
            supportingText = { Text(error ?: "Tal como aparece en el empaque.") },
            isError = error != null, // borde y texto de ayuda en rojo
            singleLine = true,
            shape = RoundedCornerShape(12.dp), // esquinas más redondeadas
            colors = OutlinedTextFieldDefaults.colors(
                // borde suave mientras no se está escribiendo;
                // al tocarlo se resalta con el color principal para que se note que está activo
                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
            ),
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun CampoFechaPreview() {
    DespensaaldiaTheme {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            CampoFecha(texto = "", error = null, onTextoChange = {})
            CampoFecha(texto = "13/11/2026", error = Mensaje_Fecha_Vencida, onTextoChange = {})
        }
    }
}
