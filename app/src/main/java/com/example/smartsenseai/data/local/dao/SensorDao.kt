package com.example.smartsenseai.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.smartsenseai.data.local.entity.SensorEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SensorDao {
    @Query("SELECT * FROM sensors ORDER BY timestamp DESC")
    fun observeAll(): Flow<List<SensorEntity>>

    @Query("SELECT * FROM sensors WHERE id = :id")
    suspend fun getById(id: String): SensorEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(sensors: List<SensorEntity>)

    @Query("DELETE FROM sensors")
    suspend fun deleteAll()
}
