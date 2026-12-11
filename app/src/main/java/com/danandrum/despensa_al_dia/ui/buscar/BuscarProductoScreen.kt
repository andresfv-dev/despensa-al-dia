package com.danandrum.despensa_al_dia.ui.buscar

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.danandrum.despensa_al_dia.ui.components.BotonPrincipal
import com.danandrum.despensa_al_dia.ui.components.BotonSecundario
import com.danandrum.despensa_al_dia.ui.components.Encabezado
import com.danandrum.despensa_al_dia.ui.theme.DespensaaldiaTheme

/**
 * En qué momento está la búsqueda. La pantalla se dibuja distinto en cada caso.
 * Cuando el producto SÍ se encuentra no hay estado: la app pasa directo a Registrar lote.
 */
sealed interface EstadoBusqueda {
    data object Inicial : EstadoBusqueda        // Figma 02: campo vacío + caja de ayuda
    data object Buscando : EstadoBusqueda       // Figma 09: spinner
    data object SinResultados : EstadoBusqueda  // Figma 06: "No encontramos ese producto"
    data object SinConexion : EstadoBusqueda    // Figma 07: sin internet
}

/**
 * Buscar producto en Open Food Facts por código de barras (Figma 02, 09, 06, 07).
 * La pantalla NO busca: solo muestra el [estado] que le llega y avisa con onBuscar.
 * Quien busca de verdad (Retrofit, desde un ViewModel) se conecta después.
 */
@Composable
fun BuscarProductoScreen(
    estado: EstadoBusqueda,
    onVolver: () -> Unit,
    onBuscar: (String) -> Unit,         // botón "Buscar producto" (se conecta con Retrofit)
    onReintentar: () -> Unit,           // "Reintentar conexión" (se conecta con Retrofit)
    onRegistrarManual: () -> Unit,      // "Registrar producto manualmente"
    onVerLotes: () -> Unit,             // "Ver mis lotes guardados" -> vuelve a Por vencer
) {
    // Lo que el tendero escribe (código de barras). Es estado de la pantalla, no del ViewModel.
    var texto by rememberSaveable { mutableStateOf("") }
    val buscando = estado == EstadoBusqueda.Buscando
    // Se puede buscar si hay algo escrito y no hay otra búsqueda en curso ni falta internet
    val puedeBuscar = texto.isNotBlank() && !buscando && estado != EstadoBusqueda.SinConexion

    Scaffold { padding ->
        Column(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 16.dp),
        ) {
            Encabezado(
                titulo = "Buscar producto",
                subtitulo = "Encuentra lo que acaba de llegar.",
                onVolver = onVolver,
            )
            OutlinedTextField(
                value = texto,
                onValueChange = { texto = it },
                placeholder = { Text("Código de barras, ej. 7702129006132") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                enabled = !buscando,
                // El botón "buscar" del teclado hace lo mismo que el botón de la pantalla
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { if (puedeBuscar) onBuscar(texto.trim()) }),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                ),
                modifier = Modifier.fillMaxWidth(),
            )
            BotonPrincipal(
                texto = if (buscando) "Buscando…" else "Buscar producto",
                enabled = puedeBuscar,
                onClick = { onBuscar(texto.trim()) },
            )

            // Lo de abajo cambia según el estado. El `when` obliga a cubrir los 4.
            when (estado) {
                EstadoBusqueda.Inicial -> CajaInfo(titulo = "¿Tienes el empaque a mano?") {
                    TextoCaja("Escribe los números del código de barras para encontrar el producto exacto.")
                    // No está en el Figma: atajo para productos que se sabe que no están en
                    // Open Food Facts (pan de panadería, marcas locales), sin tener que buscar antes.
                    TextoCaja("¿No tiene código de barras, como el pan de panadería?")
                    TextButton(onClick = onRegistrarManual) {
                        Text("Registrar producto manualmente", fontWeight = FontWeight.SemiBold)
                    }
                }

                EstadoBusqueda.Buscando -> Mensaje(
                    titulo = "Buscando…",
                    texto = "Estamos consultando Open Food Facts. Espera un momento.",
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(40.dp))
                }

                EstadoBusqueda.SinResultados -> {
                    Mensaje(
                        titulo = "No encontramos ese producto",
                        texto = "Revisa el código o busca por nombre. También puedes registrar el producto manualmente.",
                    ) {
                        IconoEnCaja(Icons.Default.Search)
                    }
                    CajaInfo(titulo = "Prueba de otra forma") {
                        TextoCaja("• Revisa el código del empaque.")
                        TextoCaja("• Prueba con el nombre del producto.")
                        TextButton(onClick = onRegistrarManual) {
                            Text("Registrar producto manualmente", fontWeight = FontWeight.SemiBold)
                        }
                    }
                }

                EstadoBusqueda.SinConexion -> {
                    Mensaje(
                        titulo = "Sin conexión",
                        texto = "Para buscar productos nuevos necesitas internet. Revisa tu conexión e inténtalo de nuevo.",
                    ) {
                        IconoEnCaja(Icons.Default.Warning)
                    }
                    CajaInfo(titulo = "Tus lotes siguen disponibles") {
                        TextoCaja("Puedes consultar Por vencer con los datos guardados en este celular, incluso sin internet.")
                    }
                    BotonPrincipal(texto = "Reintentar conexión", onClick = onReintentar)
                    BotonSecundario(texto = "Ver mis lotes guardados", onClick = onVerLotes)
                }
            }

            Text(
                text = "Datos de Open Food Facts",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 24.dp),
            )
        }
    }
}

/**
 * Mensaje centrado de los estados Buscando / Sin resultados / Sin conexión:
 * un dibujo arriba (spinner o ícono), un título y una explicación.
 * liveRegion: TalkBack lee el mensaje solo cuando aparece, sin que el usuario lo busque.
 */
@Composable
private fun Mensaje(titulo: String, texto: String, dibujo: @Composable () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 24.dp)
            .semantics { liveRegion = LiveRegionMode.Polite },
    ) {
        dibujo()
        Text(
            text = titulo,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
        )
        Text(
            text = texto,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

/** Ícono dentro de un cuadro beige redondeado, como en el Figma 06 y 07. */
@Composable
private fun IconoEnCaja(icono: ImageVector) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(64.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Icon(icono, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
    }
}

/** Caja beige con un título en negrita y contenido libre (slot) debajo. */
@Composable
private fun CajaInfo(titulo: String, contenido: @Composable ColumnScope.() -> Unit) {
    Column(
        verticalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(16.dp),
    ) {
        Text(text = titulo, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
        contenido()
    }
}

@Composable
private fun TextoCaja(texto: String) {
    Text(
        text = texto,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

// Una preview por estado: así se revisan los 4 diseños sin tener la API todavía.

@Preview(showBackground = true, heightDp = 900)
@Composable
private fun BuscarInicialPreview() {
    DespensaaldiaTheme { BuscarDePrueba(EstadoBusqueda.Inicial) }
}

@Preview(showBackground = true, heightDp = 900)
@Composable
private fun BuscarBuscandoPreview() {
    DespensaaldiaTheme { BuscarDePrueba(EstadoBusqueda.Buscando) }
}

@Preview(showBackground = true, heightDp = 900)
@Composable
private fun BuscarSinResultadosPreview() {
    DespensaaldiaTheme { BuscarDePrueba(EstadoBusqueda.SinResultados) }
}

@Preview(showBackground = true, heightDp = 1000)
@Composable
private fun BuscarSinConexionPreview() {
    DespensaaldiaTheme { BuscarDePrueba(EstadoBusqueda.SinConexion) }
}

@Composable
private fun BuscarDePrueba(estado: EstadoBusqueda) {
    BuscarProductoScreen(
        estado = estado,
        onVolver = {},
        onBuscar = {},
        onReintentar = {},
        onRegistrarManual = {},
        onVerLotes = {},
    )
}
