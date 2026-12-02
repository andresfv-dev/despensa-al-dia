package com.danandrum.despensa_al_dia

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.danandrum.despensa_al_dia.ui.LoteViewModel
import com.danandrum.despensa_al_dia.ui.porvencer.PorVencerScreen
import com.danandrum.despensa_al_dia.ui.theme.DespensaaldiaTheme

class  MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // como la app siempre esta en color crema (no cambia a modo oscuro), la barra de estado y la de
        // navegación usan siempre íconos oscuros para que el usuario no se confunda, incluso cuando el celular esté en modo oscuro.
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
        )
        setContent {
            DespensaaldiaTheme {
                // viewModel() devuelve el mismo LoteViewModel aunque se gire el celular
                val loteViewModel: LoteViewModel = viewModel()
                PorVencerScreen(
                    lotes = loteViewModel.lotes,
                    hoy = loteViewModel.hoy,
                    onLoteClick = { },      // etapa 3: navegar a Detalle del lote
                    onRegistrarClick = { }, // etapa 3: navegar a Buscar producto
                )
            }
        }
    }
}
