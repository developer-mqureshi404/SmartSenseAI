package com.example.smartsenseai.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.smartsenseai.data.local.entity.SensorHistoryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SensorHistoryDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entry: SensorHistoryEntity)

    @Query("SELECT * FROM sensor_history WHERE sensorId = :sensorId ORDER BY timestamp ASC")
    fun observeHistoryForSensor(sensorId: String): Flow<List<SensorHistoryEntity>>

    @Query("SELECT * FROM sensor_history ORDER BY timestamp DESC LIMIT :limit")
    fun observeRecent(limit: Int = 100): Flow<List<SensorHistoryEntity>>

    @Query("""
        SELECT * FROM sensor_history 
        WHERE sensorId = :sensorId AND timestamp >= :since 
        ORDER BY timestamp ASC
    """)
    fun observeHistorySince(sensorId: String, since: Long): Flow<List<SensorHistoryEntity>>

    @Query("DELETE FROM sensor_history WHERE timestamp < :before")
    suspend fun deleteOlderThan(before: Long)

    @Query("DELETE FROM sensor_history")
    suspend fun deleteAll()
}
