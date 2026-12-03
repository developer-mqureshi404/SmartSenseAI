package com.example.smartsenseai.data.remote.firebase

import com.example.smartsenseai.data.local.entity.SensorEntity
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FirebaseDataSource @Inject constructor(
    private val database: FirebaseDatabase
) {
    private val sensorsRef = database.getReference("sensors")

    /** Writes a sensor reading to Firebase Realtime Database for history. */
    suspend fun saveSensorReading(sensor: SensorEntity) {
        sensorsRef
            .child(sensor.id)
            .child(sensor.timestamp.toString())
            .setValue(sensor)
            .await()
    }

    /** Streams the latest snapshot of all sensors from Firebase. */
    fun observeSensors(): Flow<List<SensorEntity>> = callbackFlow {
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val sensors = snapshot.children.mapNotNull {
                    it.getValue(SensorEntity::class.java)
                }
                trySend(sensors)
            }
            override fun onCancelled(error: DatabaseError) {
                close(error.toException())
            }
        }
        sensorsRef.addValueEventListener(listener)
        awaitClose { sensorsRef.removeEventListener(listener) }
    }
}
