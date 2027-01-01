package com.adrireydev.ancla.data

//============ CONTRATOS DE LAS SUGERENCIAS ============
// Son dos y no uno: cada ViewModel recibe solo la función que usa.

/** Propone pasos pequeños para una tarea. */
interface SugeridorPasos {
    /** Devuelve hasta [MAX_PASOS] pasos. */
    suspend fun generar(tarea: String): List<String>
}

/** Propone la versión mínima de una tarea. */
interface SugeridorMinima {
    /** Devuelve la versión mínima, o null si no llega nada. */
    suspend fun generarMinima(tarea: String): String?
}
