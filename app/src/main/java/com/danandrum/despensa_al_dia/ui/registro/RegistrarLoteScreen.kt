package com.danandrum.despensa_al_dia.ui.registro

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.danandrum.despensa_al_dia.data.HOY_DE_EJEMPLO
import com.danandrum.despensa_al_dia.ui.theme.DespensaaldiaTheme
import com.danandrum.despensa_al_dia.ui.theme.ProductoEncontradoFondo
import com.danandrum.despensa_al_dia.ui.theme.ProductoEncontradoTexto
import java.time.LocalDate
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.height
import androidx.compose.material3.TextButton
import com.danandrum.despensa_al_dia.ui.theme.OkFondo
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import com.danandrum.despensa_al_dia.ui.theme.VerdeOliva
import com.danandrum.despensa_al_dia.ui.theme.OkTexto
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import com.danandrum.despensa_al_dia.domain.Mensaje_Fecha_Vencida
import com.danandrum.despensa_al_dia.domain.validarFechaVencimiento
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
 * Es `internal` y no `private` para poder probarla en LeerFechaTest.
 */
internal fun leerFecha(texto: String): LocalDate? =
    try {
        LocalDate.parse(texto.trim(), FORMATO_FECHA)
    } catch (e: DateTimeParseException) {
        null
    }

@Composable
fun RegistrarLoteScreen(
    nombre: String,
    codigo: String?,
    marca: String?,
    cantidadEmpaque: String?,
    imagenUrl: String?,
    hoy: LocalDate,
    onVolver: () -> Unit,
    onGuardar: (LocalDate, Int) -> Unit,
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
                onVolver = onVolver // el aviso que recibe la pantalla, pasado a la flecha
            )
            TarjetaProducto(
                nombre = nombre,
                marca = marca,
                cantidadEmpaque = cantidadEmpaque,
                codigo = codigo,
                imagenUrl = imagenUrl,
            )
            EncabezadoSeccion()
            CampoFecha(
                texto = textoFecha,
                error = errorFecha,
                onTextoChange = {
                    textoFecha = it   // guarda lo nuevo para que el campo lo muestre
                    errorFecha = null // si está corrigiendo, el error viejo se quita
                },
            )
            SelectorDCantidad(
                unidades = unidades,                     // casilla "unidades" ← tu variable unidades
                onCambiar = { unidades = it },          // casilla "onCambiar" ← guarda el número nuevo
            )
            AvisoDisponible()
            BotonGuardar(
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


@Composable
private fun Encabezado( onVolver: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        IconButton(onClick = onVolver) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Volver",
            )
        }
        Spacer(Modifier.height(12.dp))
        Text(
            text = "Registrar lote",
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.semantics { heading() }, // TalkBack lo anuncia como título
        )
        Text(
            text = "Un producto, una fecha, un lote.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/** Tarjeta con los datos del producto que llega. */
@Composable
private fun TarjetaProducto(
    nombre: String,
    marca: String?,
    cantidadEmpaque: String?,
    codigo: String?,
    imagenUrl: String?, // se usará cuando carguemos la foto con Coil
) {
    OutlinedCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(16.dp),
        ) {
            FotoProducto(nombre = nombre)
            Spacer(Modifier.width(16.dp))
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                EtiquetaEncontrado()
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

/** La etiqueta "PRODUCTO ENCONTRADO" **/
@Composable
private fun EtiquetaEncontrado() {
    Text(
        text = "PRODUCTO ENCONTRADO",
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.Bold,
        color = ProductoEncontradoTexto,
        modifier = Modifier
            .clip(RoundedCornerShape(4.dp))               // 1. redondea las esquinas
            .background(ProductoEncontradoFondo)          // 2. pinta el fondo verde
            .padding(horizontal = 8.dp, vertical = 2.dp), // 3. espacio alrededor de las letras
    )
}

/** Cuadra con la inicial, hasta que carguemos la foto real con Coil **/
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

@Composable
private fun EncabezadoSeccion(){

    Column(
        verticalArrangement = Arrangement.spacedBy(4.dp),
        modifier = Modifier.padding(top = 12.dp)
    ) {
        Text(
            text = "Datos de esta llegada",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold, // igual que "Tus lotes disponibles" en Por vencer
        )
        Text(
            text = "Si llegaron unidades con fechas distintas, registra un lote por cada fecha.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

    }

}

/**
 * Campo donde el tendero escribe la fecha de vencimiento.
 * No guarda nada: muestra [texto] y avisa con [onTextoChange] cada vez que el usuario teclea.
 */
@Composable
private fun CampoFecha(
    texto: String,
    error: String?, // null = sin error; si trae texto, el campo se pone en rojo y lo muestra
    onTextoChange: (String) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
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

@Composable

private fun SelectorDCantidad (
    unidades : Int,
    onCambiar : (Int) -> Unit,
){
Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
    Text(
        text = "Cantidad del lote",
        style = MaterialTheme.typography.bodyMedium,
        fontWeight = FontWeight.Bold,
    )
    OutlinedCard(
    shape = RoundedCornerShape(12.dp),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    modifier = Modifier.fillMaxWidth(),
    ) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        TextButton(
            onClick = { onCambiar(unidades - 1) },
            enabled = unidades > 1, // en 1 se apaga: no deja bajar a 0
        ) {
            Text("−", style = MaterialTheme.typography.titleLarge)
        }
        Text(
            text = "$unidades",
            style = MaterialTheme.typography.titleLarge,
            textAlign = TextAlign.Center,
            modifier = Modifier.weight(1f), // ocupa el centro y empuja los botones a los lados
        )
        TextButton(onClick = { onCambiar(unidades + 1) }) {
            Text("+", style = MaterialTheme.typography.titleLarge)
        }
    }
}
    Text(
        text = "Unidades recibidas, no mililitros ni gramos.",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}
}

/** Aviso **/
@Composable
private fun AvisoDisponible() {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))   // 1. redondea
            .background(OkFondo)               // 2. pinta el fondo
            .padding(12.dp),                   // 3. espacio adentro
    ) {
        Icon(
            imageVector = Icons.Default.Check,
            contentDescription = null, // decorativo: el texto ya dice todo
            tint = VerdeOliva,
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = "Se guardará como Disponible. Podrás editarlo cuando lo necesites.",
            style = MaterialTheme.typography.bodySmall,
            color = OkTexto,
        )
    }
}

/** Botón principal de la pantalla **/
@Composable
private fun BotonGuardar (onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally, // centra el texto de abajo
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp),
    ) {
        Button(
            onClick = onClick,
            shape = RoundedCornerShape(16.dp), // igual que el botón flotante "Registrar llegada"
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
        ) {
            Icon(imageVector = Icons.Default.Check, contentDescription = null)
            Spacer(Modifier.width(12.dp))
            Text("Guardar lote")
        }
        Text(
            text = "Te avisaremos antes de que se venza.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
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
