package com.adrireydev.ancla.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
//Convierte la clase en una tabla
@Entity(
//    Nombre de la tabla
    tableName = "pasos",
//    Union entre tablas, tareaId del paso tiene que coincidir con el id de una tarea que exista
    foreignKeys = [ForeignKey(
        entity = Tarea::class,
        parentColumns = ["id"],
        childColumns = ["tareaId"],
//        Si se borra la tara se borran sus pasos
        onDelete = ForeignKey.CASCADE
    )],
//    Index = encontrar rápido los pasos de una tarea por su id
    indices = [Index("tareaId")]
)

data class Paso(
//    EL id lo genera automáticamente Room
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
//   El id de la tarea a la que pertenece. Es la ruta que dice en qué carpeta está el archivo.
    val tareaId: Long,
//    El texto del paso
    val texto: String,
//  Su posición (1, 2, 3...). Así sabremos cuál es el siguiente.
    val orden: Int,
//    Empieza en false porque un nuevo paso aún está por hacer
    val hecho: Boolean = false
)