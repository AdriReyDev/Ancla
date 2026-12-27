package com.adrireydev.ancla.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

/** DAO de las tareas. Room genera el código al compilar. */
@Dao
interface TareaDao {
    //============ LEER ============
    /** Todas las tareas, la más nueva primero. Al ser Flow, avisa cuando cambian. */
    @Query("SELECT * FROM tareas ORDER BY creadaEn DESC")
    fun observarTodas(): Flow<List<Tarea>>

    //============ ESCRIBIR ============
    /** Guarda una tarea nueva y devuelve su Id */
    @Insert
    suspend fun insertar(tarea: Tarea): Long

    /** Modifica una tarea que ya existe. */
    @Update
    suspend fun actualizar(tarea: Tarea)
}