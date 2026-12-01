package com.fahad.wijha.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface LocationDao {

    @Insert
    suspend fun insert(location: LocationEntity): Long

    @Insert
    suspend fun insertAll(locations: List<LocationEntity>): List<Long>

    @Query("SELECT * FROM locations ORDER BY type ASC, name ASC")
    fun getAll(): Flow<List<LocationEntity>>

    @Query("SELECT * FROM locations ORDER BY type ASC, name ASC")
    suspend fun getAllOnce(): List<LocationEntity>

    @Query("SELECT * FROM locations WHERE id = :id")
    suspend fun getById(id: Long): LocationEntity?

    @Update
    suspend fun update(location: LocationEntity)

    @Query("DELETE FROM locations WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM locations")
    suspend fun deleteAll()
}
