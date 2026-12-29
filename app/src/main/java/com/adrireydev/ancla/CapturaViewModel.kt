package com.adrireydev.ancla

import android.app.Application
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.adrireydev.ancla.avisos.ProgramadorAvisos
import com.adrireydev.ancla.data.AnclaDatabase
import com.adrireydev.ancla.data.GeneradorPasos
import com.adrireydev.ancla.data.Paso
import com.adrireydev.ancla.data.Tarea
import java.time.LocalDate
import java.time.ZoneId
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

    //============ BASE DE DATOS ============
    // DAOs: los "exploradores" de las tablas de tareas y pasos.
    private val dao = AnclaDatabase.obtener(application).tareaDao()
    private val pasoDao = AnclaDatabase.obtener(application).pasoDao()

    // Pone y quita las alarmas de Android.
    private val avisos = ProgramadorAvisos(application)

    //============ ESTADO DE LA PANTALLA ============
    // Texto de la caja (en RAM). Al cambiar, la pantalla se redibuja.
    var texto by mutableStateOf("")

    // Id de la tarea que se ha tocado en la lista (null = ninguna todavía).
    var elegidaId by mutableStateOf<Long?>(null)

    // Id de la tarea para la que se piden pasos (null = ninguna).
    var tareaSugerida by mutableStateOf<Long?>(null)
    // Pasos propuestos por Gemini, aún sin guardar.
    var sugerencias by mutableStateOf<List<String>>(emptyList())
    // true mientras se espera la respuesta.
    var cargando by mutableStateOf(false)
    // Aviso para la pantalla si algo falla (null = sin error).
    var errorSugerencia by mutableStateOf<String?>(null)

    //============ LECTURA ============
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

    // Habla con Gemini para proponer los pasos.
    private val generador = GeneradorPasos()

    //============ TAREAS ============
    /** Actualiza el texto de la caja. */
    fun cambiarTexto(nuevo: String) {
        texto = nuevo
    }

    /** Guarda la tarea al momento y después pide a Gemini su versión mínima. */
    fun guardar() {
        if (texto.isNotBlank()) {
            val nueva = Tarea(texto = texto.trim())
            // La caja se vacía ya: capturar no espera a internet.
            texto = ""
            viewModelScope.launch {
                val id = dao.insertar(nueva)
                try {
                    val minima = generador.generarMinima(nueva.texto)
                    if (minima != null) {
                        dao.cambiarVersionMinima(id, minima)
                    }
                } catch (e: Exception) {
                    // Sin internet o con error, la tarea queda guardada sin mínimo.
                    Log.e("Ancla", "Error al pedir la versión mínima", e)
                }
            }
        }
    }

    //============ TAREA DESTACADA ============
    /** Decide qué tarea va arriba: la tocada o, si no hay ninguna, la más nueva. */
    fun destacada(tareas: List<Tarea>): Tarea? =
        tareas.find { it.id == elegidaId } ?: tareas.firstOrNull()

    /** Pone una tarea como destacada. */
    fun destacar(tarea: Tarea) {
        elegidaId = tarea.id
    }

    //============ PASOS ============
    /** Añade un paso a una tarea. Máximo 5; ignora el texto en blanco. */
    fun guardarPaso(tareaId: Long, texto: String, cuantosHay: Int){
        if (texto.isNotBlank() && cuantosHay < 5){
            val nuevo = Paso(tareaId = tareaId, texto = texto.trim(), orden = cuantosHay + 1)
            viewModelScope.launch { pasoDao.insertar(nuevo) }
        }
    }

    //============ SUGERENCIAS CON GEMINI ============
    /** Pide a Gemini pasos para una tarea. No los guarda: solo los propone en pantalla. */
    fun sugerirPasos(tarea: Tarea) {
        // Evita pedir dos veces a la vez.
        if (cargando) return
        tareaSugerida = tarea.id
        sugerencias = emptyList()
        errorSugerencia = null
        cargando = true
        viewModelScope.launch {
            try {
                sugerencias = generador.generar(tarea.texto)
                if (sugerencias.isEmpty()) {
                    errorSugerencia = "No han llegado pasos. Prueba otra vez."
                }
            } catch (e: Exception) {
                Log.e("Ancla", "Error al pedir pasos", e)
                errorSugerencia = "No se han podido pedir pasos. Puedes escribirlos tú."
            } finally {
                // Se ejecuta siempre, haya ido bien o mal.
                cargando = false
            }
        }
    }

    /** Cambia el texto de un paso propuesto mientras se edita en su caja. */
    fun cambiarSugerencia(indice: Int, nuevo: String) {
        // Crea una lista nueva: así Compose nota el cambio y redibuja.
        sugerencias = sugerencias.mapIndexed { i, paso ->
            if (i == indice) nuevo else paso
        }
    }

    /** Borra los pasos propuestos sin guardarlos. */
    fun descartarSugerencias() {
        sugerencias = emptyList()
        tareaSugerida = null
    }

    /** Guarda en Room los pasos propuestos, a continuación de los que ya hay. Máximo 5 en total. */
    fun guardarSugerencias(tareaId: Long, cuantosHay: Int) {
        // Solo los que caben, sin los que se hayan dejado en blanco.
        val validas = sugerencias.take(5 - cuantosHay).filter { it.isNotBlank() }
        viewModelScope.launch {
            validas.forEachIndexed { i, paso ->
                pasoDao.insertar(
                    Paso(tareaId = tareaId, texto = paso.trim(), orden = cuantosHay + i + 1)
                )
            }
        }
        descartarSugerencias()
    }

    //============ PASO HECHO ============
    /** Marca un paso como hecho. La pantalla pasa sola al siguiente, porque observa Room. */
    fun completarPaso(paso: Paso) {
        viewModelScope.launch {
            pasoDao.actualizar(paso.copy(hecho = true))
        }
    }
    //============ VERSION MINIMA ============
    /** Guarda la versión mínima de una tarea. Si se deja en blanco, la quita. */
    fun guardarVersionMinima(tarea: Tarea, texto: String) {
        viewModelScope.launch {
            dao.cambiarVersionMinima(tarea.id, texto.trim().ifBlank { null })
        }
    }

    //============ RECORDATORIO ============
    /** Pone el aviso dentro de unos minutos. */
    fun recordarEn(tarea: Tarea, minutos: Int) {
        // Un minuto son 60.000 milisegundos.
        guardarRecordatorio(tarea, System.currentTimeMillis() + minutos * 60_000L)
    }

    /** Pone el aviso mañana a las 9:00. */
    fun recordarManana(tarea: Tarea) {
        val manana = LocalDate.now().plusDays(1).atTime(9, 0)
        // Pasa la fecha a milisegundos según la zona horaria del móvil.
        guardarRecordatorio(tarea, manana.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli())
    }

    /** Quita el aviso de una tarea. */
    fun quitarRecordatorio(tarea: Tarea) {
        guardarRecordatorio(tarea, null)
    }

    // Guarda la hora en Room y pone la alarma (null = quita las dos cosas).
    private fun guardarRecordatorio(tarea: Tarea, cuando: Long?) {
        viewModelScope.launch {
            dao.cambiarRecordatorio(tarea.id, cuando)
            if (cuando != null) avisos.programar(tarea, cuando) else avisos.cancelar(tarea)
        }
    }
}
