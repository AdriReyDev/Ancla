package com.adrireydev.ancla.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

/**
 * DAO de los pasos (el "explorador de archivos"): se declara qué se puede hacer
 * y Room genera el código al compilar.
 */
@Dao
interface PasoDao {
    //============ LEER ============
    /** Pasos de una tarea, en orden. Al ser Flow, avisa cuando cambian. */
    @Query("SELECT * FROM pasos WHERE tareaId = :tareaId ORDER BY orden")
    fun observarDeTarea(tareaId: Long): Flow<List<Paso>>

    //============ ESCRIBIR ============
    /** Guarda un paso nuevo. */
    @Insert
    suspend fun insertar(paso: Paso)

    /** Modifica un paso que ya existe. */
    @Update
    suspend fun actualizar(paso: Paso)
}
