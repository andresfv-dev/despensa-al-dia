package com.danandrum.despensa_al_dia.ui

import com.danandrum.despensa_al_dia.data.LoteRepository
import com.danandrum.despensa_al_dia.data.local.LoteDao
import com.danandrum.despensa_al_dia.data.local.LoteEntity
import com.danandrum.despensa_al_dia.data.local.aDominio
import com.danandrum.despensa_al_dia.domain.EstadoLote
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import java.time.LocalDate

/**
 * Pruebas del LoteViewModel.
 *
 * No necesitan emulador ni base de datos real: LoteDao es una interface, así que
 * aquí se hace una versión falsa que guarda las filas en memoria. El ViewModel y el
 * repositorio no notan la diferencia.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class LoteViewModelTest {

    private val hoy = LocalDate.of(2026, 11, 13)
    private lateinit var dao: DaoFalso
    private lateinit var viewModel: LoteViewModel

    // viewModelScope usa el hilo principal de Android, que no existe en una prueba:
    // se reemplaza por uno de prueba que ejecuta las corrutinas de inmediato
    @Before
    fun preparar() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        dao = DaoFalso()
        viewModel = LoteViewModel(LoteRepository(dao), hoy)
    }

    @After
    fun limpiar() {
        Dispatchers.resetMain()
    }

    @Test
    fun alCrearse_noTieneLotes() = runTest {
        assertEquals(emptyList<Any>(), viewModel.lotes.first())
    }

    @Test
    fun registrarLote_loGuardaConIdNuevoYFechaDeHoy() = runTest {
        val vencimiento = hoy.plusDays(10)

        viewModel.registrarLote(
            nombre = "Leche",
            codigo = "7702129006132",
            marca = "Colanta",
            cantidadEmpaque = "1100 ml",
            imagenUrl = null,
            fechaVencimiento = vencimiento,
            unidades = 12,
        )

        val nuevo = viewModel.lotes.first { it.isNotEmpty() }.single()
        assertEquals(1L, nuevo.id) // lo asignó la "base de datos", no el ViewModel
        assertEquals("Leche", nuevo.nombre)
        assertEquals(vencimiento, nuevo.fechaVencimiento)
        assertEquals(hoy, nuevo.fechaRegistro)
        assertEquals(12, nuevo.unidades)
        assertEquals(EstadoLote.DISPONIBLE, nuevo.estado)
    }

    @Test
    fun cambiarEstado_soloCambiaElEstado() = runTest {
        registrarPan()

        viewModel.cambiarEstado(id = 1, estado = EstadoLote.AGOTADO)

        val lote = dao.filas.value.single().aDominio()
        assertEquals(EstadoLote.AGOTADO, lote.estado)
        assertEquals("Pan", lote.nombre)
    }

    @Test
    fun editarLote_cambiaFechaYUnidadesYConservaLoDemas() = runTest {
        registrarPan()
        val original = dao.filas.value.single().aDominio()
        val nuevaFecha = hoy.plusDays(20)

        viewModel.editarLote(original, nuevaFecha, unidades = 5)

        val editado = dao.filas.value.single().aDominio()
        assertEquals(nuevaFecha, editado.fechaVencimiento)
        assertEquals(5, editado.unidades)
        assertEquals(original.copy(fechaVencimiento = nuevaFecha, unidades = 5), editado)
    }

    private fun registrarPan() {
        viewModel.registrarLote(
            nombre = "Pan",
            codigo = null,
            marca = null,
            cantidadEmpaque = null,
            imagenUrl = null,
            fechaVencimiento = hoy.plusDays(3),
            unidades = 1,
        )
    }
}

/** LoteDao en memoria: hace lo mismo que Room pero con una lista. */
private class DaoFalso : LoteDao {
    val filas = MutableStateFlow<List<LoteEntity>>(emptyList())

    override fun observarLotes(): Flow<List<LoteEntity>> =
        filas.map { lista -> lista.sortedBy { it.fechaVencimiento } }

    override suspend fun obtenerLotes(): List<LoteEntity> = filas.value

    override fun observarLote(id: Long): Flow<LoteEntity?> =
        filas.map { lista -> lista.find { it.id == id } }

    override suspend fun insertar(lote: LoteEntity): Long {
        val id = (filas.value.maxOfOrNull { it.id } ?: 0) + 1 // como autoGenerate
        filas.update { it + lote.copy(id = id) }
        return id
    }

    override suspend fun editar(lote: LoteEntity) {
        filas.update { lista -> lista.map { if (it.id == lote.id) lote else it } }
    }

    override suspend fun cambiarEstado(id: Long, estado: EstadoLote) {
        filas.update { lista -> lista.map { if (it.id == id) it.copy(estado = estado) else it } }
    }
}
