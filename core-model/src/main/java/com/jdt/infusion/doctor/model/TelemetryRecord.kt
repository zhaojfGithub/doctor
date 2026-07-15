package com.jdt.infusion.doctor.model

data class TelemetryRecord(
    val id: String,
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
