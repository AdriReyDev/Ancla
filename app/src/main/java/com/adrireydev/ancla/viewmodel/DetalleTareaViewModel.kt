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
import com.adrireydev.ancla.avisos.Recordatorios
import com.adrireydev.ancla.data.MAX_PASOS
import com.adrireydev.ancla.data.Paso
import com.adrireydev.ancla.data.RepositorioPasos
import com.adrireydev.ancla.data.RepositorioTareas
import com.adrireydev.ancla.data.SugeridorPasos
import com.adrireydev.ancla.data.Tarea
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

//============ ESTADO DE LAS SUGERENCIAS ============
/**
 * Los pasos propuestos, aún sin guardar.
 *
 * @property tareaId tarea para la que se han pedido (null = ninguna).
 * @property cargando true mientras se espera la respuesta.
 * @property error aviso para la pantalla si algo falla (null = sin error).
 */
data class Sugerencias(
    val tareaId: Long? = null,
    val pasos: List<String> = emptyList(),
    val cargando: Boolean = false,
    val error: String? = null
)

//============ VIEWMODEL DEL DETALLE ============
/**
 * Lógica del detalle de una tarea: sus pasos, sus sugerencias, su versión mínima y su aviso.
 *
 * Recibe sus piezas por el constructor y solo conoce sus contratos, no Room ni Gemini.
 */
class DetalleTareaViewModel(
    private val tareas: RepositorioTareas,
    private val pasos: RepositorioPasos,
    private val sugeridor: SugeridorPasos,
    private val recordatorios: Recordatorios
) : ViewModel() {

    //============ PASOS ============
    /** Pasos de una tarea, en orden. */
    fun pasosDe(tareaId: Long): Flow<List<Paso>> = pasos.deTarea(tareaId)

    /** Añade un paso a una tarea. Ignora el texto en blanco y no pasa del máximo. */
    fun guardarPaso(tareaId: Long, texto: String, cuantosHay: Int) {
        if (texto.isBlank() || cuantosHay >= MAX_PASOS) return
        viewModelScope.launch {
            pasos.guardar(Paso(tareaId = tareaId, texto = texto.trim(), orden = cuantosHay + 1))
        }
    }

    /** Marca un paso como hecho. La pantalla pasa sola al siguiente, porque observa los pasos. */
    fun completarPaso(paso: Paso) {
        viewModelScope.launch { pasos.completar(paso) }
    }

    //============ SUGERENCIAS ============
    // private set: la pantalla las lee, pero solo se cambian desde aquí.
    var sugerencias by mutableStateOf(Sugerencias())
        private set

    /** Pide pasos para una tarea. No los guarda: solo los propone en pantalla. */
    fun sugerirPasos(tarea: Tarea) {
        // Evita pedir dos veces a la vez.
        if (sugerencias.cargando) return
        sugerencias = Sugerencias(tareaId = tarea.id, cargando = true)
        viewModelScope.launch {
            sugerencias = try {
                val propuestos = sugeridor.generar(tarea.texto)
                Sugerencias(
                    tareaId = tarea.id,
                    pasos = propuestos,
                    error = if (propuestos.isEmpty()) "No han llegado pasos. Prueba otra vez." else null
                )
            } catch (e: CancellationException) {
                // No es un error: la pantalla se ha cerrado. Se deja pasar.
                throw e
            } catch (e: Exception) {
                Log.e("Ancla", "Error al pedir pasos", e)
                Sugerencias(
                    tareaId = tarea.id,
                    error = "No se han podido pedir pasos. Puedes escribirlos tú."
                )
            }
        }
    }

    /** Cambia el texto de un paso propuesto mientras se edita en su caja. */
    fun cambiarSugerencia(indice: Int, nuevo: String) {
        // Crea una copia con la lista cambiada: así Compose nota el cambio y redibuja.
        sugerencias = sugerencias.copy(
            pasos = sugerencias.pasos.mapIndexed { i, paso -> if (i == indice) nuevo else paso }
        )
    }

    /** Borra los pasos propuestos sin guardarlos. */
    fun descartarSugerencias() {
        sugerencias = Sugerencias()
    }

    /** Guarda los pasos propuestos, a continuación de los que ya hay y sin pasar del máximo. */
    fun guardarSugerencias(tareaId: Long, cuantosHay: Int) {
        // Solo los que caben, sin los que se hayan dejado en blanco.
        val validas = sugerencias.pasos.take(MAX_PASOS - cuantosHay).filter { it.isNotBlank() }
        viewModelScope.launch {
            validas.forEachIndexed { i, paso ->
                pasos.guardar(
                    Paso(tareaId = tareaId, texto = paso.trim(), orden = cuantosHay + i + 1)
                )
            }
        }
        descartarSugerencias()
    }

    //============ VERSION MINIMA ============
    /** Guarda la versión mínima de una tarea. Si se deja en blanco, la quita. */
    fun guardarVersionMinima(tarea: Tarea, texto: String) {
        viewModelScope.launch {
            tareas.cambiarVersionMinima(tarea.id, texto.trim().ifBlank { null })
        }
    }

    //============ RECORDATORIO ============
    /** Pone el aviso dentro de unos minutos. */
    fun recordarEn(tarea: Tarea, minutos: Int) {
        viewModelScope.launch { recordatorios.enMinutos(tarea, minutos) }
    }

    /** Pone el aviso mañana a las 9:00. */
    fun recordarManana(tarea: Tarea) {
        viewModelScope.launch { recordatorios.manana(tarea) }
    }

    /** Quita el aviso de una tarea. */
    fun quitarRecordatorio(tarea: Tarea) {
        viewModelScope.launch { recordatorios.quitar(tarea) }
    }

    //============ CREAR EL VIEWMODEL ============
    companion object {
        /** Le dice a Android cómo crearlo: con las piezas del contenedor. */
        val Factory = viewModelFactory {
            initializer {
                val piezas = (this[APPLICATION_KEY] as AnclaApp).contenedor
                DetalleTareaViewModel(
                    piezas.tareas,
                    piezas.pasos,
                    piezas.sugeridorPasos,
                    piezas.recordatorios
                )
            }
        }
    }
}
