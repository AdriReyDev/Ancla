package com.adrireydev.ancla.viewmodel

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.adrireydev.ancla.AnclaApp
import com.adrireydev.ancla.data.RepositorioTareas
import com.adrireydev.ancla.data.SugeridorMinima
import com.adrireydev.ancla.data.Tarea
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

//============ ESTADO DE LA LISTA ============
/** Las tareas ya repartidas: la destacada (null = no hay ninguna) y las demás. */
data class ListaTareas(
    val destacada: Tarea? = null,
    val otras: List<Tarea> = emptyList()
)

//============ VIEWMODEL DE CAPTURA ============
/**
 * Lógica de la pantalla principal: apuntar tareas y decidir cuál se destaca.
 *
 * Recibe sus piezas por el constructor y solo conoce sus contratos, no Room ni Gemini.
 */
class CapturaViewModel(
    private val tareas: RepositorioTareas,
    private val sugeridor: SugeridorMinima
) : ViewModel() {

    //============ ESTADO DE LA PANTALLA ============
    // Texto de la caja. private set: la pantalla lo lee, pero solo se cambia desde aquí.
    var texto by mutableStateOf("")
        private set

    // Id de la tarea que se ha tocado en la lista (null = ninguna todavía).
    private val elegidaId = MutableStateFlow<Long?>(null)

    /** La tarea destacada (la tocada o, si no hay ninguna, la más nueva) y las demás. */
    // combine: se calcula otra vez si cambian las tareas o la elegida.
    val lista: StateFlow<ListaTareas> =
        combine(tareas.tareas, elegidaId) { todas, id ->
            val destacada = todas.find { it.id == id } ?: todas.firstOrNull()
            ListaTareas(destacada, todas.filter { it.id != destacada?.id })
        }.stateIn(
            viewModelScope,
            // Deja de vigilar tras 5 s sin pantalla (cubre el giro).
            SharingStarted.WhileSubscribed(5000), ListaTareas()
        )

    //============ ACCIONES ============
    /** Actualiza el texto de la caja. */
    fun cambiarTexto(nuevo: String) {
        texto = nuevo
    }

    /** Pone una tarea como destacada. */
    fun destacar(tarea: Tarea) {
        elegidaId.value = tarea.id
    }

    /** Guarda la tarea al momento y después pide su versión mínima. */
    fun guardar() {
        if (texto.isBlank()) return
        val nueva = Tarea(texto = texto.trim())
        // La caja se vacía ya: capturar no espera a internet.
        texto = ""
        viewModelScope.launch {
            val id = tareas.guardar(nueva)
            pedirMinima(id, nueva.texto)
        }
    }

    // Si algo falla, la tarea queda guardada sin mínimo.
    private suspend fun pedirMinima(id: Long, texto: String) {
        try {
            val minima = sugeridor.generarMinima(texto)
            if (minima != null) tareas.cambiarVersionMinima(id, minima)
        } catch (e: CancellationException) {
            // No es un error: la pantalla se ha cerrado. Se deja pasar.
            throw e
        } catch (e: Exception) {
            Log.e("Ancla", "Error al pedir la versión mínima", e)
        }
    }

    //============ CREAR EL VIEWMODEL ============
    companion object {
        /** Le dice a Android cómo crearlo: con las piezas del contenedor. */
        val Factory = viewModelFactory {
            initializer {
                val piezas = (this[APPLICATION_KEY] as AnclaApp).contenedor
                CapturaViewModel(piezas.tareas, piezas.sugeridorMinima)
            }
        }
    }
}
