package com.danandrum.despensa_al_dia.notificaciones

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.danandrum.despensa_al_dia.data.LoteRepository
import com.danandrum.despensa_al_dia.data.local.DespensaDatabase
import com.danandrum.despensa_al_dia.domain.mensajeDeAlerta
import java.time.LocalDate

class AvisoDiarioWorker(
    context: Context,
    params: WorkerParameters,
): CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {

        val dao = DespensaDatabase.obtener(applicationContext).loteDao()
        val lotes = LoteRepository(dao).obtenerLotes()


        val mensaje = mensajeDeAlerta(lotes, LocalDate.now())
        if (mensaje != null){
            mostrarAvisoDeVencimientos(applicationContext, mensaje)
        }
        return Result.success()
    }

}