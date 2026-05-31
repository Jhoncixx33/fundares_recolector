package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [CollectorProfile::class, CollectionRoute::class, CollectionLog::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun fundaresDao(): FundaresDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "fundares_database"
                )
                    .fallbackToDestructiveMigration()
                    .addCallback(DatabaseCallback())
                    .build()
                INSTANCE = instance
                instance
            }
        }

        private class DatabaseCallback : RoomDatabase.Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                // We prepopulate routes on creation
                INSTANCE?.let { database ->
                    CoroutineScope(Dispatchers.IO).launch {
                        prepopulateDatabase(database.fundaresDao())
                    }
                }
            }
        }

        suspend fun prepopulateDatabase(dao: FundaresDao) {
            // Check if routes already exist to avoid duplicate inserts
            // Insert standard default routes from screens
            val defaultRoutes = listOf(
                CollectionRoute(
                    id = 1,
                    name = "Sector Norte - Bloque B",
                    destinationName = "TechCorp",
                    address = "Av. Industrial #405, Sector 7",
                    arrivalTimeEstMin = 8,
                    distanceKm = 1.2,
                    materialTypes = "Plástico & Papel",
                    isPriority = true,
                    status = "PENDIENTE",
                    nextStopDesc = "Próxima parada: 10:30 AM"
                ),
                CollectionRoute(
                    id = 2,
                    name = "Planta de Compostaje",
                    destinationName = "Compostera Metropolitana",
                    address = "Camino Rural Km 4.5",
                    arrivalTimeEstMin = 22,
                    distanceKm = 8.5,
                    materialTypes = "Residuos Orgánicos",
                    isPriority = false,
                    status = "COMPLETADO",
                    nextStopDesc = "Completado 08:45 AM",
                    completedTimeDesc = "08:45 AM"
                ),
                CollectionRoute(
                    id = 3,
                    name = "Zona Industrial #4",
                    destinationName = "Metalúrgica del Sur",
                    address = "Av. de los Metales 789",
                    arrivalTimeEstMin = 15,
                    distanceKm = 4.3,
                    materialTypes = "Metal & Vidrio",
                    isPriority = false,
                    status = "PENDIENTE",
                    nextStopDesc = "Próxima parada: 12:00 PM"
                )
            )
            dao.insertRoutes(defaultRoutes)
        }
    }
}
