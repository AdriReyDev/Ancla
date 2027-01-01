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
import com.adrireydev.ancla.data.Paso
import com.adrireydev.ancla.ui.theme.AnclaTheme
import com.adrireydev.ancla.viewmodel.Sugerencias

//============ PASO ACTUAL ============
/**
 * El primer paso sin hacer con su botón Hecho, o "¡Terminada!" si ya no queda ninguno.
 *
 * No conoce el ViewModel: recibe los pasos y avisa del que se ha completado.
 *
 * @param alCompletar se llama al pulsar Hecho, con el paso que se ha terminado.
 */
@Composable
fun SiguientePaso(pasos: List<Paso>, alCompletar: (Paso) -> Unit) {
    Column {
        // Primer paso sin hacer (null = no hay pasos o están todos hechos).
        val siguiente = pasos.firstOrNull { !it.hecho }
        if (siguiente != null) {
            Text(
                text = "Paso ${siguiente.orden} de ${pasos.size}: ${siguiente.texto}",
                modifier = Modifier.padding(start = 16.dp)
            )
            Button(onClick = { alCompletar(siguiente) }) {
                Text("Hecho")
            }
        } else if (pasos.isNotEmpty()) {
            Text(
                text = "¡Terminada!",
                modifier = Modifier.padding(start = 16.dp)
            )
        }
    }
}

//============ AÑADIR UN PASO ============
/**
 * Botón "Añadir paso" que abre una caja para escribirlo.
 *
 * @param alGuardar se llama al pulsar Guardar paso, con el texto escrito.
 */
@Composable
fun AnadirPaso(alGuardar: (String) -> Unit) {
    // Estado solo visual: caja abierta y texto escrito.
    var abierta by rememberSaveable { mutableStateOf(false) }
    var texto by rememberSaveable { mutableStateOf("") }

    Column {
        if (abierta) {
            OutlinedTextField(
                value = texto,
                onValueChange = { texto = it },
                label = { Text("Siguiente paso") },
                modifier = Modifier.fillMaxWidth()
            )
            Button(onClick = { alGuardar(texto); texto = "" }) {
                Text("Guardar paso")
            }
        } else {
            TextButton(onClick = { abierta = true }) {
                Text("Añadir paso")
            }
        }
    }
}

//============ PASOS SUGERIDOS ============
/**
 * Botón "Sugerir pasos" y, cuando llegan, una caja editable por cada paso propuesto.
 *
 * @param sonDeEstaTarea false si las sugerencias se pidieron para otra tarea.
 * @param huecos cuántos pasos caben todavía.
 * @param alCambiar se llama al editar una caja, con su posición y el texto nuevo.
 */
@Composable
fun PasosSugeridos(
    sugerencias: Sugerencias,
    sonDeEstaTarea: Boolean,
    huecos: Int,
    alPedir: () -> Unit,
    alCambiar: (Int, String) -> Unit,
    alGuardar: () -> Unit,
    alDescartar: () -> Unit
) {
    Column {
        // Se desactiva mientras llega la respuesta.
        TextButton(onClick = alPedir, enabled = !sugerencias.cargando) {
            Text(if (sonDeEstaTarea && sugerencias.cargando) "Pensando..." else "Sugerir pasos")
        }
        if (sonDeEstaTarea) {
            // Aviso de error, si lo hay.
            sugerencias.error?.let { Text(it) }
            // Solo los pasos que caben.
            sugerencias.pasos.take(huecos).forEachIndexed { i, paso ->
                OutlinedTextField(
                    value = paso,
                    onValueChange = { alCambiar(i, it) },
                    modifier = Modifier.fillMaxWidth()
                )
            }
            // Los botones solo salen si hay pasos propuestos.
            if (sugerencias.pasos.isNotEmpty()) {
                Button(onClick = alGuardar) { Text("Guardar pasos") }
                TextButton(onClick = alDescartar) { Text("Descartar") }
            }
        }
    }
}

//============ VISTAS PREVIAS ============
// Solo para Android Studio: pasos inventados, sin base de datos.
@Preview(showBackground = true)
@Composable
fun SiguientePasoPreview() {
    AnclaTheme {
        SiguientePaso(
            pasos = listOf(
                Paso(tareaId = 1, texto = "Sacar la olla", orden = 1, hecho = true),
                Paso(tareaId = 1, texto = "Lavar las lentejas", orden = 2)
            ),
            alCompletar = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun TareaTerminadaPreview() {
    AnclaTheme {
        SiguientePaso(
            pasos = listOf(Paso(tareaId = 1, texto = "Sacar la olla", orden = 1, hecho = true)),
            alCompletar = {}
        )
    }
}
