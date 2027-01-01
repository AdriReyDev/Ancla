package com.adrireydev.ancla.ui

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.adrireydev.ancla.ui.theme.AnclaTheme
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

//============ AVISO DE UNA TAREA ============
/**
 * Muestra el aviso de una tarea o los botones para ponerlo.
 *
 * Ofrece pocas opciones rápidas para no tener que buscar en un calendario.
 * No conoce el ViewModel: recibe la hora y avisa de lo que se elige.
 *
 * @param cuando hora del aviso en milisegundos (null = sin aviso).
 */
@Composable
fun Recordatorio(
    cuando: Long?,
    alRecordarEn: (Int) -> Unit,
    alRecordarManana: () -> Unit,
    alQuitar: () -> Unit
) {
    // true mientras se ven las opciones.
    var abierto by rememberSaveable { mutableStateOf(false) }

    Column {
        if (cuando != null) {
            Text(
                text = "Aviso: ${formatearAviso(cuando)}",
                modifier = Modifier.padding(start = 16.dp)
            )
            TextButton(onClick = alQuitar) { Text("Quitar aviso") }
        } else if (abierto) {
            // Al elegir una opción, las demás se esconden.
            TextButton(onClick = { alRecordarEn(10); abierto = false }) { Text("En 10 minutos") }
            TextButton(onClick = { alRecordarEn(60); abierto = false }) { Text("En 1 hora") }
            TextButton(onClick = { alRecordarManana(); abierto = false }) { Text("Mañana a las 9:00") }
            TextButton(onClick = { abierto = false }) { Text("Cancelar") }
        } else {
            TextButton(onClick = { abierto = true }) { Text("Recuérdamelo") }
        }
    }
}

//============ PERMISO DE NOTIFICACIONES ============
/** El [Recordatorio] que además pide permiso para notificar cuando se pone un aviso. */
@Composable
fun RecordatorioConPermiso(
    cuando: Long?,
    alRecordarEn: (Int) -> Unit,
    alRecordarManana: () -> Unit,
    alQuitar: () -> Unit
) {
    // true si se ha dicho que no a las notificaciones.
    var sinPermiso by remember { mutableStateOf(false) }
    // Abre la pregunta de Android y recibe la respuesta.
    val preguntar = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { concedido -> sinPermiso = !concedido }
    // Antes de Android 13 no hace falta preguntar. Si ya se aceptó, no vuelve a salir.
    val pedirPermiso = {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            preguntar.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    Column {
        Recordatorio(
            cuando = cuando,
            alRecordarEn = { alRecordarEn(it); pedirPermiso() },
            alRecordarManana = { alRecordarManana(); pedirPermiso() },
            alQuitar = alQuitar
        )
        if (sinPermiso) {
            Text("Ancla no puede avisarte. Activa sus notificaciones en los Ajustes del móvil.")
        }
    }
}

//============ FORMATO DE LA HORA ============
// Pasa los milisegundos a un texto corto en español, con la hora del móvil.
private fun formatearAviso(cuando: Long): String =
    Instant.ofEpochMilli(cuando)
        .atZone(ZoneId.systemDefault())
        .format(DateTimeFormatter.ofPattern("EEE d MMM, HH:mm", Locale.forLanguageTag("es")))

//============ VISTAS PREVIAS ============
// Solo para Android Studio: una tarea sin aviso y otra con aviso.
@Preview(showBackground = true)
@Composable
fun RecordatorioVacioPreview() {
    AnclaTheme {
        Recordatorio(cuando = null, alRecordarEn = {}, alRecordarManana = {}, alQuitar = {})
    }
}

@Preview(showBackground = true)
@Composable
fun RecordatorioPuestoPreview() {
    AnclaTheme {
        Recordatorio(
            cuando = 1798617600000L,
            alRecordarEn = {},
            alRecordarManana = {},
            alQuitar = {}
        )
    }
}
