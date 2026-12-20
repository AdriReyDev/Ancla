package com.adrireydev.ancla.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

/**
 * Operaciones para leer y guardar tareas en la base de datos.
 * Room genera la implementación al compilar.
 */

// @Dao: el "explorador de archivos" del disco. Solo se declara qué se puede hacer.
@Dao
// interface: dice QUÉ se puede hacer, no CÓMO. El cómo lo genera KSP.
interface TareaDao {
    /**
     * Devuelve todas las tareas, la más nueva primero.
     * Es un Flow: avisa solo cada vez que la tabla cambia.
     */
    // SQL: "dame todo de la tabla tareas, de más nueva a más vieja".
    @Query("SELECT * FROM tareas ORDER BY creadaEn DESC")

//   Flow<List<Tarea>>: como un monitor conectado en directo a la carpeta.
//   Si se añade una tarea, la lista nueva llega sola, sin volver a preguntar.
    fun observarTodas(): Flow<List<Tarea>>

    /** Guarda una tarea nueva en el disco. */
    // @Insert: Room ya sabe hacer el INSERT, no hace falta escribir SQL.
    @Insert
//    La función puede pausarse mientras trabaja en segundo plano gracias a suspend
    suspend fun insertar(tarea: Tarea)
}