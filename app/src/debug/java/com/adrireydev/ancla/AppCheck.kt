package com.adrireydev.ancla

import com.google.firebase.Firebase
import com.google.firebase.appcheck.appCheck
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory

//============ APP CHECK (DEPURACION) ============
/** Activa App Check con un token de depuración. Solo para la versión de desarrollo. */
fun configurarAppCheck() {
    Firebase.appCheck.installAppCheckProviderFactory(
        DebugAppCheckProviderFactory.getInstance()
    )
}

