package com.adrireydev.ancla.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.adrireydev.ancla.CapturaViewModel
import com.adrireydev.ancla.data.Tarea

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
