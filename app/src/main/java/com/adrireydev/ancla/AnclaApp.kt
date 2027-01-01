package com.adrireydev.ancla

import android.app.Application

//============ APLICACION ============
/**
 * La app entera. Android la crea antes que ninguna pantalla y solo hay una.
 *
 * Guarda el [Contenedor] para que las pantallas y los avisos usen las mismas piezas.
 */
class AnclaApp : Application() {
    // by lazy: se crea la primera vez que alguien lo usa.
    val contenedor by lazy { Contenedor(this) }
}
