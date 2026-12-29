package com.adrireydev.ancla

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import com.adrireydev.ancla.ui.PantallaCaptura
import com.adrireydev.ancla.ui.theme.AnclaTheme

//============ ACTIVITY ============
/**
 * Punto de entrada de Ancla.
 *
 * Android crea esta Activity al abrir la app y la vuelve a crear al girar el móvil
 * (por eso onCreate se ejecuta otra vez). Su único trabajo es decir qué se dibuja.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Activa App Check antes de usar Firebase
        configurarAppCheck()
        // Dibuja también detrás de las barras del sistema
        enableEdgeToEdge()
        setContent {
            AnclaTheme {
                // innerPadding: margen para no quedar bajo las barras del sistema
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    // Aquí se llama a la pantalla
                    PantallaCaptura(
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}
