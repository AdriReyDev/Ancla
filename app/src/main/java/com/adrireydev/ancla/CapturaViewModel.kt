package com.adrireydev.ancla

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.adrireydev.ancla.data.AnclaDatabase
import com.adrireydev.ancla.data.Paso
import com.adrireydev.ancla.data.Tarea
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * ViewModel de la pantalla de captura (la "torre"): la pantalla dibuja y él gestiona los datos.
 *
 * @param application Context de toda la app; Room lo necesita para crear ancla.db.
 */
class CapturaViewModel(application: Application) : AndroidViewModel(application) {

    // DAOs: los "exploradores" de las tablas de tareas y pasos.
    private val dao = AnclaDatabase.obtener(application).tareaDao()
    private val pasoDao = AnclaDatabase.obtener(application).pasoDao()

    // Texto de la caja (en RAM). Al cambiar, la pantalla se redibuja.
    var texto by mutableStateOf("")

    // Tareas del disco en directo. Deja de vigilar tras 5 s sin pantalla (cubre el giro).
    val tareas: StateFlow<List<Tarea>> =
        dao.observarTodas()
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(5000), emptyList()
            )

    /** Pasos de una tarea, en orden. */
    fun pasosDe(tareaId: Long): Flow<List<Paso>> =
        pasoDao.observarDeTarea(tareaId)

    /** Actualiza el texto de la caja. */
    fun cambiarTexto(nuevo: String) {
        texto = nuevo
    }

    /** Guarda el texto como tarea nueva y vacía la caja. Ignora el texto en blanco. */
    fun guardar() {
        if (texto.isNotBlank()) {
            val nueva = Tarea(texto = texto.trim())
            // insertar es suspend: se lanza en una corrutina para no congelar la pantalla.
            viewModelScope.launch { dao.insertar(nueva) }
            texto = ""
        }
    }

    /** Añade un paso a una tarea. Máximo 5; ignora el texto en blanco. */
    fun guardarPaso(tareaId: Long, texto: String, cuantosHay: Int){
        if (texto.isNotBlank() && cuantosHay < 5){
            val nuevo = Paso(tareaId = tareaId, texto = texto.trim(), orden = cuantosHay + 1)
            viewModelScope.launch { pasoDao.insertar(nuevo) }
        }
    }
}
