package com.danandrum.despensa_al_dia.data.local

import androidx.room.TypeConverter
import java.time.LocalDate

/** Traduce los tipos que SQLite no conoce */
class Converters {
    //Ej: LocalDate -> 2026-11-15
    @TypeConverter
    fun fechaATexto(fecha: LocalDate): String = fecha.toString()

    //Ej: 2026-11-15 -> LocalDate
    @TypeConverter
    fun textoAFecha(texto: String): LocalDate = LocalDate.parse(texto)
}