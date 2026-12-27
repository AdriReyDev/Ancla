package com.adrireydev.ancla.data

import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend

//============ PASOS CON GEMINI ============
/** Pide a Gemini que divida una tarea en pasos pequeños. */
class GeneradorPasos {
    // Modelo de Gemini, usado a través de Firebase.
    private val modelo = Firebase.ai(backend = GenerativeBackend.googleAI())
        .generativeModel("gemini-3.5-flash-lite")

    /** Devuelve hasta 5 pasos. Es suspend porque espera la respuesta de internet. */
    suspend fun generar(tarea: String): List<String> {
        val peticion = """
        Divide esta tarea en un máximo de 5 pasos muy pequeños y concretos,
        para una persona con TDAH a la que le cuesta empezar.
        El primer paso debe poder hacerse en menos de 2 minutos.
        Escribe un paso por línea, sin números, guiones ni texto extra.
        Tarea: $tarea
    """.trimIndent()

        val respuesta = modelo.generateContent(peticion)

        // Una línea = un paso. Quita las vacías y se queda con 5 como mucho.
        return respuesta.text.orEmpty()
            .lines()
            .map { it.trim() }
            .filter { it.isNotBlank() }
            .take(5)
    }
}