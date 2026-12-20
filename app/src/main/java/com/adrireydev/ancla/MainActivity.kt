package com.adrireydev.ancla

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.adrireydev.ancla.ui.theme.AnclaTheme

/**
 * Punto de entrada de Ancla.
 *
 * Android crea esta Activity al abrir la app y la vuelve a crear al girar el móvil
 * (por eso onCreate se ejecuta otra vez). Su único trabajo es decir qué se dibuja.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // La app usa toda la pantalla, también detrás de las barras del sistema
        enableEdgeToEdge()
        // Indica qué se dibuja en pantalla
        setContent {
            // Aplica los colores y la tipografía de Ancla
            AnclaTheme {
                // Scaffold da la estructura base; innerPadding es el margen
                // para que el contenido no quede bajo las barras del sistema
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    PantallaCaptura(
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}


/**
 * Pantalla principal: caja para apuntar, botón Guardar y lista de tareas.
 *
 * Solo dibuja (es el "monitor"): los datos y la lógica viven en [CapturaViewModel].
 * viewModel() devuelve siempre el mismo ViewModel aunque se gire el móvil,
 * y las tareas vienen de Room, así que no se pierden ni al rotar ni al cerrar la app.
 */
@Composable
fun PantallaCaptura(modifier: Modifier = Modifier, vm: CapturaViewModel = viewModel()) {
    // Se enchufa al StateFlow del ViewModel: cada vez que cambian las tareas en el disco,
    // la pantalla se redibuja. by: permite usar tareas directamente como una lista.
    val tareas by vm.tareas.collectAsState()
    // Apila los elementos uno debajo de otro, con 16 dp de margen
    Column(modifier = modifier.padding(16.dp)) {
        // Campo de texto con borde (OutlinedTextField; TextField sería con fondo relleno)
        OutlinedTextField(
            // Obligatorio: muestra el texto que guarda el ViewModel
            value = vm.texto,
            // Obligatorio: al escribir, avisa al ViewModel del nuevo texto
            onValueChange = { vm.cambiarTexto(it) },
            label = { Text("Descarga tu mente") },
            modifier = Modifier.fillMaxWidth()
        )
        // Botón Guardar: pide al ViewModel que guarde la tarea en Room
        Button(onClick = { vm.guardar() }) {
            Text("Guardar")
        }
        // Lista perezosa: solo dibuja lo que se ve en pantalla
        LazyColumn {
            // Por cada Tarea (objeto, no String), dibuja su campo texto
            items(tareas) { tarea ->
                Text(tarea.texto)
            }
        }
    }

}

/**
 * Vista previa en Android Studio, para ver la pantalla sin ejecutar la app.
 */
@Preview(showBackground = true)
@Composable
fun PantallaCapturaPreview() {
    PantallaCaptura()
}