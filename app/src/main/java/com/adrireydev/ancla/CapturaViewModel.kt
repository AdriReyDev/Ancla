package com.adrireydev.ancla

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.adrireydev.ancla.data.AnclaDatabase
import com.adrireydev.ancla.data.Tarea
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * ViewModel de la pantalla de captura rápida (la "torre" del ordenador).
 *
 * Guarda lo que el usuario está escribiendo (en RAM) y lee y guarda las tareas
 * en Room (el disco duro), así sobreviven al girar el móvil y también al cerrar la app.
 * Sigue el patrón MVVM: la pantalla solo dibuja y el ViewModel decide qué datos hay.
 *
 * @param application la app entera, creada por Android al arrancar. Es un Context
 * que no se destruye al girar la pantalla; Room lo necesita para saber dónde crear ancla.db.
 */
// AndroidViewModel: un ViewModel que recibe la Application al nacer.
// viewModel() se la pasa sola desde la pantalla.
class CapturaViewModel(application: Application): AndroidViewModel(application) {

    // Abre (o crea la primera vez) la base de datos y se queda con su DAO,
    // el "explorador" para insertar y leer tareas. private: solo lo usa este ViewModel.
    private val dao = AnclaDatabase.obtener(application).tareaDao()

    // Texto que hay ahora mismo en la caja. Vive en RAM, no en el disco.
    // Es estado: al cambiar, la pantalla se redibuja.
    var texto by mutableStateOf("")

    // Tareas guardadas en el disco, la más reciente primero.
    // observarTodas() es un Flow: un monitor en directo de la tabla.
    // stateIn lo convierte en StateFlow, que siempre tiene un valor actual:
    //  - viewModelScope: vigila mientras viva el ViewModel.
    //  - WhileSubscribed(5000): si nadie mira la pantalla 5 s, deja de vigilar (cubre el giro).
    //  - emptyList(): valor inicial mientras llegan los datos del disco.
    val tareas: StateFlow<List<Tarea>> =
        dao.observarTodas()
            .stateIn(viewModelScope,
                SharingStarted.WhileSubscribed(5000), emptyList())

    /** Actualiza el texto de la caja cada vez que el usuario escribe. */
    fun cambiarTexto(nuevo: String){
        texto = nuevo
    }

    /**
     * Guarda el texto actual como tarea nueva en la base de datos y vacía la caja.
     * Si el texto está vacío o solo tiene espacios, no hace nada.
     * No hace falta añadirla a [tareas] a mano: el Flow avisa solo y la lista se actualiza.
     */
    fun guardar(){
        if (texto.isNotBlank()){
            // Crea la tarea; id y creadaEn los pone solos (valores por defecto).
            val nueva = Tarea(texto = texto.trim())
            // launch: guarda en segundo plano sin congelar la pantalla
            // (insertar es suspend, solo se puede llamar desde una corrutina).
            viewModelScope.launch { dao.insertar(nueva) }
            texto = ""
        }
    }
}