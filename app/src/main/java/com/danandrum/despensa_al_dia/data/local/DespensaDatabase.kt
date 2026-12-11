package com.danandrum.despensa_al_dia.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

/**
 * La base de datos: une la tabla (LoteEntity), los traductores (Converters)
 * y las consultas (LoteDao). Crea el archivo "despensa.db" en el celular.
 *
 * version: si más adelante cambia LoteEntity (una columna nueva), se sube a 2.
 * exportSchema = false: no guardamos el historial del esquema en el repo.
 */
@Database(entities = [LoteEntity::class], version = 1, exportSchema = false)
@TypeConverters(Converters::class)
abstract class DespensaDatabase : RoomDatabase() {

    // Room genera el código de esta función a partir de LoteDao
    abstract fun loteDao(): LoteDao

    companion object {
        // @Volatile: si dos hilos preguntan a la vez, ambos ven el mismo valor
        @Volatile
        private var instancia: DespensaDatabase? = null

        /** Siempre la misma base de datos para toda la app */
        fun obtener(context: Context): DespensaDatabase =
            instancia ?: synchronized(this) {
                instancia ?: Room.databaseBuilder(
                    context.applicationContext,
                    DespensaDatabase::class.java,
                    "despensa.db",
                ).build().also { instancia = it }
            }
    }
}
