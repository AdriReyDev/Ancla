package com.adrireydev.ancla

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.adrireydev.ancla.data.Tarea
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
                    PantallaCaptura(
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}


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

//============ DETALLE DE UNA TAREA ============
/**
 * Una tarea completa: su siguiente paso, los botones para añadir o sugerir pasos
 * y su versión mínima.
 *
 * Está en su propia función para dibujar solo la tarea destacada.
 */
@Composable
fun DetalleTarea(tarea: Tarea, vm: CapturaViewModel, modifier: Modifier = Modifier) {
    // remember: evita abrir una consulta nueva en cada redibujado.
    val flujo = remember(tarea.id) { vm.pasosDe(tarea.id) }
    // Un Flow no tiene valor de partida: empieza con la lista vacía.
    val pasos by flujo.collectAsState(initial = emptyList())

    // La tarea y debajo solo su siguiente paso, para no agobiar.
    Column(modifier = modifier) {
        Text(text = tarea.texto, style = MaterialTheme.typography.titleLarge)
        //============ SIGUIENTE PASO ============
        // Primer paso sin hacer (null = no hay pasos o están todos hechos).
        val siguiente = pasos.firstOrNull { !it.hecho }
        if (siguiente != null) {
            Text(
                text = "Paso ${siguiente.orden} de ${pasos.size}: ${siguiente.texto}",
                modifier = Modifier.padding(start = 16.dp)
            )
            Button(onClick = { vm.completarPaso(siguiente) }) {
                Text("Hecho")
            }
        } else if (pasos.isNotEmpty()) {
            Text(
                text = "¡Terminada!",
                modifier = Modifier.padding(start = 16.dp)
            )
        }
        //============ AÑADIR PASOS ============
        // Con 5 pasos ya no se ofrece añadir más.
        if (pasos.size < 5) {
            // Estado propio de esta fila: caja abierta y texto escrito.
            var abierta by rememberSaveable { mutableStateOf(false) }
            var textoPaso by rememberSaveable { mutableStateOf("") }

            if (abierta) {
                OutlinedTextField(
                    value = textoPaso,
                    onValueChange = { textoPaso = it },
                    label = { Text("Siguiente paso") },
                    modifier = Modifier.fillMaxWidth()
                )
                Button(onClick = {
                    vm.guardarPaso(tarea.id, textoPaso, pasos.size)
                    textoPaso = ""
                }) {
                    Text("Guardar paso")
                }
            } else {
                TextButton(onClick = { abierta = true }) {
                    Text("Añadir paso")
                }
            }
            //============ SUGERENCIAS CON GEMINI ============
            // true si las sugerencias son de esta tarea.
            val esEsta = vm.tareaSugerida == tarea.id

            // Se desactiva mientras Gemini responde.
            TextButton(
                onClick = { vm.sugerirPasos(tarea) }, enabled = !vm.cargando
            ) {
                Text(if (esEsta && vm.cargando) "Pensando..." else "Sugerir pasos")
            }

            // Aviso de error o pasos propuestos (aún sin guardar).
            if (esEsta) {
                vm.errorSugerencia?.let { Text(it) }
                // Una caja editable por paso, solo los que caben hasta llegar a 5.
                vm.sugerencias.take(5 - pasos.size).forEachIndexed { i, paso ->
                    OutlinedTextField(
                        value = paso,
                        onValueChange = { vm.cambiarSugerencia(i, it) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                // Los botones solo salen si hay pasos propuestos.
                if (vm.sugerencias.isNotEmpty()) {
                    Button(onClick = { vm.guardarSugerencias(tarea.id, pasos.size) }) {
                        Text("Guardar pasos")
                    }
                    TextButton(onClick = { vm.descartarSugerencias() }) {
                        Text("Descartar")
                    }
                }
            }
        }
        //============ VERSION MINIMA ============
        // Estado de esta fila para escribir la versión mínima.
        var editandoMinima by rememberSaveable { mutableStateOf(false) }
        var textoMinima by rememberSaveable { mutableStateOf("") }

        // Solo se muestra si la tarea tiene una.
        tarea.versionMinima?.let {
            Text(text = "Mínimo: $it", modifier = Modifier.padding(start = 16.dp))
        }

        if (editandoMinima) {
            OutlinedTextField(
                value = textoMinima,
                onValueChange = { textoMinima = it },
                label = { Text("Lo mínimo que vale") },
                modifier = Modifier.fillMaxWidth()
            )
            Button(onClick = {
                vm.guardarVersionMinima(tarea, textoMinima)
                editandoMinima = false
            }) {
                Text("Guardar mínimo")
            }
        } else {
            TextButton(onClick = {
                // La caja empieza con lo que ya había guardado.
                textoMinima = tarea.versionMinima.orEmpty()
                editandoMinima = true
            }) {
                Text("Versión mínima")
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