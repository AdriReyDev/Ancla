package com.adrireydev.ancla.data

import kotlinx.coroutines.flow.Flow

//============ CONTRATO ============
/**
 * Qué se puede hacer con las tareas, sin decir dónde se guardan.
 *
 * Los ViewModel solo conocen este contrato. Si un día los datos van a otro sitio,
 * se escribe otra clase que lo cumpla y los ViewModel no cambian.
 */
interface RepositorioTareas {
    /** Todas las tareas, la más nueva primero. Avisa cuando cambian. */
    val tareas: Flow<List<Tarea>>

    /** Guarda una tarea nueva y devuelve su id. */
    suspend fun guardar(tarea: Tarea): Long

    /** Cambia la versión mínima de una tarea (null = la quita). */
    suspend fun cambiarVersionMinima(id: Long, minima: String?)

    /** Cambia la hora del aviso de una tarea (null = la quita). */
    suspend fun cambiarRecordatorio(id: Long, cuando: Long?)

    /** Tareas con un aviso posterior a [ahora]. */
    suspend fun conAvisoPendiente(ahora: Long): List<Tarea>
}

//============ VERSION CON ROOM ============
/** Cumple el contrato guardando las tareas en Room (el "disco duro"). */
class RepositorioTareasRoom(private val dao: TareaDao) : RepositorioTareas {
    override val tareas: Flow<List<Tarea>> = dao.observarTodas()

    override suspend fun guardar(tarea: Tarea): Long = dao.insertar(tarea)

    override suspend fun cambiarVersionMinima(id: Long, minima: String?) =
        dao.cambiarVersionMinima(id, minima)

    override suspend fun cambiarRecordatorio(id: Long, cuando: Long?) =
        dao.cambiarRecordatorio(id, cuando)

    override suspend fun conAvisoPendiente(ahora: Long): List<Tarea> =
        dao.conAvisoPendiente(ahora)
}
