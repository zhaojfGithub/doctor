package com.jdt.infusion.doctor.data.repository

import android.util.Log
import com.jdt.infusion.doctor.data.local.InfusionDao
import com.jdt.infusion.doctor.data.local.TelemetryDao
import com.jdt.infusion.doctor.data.local.TelemetryEntity
import com.jdt.infusion.doctor.model.AlarmProcessingStatus
import com.jdt.infusion.doctor.model.AlarmType
import com.jdt.infusion.doctor.model.DeviceStatus
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MockRealtimeDataSource @Inject constructor(
    private val infusionDao: InfusionDao,
    private val telemetryDao: TelemetryDao
) {
    private val job = SupervisorJob()
    private val scope = CoroutineScope(Dispatchers.IO + job)
    private var isRunning = false
    private var stepCount = 0

    fun startSimulation() {
        synchronized(this) {
            if (isRunning) return
            isRunning = true
        }
        scope.launch {
            while (true) {
                delay(3000)
                try {
                    simulateStep()
                } catch (e: Exception) {
                    Log.e("Simulation", "Error in simulation", e)
                }
            }
        }
    }

    private suspend fun simulateStep() {
        val records = infusionDao.getAll()
        if (records.isEmpty()) return

        stepCount++
        val updatedEntities = records.map { entity ->
            // Constraint: Non-running state records absolutely do not have their volume increased or telemetry written.
            if (entity.status != DeviceStatus.RUNNING) {
                return@map entity
            }

            // Calculate increment based on 3 seconds: Rate / 1200.0
            val increment = entity.infusionRate / 1200.0
            var newVolumeInfused = entity.volumeInfused + increment
            var newStatus = entity.status
            var newAlarmType = entity.alarmType
            var newAlarmProcessingStatus = entity.alarmProcessingStatus
            var newRunningPressure = entity.runningPressure ?: 12.0

            // If infusion completes
            if (newVolumeInfused >= entity.volumeTotal) {
                newVolumeInfused = entity.volumeTotal
                newStatus = DeviceStatus.FINISHED
                newAlarmType = AlarmType.INFUSION_FINISHED
                newAlarmProcessingStatus = AlarmProcessingStatus.UNPROCESSED
            } else if (entity.alarmType == AlarmType.NONE) {
                // Random physical fault simulation (1% probability per 3 seconds loop)
                if (Math.random() < 0.01) {
                    val faultType = if (Math.random() < 0.5) AlarmType.OCCLUSION else AlarmType.AIR_BUBBLE
                    newAlarmType = faultType
                    newAlarmProcessingStatus = AlarmProcessingStatus.UNPROCESSED
                    newRunningPressure = if (faultType == AlarmType.OCCLUSION) 35.0 else 12.0
                }
            }

            val newBatteryLevel = if (stepCount % 15 == 0 && entity.batteryLevel > 0) {
                entity.batteryLevel - 1
            } else {
                entity.batteryLevel
            }

            val updatedEntity = entity.copy(
                volumeInfused = newVolumeInfused,
                status = newStatus,
                alarmType = newAlarmType,
                alarmProcessingStatus = newAlarmProcessingStatus,
                batteryLevel = newBatteryLevel,
                runningPressure = newRunningPressure,
                lastUpdateTime = System.currentTimeMillis()
            )

            // Insert a telemetry record for RUNNING records
            val isWirelessDisconnected = entity.alarmType == AlarmType.WIRELESS_DISCONNECTED || entity.signalStrength == 0
            if (!isWirelessDisconnected) {
                val telemetryId = "tel_${UUID.randomUUID()}"
                val telemetry = TelemetryEntity(
                    id = telemetryId,
                    infusionRecordId = entity.id,
                    receivedAt = System.currentTimeMillis(),
                    remainingVolume = updatedEntity.volumeTotal - updatedEntity.volumeInfused,
                    infusedVolume = updatedEntity.volumeInfused,
                    batteryLevel = updatedEntity.batteryLevel,
                    infusionRate = updatedEntity.infusionRate,
                    runningPressure = updatedEntity.runningPressure,
                    signalStrength = updatedEntity.signalStrength,
                    reminderText = when {
                        updatedEntity.status == DeviceStatus.FINISHED -> "输注已完成"
                        updatedEntity.alarmType != AlarmType.NONE -> "设备存在异常报警: ${updatedEntity.alarmType}"
                        updatedEntity.batteryLevel < 20 -> "设备电量偏低，请及时充电"
                        updatedEntity.volumeTotal - updatedEntity.volumeInfused < 50.0 -> "输注即将结束，剩余量不足50ml"
                        else -> null
                    }
                )
                telemetryDao.insert(telemetry)
                telemetryDao.deleteOldRecords(entity.id, 100)
            }

            updatedEntity
        }

        infusionDao.insertAll(updatedEntities)
    }
}
