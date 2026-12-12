package com.danandrum.despensa_al_dia.data.remote

import com.google.gson.annotations.SerializedName

/** La respuesta completa de /api/v2/product/{codigo} */
data class RespuestaProducto(
    val status: Int, // 1 = encontrado, 0 = no existe
    val product: ProductoDto?, // null cuando status = 0
)

/**
 * Lo que nos interesa del producto. Todo es String? porque Open Food Facts lo llenan
 * voluntarios y cualquier campo puede faltar (incluso el nombre).
 * @SerializedName dice qué clave del JSON va en cada propiedad.
 */
data class ProductoDto(
    @SerializedName("product_name")
    val nombre: String?,
    @SerializedName("brands")
    val marca: String?,
    @SerializedName("quantity")
    val cantidad: String?, // ej. "1100 ml"
    @SerializedName("image_front_small_url")
    val imagenUrl: String?,
)
