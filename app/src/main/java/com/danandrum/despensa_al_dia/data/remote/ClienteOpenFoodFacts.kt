package com.danandrum.despensa_al_dia.data.remote

import android.content.Context
import coil.ImageLoader
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/**
 * Arma Retrofit una sola vez para toda la app (como DespensaDatabase con Room).
 * `by lazy`: se crea la primera vez que alguien usa `api`, no al abrir la app.
 */
object ClienteOpenFoodFacts {

    private const val URL_BASE = "https://world.openfoodfacts.org/"

    // Open Food Facts pide que cada app se identifique con un nombre (sin datos personales)
    private const val AGENTE = "DespensaAlDia/1.0 (Android)"

    // OkHttp es quien hace la conexión de verdad; Retrofit va encima.
    // El interceptor le agrega el User-Agent a todas las peticiones.
    // Los timeouts evitan que "Buscando…" se quede para siempre con mala señal.
    private val cliente = OkHttpClient.Builder()
        .addInterceptor { cadena ->
            val peticion = cadena.request().newBuilder()
                .header("User-Agent", AGENTE)
                .build()
            cadena.proceed(peticion)
        }
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .build()

    val api: OpenFoodFactsApi by lazy {
        Retrofit.Builder()
            .baseUrl(URL_BASE)
            .client(cliente)
            .addConverterFactory(GsonConverterFactory.create()) // JSON -> RespuestaProducto
            .build()
            .create(OpenFoodFactsApi::class.java) // Retrofit escribe el código de la interface
    }

    // Coil descarga las fotos con el mismo cliente (mismo User-Agent), pero espera hasta 30 s:
    // el servidor de imágenes de Open Food Facts a veces tarda más de 10.
    private var fotos: ImageLoader? = null

    fun cargadorDeFotos(context: Context): ImageLoader = synchronized(this) {
        fotos ?: ImageLoader.Builder(context.applicationContext)
            .okHttpClient(
                cliente.newBuilder()
                    .connectTimeout(30, TimeUnit.SECONDS)
                    .readTimeout(30, TimeUnit.SECONDS)
                    .build(),
            )
            .build()
            .also { fotos = it }
    }
}
