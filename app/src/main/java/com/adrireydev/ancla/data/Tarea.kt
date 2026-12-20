package com.adrireydev.ancla.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Una tarea capturada por el usuario.
 * Room la guarda como una fila de la tabla "tareas".
 *
 * @property id identificador único; Room lo pone solo (1, 2, 3...).
 * @property texto lo que el usuario escribió.
 * @property creadaEn momento de creación, en milisegundos.
 */

// @Entity: esta clase es una tabla de Room llamada "tareas".
@Entity(tableName= "tareas")
// data class: clase solo para datos; Kotlin genera equals, toString y copy.
data class Tarea(
    // @PrimaryKey: número de serie único de cada fila; autoGenerate = Room lo asigna (0 = aún sin id).
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val texto: String,
    // Valor por defecto: basta con Tarea(texto = "...") para crear una tarea.
    val creadaEn : Long = System.currentTimeMillis()
)