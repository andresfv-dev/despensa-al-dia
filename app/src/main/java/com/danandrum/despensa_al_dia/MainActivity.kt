package com.danandrum.despensa_al_dia

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.danandrum.despensa_al_dia.data.HOY_DE_EJEMPLO
import com.danandrum.despensa_al_dia.data.lotesDeEjemplo
import com.danandrum.despensa_al_dia.ui.porvencer.PorVencerScreen
import com.danandrum.despensa_al_dia.ui.theme.DespensaaldiaTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DespensaaldiaTheme {
                PorVencerScreen(
                    lotes = lotesDeEjemplo,
                    hoy = HOY_DE_EJEMPLO,
                    onLoteClick = { },      // etapa 3: navegar a Detalle del lote
                    onRegistrarClick = { }, // etapa 3: navegar a Buscar producto
                )
            }
        }
    }
}
