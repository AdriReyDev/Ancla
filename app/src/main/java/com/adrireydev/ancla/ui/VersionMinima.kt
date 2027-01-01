package com.adrireydev.ancla.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.adrireydev.ancla.ui.theme.AnclaTheme

//============ VERSION MINIMA ============
/**
 * Muestra la versión mínima de una tarea y deja escribirla o corregirla.
 *
 * @param minima lo que hay guardado (null = nada).
 * @param alGuardar se llama al pulsar Guardar mínimo, con el texto escrito.
 */
@Composable
fun VersionMinima(minima: String?, alGuardar: (String) -> Unit) {
    // Estado solo visual: caja abierta y texto escrito.
    var editando by rememberSaveable { mutableStateOf(false) }
    var texto by rememberSaveable { mutableStateOf("") }

    Column {
        // Solo se muestra si la tarea tiene una.
        minima?.let {
            Text(text = "Mínimo: $it", modifier = Modifier.padding(start = 16.dp))
        }
        if (editando) {
            OutlinedTextField(
                value = texto,
                onValueChange = { texto = it },
                label = { Text("Lo mínimo que vale") },
                modifier = Modifier.fillMaxWidth()
            )
            Button(onClick = { alGuardar(texto); editando = false }) {
                Text("Guardar mínimo")
            }
        } else {
            TextButton(onClick = {
                // La caja empieza con lo que ya había guardado.
                texto = minima.orEmpty()
                editando = true
            }) {
                Text("Versión mínima")
            }
        }
    }
}

//============ VISTA PREVIA ============
// Solo para Android Studio: datos de ejemplo.
@Preview(showBackground = true)
@Composable
fun VersionMinimaPreview() {
    AnclaTheme {
        VersionMinima(minima = "Lavar solo los platos visibles", alGuardar = {})
    }
}
