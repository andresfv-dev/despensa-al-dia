package com.danandrum.despensa_al_dia

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.danandrum.despensa_al_dia.navigation.DespensaNavHost
import com.danandrum.despensa_al_dia.notificaciones.crearCanalDeAvisos
import com.danandrum.despensa_al_dia.ui.theme.DespensaaldiaTheme
import com.danandrum.despensa_al_dia.notificaciones.programarAvisoDiario


class  MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        crearCanalDeAvisos(this)
        programarAvisoDiario(this)

        // como la app siempre esta en color crema (no cambia a modo oscuro), la barra de estado y la de
        // navegación usan siempre íconos oscuros para que el usuario no se confunda, incluso cuando el celular esté en modo oscuro.
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
        )
        setContent {
            DespensaaldiaTheme {
                // El NavHost decide qué pantalla mostrar; ver navigation/DespensaNavHost.kt
                DespensaNavHost()
            }
        }
    }
}
