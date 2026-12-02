package com.danandrum.despensa_al_dia.navigation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.danandrum.despensa_al_dia.domain.Lote
import com.danandrum.despensa_al_dia.ui.LoteViewModel
import com.danandrum.despensa_al_dia.ui.porvencer.PorVencerScreen
import com.danandrum.despensa_al_dia.ui.registro.RegistrarLoteScreen

//Las rutas se escriben una sola vez en este object para que startDestination, composable
// y navigate usen el mismo texto. const val = texto fijo que nunca cambia (en caso de no coincidir, la navegación falla)..
object Rutas {
    const val POR_VENCER = "porvencer"
    const val ARG_LOTE_ID = "loteId"
    const val DETALLE = "detalle/{loteId}" // patrón registrado
    const val REGISTRO = "registro"

    /** Ruta concreta: detalle(2) -> "detalle/2". */
    fun detalle(loteId: Long) = "detalle/$loteId"
}

/**
 * Mapa de la app: qué pantalla se muestra en cada ruta.
 * Recorrido: Por vencer -> tocar una tarjeta -> detalle/{id} -> Volver -> Por vencer.
 */
@Composable
fun DespensaNavHost() {
    // El controlador lleva al usuario entre destinos y recuerda la pila de pantallas
    val navController = rememberNavController()
    // Se crea AFUERA del NavHost para que Por vencer y Detalle compartan el mismo ViewModel.
    // un ejemplo practico para entender bien este punto, si yo y tu tenemos dos cuadernos distintos para la misma cosa
    // y anotamos cosas distintas, al final se va a volver un despelote, igual pasa aqui, si tenemos diferentes viewmodel
    // una pantalla haria una cosa y la otra seguiria igual que siempre por que no se enteraria del cambio.
    val loteViewModel: LoteViewModel = viewModel()

    NavHost(navController = navController, startDestination = Rutas.POR_VENCER) {

        composable(Rutas.POR_VENCER) {
            PorVencerScreen(
                lotes = loteViewModel.lotes,
                hoy = loteViewModel.hoy,
                // La pantalla avisa qué lote se tocó; aquí se decide a dónde ir
                onLoteClick = { lote -> navController.navigate(Rutas.detalle(lote.id)) }, // cuando se da click en un lote directamente te lleva a "detalle del lote.id"
                // TEMPORAL: va directo a Registrar. En la fase 6 irá primero a Buscar producto.
                onRegistrarClick = { navController.navigate(Rutas.REGISTRO) },
            )
        }

        composable(Rutas.REGISTRO) {
            // TEMPORAL: producto de ejemplo (la Leche del Figma).
            // En la fase 6 estos datos llegan desde Buscar producto (Open Food Facts).
            val nombre = "Leche"
            val codigo = "7702129006132"
            val marca = "Colanta"
            val cantidadEmpaque = "1100 ml"
            val imagenUrl: String? = null

            // Misma protección que el Detalle: solo se regresa si hay una pantalla debajo.
            val volver = {
                if (navController.previousBackStackEntry != null) {
                    navController.popBackStack()
                }
            }

            RegistrarLoteScreen(
                nombre = nombre,
                codigo = codigo,
                marca = marca,
                cantidadEmpaque = cantidadEmpaque,
                imagenUrl = imagenUrl,
                hoy = loteViewModel.hoy,
                onVolver = { volver() },
                // La pantalla ya validó la fecha (Regla 1); aquí solo se guarda y se vuelve.
                // Como el ViewModel es compartido, Por vencer muestra el lote nuevo al volver.
                onGuardar = { fecha, unidades ->
                    loteViewModel.registrarLote(
                        nombre = nombre,
                        codigo = codigo,
                        marca = marca,
                        cantidadEmpaque = cantidadEmpaque,
                        imagenUrl = imagenUrl,
                        fechaVencimiento = fecha,
                        unidades = unidades,
                    )
                    volver()
                },
            )
        }

        composable(
            route = Rutas.DETALLE,
            // Lote.id es Long, así que el argumento también
            arguments = listOf(navArgument(Rutas.ARG_LOTE_ID) { type = NavType.LongType }),
        ) { entry ->
            val loteId = entry.arguments?.getLong(Rutas.ARG_LOTE_ID)
            // Se busca por id y no por posición: si la lista cambia de orden, sigue siendo el mismo lote.
            // find devuelve null si el id no existe (por ejemplo detalle/99).
            val lote = loteViewModel.lotes.find { it.id == loteId }

            DetalleProvisional(
                lote = lote,
                onVolver = {
                    // Solo se regresa si hay una pantalla debajo: con un doble toque rápido,
                    // el segundo popBackStack sacaría también Por vencer y la app quedaría en blanco.
                    if (navController.previousBackStackEntry != null) {
                        navController.popBackStack()
                    }
                },
            )
        }
    }
}

/**
 * Pantalla TEMPORAL para probar la navegación mientras se termina ui/detalle/, una vez hecha la pantalla
 * se elimina esta cosa xd
 */
@Composable
private fun DetalleProvisional(lote: Lote?, onVolver: () -> Unit) {
    Surface(modifier = Modifier.fillMaxSize()) {
        Column(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier
                .safeDrawingPadding()
                .padding(24.dp),
        ) {
            Text(
                text = lote?.nombre ?: "Lote no disponible",
                style = MaterialTheme.typography.headlineMedium,
            )
            Button(onClick = onVolver) {
                Text("Volver a Por vencer")
            }
        }
    }
}
