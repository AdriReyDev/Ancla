package com.adrireydev.ancla.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

/**
 * Operaciones para leer y guardar tareas en la base de datos.
 * Room genera la implementación al compilar.
 */

// @Dao: el "explorador de archivos" del disco. Solo se declara qué se puede hacer.
@Dao
// interface: dice QUÉ se puede hacer, no CÓMO. El cómo lo genera KSP.
interface PasoDao {
    /**
     * Devuelve los pasos de una tarea por orden.
     * Es un Flow: avisa solo cada vez que la tabla cambia.
     */
    // SQL: "dame solo la carpeta de esa tarea :tareaId ordenada por su posición".
    @Query("SELECT * FROM pasos WHERE tareaId = :tareaId ORDER BY orden")

//   Flow<List<Paso>>: como un monitor conectado en directo a la carpeta.
//   Si se añade un paso, la lista nueva llega sola, sin volver a preguntar.
    fun observarDeTarea(tareaId: Long): Flow<List<Paso>>

    /** Guarda una paso nuevo en el disco. */
    // @Insert: Room ya sabe hacer el INSERT, no hace falta escribir SQL.
    @Insert
//    La función puede pausarse mientras trabaja en segundo plano gracias a suspend
    suspend fun insertar(paso: Paso)

// Modifica un paso que ya existe
    @Update
    suspend fun actualizar(paso: Paso)
}
