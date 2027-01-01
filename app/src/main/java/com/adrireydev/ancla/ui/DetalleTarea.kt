package com.adrireydev.ancla.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.adrireydev.ancla.data.MAX_PASOS
import com.adrireydev.ancla.data.Tarea
import com.adrireydev.ancla.viewmodel.DetalleTareaViewModel

//============ DETALLE DE UNA TAREA ============
/**
 * Una tarea completa: su siguiente paso, su aviso, los botones para añadir o sugerir pasos
 * y su versión mínima.
 *
 * Solo coloca las piezas y las conecta con el ViewModel. Cada pieza está en su función
 * y no conoce el ViewModel: recibe datos y avisa de lo que se pulsa.
 */
@Composable
fun DetalleTarea(
    tarea: Tarea,
    modifier: Modifier = Modifier,
    vm: DetalleTareaViewModel = viewModel(factory = DetalleTareaViewModel.Factory)
) {
    // remember: evita abrir una consulta nueva en cada redibujado.
    val flujo = remember(tarea.id) { vm.pasosDe(tarea.id) }
    // Un Flow no tiene valor de partida: empieza con la lista vacía.
    val pasos by flujo.collectAsState(initial = emptyList())

    // La tarea y debajo solo su siguiente paso, para no agobiar.
    Column(modifier = modifier) {
        Text(text = tarea.texto, style = MaterialTheme.typography.titleLarge)
        SiguientePaso(pasos = pasos, alCompletar = { vm.completarPaso(it) })
        RecordatorioConPermiso(
            cuando = tarea.recordatorio,
            alRecordarEn = { vm.recordarEn(tarea, it) },
            alRecordarManana = { vm.recordarManana(tarea) },
            alQuitar = { vm.quitarRecordatorio(tarea) }
        )
        // Con el máximo de pasos ya no se ofrece añadir más.
        if (pasos.size < MAX_PASOS) {
            AnadirPaso(alGuardar = { vm.guardarPaso(tarea.id, it, pasos.size) })
            PasosSugeridos(
                sugerencias = vm.sugerencias,
                // true si las sugerencias son de esta tarea.
                sonDeEstaTarea = vm.sugerencias.tareaId == tarea.id,
                huecos = MAX_PASOS - pasos.size,
                alPedir = { vm.sugerirPasos(tarea) },
                alCambiar = { indice, texto -> vm.cambiarSugerencia(indice, texto) },
                alGuardar = { vm.guardarSugerencias(tarea.id, pasos.size) },
                alDescartar = { vm.descartarSugerencias() }
            )
        }
        VersionMinima(
            minima = tarea.versionMinima,
            alGuardar = { vm.guardarVersionMinima(tarea, it) }
        )
    }
}
