package com.danandrum.despensa_al_dia.ui

import com.danandrum.despensa_al_dia.data.HOY_DE_EJEMPLO
import com.danandrum.despensa_al_dia.data.lotesDeEjemplo
import com.danandrum.despensa_al_dia.domain.EstadoLote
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

    @Test
    fun registrarLote_agregaUnLoteNuevoAlFinal() {
        val viewModel = LoteViewModel()
        val vencimiento = HOY_DE_EJEMPLO.plusDays(10)

        viewModel.registrarLote(
            nombre = "Leche",
            codigo = "7702129006132",
            marca = "Colanta",
            cantidadEmpaque = "1100 ml",
            imagenUrl = null,
            fechaVencimiento = vencimiento,
            unidades = 12,
        )

        // Los de ejemplo siguen iguales y hay uno más al final
        assertEquals(lotesDeEjemplo.size + 1, viewModel.lotes.size)
        assertEquals(lotesDeEjemplo, viewModel.lotes.dropLast(1))

        val nuevo = viewModel.lotes.last()
        assertEquals(lotesDeEjemplo.maxOf { it.id } + 1, nuevo.id)
        assertEquals("Leche", nuevo.nombre)
        assertEquals(vencimiento, nuevo.fechaVencimiento)
        assertEquals(HOY_DE_EJEMPLO, nuevo.fechaRegistro)
        assertEquals(12, nuevo.unidades)
        assertEquals(EstadoLote.DISPONIBLE, nuevo.estado)
    }
}
