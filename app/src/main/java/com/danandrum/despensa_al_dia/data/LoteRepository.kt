package com.danandrum.despensa_al_dia.data

import com.danandrum.despensa_al_dia.data.local.LoteDao
import com.danandrum.despensa_al_dia.data.local.aDominio
import com.danandrum.despensa_al_dia.data.local.aEntity
import com.danandrum.despensa_al_dia.domain.EstadoLote
import com.danandrum.despensa_al_dia.domain.Lote
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * El único que habla con la base de datos. El ViewModel le pide lotes
 * y nunca ve LoteEntity: aquí se traduce entre la tabla y el dominio.
 * Cuando llegue Retrofit, la búsqueda en Open Food Facts también pasa por aquí
 * (o por un repositorio hermano), y el ViewModel no tiene que cambiar.
 */
class LoteRepository(private val dao: LoteDao) {

    // map sobre el Flow: cada vez que la tabla cambia, llega una lista nueva
    // de LoteEntity y la convertimos a una lista de Lote
    fun observarLotes(): Flow<List<Lote>> =
        dao.observarLotes().map { filas -> filas.map { it.aDominio() } }

    // Para el aviso diario: una foto de la tabla en este momento, ya convertida a Lote
    suspend fun obtenerLotes(): List<Lote> = dao.obtenerLotes().map { it.aDominio() }

    // ?. porque el lote puede no existir (lo borraron, o el id llegó mal)
    fun observarLote(id: Long): Flow<Lote?> =
        dao.observarLote(id).map { it?.aDominio() }

    // id = 0 para que Room le asigne uno nuevo (autoGenerate)
    suspend fun registrar(lote: Lote): Long = dao.insertar(lote.copy(id = 0).aEntity())

    suspend fun actualizar(lote: Lote) = dao.editar(lote.aEntity())

    suspend fun cambiarEstado(id: Long, estado: EstadoLote) = dao.cambiarEstado(id, estado)
}
