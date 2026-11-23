package com.danandrum.despensa_al_dia.ui

import com.danandrum.despensa_al_dia.data.HOY_DE_EJEMPLO
import com.danandrum.despensa_al_dia.data.lotesDeEjemplo
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Pruebas del LoteViewModel.
 *
 * No necesitan emulador: el ViewModel no usa nada de la pantalla,
 * así que se crea como cualquier clase y se revisa su estado.
 */
class LoteViewModelTest {

    @Test
    fun alCrearse_tieneLosLotesDeEjemplo() {
        val viewModel = LoteViewModel()

        assertEquals(lotesDeEjemplo, viewModel.lotes)
    }

    @Test
    fun alCrearse_usaLaFechaDelFigma() {
        val viewModel = LoteViewModel()

        assertEquals(HOY_DE_EJEMPLO, viewModel.hoy)
    }
}
