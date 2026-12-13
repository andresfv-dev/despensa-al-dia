package com.danandrum.despensa_al_dia.ui.detalle

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.danandrum.despensa_al_dia.data.HOY_DE_EJEMPLO
import com.danandrum.despensa_al_dia.data.lotesDeEjemplo
import com.danandrum.despensa_al_dia.domain.EstadoLote
import com.danandrum.despensa_al_dia.domain.Lote
import com.danandrum.despensa_al_dia.domain.MENSAJE_LOTE_VENCIDO
import com.danandrum.despensa_al_dia.domain.Vencimiento
import com.danandrum.despensa_al_dia.domain.estadosPermitidos
import com.danandrum.despensa_al_dia.domain.vencimiento
import com.danandrum.despensa_al_dia.ui.components.AvisoCaja
import com.danandrum.despensa_al_dia.ui.components.BotonPrincipal
import com.danandrum.despensa_al_dia.ui.components.BotonSecundario
import com.danandrum.despensa_al_dia.ui.components.Encabezado
import com.danandrum.despensa_al_dia.ui.components.EtiquetaVencimiento
import com.danandrum.despensa_al_dia.ui.components.TarjetaProducto
import com.danandrum.despensa_al_dia.ui.components.TituloSeccion
import com.danandrum.despensa_al_dia.ui.theme.DesactivadoTexto
import com.danandrum.despensa_al_dia.ui.theme.DespensaaldiaTheme
import com.danandrum.despensa_al_dia.ui.theme.ProntoFondo
import com.danandrum.despensa_al_dia.ui.theme.ProntoTexto
import com.danandrum.despensa_al_dia.ui.theme.VencidoFondo
import com.danandrum.despensa_al_dia.ui.theme.VencidoTexto
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private val FORMATO_FECHA_LARGA =
    DateTimeFormatter.ofPattern("d MMM yyyy", Locale.forLanguageTag("es-CO"))

/**
 * Detalle del lote (Figma 04) y su variante vencida (Figma 05).
 * Es UNA sola pantalla: lo que cambia entre las dos lo decide lote.vencimiento(hoy).
 *
 * Flujo de un evento:
 * tap en "Retirado" -> seleccionado = RETIRADO -> Compose recompone -> el radio se marca
 * y "Guardar estado" se activa -> tap en Guardar -> onGuardarEstado(RETIRADO) -> quien
 * llamó la pantalla (el NavHost) decide qué hacer con eso.
 */
@Composable
fun DetalleLoteScreen(
    lote: Lote?,                              // null = el id no existe -> "Lote no disponible"
    hoy: LocalDate,
    onVolver: () -> Unit,
    onEditar: () -> Unit,                     // botón "Editar fecha y cantidad"
    onGuardarEstado: (EstadoLote) -> Unit,    // botón "Guardar estado"
) {
    // La opción que el tendero marcó. null = todavía no ha elegido.
    // Si el lote ya tenía un estado final (ej. Retirado), aparece marcado.
    var seleccionado by rememberSaveable(lote?.id) {
        mutableStateOf(lote?.estado?.takeIf { it != EstadoLote.DISPONIBLE })
    }
    val vencido = lote != null && lote.vencimiento(hoy) == Vencimiento.Vencido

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
                titulo = "Detalle del lote",
                subtitulo = if (vencido) {
                    "Retíralo del estante para evitar riesgos."
                } else {
                    "Todo lo que necesitas de este lote."
                },
                onVolver = onVolver,
            )

            // 1. El id no existe (ej. detalle/99): se avisa y no se dibuja nada más.
            if (lote == null) {
                Text("Lote no disponible", style = MaterialTheme.typography.bodyLarge)
                return@Column
            }

            // 2. Tarjeta del producto, con la etiqueta de vencimiento en el slot.
            TarjetaProducto(
                nombre = lote.nombre,
                marca = lote.marca,
                cantidadEmpaque = lote.cantidadEmpaque,
                codigo = lote.codigo,
                imagenUrl = lote.imagenUrl,
            ) {
                EtiquetaVencimiento(lote.vencimiento(hoy))
            }

            // 3. Tabla con los datos del lote.
            OutlinedCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp), // espacio ENTRE filas
                    modifier = Modifier.padding(16.dp),                // espacio entre el borde y las filas
                ) {
                    FilaDato("Vencimiento", lote.fechaVencimiento.format(FORMATO_FECHA_LARGA))
                    FilaDato("Cantidad", if (lote.unidades == 1) "1 unidad" else "${lote.unidades} unidades")
                    FilaDato("Estado actual", textoEstado(lote.estado))
                    FilaDato("Registrado", lote.fechaRegistro.format(FORMATO_FECHA_LARGA))
                }
            }

            // 4. Aviso según el vencimiento. Si está OK no hay aviso.
            AvisoVencimiento(lote.vencimiento(hoy))

            // 5. Opciones de estado. Regla 2: estadosPermitidos() deja fuera AGOTADO si está vencido.
            TituloSeccion(titulo = "¿Qué pasó con este lote?")
            val permitidos = estadosPermitidos(lote, hoy)
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                // selectableGroup: TalkBack anuncia las 3 opciones como un solo grupo ("1 de 3")
                modifier = Modifier.selectableGroup(),
            ) {
                OPCIONES_ESTADO.forEach { opcion ->
                    val permitido = opcion.estado in permitidos
                    OpcionEstado(
                        titulo = opcion.titulo,
                        // Si la opción está bloqueada, la descripción explica POR QUÉ (Regla 2)
                        descripcion = if (permitido) opcion.descripcion else "No disponible para lotes vencidos",
                        seleccionada = seleccionado == opcion.estado,
                        habilitada = permitido,
                        onClick = { seleccionado = opcion.estado },
                    )
                }
            }

            // 6. Botones. "Guardar estado" se activa solo cuando hay algo elegido.
            BotonPrincipal(
                texto = "Guardar estado",
                enabled = seleccionado != null,
                nota = if (vencido) "Un lote vencido no debe venderse." else null,
                onClick = { seleccionado?.let(onGuardarEstado) },
            )
            // El Figma no muestra Editar en un lote vencido: ya no tiene sentido cambiarle la fecha.
            if (!vencido) {
                BotonSecundario(texto = "Editar fecha y cantidad", onClick = onEditar)
            }
        }
    }
}

/** Una opción de la lista: Agotado, Retirado o Devuelto al proveedor. */
private data class OpcionEstadoInfo(val estado: EstadoLote, val titulo: String, val descripcion: String)

private val OPCIONES_ESTADO = listOf(
    OpcionEstadoInfo(EstadoLote.AGOTADO, "Agotado", "Se vendieron todas las unidades."),
    OpcionEstadoInfo(EstadoLote.RETIRADO, "Retirado", "Ya no está en el estante."),
    OpcionEstadoInfo(EstadoLote.DEVUELTO, "Devuelto al proveedor", "Se entregó de vuelta al proveedor."),
)

/** Aviso naranja (vence pronto) o rojo (vencido). No dibuja nada si el lote está OK. */
@Composable
private fun AvisoVencimiento(vencimiento: Vencimiento) {
    when (vencimiento) {
        Vencimiento.Vencido -> AvisoCaja(
            texto = MENSAJE_LOTE_VENCIDO,
            icono = Icons.Default.Warning,
            fondo = VencidoFondo,
            colorTexto = VencidoTexto,
        )
        is Vencimiento.Pronto -> AvisoCaja(
            texto = if (vencimiento.dias == 1L) {
                "Vence mañana. Dale prioridad en el estante."
            } else {
                "Vence en ${vencimiento.dias} días. Dale prioridad en el estante."
            },
            icono = Icons.Default.Warning,
            fondo = ProntoFondo,
            colorTexto = ProntoTexto,
        )
        Vencimiento.Ok -> Unit // sin aviso
    }
}

/**
 * Tarjeta con un RadioButton, el título y la descripción.
 * Toda la tarjeta se puede tocar (no solo el circulito), así es más fácil acertarle.
 */
@Composable
private fun OpcionEstado(
    titulo: String,
    descripcion: String,
    seleccionada: Boolean,
    habilitada: Boolean,
    onClick: () -> Unit,
) {
    // Bloqueada = texto gris, igual que en el Figma 05
    val colorTitulo = if (habilitada) MaterialTheme.colorScheme.onSurface else DesactivadoTexto
    val colorDescripcion = if (habilitada) MaterialTheme.colorScheme.onSurfaceVariant else DesactivadoTexto

    OutlinedCard(
        shape = RoundedCornerShape(12.dp),
        // La opción marcada lleva el borde verde para que se note cuál está elegida
        border = BorderStroke(
            width = 1.dp,
            color = if (seleccionada) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
        ),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                // selectable: hace tocable toda la fila y le dice a TalkBack que es un "botón de opción"
                .selectable(
                    selected = seleccionada,
                    enabled = habilitada,
                    role = Role.RadioButton,
                    onClick = onClick,
                )
                .padding(horizontal = 12.dp, vertical = 12.dp),
        ) {
            RadioButton(
                selected = seleccionada,
                onClick = null, // null: el toque lo maneja la fila completa (selectable)
                enabled = habilitada,
            )
            Spacer(Modifier.width(12.dp))
            Column {
                Text(
                    text = titulo,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = colorTitulo,
                )
                Text(
                    text = descripcion,
                    style = MaterialTheme.typography.bodySmall,
                    color = colorDescripcion,
                )
            }
        }
    }
}

/** Una fila de la tabla: etiqueta gris a la izquierda, valor en negrita a la derecha. */
@Composable
private fun FilaDato(etiqueta: String, valor: String) {
    Row(
        horizontalArrangement = Arrangement.SpaceBetween, // uno a cada borde…
        modifier = Modifier.fillMaxWidth(),               // …pero solo funciona si la fila ocupa todo el ancho
    ) {
        Text(
            text = etiqueta,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant, // gris, como en el Figma
        )
        Text(
            text = valor,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
        )
    }
}

/** Convierte el enum en el texto que ve el tendero. El `when` obliga a cubrir los 4 casos. */
private fun textoEstado(estado: EstadoLote): String =
    when (estado) {
        EstadoLote.DISPONIBLE -> "Disponible"
        EstadoLote.AGOTADO -> "Agotado"
        EstadoLote.RETIRADO -> "Retirado"
        EstadoLote.DEVUELTO -> "Devuelto al proveedor"
    }

@Preview(showBackground = true, heightDp = 1100)
@Composable
private fun DetalleLoteScreenPreview() {
    DespensaaldiaTheme {
        DetalleLoteScreen(
            lote = lotesDeEjemplo[1], // Leche: vence en 2 días
            hoy = HOY_DE_EJEMPLO,
            onVolver = {},
            onEditar = {},
            onGuardarEstado = {},
        )
    }
}

@Preview(showBackground = true, heightDp = 1100)
@Composable
private fun DetalleLoteVencidoPreview() {
    DespensaaldiaTheme {
        DetalleLoteScreen(
            lote = lotesDeEjemplo[0], // Yogurt: ya venció
            hoy = HOY_DE_EJEMPLO,
            onVolver = {},
            onEditar = {},
            onGuardarEstado = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun DetalleLoteNoDisponiblePreview() {
    DespensaaldiaTheme {
        DetalleLoteScreen(lote = null, hoy = HOY_DE_EJEMPLO, onVolver = {}, onEditar = {}, onGuardarEstado = {})
    }
}
