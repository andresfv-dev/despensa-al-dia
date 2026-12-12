package com.danandrum.despensa_al_dia.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.danandrum.despensa_al_dia.domain.EstadoLote
import kotlinx.coroutines.flow.Flow

@Dao
interface LoteDao {

    // Por vencer: todos, el que vence primero arriba
    @Query("SELECT * FROM lotes ORDER BY fecha_vencimiento ASC")
    fun observarLotes(): Flow<List<LoteEntity>>

    // Aviso diario: el Worker lee la lista una sola vez (no necesita escuchar cambios)
    @Query("SELECT * FROM lotes")
    suspend fun obtenerLotes(): List<LoteEntity>

    // Detalle / Editar: uno solo (null si no existe)
    @Query("SELECT * FROM lotes WHERE id = :id")
    fun observarLote(id: Long): Flow<LoteEntity?>

    // Registro manual: devuelve el id que Room le asignó
    @Insert
    suspend fun insertar(lote: LoteEntity): Long

    // Editar: reemplaza todos los campos del lote buscandolo por id
    @Update
    suspend fun editar(lote: LoteEntity)

    // cambia solo el estado sin tocar las demás columnas
    @Query("UPDATE lotes SET estado = :estado WHERE id = :id")
    suspend fun cambiarEstado(id: Long, estado: EstadoLote)
}