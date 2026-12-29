package com.adrireydev.ancla.data

import androidx.room.Entity
import androidx.room.PrimaryKey

//============ TABLA TAREAS ============
/**
 * Una tarea capturada: una fila de la tabla "tareas".
 *
 * @property creadaEn momento de creación, en milisegundos.
 */
@Entity(tableName= "tareas")
data class Tarea(
    // Room asigna el id (0 = aún sin id).
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val texto: String,
    val creadaEn : Long = System.currentTimeMillis(),
    val versionMinima: String? = null,
    // Cuándo avisar, en milisegundos (null = sin aviso).
    val recordatorio: Long? = null
)