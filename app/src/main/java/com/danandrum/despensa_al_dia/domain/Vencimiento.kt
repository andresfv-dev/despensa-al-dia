package com.danandrum.despensa_al_dia.domain

import java.time.LocalDate
import java.time.temporal.ChronoUnit

/** Cuánto le falta a un lote para vencerse. El `when` sobre esto obliga a cubrir los 3 casos. */
sealed interface Vencimiento {
    data object Vencido : Vencimiento
    data class Pronto(val dias: Long) : Vencimiento
    data object Ok : Vencimiento
}

/** Con cuántos días de anticipación un lote pasa a "Vence pronto". */
const val DIAS_DE_AVISO = 7L

/**
 * `hoy` llega como parámetro (en vez de usar LocalDate.now() adentro)
 * para poder probar la función y reproducir las fechas del Figma.
 */
fun Lote.vencimiento(hoy: LocalDate, diasAviso: Long = DIAS_DE_AVISO): Vencimiento {
    val dias = ChronoUnit.DAYS.between(hoy, fechaVencimiento)
    return when {
        dias <= 0 -> Vencimiento.Vencido
        dias <= diasAviso -> Vencimiento.Pronto(dias)
        else -> Vencimiento.Ok
    }
}
