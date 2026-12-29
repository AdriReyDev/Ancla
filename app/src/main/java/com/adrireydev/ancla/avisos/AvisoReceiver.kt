package com.adrireydev.ancla.avisos

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import com.adrireydev.ancla.MainActivity
import com.adrireydev.ancla.R

//============ RECIBIR EL AVISO ============
/** Android lo llama cuando llega la hora: muestra la notificación de la tarea. */
class AvisoReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val id = intent.getLongExtra(ProgramadorAvisos.EXTRA_ID, 0)
        val texto = intent.getStringExtra(ProgramadorAvisos.EXTRA_TEXTO) ?: return
        mostrar(context, id, texto)
    }

    //============ MOSTRAR LA NOTIFICACION ============
    private fun mostrar(context: Context, id: Long, texto: String) {
        val notificaciones = context.getSystemService(NotificationManager::class.java)
        // Si no hay permiso, Android no la enseñaría.
        if (!notificaciones.areNotificationsEnabled()) return

        // Canal: el grupo de notificaciones que se puede ajustar en Ajustes. Si ya existe, no cambia.
        // IMPORTANCE_HIGH: suena y asoma por arriba de la pantalla.
        notificaciones.createNotificationChannel(
            NotificationChannel(CANAL, "Avisos de tareas", NotificationManager.IMPORTANCE_HIGH)
        )

        // Al tocar la notificación se abre Ancla.
        val abrirApp = PendingIntent.getActivity(
            context,
            0,
            Intent(context, MainActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP),
            PendingIntent.FLAG_IMMUTABLE
        )

        val notificacion = NotificationCompat.Builder(context, CANAL)
            .setSmallIcon(R.drawable.ic_aviso)
            .setContentTitle(texto)
            .setContentText("Es la hora que elegiste. Empieza por un solo paso.")
            .setContentIntent(abrirApp)
            // Al tocarla, desaparece.
            .setAutoCancel(true)
            .build()

        // El id evita que el aviso de una tarea tape el de otra.
        notificaciones.notify(id.toInt(), notificacion)
    }

    private companion object {
        const val CANAL = "avisos"
    }
}
