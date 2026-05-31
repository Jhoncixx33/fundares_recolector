package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface FundaresDao {

    // --- Profile ---
    @Query("SELECT * FROM collector_profile WHERE id = 1 LIMIT 1")
    fun getProfile(): Flow<CollectorProfile?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveProfile(profile: CollectorProfile)

    @Query("DELETE FROM collector_profile")
    suspend fun clearProfile()

    // --- Routes ---
    @Query("SELECT * FROM collection_routes ORDER BY id ASC")
    fun getAllRoutes(): Flow<List<CollectionRoute>>

    @Query("SELECT * FROM collection_routes WHERE id = :routeId LIMIT 1")
    suspend fun getRouteById(routeId: Int): CollectionRoute?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRoute(route: CollectionRoute)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRoutes(routes: List<CollectionRoute>)

    @Query("UPDATE collection_routes SET status = :status, completedTimeDesc = :completedTimeDesc WHERE id = :routeId")
    suspend fun updateRouteStatus(routeId: Int, status: String, completedTimeDesc: String)

    @Query("DELETE FROM collection_routes")
    suspend fun clearRoutes()

    // --- Logs ---
    @Query("SELECT * FROM collection_logs ORDER BY dateTimestamp DESC")
    fun getAllLogs(): Flow<List<CollectionLog>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: CollectionLog)

    @Query("DELETE FROM collection_logs")
    suspend fun clearLogs()
}
