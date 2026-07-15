package com.jdt.infusion.doctor.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "telemetry_records",
    indices = [
        Index("infusionRecordId"),
        Index("receivedAt")
    ]
)
data class TelemetryEntity(
    @PrimaryKey val id: String,
    val infusionRecordId: String,
    val receivedAt: Long,
    val remainingVolume: Double,
    val infusedVolume: Double,
    val batteryLevel: Int,
    val infusionRate: Double,
    val runningPressure: Double?,
    val signalStrength: Int,
    val reminderText: String?
)
