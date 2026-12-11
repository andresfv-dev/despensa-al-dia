package com.danandrum.despensa_al_dia.domain

import java.time.LocalDate

fun mensajeDeAlerta(lotes: List<Lote>, hoy: LocalDate): String? {

    val disponibles= lotes.filter { it.estado == EstadoLote.DISPONIBLE }
    val vencidos = disponibles.count {it.vencimiento(hoy) == Vencimiento.Vencido }
    val estaSemana = disponibles.count { it.vencimiento(hoy) is Vencimiento.Pronto }

    val textoVencidos =if (vencidos == 1) "1 producto ya venció" else
        "$vencidos productos ya vencieron"
    val textoSemana = if (estaSemana == 1) "1 producto vence esta semana" else
        "$estaSemana productos vencen esta semana"

    return when {
        vencidos > 0 && estaSemana > 0 -> "$textoVencidos y $textoSemana."
        vencidos > 0 -> "$textoVencidos."
        estaSemana > 0 -> "$textoSemana."

        else -> null
    }
}

