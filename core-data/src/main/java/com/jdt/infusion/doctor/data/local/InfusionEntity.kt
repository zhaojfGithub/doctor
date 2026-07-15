package com.jdt.infusion.doctor.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.jdt.infusion.doctor.model.AlarmProcessingStatus
import com.jdt.infusion.doctor.model.AlarmType
import com.jdt.infusion.doctor.model.DeviceStatus

@Entity(
    tableName = "infusion_records",
    indices = [
        Index("wardId"),
        Index("bedNumber"),
        Index("status"),
        Index("alarmType"),
        Index("lastUpdateTime")
    ]
)
data class InfusionEntity(
    @PrimaryKey val id: String,
    val inpatientNumber: String,
    val patientName: String,
    val gender: String?,
    val age: Int?,
    val wardId: String,
    val wardName: String,
    val bedNumber: String,
    val doctorName: String?,
    val deviceType: String?,
    val pumpAlias: String?,
    val productNumber: String?,
    val medicineName: String?,
    val prescriptionText: String?,
    val punctureMethod: String?,
    val status: DeviceStatus,
    val alarmType: AlarmType,
    val alarmProcessingStatus: AlarmProcessingStatus,
    val volumeTotal: Double,
    val volumeInfused: Double,
    val infusionRate: Double,
    val batteryLevel: Int,
    val signalStrength: Int,
    val runningPressure: Double?,
    val isHomeCare: Boolean,
    val isPatientAbnormal: Boolean,
    val isDeviceBound: Boolean,
    val hasDeviceConflict: Boolean,
    val startTime: Long?,
    val lastUpdateTime: Long,
    val dataConnectionStatus: Boolean
)
