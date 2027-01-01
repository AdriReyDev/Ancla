package com.adrireydev.ancla.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

/** DAO de las tareas. Room genera el código al compilar. */
@Dao
interface TareaDao {
    //============ LEER ============
    /** Todas las tareas, la más nueva primero. Al ser Flow, avisa cuando cambian. */
    @Query("SELECT * FROM tareas ORDER BY creadaEn DESC")
    fun observarTodas(): Flow<List<Tarea>>

    /** Tareas con un aviso que todavía no ha llegado. */
    @Query("SELECT * FROM tareas WHERE recordatorio > :ahora")
    suspend fun conAvisoPendiente(ahora: Long): List<Tarea>

    //============ ESCRIBIR ============
    /** Guarda una tarea nueva y devuelve su Id */
    @Insert
    suspend fun insertar(tarea: Tarea): Long

    /** Cambia solo la versión mínima de una tarea. */
    @Query("UPDATE tareas SET versionMinima = :minima WHERE id = :id")
    suspend fun cambiarVersionMinima(id: Long, minima: String?)

    /** Cambia solo la hora del aviso de una tarea. */
    @Query("UPDATE tareas SET recordatorio = :cuando WHERE id = :id")
    suspend fun cambiarRecordatorio(id: Long, cuando: Long?)
}