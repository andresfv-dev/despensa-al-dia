package com.danandrum.despensa_al_dia.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.danandrum.despensa_al_dia.data.HOY_DE_EJEMPLO
import com.danandrum.despensa_al_dia.data.lotesDeEjemplo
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
}
