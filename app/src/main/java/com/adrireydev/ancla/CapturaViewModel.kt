package com.adrireydev.ancla

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
/**
 * ViewModel de la pantalla de captura rápida.
 *
 * Guarda lo que el usuario está escribiendo y la lista de tareas apuntadas,
 * y contiene la lógica para guardarlas. Al vivir fuera de la pantalla,
 * los datos sobreviven cuando Android la destruye y la vuelve a crear
 * (por ejemplo, al girar el móvil). Sigue el patrón MVVM: la pantalla
 * solo dibuja y el ViewModel decide qué datos hay.
 */

class CapturaViewModel: ViewModel() {
//    Texto que hay ahora mismo en la caja.
//    Es estado: al cambiar, la pantalla se redibuja
    var texto by mutableStateOf("")
//    Tareas apuntadas, la más reciente primero.
//    Lista de estado: al añadir, se redibuja
    val tareas = mutableStateListOf<String>()
    /** Actualiza el texto de la caja cada vez que el usuario escribe. */
    fun cambiarTexto(nuevo: String){
        texto = nuevo
    }
    /**
     * Guarda el texto actual como tarea nueva, arriba de la lista,
     * y vacía la caja. Si el texto está vacío o solo tiene espacios, no hace nada.
     */
    fun guardar(){
        if (texto.isNotBlank()){
            tareas.add(0,texto.trim())
            texto = ""
        }
    }
}