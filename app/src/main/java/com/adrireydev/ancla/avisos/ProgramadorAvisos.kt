package com.adrireydev.ancla.avisos

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.adrireydev.ancla.data.Tarea

//============ CONTRATO ============
/** Algo que sabe poner y quitar alarmas, sin decir cómo lo hace. */
interface Despertador {
    /** Programa el aviso de una tarea. Si ya tenía uno, lo sustituye. */
    fun programar(tarea: Tarea, cuando: Long)

    /** Quita el aviso de una tarea. */
    fun cancelar(tarea: Tarea)
}

//============ PROGRAMAR AVISOS ============
/**
 * Cumple el contrato con las alarmas de Android (el "despertador" del móvil).
 *
 * A la hora elegida, Android llama a [AvisoReceiver] aunque la app esté cerrada.
 */
class ProgramadorAvisos(private val context: Context) : Despertador {
    private val alarmas = context.getSystemService(AlarmManager::class.java)

    override fun programar(tarea: Tarea, cuando: Long) {
        // Desde Android 12, la hora exacta necesita permiso. Sin él, Android puede retrasar el aviso.
        val puedeExacta =
            Build.VERSION.SDK_INT < Build.VERSION_CODES.S || alarmas.canScheduleExactAlarms()
        // RTC_WAKEUP: usa el reloj del móvil y lo despierta si está dormido.
        if (puedeExacta) {
            alarmas.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, cuando, encargo(tarea))
        } else {
            alarmas.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, cuando, encargo(tarea))
        }
    }

    override fun cancelar(tarea: Tarea) {
        alarmas.cancel(encargo(tarea))
    }

    // PendingIntent: un encargo que Android guarda y ejecuta más tarde en nombre de Ancla.
    // El id de la tarea distingue el encargo de cada una.
    private fun encargo(tarea: Tarea): PendingIntent {
        val intent = Intent(context, AvisoReceiver::class.java)
            .putExtra(EXTRA_ID, tarea.id)
            .putExtra(EXTRA_TEXTO, tarea.texto)
        return PendingIntent.getBroadcast(
            context,
            tarea.id.toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    companion object {
        // Nombres de los datos que viajan dentro del encargo.
        const val EXTRA_ID = "tareaId"
        const val EXTRA_TEXTO = "texto"
    }
}
