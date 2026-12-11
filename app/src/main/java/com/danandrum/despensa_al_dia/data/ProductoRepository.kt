package com.danandrum.despensa_al_dia.data

import com.danandrum.despensa_al_dia.data.remote.OpenFoodFactsApi
import com.danandrum.despensa_al_dia.data.remote.ProductoDto
import com.danandrum.despensa_al_dia.domain.Producto
import retrofit2.HttpException
import java.io.IOException

/** Los 3 resultados posibles de una búsqueda. El `when` obliga a manejar todos. */
sealed interface ResultadoBusqueda {
    data class Encontrado(val producto: Producto) : ResultadoBusqueda
    data object NoEncontrado : ResultadoBusqueda
    data object SinConexion : ResultadoBusqueda
}

/**
 * El único que habla con Open Food Facts. Convierte la respuesta (o el error)
 * en un ResultadoBusqueda, así el ViewModel nunca ve excepciones ni DTOs.
 */
class ProductoRepository(private val api: OpenFoodFactsApi) {

    suspend fun buscarPorCodigo(codigo: String): ResultadoBusqueda = try {
        val respuesta = api.buscarProducto(codigo)
        val dto = respuesta.product
        // Sin nombre no sirve para registrar: se trata como no encontrado
        // y el tendero puede registrarlo a mano.
        if (respuesta.status == 1 && dto != null && !dto.nombre.isNullOrBlank()) {
            ResultadoBusqueda.Encontrado(dto.aDominio(codigo))
        } else {
            ResultadoBusqueda.NoEncontrado
        }
    } catch (e: HttpException) {
        // La API responde 404 cuando el código no existe; otro código (500…) es un fallo del servidor
        if (e.code() == 404) ResultadoBusqueda.NoEncontrado else ResultadoBusqueda.SinConexion
    } catch (e: IOException) {
        // Sin internet, modo avión o se acabó el tiempo de espera
        ResultadoBusqueda.SinConexion
    }
}

/** De la API al dominio. Los textos vacíos se vuelven null para no mostrar "Colanta - ". */
private fun ProductoDto.aDominio(codigo: String) = Producto(
    codigo = codigo,
    nombre = nombre.orEmpty().trim(),
    // "brands" a veces trae varias separadas por coma ("Colanta, Alpina"): nos quedamos con la primera
    marca = marca?.substringBefore(",")?.trim()?.ifBlank { null },
    cantidadEmpaque = cantidad?.trim()?.ifBlank { null },
    imagenUrl = imagenUrl?.ifBlank { null },
)
