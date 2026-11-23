package com.danandrum.despensa_al_dia.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

// Colores del Figma. Va FUERA de la función: se crea una sola vez y la función lo usa.
private val ColoresDespensa = lightColorScheme(
    primary = VerdeOliva,
    onPrimary = Blanco,
    primaryContainer = VerdeOliva,   // botón "Registrar llegada"
    onPrimaryContainer = Blanco,     // texto y ícono del botón "Registrar llegada"
    background = Crema,
    onBackground = TextoPrincipal,
    surface = Blanco,
    onSurface = TextoPrincipal,
    surfaceVariant = Beige,
    onSurfaceVariant = TextoSecundario,
    secondaryContainer = Beige,      //resumen card
    outlineVariant = Borde,
    error = Rojo,
)

/**
 * los deje sin colores dinámicos (los del fondo de pantalla) y sin modo oscuro,
 * porque el diseño de figma no tiene versión oscura y pues creo que no hay necesidad por ahora.
 */
@Composable
fun DespensaaldiaTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = ColoresDespensa,
        typography = Typography,
        content = content
    )
}
