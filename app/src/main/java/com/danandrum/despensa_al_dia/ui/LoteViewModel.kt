package com.danandrum.despensa_al_dia.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.danandrum.despensa_al_dia.data.LoteRepository
import com.danandrum.despensa_al_dia.data.local.DespensaDatabase
import com.danandrum.despensa_al_dia.domain.EstadoLote
import com.danandrum.despensa_al_dia.domain.Lote
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

/**
 * Es la única fuente de verdad de los lotes para las pantallas. Sobrevive al girar
 * el celular y la comparten Por vencer, Detalle, Editar y Registro manual.
 *
 * Los lotes vienen de Room a través del repositorio: el ViewModel no guarda una
 * copia propia, solo expone lo que hay en la base de datos.
 *
 * `hoy` llega por el constructor para que las pruebas usen una fecha fija;
 * en la app es la fecha real del celular.
 */
class LoteViewModel(
    private val repository: LoteRepository,
    val hoy: LocalDate = LocalDate.now(),
) : ViewModel() {

    /**
     * Lista "viva" de lotes. Cada vez que Room cambia la tabla, llega una lista nueva
     * y Compose redibuja las pantallas que la están leyendo.
     *
     * stateIn convierte el Flow del repositorio en un StateFlow, que siempre tiene un
     * valor actual (emptyList mientras Room hace la primera lectura).
     * WhileSubscribed(5_000): si nadie mira la lista por 5 s, deja de escuchar a Room;
     * los 5 s evitan reiniciar la consulta al girar el celular.
     */
    val lotes: StateFlow<List<Lote>> = repository.observarLotes().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList(),
    )

    /**
     * Registro manual (y más adelante el producto encontrado con Retrofit).
     * La Regla 1 (fecha posterior a hoy) la valida la pantalla antes de llamar aquí.
     *
     * viewModelScope.launch: guardar en disco es suspend, así que se lanza una corrutina.
     * Si el usuario sale de la app, el ViewModel la cancela solo.
     */
    fun registrarLote(
        nombre: String,
        codigo: String?,
        marca: String?,           // puede venir vacía de la API
        cantidadEmpaque: String?, // ej. "1100 ml"
        imagenUrl: String?,
        fechaVencimiento: LocalDate,
        unidades: Int,            // cuántas unidades llegaron en este lote
    ) {
        val nuevoLote = Lote(
            id = 0, // Room le asigna el id al insertar (autoGenerate)
            nombre = nombre,
            codigo = codigo,
            marca = marca,
            cantidadEmpaque = cantidadEmpaque,
            fechaVencimiento = fechaVencimiento,
            fechaRegistro = hoy, // la fecha de registro la pone la app, no el tendero
            unidades = unidades,
            imagenUrl = imagenUrl,
            // estado no se pasa: Lote ya empieza en DISPONIBLE por defecto
        )
        viewModelScope.launch { repository.registrar(nuevoLote) }
    }

    /** Detalle -> Guardar estado. La Regla 2 ya la aplicó la pantalla (opciones deshabilitadas). */
    fun cambiarEstado(id: Long, estado: EstadoLote) {
        viewModelScope.launch { repository.cambiarEstado(id, estado) }
    }

    /** Editar -> Guardar cambios. Solo cambian fecha y unidades; lo demás se conserva con copy. */
    fun editarLote(lote: Lote, fechaVencimiento: LocalDate, unidades: Int) {
        viewModelScope.launch {
            repository.actualizar(lote.copy(fechaVencimiento = fechaVencimiento, unidades = unidades))
        }
    }

    companion object {
        /**
         * El ViewModel ahora necesita un repositorio, y Android no sabe crearlo solo
         * (viewModel() sin más solo sabe usar constructores vacíos). La Factory le dice cómo:
         * toma la Application -> abre la base de datos -> crea el repositorio -> crea el ViewModel.
         */
        val Factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                val dao = DespensaDatabase.obtener(app).loteDao()
                LoteViewModel(LoteRepository(dao))
            }
        }
    }
}
