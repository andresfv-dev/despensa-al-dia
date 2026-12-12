package com.danandrum.despensa_al_dia.notificaciones

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.PeriodicWorkRequestBuilder
import com.danandrum.despensa_al_dia.MainActivity
import com.danandrum.despensa_al_dia.R
import java.util.concurrent.TimeUnit
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.time.Duration
import java.time.LocalDateTime




private const val CANAL_VENCIMIENTOS = "vencimientos"
private const val ID_AVISO_DIARIO = 1
private const val HORA_DEL_AVISO = 7

fun crearCanalDeAvisos(context: Context){
    val canal = NotificationChannel(
        CANAL_VENCIMIENTOS,
        "Productos por vencer", //el nombre que ve el usuario en ajustes

        NotificationManager.IMPORTANCE_DEFAULT,
    )
    canal.description="Aviso diario de los lotes que vencen pronto."
    val manager = context.getSystemService(NotificationManager::class.java)
    manager.createNotificationChannel(canal)
}
/**Muestra el aviso en la barra del celular con el texto de mensajeDeAlerta.
Si no hay permiso (Android 13+), no hace nada. (la alerta en el sistema cubre el caso)*/
fun mostrarAvisoDeVencimientos(context: Context, mensaje : String){
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && ContextCompat.checkSelfPermission
            (context, Manifest.permission.POST_NOTIFICATIONS)
        != PackageManager.PERMISSION_GRANTED
    ){
        return
}
    //al tocar la noti se abre la App (en por vencer)
    val abrirApp = PendingIntent.getActivity(context, 0, Intent (context, MainActivity::class.java),
        PendingIntent.FLAG_IMMUTABLE,
    )

    val notificacion = NotificationCompat.Builder(context, CANAL_VENCIMIENTOS)
        .setSmallIcon(R.drawable.ic_launcher_foreground)
        .setContentTitle("Revisa tu despensa")
        .setContentText(mensaje)
    // BigTextStyle: si el mensaje es largo, se ve completo al expandir la notificación
        .setStyle(NotificationCompat.BigTextStyle().bigText(mensaje))
        .setContentIntent(abrirApp)
        .setAutoCancel(true) //al tocarla desaparece
        .build()

    NotificationManagerCompat.from(context).notify(ID_AVISO_DIARIO, notificacion)
}

fun programarAvisoDiario(context: Context) {
    val pedido = PeriodicWorkRequestBuilder<AvisoDiarioWorker>(1, TimeUnit.DAYS) //repite este trabajo cada 1 día
        .setInitialDelay(minutosHastaElAviso(), TimeUnit.MINUTES) //pero la primera vez, espera esta cantidad de minutos
        .build()

    WorkManager.getInstance(context).enqueueUniquePeriodicWork(
        "aviso-diario",                  // nombre único de la tarea
        ExistingPeriodicWorkPolicy.KEEP,
        pedido,
    )
}

private fun minutosHastaElAviso(): Long {
    val ahora = LocalDateTime.now()
    var proximoAviso = ahora.toLocalDate().atTime(HORA_DEL_AVISO, 0)
    if (!proximoAviso.isAfter(ahora)) {
        proximoAviso = proximoAviso.plusDays(1)
    }
    return Duration.between(ahora, proximoAviso).toMinutes()
}