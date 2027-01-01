package com.adrireydev.ancla.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/** Máximo de pasos por tarea: pocos, para no agobiar. */
const val MAX_PASOS = 5

//============ TABLA PASOS ============
/** Un paso de una tarea. Si se borra la tarea, se borran sus pasos (CASCADE). */
@Entity(
    tableName = "pasos",
    foreignKeys = [ForeignKey(
        entity = Tarea::class,
        parentColumns = ["id"],
        childColumns = ["tareaId"],
        onDelete = ForeignKey.CASCADE
    )],
    // Índice para encontrar rápido los pasos de una tarea.
    indices = [Index("tareaId")]
)
data class Paso(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val tareaId: Long,
    val texto: String,
    // Posición (1, 2, 3...): indica cuál es el siguiente.
    val orden: Int,
    val hecho: Boolean = false
)