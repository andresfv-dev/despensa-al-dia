package com.danandrum.despensa_al_dia.domain

import java.time.LocalDate

enum class EstadoLote { DISPONIBLE, AGOTADO, RETIRADO, DEVUELTO }

data class Lote(
    val id: Long,
    val nombre: String,
    val codigo: String?,
    val marca: String?,            // nullable: la API a veces no la trae
    val cantidadEmpaque: String?,  // "1100 ml"
    val fechaVencimiento: LocalDate,
    val fechaRegistro: LocalDate,
    val unidades: Int,
    val imagenUrl: String?,
    val estado: EstadoLote = EstadoLote.DISPONIBLE,
)