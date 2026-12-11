package com.danandrum.despensa_al_dia.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate

/** Pruebas del texto de la alerta (Alerta.kt). Mismo "hoy" que el Figma. */
class AlertaTest {

    private val hoy = LocalDate.of(2026, 11, 13)

    private fun lote(vence: LocalDate, estado: EstadoLote = EstadoLote.DISPONIBLE) = Lote(
        id = 1, nombre = "Leche", codigo = null, marca = null, cantidadEmpaque = null,
        fechaVencimiento = vence, fechaRegistro = hoy, unidades = 1, imagenUrl = null,
        estado = estado,
    )

    @Test
    fun sinLotes_noHayAlerta() {
        assertNull(mensajeDeAlerta(emptyList(), hoy))
    }

    @Test
    fun loteQueVenceEnUnMes_noHayAlerta() {
        assertNull(mensajeDeAlerta(listOf(lote(hoy.plusDays(30))), hoy))
    }

    @Test
    fun dosLotesEstaSemana_usaPlural() {
        val lotes = listOf(lote(hoy.plusDays(2)), lote(hoy.plusDays(3)))
        assertEquals("2 productos vencen esta semana.", mensajeDeAlerta(lotes, hoy))
    }

    @Test
    fun dosLotesVencidos_usaPlural() {
        val lotes = listOf(lote(hoy.minusDays(1)), lote(hoy))
        assertEquals("2 productos ya vencieron.", mensajeDeAlerta(lotes, hoy))
    }

    @Test
    fun vencidoYEstaSemana_juntaLosDos() {
        val lotes = listOf(lote(hoy.minusDays(1)), lote(hoy.plusDays(2)))
        assertEquals("1 producto ya venció y 1 producto vence esta semana.", mensajeDeAlerta(lotes, hoy))
    }

    @Test
    fun loteRetirado_noCuenta() {
        val lotes = listOf(lote(hoy.minusDays(1), estado = EstadoLote.RETIRADO))
        assertNull(mensajeDeAlerta(lotes, hoy))
    }
}
