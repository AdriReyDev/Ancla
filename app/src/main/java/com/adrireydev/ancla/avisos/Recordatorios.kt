package com.adrireydev.ancla.avisos

import com.adrireydev.ancla.data.RepositorioTareas
import com.adrireydev.ancla.data.Tarea
import java.time.Instant
import java.time.ZoneId

//============ RECORDATORIOS ============
/**
 * Las reglas de los avisos: cuándo avisar, guardarlo y poner la alarma.
 *
 * Mantiene de acuerdo los dos sitios donde vive un aviso: la hora guardada y la alarma.
 *
 * @param tareas dónde se guarda la hora.
 * @param despertador quién pone la alarma.
 * @param ahora da la hora actual en milisegundos. En las pruebas se pone una fija.
 */
class Recordatorios(
    private val tareas: RepositorioTareas,
    private val despertador: Despertador,
    private val ahora: () -> Long = System::currentTimeMillis
) {
    //============ PONER Y QUITAR ============
    /** Pone el aviso dentro de unos minutos. */
    suspend fun enMinutos(tarea: Tarea, minutos: Int) {
        // Un minuto son 60.000 milisegundos.
        poner(tarea, ahora() + minutos * 60_000L)
    }

    /** Pone el aviso mañana a las 9:00. */
    suspend fun manana(tarea: Tarea) {
        // Zona horaria del móvil: las 9:00 no son el mismo momento en todos los países.
        val zona = ZoneId.systemDefault()
        val hoy = Instant.ofEpochMilli(ahora()).atZone(zona).toLocalDate()
        poner(tarea, hoy.plusDays(1).atTime(9, 0).atZone(zona).toInstant().toEpochMilli())
    }

    /** Quita el aviso de una tarea. */
    suspend fun quitar(tarea: Tarea) {
        tareas.cambiarRecordatorio(tarea.id, null)
        despertador.cancelar(tarea)
    }

    //============ RECUPERAR TRAS REINICIAR ============
    /** Vuelve a poner las alarmas de los avisos que todavía no han llegado. */
    suspend fun recuperar() {
        tareas.conAvisoPendiente(ahora()).forEach { tarea ->
            // Si la tarea tiene hora, la llama "cuando" y pone la alarma a esa hora.
            tarea.recordatorio?.let { cuando -> despertador.programar(tarea, cuando) }
        }
    }

    // Guarda la hora y pone la alarma.
    private suspend fun poner(tarea: Tarea, cuando: Long) {
        tareas.cambiarRecordatorio(tarea.id, cuando)
        despertador.programar(tarea, cuando)
    }
}
