package com.danandrum.despensa_al_dia.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

/**
 * Pruebas de las reglas de negocio (Reglas.kt).
 *
 * Todas usan el mismo "hoy" que el Figma: 13 de noviembre de 2026.
 * Cada prueba revisa un solo caso: ayer, hoy o mañana.
 */
class ReglasTest {

    private val hoy = LocalDate.of(2026, 11, 13)
    private val ayer = hoy.minusDays(1)
    private val manana = hoy.plusDays(1)

    /** Crea un lote de prueba. Solo importa la fecha de vencimiento; lo demás es relleno. */
    private fun loteQueVence(fecha: LocalDate) = Lote(
        id = 1,
        nombre = "Leche",
        codigo = "7702129006132",
        marca = "Colanta",
        cantidadEmpaque = "1100 ml",
        fechaVencimiento = fecha,
        fechaRegistro = hoy,
        unidades = 12,
        imagenUrl = null,
    )

    // ─── Definición de "vencido" (Vencimiento.kt) ─────────────────────

    @Test
    fun vencimiento_loteQueVenceHoy_yaEstaVencido() {
        assertEquals(Vencimiento.Vencido, loteQueVence(hoy).vencimiento(hoy))
    }

    @Test
    fun vencimiento_loteQueVenceManana_venceEnUnDia() {
        assertEquals(Vencimiento.Pronto(1), loteQueVence(manana).vencimiento(hoy))
    }

    // ─── Regla 1: no se registra un lote que vence hoy o antes ────────

    @Test
    fun regla1_fechaDeAyer_noEsValida() {
        assertFalse(validarFechaVencimiento(ayer, hoy))
    }

    @Test
    fun regla1_fechaDeHoy_noEsValida() {
        // El mismo día de vencimiento ya no se puede vender (decisión del equipo).
        assertFalse(validarFechaVencimiento(hoy, hoy))
    }

    @Test
    fun regla1_fechaDeManana_siEsValida() {
        assertTrue(validarFechaVencimiento(manana, hoy))
    }

    // ─── Regla 2: un lote vencido no se puede marcar como Agotado ─────

    @Test
    fun regla2_loteVencido_soloRetiradoODevuelto() {
        val estados = estadosPermitidos(loteQueVence(ayer), hoy)
        assertEquals(listOf(EstadoLote.RETIRADO, EstadoLote.DEVUELTO), estados)
    }

    @Test
    fun regla2_loteQueVenceHoy_soloRetiradoODevuelto() {
        val estados = estadosPermitidos(loteQueVence(hoy), hoy)
        assertEquals(listOf(EstadoLote.RETIRADO, EstadoLote.DEVUELTO), estados)
    }

    @Test
    fun regla2_loteVigente_puedeMarcarseAgotado() {
        val estados = estadosPermitidos(loteQueVence(manana), hoy)
        assertEquals(listOf(EstadoLote.AGOTADO, EstadoLote.RETIRADO, EstadoLote.DEVUELTO), estados)
    }
}
