package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface DevotionalDao {
    // Favorites Queries
    @Query("SELECT * FROM favorites ORDER BY savedAt DESC")
    fun getAllFavorites(): Flow<List<FavoriteItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFavorite(item: FavoriteItem)

    @Delete
    suspend fun deleteFavorite(item: FavoriteItem)

    @Query("SELECT EXISTS(SELECT 1 FROM favorites WHERE id = :id LIMIT 1)")
    fun isFavorite(id: String): Flow<Boolean>

    // Jap Records Queries
    @Query("SELECT * FROM jap_records ORDER BY timestamp DESC")
    fun getAllJapRecords(): Flow<List<JapRecord>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertJapRecord(record: JapRecord)

    @Query("DELETE FROM jap_records")
    suspend fun clearJapHistory()

    // Mantra Queries
    @Query("SELECT * FROM mantras ORDER BY lastChanted DESC")
    fun getAllMantras(): Flow<List<MantraEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMantra(mantra: MantraEntity)

    @Update
    suspend fun updateMantra(mantra: MantraEntity)

    @Delete
    suspend fun deleteMantra(mantra: MantraEntity)

    @Query("SELECT * FROM mantras WHERE id = :id")
    suspend fun getMantraById(id: Int): MantraEntity?
}
