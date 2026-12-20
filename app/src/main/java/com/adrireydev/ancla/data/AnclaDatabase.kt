package com.adrireydev.ancla.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

/**
 * Base de datos local de Ancla (el "disco duro" de la app).
 * Contiene la tabla de tareas y da acceso a su DAO.
 */
// entities: tablas que tiene el disco. version: formato actual (subirla si cambian columnas).
// exportSchema = false: no guardar historial del formato en archivos (evita un aviso).
@Database(entities = [Tarea::class], version = 1, exportSchema = false)
// abstract: el código real lo genera KSP al compilar.
abstract class AnclaDatabase : RoomDatabase() {

    /** Explorador para leer y guardar tareas. */
    abstract fun tareaDao(): TareaDao

    // companion object: pertenece a la clase, no a un objeto concreto.
    // Aquí guardamos el único disco de toda la app (singleton).
    companion object {
        /** La única instancia de la base de datos. */
        // @Volatile: todos los hilos ven siempre el valor actualizado.
        @Volatile
        private var instancia: AnclaDatabase? = null

        /**
         * Devuelve la base de datos; la crea la primera vez.
         * @param context contexto de la app.
         */
        fun obtener(context: Context): AnclaDatabase =
            // Si ya existe, la devuelve. Si no, entra a crearla.
            instancia ?: synchronized(this) {
                // synchronized: solo un hilo a la vez puede pasar por aquí.
                // Se vuelve a comprobar por si otro hilo la creó mientras esperábamos.
                instancia ?: Room.databaseBuilder(
                    // applicationContext: el de la app entera, no el de una pantalla.
                    context.applicationContext,
                    AnclaDatabase::class.java,
                    // Nombre del archivo de la base de datos en el móvil.
                    "ancla.db"
                // build() crea la base de datos; also la guarda para la próxima vez.
                ).build().also { instancia = it }
            }
    }
}