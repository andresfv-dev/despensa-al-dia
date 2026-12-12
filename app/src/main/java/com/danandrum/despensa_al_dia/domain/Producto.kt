package com.danandrum.despensa_al_dia.domain

/**
 * Un producto encontrado en Open Food Facts. Todavía no es un lote:
 * le faltan la fecha de vencimiento y las unidades, que pone el tendero en Registrar.
 */
data class Producto(
    val codigo: String,
    val nombre: String,
    val marca: String?,
    val cantidadEmpaque: String?, // "1100 ml"
    val imagenUrl: String?,
)
