package com.adrireydev.ancla.data

import kotlinx.coroutines.flow.Flow

//============ CONTRATO ============
/** Qué se puede hacer con los pasos, sin decir dónde se guardan. */
interface RepositorioPasos {
    /** Pasos de una tarea, en orden. Avisa cuando cambian. */
    fun deTarea(tareaId: Long): Flow<List<Paso>>

    /** Guarda un paso nuevo. */
    suspend fun guardar(paso: Paso)

    /** Marca un paso como hecho. */
    suspend fun completar(paso: Paso)
}

//============ VERSION CON ROOM ============
/** Cumple el contrato guardando los pasos en Room. */
class RepositorioPasosRoom(private val dao: PasoDao) : RepositorioPasos {
    override fun deTarea(tareaId: Long): Flow<List<Paso>> = dao.observarDeTarea(tareaId)

    override suspend fun guardar(paso: Paso) = dao.insertar(paso)

    override suspend fun completar(paso: Paso) = dao.actualizar(paso.copy(hecho = true))
}
