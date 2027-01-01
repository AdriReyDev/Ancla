package com.adrireydev.ancla.data

import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend

//============ PASOS CON GEMINI ============
/** Pide a Gemini los pasos y la versión mínima de una tarea. Cumple los dos contratos. */
class GeneradorPasos : SugeridorPasos, SugeridorMinima {
    // Modelo de Gemini, usado a través de Firebase.
    private val modelo = Firebase.ai(backend = GenerativeBackend.googleAI())
        .generativeModel("gemini-3.5-flash-lite")

    /** Devuelve hasta [MAX_PASOS] pasos. Es suspend porque espera la respuesta de internet. */
    override suspend fun generar(tarea: String): List<String> {
        val peticion = """
        Divide esta tarea en un máximo de $MAX_PASOS pasos muy pequeños y concretos,
        para una persona con TDAH a la que le cuesta empezar.
        El primer paso debe poder hacerse en menos de 2 minutos.
        Escribe un paso por línea, sin números, guiones ni texto extra.
        Tarea: $tarea
    """.trimIndent()

        val respuesta = modelo.generateContent(peticion)

        // Una línea = un paso. Quita las vacías y se queda con el máximo.
        return respuesta.text.orEmpty()
            .lines()
            .map { it.trim() }
            .filter { it.isNotBlank() }
            .take(MAX_PASOS)
    }
    /** Devuelve la versión mínima de una tarea, o null si no llega nada. */
    override suspend fun generarMinima(tarea: String): String? {
        val peticion = """
        Propón la versión reducida de esta tarea para una persona con TDAH
        que hoy tiene poca energía.
        Debe llevar entre 5 y 10 minutos y dejar un resultado que se note.
        Responde con una sola frase de menos de 15 palabras, sin comillas,
        sin ánimos ni frases como "ya has terminado".
        Tarea: $tarea
    """.trimIndent()

        return modelo.generateContent(peticion).text?.trim()?.ifBlank { null }
    }
}