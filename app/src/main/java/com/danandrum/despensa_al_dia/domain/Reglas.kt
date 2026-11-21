package com.danandrum.despensa_al_dia.domain
import com.danandrum.despensa_al_dia.domain.EstadoLote.AGOTADO
import com.danandrum.despensa_al_dia.domain.EstadoLote.DEVUELTO
import com.danandrum.despensa_al_dia.domain.EstadoLote.RETIRADO
import java.time.LocalDate

//1) no se puede registrar lotes vencidos: la fecha debe ser después de hoy
//   (un producto que vence hoy ya no se puede vender, decisión del equipo)

const val Mensaje_Fecha_Vencida = "Este producto vence hoy o ya venció. Revisa el empaque."
const val MENSAJE_LOTE_VENCIDO = "Este producto ya venció; no debería venderse."


fun validarFechaVencimiento(fechaVencimiento: LocalDate, hoy: LocalDate): Boolean {

    if (!fechaVencimiento.isAfter(hoy)) {
        return false
    }
    return true
    }

//2) Un lote vencido no debe marcarse como agotado.

fun estadosPermitidos(lote: Lote, hoy: LocalDate): List<EstadoLote> {
    if (lote.vencimiento(hoy) == Vencimiento.Vencido) {
        return listOf(RETIRADO, DEVUELTO)
    }
    return listOf( AGOTADO, RETIRADO, DEVUELTO )
}






