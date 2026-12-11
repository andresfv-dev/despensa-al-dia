package com.danandrum.despensa_al_dia.ui.buscar

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.danandrum.despensa_al_dia.data.ProductoRepository
import com.danandrum.despensa_al_dia.data.ResultadoBusqueda
import com.danandrum.despensa_al_dia.data.remote.ClienteOpenFoodFacts
import com.danandrum.despensa_al_dia.domain.Producto
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Busca productos en Open Food Facts y le dice a la pantalla en qué estado está.
 * Lo comparten Buscar y Registrar lote: Buscar encuentra el producto y Registrar lo usa.
 */
class BuscarViewModel(private val repository: ProductoRepository) : ViewModel() {

    // Mutable adentro, solo lectura afuera (igual que el private set de antes)
    private val _estado = MutableStateFlow<EstadoBusqueda>(EstadoBusqueda.Inicial)
    val estado: StateFlow<EstadoBusqueda> = _estado.asStateFlow()

    /**
     * Aviso de "ya se encontró, ve a Registrar". No es un estado de la pantalla sino un
     * evento: se usa una vez y se apaga con [yaNavego], para que al volver con ← desde
     * Registrar la app no salte otra vez a Registrar.
     */
    private val _irARegistrar = MutableStateFlow(false)
    val irARegistrar: StateFlow<Boolean> = _irARegistrar.asStateFlow()

    /** El último producto encontrado. Registrar lote lo lee para llenar la tarjeta. */
    var productoEncontrado: Producto? = null
        private set

    // Para "Reintentar conexión": repite la búsqueda sin que el tendero vuelva a escribir
    private var ultimoCodigo: String? = null

    fun buscar(codigo: String) {
        ultimoCodigo = codigo
        _estado.value = EstadoBusqueda.Buscando
        // La llamada a internet es suspend: corre en una corrutina y no congela la pantalla
        viewModelScope.launch {
            when (val resultado = repository.buscarPorCodigo(codigo)) {
                is ResultadoBusqueda.Encontrado -> {
                    productoEncontrado = resultado.producto
                    _estado.value = EstadoBusqueda.Inicial // si vuelve a Buscar, la ve limpia
                    _irARegistrar.value = true
                }
                ResultadoBusqueda.NoEncontrado -> _estado.value = EstadoBusqueda.SinResultados
                ResultadoBusqueda.SinConexion -> _estado.value = EstadoBusqueda.SinConexion
            }
        }
    }

    fun reintentar() {
        ultimoCodigo?.let { buscar(it) }
    }

    fun yaNavego() {
        _irARegistrar.value = false
    }

    /** Al entrar a Buscar desde Por vencer, la pantalla empieza limpia. */
    fun reiniciar() {
        _estado.value = EstadoBusqueda.Inicial
        _irARegistrar.value = false
        ultimoCodigo = null
    }

    companion object {
        // Igual que en LoteViewModel: le dice a Android cómo crear el ViewModel con su repositorio
        val Factory = viewModelFactory {
            initializer { BuscarViewModel(ProductoRepository(ClienteOpenFoodFacts.api)) }
        }
    }
}
