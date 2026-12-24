package com.adrireydev.ancla.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/**
 * Base de datos local de Ancla (el "disco duro" de la app).
 * Contiene la tabla de tareas y da acceso a su DAO.
 */
// entities: tablas que tiene el disco. version: formato actual (subirla si cambian columnas).
// exportSchema = false: no guardar historial del formato en archivos (evita un aviso).
@Database(entities = [Tarea::class, Paso::class], version = 2, exportSchema = false)
// abstract: el código real lo genera KSP al compilar.
abstract class AnclaDatabase : RoomDatabase() {

    /** Explorador para leer y guardar tareas. */
    abstract fun tareaDao(): TareaDao
    abstract fun pasoDao(): PasoDao

    // companion object: pertenece a la clase, no a un objeto concreto.
    // Aquí guardamos el único disco de toda la app (singleton).
    companion object {
        /** La única instancia de la base de datos. */
        // @Volatile: todos los hilos ven siempre el valor actualizado.
        @Volatile
        private var instancia: AnclaDatabase? = null


        //Migration(1, 2): instalador para pasar de la versión 1 a la 2.
        private val MIGRACION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                //execSQL: ejecuta una orden SQL, como un comando en la terminal.
                db.execSQL(
                    //CREATE TABLE: crea la tabla con las mismas columnas que Paso
                    "CREATE TABLE IF NOT EXISTS pasos (" +
                            "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                            "tareaId INTEGER NOT NULL, " +
                            "texto TEXT NOT NULL, " +
                            "orden INTEGER NOT NULL, " +

                            "hecho INTEGER NOT NULL, " + //Integer 0 o 1 SQLite no tiene tipo booleano
                            "FOREIGN KEY(tareaId) REFERENCES tareas(id) " +
                            "ON UPDATE NO ACTION ON DELETE CASCADE)"
                )
                /*CREATE INDEX: crea el índice, con el nombre exacto que Room espera.
                index_pasos_tareaId Es el nombre que Room da al índice: index_ + tabla + columna. Con
                otro nombre no lo reconocería*/

                db.execSQL("CREATE INDEX IF NOT EXISTS index_pasos_tareaId ON pasos (tareaId)")
            }
        }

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

                    //.addMigrations(MIGRACION_1_2) le proporciona el instalador a ROOM
                    // build() crea la base de datos; also la guarda para la próxima vez.
                ).addMigrations(MIGRACION_1_2).build().also { instancia = it }
            }
    }
}