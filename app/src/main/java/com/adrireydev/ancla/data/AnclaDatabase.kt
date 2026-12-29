package com.adrireydev.ancla.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/**
 * Base de datos local de Ancla (el "disco duro"). KSP genera el código al compilar.
 */
// Si cambia una tabla: subir version y escribir una Migration.
@Database(entities = [Tarea::class, Paso::class], version = 4, exportSchema = false)
abstract class AnclaDatabase : RoomDatabase() {

    //============ DAOS ============
    abstract fun tareaDao(): TareaDao
    abstract fun pasoDao(): PasoDao

    companion object {
        // Una sola instancia para toda la app (singleton). @Volatile: visible en todos los hilos.
        @Volatile
        private var instancia: AnclaDatabase? = null


        //============ MIGRACIONES ============
        // Pasa de la versión 1 a la 2: crea la tabla pasos sin perder las tareas.
        private val MIGRACION_1_2 = object : Migration(1, 2) {
            // db (SupportSQLiteDatabase): la base de datos SQLite abierta, que entrega Room.
            override fun migrate(db: SupportSQLiteDatabase) {
                // execSQL: manda una orden SQL directamente a SQLite, como en una terminal.
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS pasos (" +
                            "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                            "tareaId INTEGER NOT NULL, " +
                            "texto TEXT NOT NULL, " +
                            "orden INTEGER NOT NULL, " +
                            "hecho INTEGER NOT NULL, " + // SQLite no tiene booleano: 0 o 1
                            "FOREIGN KEY(tareaId) REFERENCES tareas(id) " +
                            "ON UPDATE NO ACTION ON DELETE CASCADE)"
                )
                // El índice debe llamarse como Room espera: index_tabla_columna.
                db.execSQL("CREATE INDEX IF NOT EXISTS index_pasos_tareaId ON pasos (tareaId)")
            }
        }
        // Pasa de la versión 2 a la 3: añade la columna sin tocar las tareas.
        private val MIGRACION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE tareas ADD COLUMN versionMinima TEXT")
            }
        }
        // Pasa de la versión 3 a la 4: añade la hora del aviso. En SQLite, un Long es INTEGER.
        private val MIGRACION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE tareas ADD COLUMN recordatorio INTEGER")
            }
        }

        //============ CREAR LA BASE DE DATOS ============
        /** Devuelve la base de datos; la crea la primera vez. */
        fun obtener(context: Context): AnclaDatabase =
            instancia ?: synchronized(this) {
                // Se comprueba otra vez por si otro hilo la creó mientras esperábamos.
                instancia ?: Room.databaseBuilder(
                    context.applicationContext,
                    AnclaDatabase::class.java,
                    "ancla.db"
                ).addMigrations(MIGRACION_1_2, MIGRACION_2_3, MIGRACION_3_4).build().also { instancia = it }
            }
    }
}