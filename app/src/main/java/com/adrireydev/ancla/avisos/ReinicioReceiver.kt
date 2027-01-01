package com.adrireydev.ancla.avisos

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.adrireydev.ancla.AnclaApp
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
                // Coge la app, que guarda las piezas ya montadas.
                val app = context.applicationContext as AnclaApp
                // Lee los avisos pendientes y vuelve a poner sus alarmas.
                app.contenedor.recordatorios.recuperar()
            } finally {
                // Se hace siempre, aunque algo falle: avisa a Android de que ya ha terminado.
                espera.finish()
            }
        }
    }
}