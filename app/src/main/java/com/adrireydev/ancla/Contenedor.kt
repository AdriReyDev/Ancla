package com.adrireydev.ancla

import android.content.Context
import com.adrireydev.ancla.avisos.ProgramadorAvisos
import com.adrireydev.ancla.avisos.Recordatorios
import com.adrireydev.ancla.data.AnclaDatabase
import com.adrireydev.ancla.data.GeneradorPasos
import com.adrireydev.ancla.data.RepositorioPasos
import com.adrireydev.ancla.data.RepositorioPasosRoom
import com.adrireydev.ancla.data.RepositorioTareas
import com.adrireydev.ancla.data.RepositorioTareasRoom
import com.adrireydev.ancla.data.SugeridorMinima
import com.adrireydev.ancla.data.SugeridorPasos

//============ MONTAR LAS PIEZAS ============
/**
 * Crea las piezas de Ancla y las conecta entre sí, como quien monta un ordenador.
 *
 * Es el único sitio que sabe que se usa Room, Gemini y las alarmas de Android.
 * Las demás clases reciben lo que necesitan ya hecho (inyección de dependencias).
 */
class Contenedor(context: Context) {
    //============ DATOS ============
    private val baseDatos by lazy { AnclaDatabase.obtener(context) }
    val tareas: RepositorioTareas by lazy { RepositorioTareasRoom(baseDatos.tareaDao()) }
    val pasos: RepositorioPasos by lazy { RepositorioPasosRoom(baseDatos.pasoDao()) }

    //============ GEMINI ============
    // El mismo objeto cumple los dos contratos.
    private val gemini by lazy { GeneradorPasos() }
    val sugeridorPasos: SugeridorPasos get() = gemini
    val sugeridorMinima: SugeridorMinima get() = gemini

    //============ AVISOS ============
    val recordatorios by lazy { Recordatorios(tareas, ProgramadorAvisos(context)) }
}
