package com.danandrum.despensa_al_dia.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.danandrum.despensa_al_dia.data.HOY_DE_EJEMPLO
import com.danandrum.despensa_al_dia.data.lotesDeEjemplo
import com.danandrum.despensa_al_dia.domain.Lote
import java.time.LocalDate

/**
 * es la unica fuente de verdad de los lotes. Sobrevive al girar el celular
 * y la comparten Por vencer y Detalle del lote ( de la fase 4).
 */
class LoteViewModel : ViewModel() {

    // private set: las pantallas leen la lista, pero solo el ViewModel la cambia
    var lotes by mutableStateOf(lotesDeEjemplo)
        private set

    // fecha fija para que coincida con Figma; con Room pasa a LocalDate.now()
    val hoy: LocalDate = HOY_DE_EJEMPLO

    /**
     * La pantalla Registrar no puede cambiar `lotes` (private set), así que le pide
     * al ViewModel que agregue el lote.
     * recibe datos -> arma lo nuevo -> reemplaza la lista.
     * La Regla 1 (fecha posterior a hoy) la valida la pantalla antes de llamar aquí.
     */
    fun registrarLote(
        nombre: String,
        codigo: String?,
        marca: String?,           // puede venir vacía de la API
        cantidadEmpaque: String?, // ej. "1100 ml"
        imagenUrl: String?,
        fechaVencimiento: LocalDate,
        unidades: Int,            // cuántas unidades llegaron en este lote
    ) {
        val nuevoLote = Lote(
            // id más alto + 1; si la lista está vacía, maxOfOrNull da null y se usa 0.
            // Temporal: con Room el id lo genera la base de datos.
            id = (lotes.maxOfOrNull { it.id } ?: 0) + 1,
            nombre = nombre,
            codigo = codigo,
            marca = marca,
            cantidadEmpaque = cantidadEmpaque,
            fechaVencimiento = fechaVencimiento,
            fechaRegistro = hoy, // la fecha de registro la pone la app, no el tendero
            unidades = unidades,
            imagenUrl = imagenUrl,
            // estado no se pasa: Lote ya empieza en DISPONIBLE por defecto
        )
        // `+` crea una lista nueva con el lote al final; al reasignarla, Compose redibuja Por vencer
        lotes = lotes + nuevoLote
    }
}
