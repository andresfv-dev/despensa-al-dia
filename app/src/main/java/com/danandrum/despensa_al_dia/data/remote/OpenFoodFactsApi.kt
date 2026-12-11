package com.danandrum.despensa_al_dia.data.remote

import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface OpenFoodFactsApi {
    @GET("api/v2/product/{codigo}")
    suspend fun buscarProducto(
        @Path("codigo") codigo: String,
        @Query("fields") campos: String = "product_name,brands,quantity,image_front_small_url",
    ): RespuestaProducto
}