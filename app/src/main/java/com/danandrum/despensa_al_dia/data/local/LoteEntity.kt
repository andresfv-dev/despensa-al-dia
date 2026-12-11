package com.danandrum.despensa_al_dia.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.danandrum.despensa_al_dia.domain.EstadoLote
import com.danandrum.despensa_al_dia.domain.Lote
import java.time.LocalDate

/** Una fila de la tabla "lotes". */
@Entity(tableName = "lotes")
data class LoteEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0, // 0 es que todavia no tiene id y room le asigna uno nuevo al insertar
    val nombre: String,
    val codigo: String?,           // null en el registro manual (pan de panadería)
    val marca: String?,
    @ColumnInfo(name = "cantidad_empaque")
    val cantidadEmpaque: String?,
    @ColumnInfo(name = "fecha_vencimiento")
    val fechaVencimiento: LocalDate,
    @ColumnInfo(name = "fecha_registro")
    val fechaRegistro: LocalDate,
    val unidades: Int,
    @ColumnInfo(name = "imagen_url")
    val imagenUrl: String?,
    val estado: EstadoLote,
)

/** De la tabla a la pantalla. */
fun LoteEntity.aDominio(): Lote = Lote(
    id = id,
    nombre = nombre,
    codigo = codigo,
    marca = marca,
    cantidadEmpaque = cantidadEmpaque,
    fechaVencimiento = fechaVencimiento,
    fechaRegistro = fechaRegistro,
    unidades = unidades,
    imagenUrl = imagenUrl,
    estado = estado,
)

/** De la pantalla a la tabla. */
fun Lote.aEntity(): LoteEntity = LoteEntity(
    id = id,
    nombre = nombre,
    codigo = codigo,
    marca = marca,
    cantidadEmpaque = cantidadEmpaque,
    fechaVencimiento = fechaVencimiento,
    fechaRegistro = fechaRegistro,
    unidades = unidades,
    imagenUrl = imagenUrl,
    estado = estado,
)
