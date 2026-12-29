package com.adrireydev.ancla.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.adrireydev.ancla.CapturaViewModel

//============ PANTALLA PRINCIPAL ============
/**
 * Pantalla principal: caja para apuntar, botón Guardar, una tarea destacada
 * y las demás en una lista de títulos.
 *
 * Solo dibuja (es el "monitor"): los datos y la lógica viven en [CapturaViewModel].
 * viewModel() devuelve siempre el mismo ViewModel aunque se gire el móvil,
 * y las tareas vienen de Room, así que no se pierden ni al rotar ni al cerrar la app.
 */
@Composable
fun PantallaCaptura(modifier: Modifier = Modifier, vm: CapturaViewModel = viewModel()) {
    // Observa el StateFlow: si cambian las tareas, la pantalla se redibuja.
    val tareas by vm.tareas.collectAsState()
    Column(modifier = modifier.padding(16.dp)) {
        //============ CAPTURA RAPIDA ============
        OutlinedTextField(
            value = vm.texto,
            onValueChange = { vm.cambiarTexto(it) },
            label = { Text("Descarga tu mente") },
            modifier = Modifier.fillMaxWidth()
        )
        Button(onClick = { vm.guardar() }) {
            Text("Guardar")
        }
        //============ TAREA DESTACADA ============
        // El ViewModel decide cuál es; la pantalla solo la dibuja.
        val destacada = vm.destacada(tareas)

        // Al cambiar la destacada, la lista vuelve arriba para que se vea.
        val estadoLista = rememberLazyListState()
        LaunchedEffect(destacada?.id) { estadoLista.scrollToItem(0) }

        // Lista perezosa: solo dibuja lo que se ve
        LazyColumn(state = estadoLista) {
            if (destacada != null) {
                // key: cada tarea guarda su propio estado (cajas abiertas y texto escrito).
                item(key = "destacada-${destacada.id}") {
                    Card(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                        // Llama y pinta
                        DetalleTarea(destacada, vm, Modifier.padding(16.dp))
                    }
                }
            }
            //============ LISTA DE TITULOS ============
            // Las demás, solo con el título. Al tocar una, pasa a ser la destacada.
            items(tareas.filter { it.id != destacada?.id }, key = { it.id }) { tarea ->
                Text(
                    text = tarea.texto,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { vm.destacar(tarea) }
                        .padding(16.dp)
                )
            }
        }
    }
}

//============ VISTA PREVIA ============
// Vista previa de Android Studio. Pendiente: ahora falla porque crea el ViewModel.
@Preview(showBackground = true)
@Composable
fun PantallaCapturaPreview() {
    PantallaCaptura()
}
