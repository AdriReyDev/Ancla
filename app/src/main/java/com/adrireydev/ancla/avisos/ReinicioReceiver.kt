package com.adrireydev.ancla.avisos

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.adrireydev.ancla.data.AnclaDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

//============ RECUPERAR AVISOS AL REINICIAR ============
/** Android lo llama al encender el móvil: vuelve a poner las alarmas guardadas en Room. */
// BroadcastReceiver: una clase que escucha mensajes de Android.
class ReinicioReceiver : BroadcastReceiver() {
    // Android llama a esta función cuando llega el mensaje. "intent" es el mensaje.
    override fun onReceive(context: Context, intent: Intent) {
        // ¿El mensaje es "el móvil ya ha arrancado"? Si no lo es, sale.
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return

        // Pide a Android que no cierre Ancla todavía: leer la base de datos tarda un poco.
        val espera = goAsync()
        // Corrutina: trabaja en segundo plano. Dispatchers.IO son los hilos para leer del disco.
        CoroutineScope(Dispatchers.IO).launch {
            try {
                // Abre la base de datos (el "disco duro") y coge el DAO de las tareas.
                val dao = AnclaDatabase.obtener(context).tareaDao()
                // Prepara la clase que pone las alarmas.
                val avisos = ProgramadorAvisos(context)
                // Pide las tareas con un aviso posterior a ahora y las recorre una a una.
                dao.conAvisoPendiente(System.currentTimeMillis()).forEach { tarea ->
                    // Si la tarea tiene hora, la llama "cuando" y pone la alarma a esa hora.
                    tarea.recordatorio?.let { cuando -> avisos.programar(tarea, cuando) }
                }
            } finally {
                // Se hace siempre, aunque algo falle: avisa a Android de que ya ha terminado.
                espera.finish()
            }
        }
    }
}