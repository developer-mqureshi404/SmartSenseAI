package com.example.smartsenseai.data.repository

import com.example.smartsenseai.data.local.dao.SensorDao
import com.example.smartsenseai.data.local.dao.SensorHistoryDao
import com.example.smartsenseai.data.mapper.toDomain
import com.example.smartsenseai.data.mapper.toEntity
import com.example.smartsenseai.data.mapper.toHistoryEntity
import com.example.smartsenseai.data.remote.fake.FakeDataSource
import com.example.smartsenseai.data.remote.mqtt.MqttConfig
import com.example.smartsenseai.data.remote.mqtt.MqttDataSource
import com.example.smartsenseai.data.remote.mqtt.SensorMqttPayload
import com.example.smartsenseai.domain.model.Sensor
import com.example.smartsenseai.domain.repository.SensorRepository
import com.example.smartsenseai.utils.Result
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SensorRepositoryImpl @Inject constructor(
    private val sensorDao: SensorDao,
    private val historyDao: SensorHistoryDao,
    private val mqttDataSource: MqttDataSource,
    private val fakeDataSource: FakeDataSource
) : SensorRepository {

    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    init {
        val useFake = MqttConfig.BROKER_URL.contains("your-broker")

        scope.launch {
            val source: Flow<SensorMqttPayload> = if (useFake) {
                fakeDataSource.observeFakeSensors()
            } else {
                mqttDataSource.observeSensorUpdates()
            }

            source.collect { payload ->
                val entity = payload.toEntity()
                sensorDao.upsertAll(listOf(entity))
                historyDao.insert(entity.toDomain().toHistoryEntity())
            }
        }
    }

    override fun observeSensors(): Flow<List<Sensor>> =
        sensorDao.observeAll().map { it.map { e -> e.toDomain() } }

    override suspend fun getSensorById(id: String): Result<Sensor> {
        val entity = sensorDao.getById(id)
        return if (entity != null) Result.Success(entity.toDomain())
        else Result.Error(Exception("Sensor not found: $id"))
    }

    override suspend fun syncSensors(): Result<Unit> = Result.Success(Unit)
}
