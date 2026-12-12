package com.danandrum.despensa_al_dia.navigation

import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.danandrum.despensa_al_dia.ui.LoteViewModel
import com.danandrum.despensa_al_dia.ui.buscar.BuscarProductoScreen
import com.danandrum.despensa_al_dia.ui.buscar.BuscarViewModel
import com.danandrum.despensa_al_dia.ui.detalle.DetalleLoteScreen
import com.danandrum.despensa_al_dia.ui.editar.EditarLoteScreen
import com.danandrum.despensa_al_dia.ui.porvencer.PorVencerScreen
import com.danandrum.despensa_al_dia.ui.registro.RegistrarLoteScreen
import com.danandrum.despensa_al_dia.ui.registro.RegistroManualScreen
import android.Manifest

//Las rutas se escriben una sola vez en este object para que startDestination, composable
// y navigate usen el mismo texto. const val = texto fijo que nunca cambia (en caso de no coincidir, la navegación falla)..
object Rutas {
    const val POR_VENCER = "porvencer"
    const val BUSCAR = "buscar"
    const val REGISTRO_MANUAL = "registro-manual"
    const val REGISTRAR = "registrar" // con el producto encontrado en Open Food Facts

    // Rutas con argumento: {loteId} es un hueco que se llena con el id del lote
    const val ARG_LOTE_ID = "loteId"
    const val DETALLE = "detalle/{loteId}" // patrón registrado
    const val EDITAR = "editar/{loteId}"

    /** Ruta concreta: detalle(2) -> "detalle/2". */
    fun detalle(loteId: Long) = "detalle/$loteId"

    /** Ruta concreta: editar(2) -> "editar/2". */
    fun editar(loteId: Long) = "editar/$loteId"
}

/**
 * Mapa de la app: qué pantalla se muestra en cada ruta.
 *
 * Recorridos:
 * - Por vencer -> tocar un lote -> Detalle -> Editar fecha y cantidad -> Editar
 * - Por vencer -> Registrar llegada -> Buscar -> (encontrado) -> Registrar lote
 *   -> Guardar -> vuelve a Por vencer con el lote nuevo
 * - Por vencer -> Registrar llegada -> Buscar -> (Sin resultados o atajo) -> Registro manual
 *   -> Guardar -> vuelve a Por vencer con el lote nuevo
 *
 * Aquí se decide a dónde ir. Así cada pantalla se puede ver en su @Preview sin
 * navegación y, si cambia el recorrido, solo se toca este archivo.
 */
@Composable
fun DespensaNavHost() {
    // El controlador lleva al usuario entre destinos y recuerda la pila de pantallas
    val navController = rememberNavController()
    // Se crea AFUERA del NavHost para que todas las pantallas compartan el mismo ViewModel.
    // un ejemplo practico para entender bien este punto, si yo y tu tenemos dos cuadernos distintos para la misma cosa
    // y anotamos cosas distintas, al final se va a volver un despelote, igual pasa aqui, si tenemos diferentes viewmodel
    // una pantalla haria una cosa y la otra seguiria igual que siempre por que no se enteraria del cambio.
    // factory: el ViewModel necesita el repositorio, y la Factory sabe cómo crearlo (ver LoteViewModel)
    val loteViewModel: LoteViewModel = viewModel(factory = LoteViewModel.Factory)
    // Se escucha la lista de Room. Cada vez que la tabla cambia, `lotes` cambia y Compose redibuja.
    // WithLifecycle: deja de escuchar cuando la app está en segundo plano (ahorra batería).
    val lotes by loteViewModel.lotes.collectAsStateWithLifecycle()
    // También afuera: Buscar encuentra el producto y Registrar lo usa, así que lo comparten
    val buscarViewModel: BuscarViewModel = viewModel(factory = BuscarViewModel.Factory)
    // funciona igual si dicen que no: la alerta de Por vencer sigue apareciendo.
    // Por eso no hacemos nada con la respuesta: { }.
    val pedirPermisoNotificaciones = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { }
    // Solo Android 13 (TIRAMISU) o superior pide este permiso; en los anteriores ya viene concedido.
    // Primer lote y Android 13+: se muestra la explicación y, al guardar, se pide el permiso
    val vaAPedirPermiso = lotes.isEmpty() && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
    val pedirPermisoSiEsPrimerLote = {
        if (vaAPedirPermiso) {
            pedirPermisoNotificaciones.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    NavHost(navController = navController, startDestination = Rutas.POR_VENCER) {

        composable(Rutas.POR_VENCER) {
            PorVencerScreen(
                lotes = lotes,
                hoy = loteViewModel.hoy,
                // La pantalla avisa qué lote se tocó
                onLoteClick = { lote -> navController.navigate(Rutas.detalle(lote.id)) },
                onRegistrarClick = {
                    buscarViewModel.reiniciar() // Buscar empieza limpia cada vez
                    navController.navigate(Rutas.BUSCAR)
                },
            )
        }

        composable(
            route = Rutas.DETALLE,
            // Lote.id es Long, así que el argumento también
            arguments = listOf(navArgument(Rutas.ARG_LOTE_ID) { type = NavType.LongType }),
        ) { entry ->
            val loteId = entry.loteId()
            // Se busca por id y no por posición: si la lista cambia de orden, sigue siendo el mismo lote.
            // find devuelve null si el id no existe (por ejemplo detalle/99) -> "Lote no disponible".
            val lote = lotes.find { it.id == loteId }

            DetalleLoteScreen(
                lote = lote,
                hoy = loteViewModel.hoy,
                onVolver = { navController.volver() },
                onEditar = { navController.navigate(Rutas.editar(loteId)) },
                // Se guarda en Room y se vuelve a Por vencer: si quedó Agotado/Retirado/Devuelto,
                // ya no aparece en la lista (solo se muestran los DISPONIBLE)
                onGuardarEstado = { estado ->
                    loteViewModel.cambiarEstado(loteId, estado)
                    navController.volver()
                },
            )
        }

        composable(
            route = Rutas.EDITAR,
            arguments = listOf(navArgument(Rutas.ARG_LOTE_ID) { type = NavType.LongType }),
        ) { entry ->
            val loteId = entry.loteId()
            val lote = lotes.find { it.id == loteId }

            EditarLoteScreen(
                lote = lote,
                hoy = loteViewModel.hoy,
                onVolver = { navController.volver() },
                // La pantalla ya validó la fecha (Regla 1). Se guarda y se vuelve al Detalle,
                // que muestra los datos nuevos solo porque escucha la misma lista de Room.
                onGuardar = { fecha, unidades ->
                    if (lote != null) loteViewModel.editarLote(lote, fecha, unidades)
                    navController.volver()
                },
            )
        }

        composable(Rutas.BUSCAR) {
            val estado by buscarViewModel.estado.collectAsStateWithLifecycle()
            val irARegistrar by buscarViewModel.irARegistrar.collectAsStateWithLifecycle()

            // LaunchedEffect corre su bloque cuando cambia la clave (irARegistrar), no en cada
            // redibujo. Se navega una sola vez y se apaga el aviso: así, al volver con ← desde
            // Registrar, Buscar no salta otra vez a Registrar.
            LaunchedEffect(irARegistrar) {
                if (irARegistrar) {
                    buscarViewModel.yaNavego()
                    navController.navigate(Rutas.REGISTRAR)
                }
            }

            BuscarProductoScreen(
                estado = estado,
                onVolver = { navController.volver() },
                onBuscar = { codigo -> buscarViewModel.buscar(codigo) },
                onReintentar = { buscarViewModel.reintentar() },
                onRegistrarManual = { navController.navigate(Rutas.REGISTRO_MANUAL) },
                // Vuelve a Por vencer sacando Buscar de la pila (inclusive = false: Por vencer se queda)
                onVerLotes = { navController.popBackStack(Rutas.POR_VENCER, inclusive = false) },
            )
        }

        composable(Rutas.REGISTRAR) {
            val producto = buscarViewModel.productoEncontrado
            if (producto == null) {
                // No debería pasar (solo se llega aquí tras encontrar uno). Por si acaso, se vuelve.
                LaunchedEffect(Unit) { navController.volver() }
                return@composable
            }

            RegistrarLoteScreen(
                nombre = producto.nombre,
                codigo = producto.codigo,
                marca = producto.marca,
                cantidadEmpaque = producto.cantidadEmpaque,
                imagenUrl = producto.imagenUrl,
                hoy = loteViewModel.hoy,
                vaAPedirPermiso = vaAPedirPermiso,
                onVolver = { navController.volver() },
                // La pantalla ya validó la fecha (Regla 1). Los datos del producto vienen de la API.
                onGuardar = { fecha, unidades ->
                    pedirPermisoSiEsPrimerLote() // permiso de notificaciones (solo primer lote, Android 13+)
                    loteViewModel.registrarLote(
                        nombre = producto.nombre,
                        codigo = producto.codigo,
                        marca = producto.marca,
                        cantidadEmpaque = producto.cantidadEmpaque,
                        imagenUrl = producto.imagenUrl,
                        fechaVencimiento = fecha,
                        unidades = unidades,
                    )
                    // Pila: Por vencer -> Buscar -> Registrar. Se vuelve directo a Por vencer.
                    navController.popBackStack(Rutas.POR_VENCER, inclusive = false)
                },
            )
        }

        composable(Rutas.REGISTRO_MANUAL) {
            RegistroManualScreen(
                hoy = loteViewModel.hoy,
                vaAPedirPermiso = vaAPedirPermiso,
                onVolver = { navController.volver() },
                // La pantalla ya validó nombre y fecha (Regla 1); aquí solo se guarda.
                onGuardar = { nombre, marca, fecha, unidades ->
                    pedirPermisoSiEsPrimerLote()//permiso Noti
                    loteViewModel.registrarLote(
                        nombre = nombre,
                        codigo = null,          // escrito a mano: no tiene código de barras
                        marca = marca,
                        cantidadEmpaque = null,
                        imagenUrl = null,
                        fechaVencimiento = fecha,
                        unidades = unidades,
                    )
                    // Pila: Por vencer -> Buscar -> Registro manual.
                    // Se vuelve directo a Por vencer (no a Buscar) para ver el lote recién guardado.
                    navController.popBackStack(Rutas.POR_VENCER, inclusive = false)
                },
            )
        }
    }
}

/**
 * Regresa a la pantalla anterior, pero solo si hay una debajo: con un doble toque rápido,
 * el segundo popBackStack sacaría también Por vencer y la app quedaría en blanco.
 * Es una función de extensión: se "le agrega" a NavController y se usa como navController.volver().
 */
private fun NavController.volver() {
    if (previousBackStackEntry != null) {
        popBackStack()
    }
}

/** Lee el {loteId} de la ruta. Si no viene (no debería pasar), -1 no coincide con ningún lote. */
private fun NavBackStackEntry.loteId(): Long =
    arguments?.getLong(Rutas.ARG_LOTE_ID) ?: -1L
