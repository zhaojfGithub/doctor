package com.jdt.infusion.doctor.data.local

import com.jdt.infusion.doctor.model.TelemetryRecord

object TelemetryMapper {
    fun mapToDomain(entity: TelemetryEntity): TelemetryRecord {
        return TelemetryRecord(
            id = entity.id,
            infusionRecordId = entity.infusionRecordId,
            receivedAt = entity.receivedAt,
            remainingVolume = entity.remainingVolume,
            infusedVolume = entity.infusedVolume,
            batteryLevel = entity.batteryLevel,
            infusionRate = entity.infusionRate,
            runningPressure = entity.runningPressure,
            signalStrength = entity.signalStrength,
            reminderText = entity.reminderText
        )
    }

    fun mapToEntity(domain: TelemetryRecord): TelemetryEntity {
        return TelemetryEntity(
            id = domain.id,
            infusionRecordId = domain.infusionRecordId,
            receivedAt = domain.receivedAt,
            remainingVolume = domain.remainingVolume,
            infusedVolume = domain.infusedVolume,
            batteryLevel = domain.batteryLevel,
            infusionRate = domain.infusionRate,
            runningPressure = domain.runningPressure,
            signalStrength = domain.signalStrength,
            reminderText = domain.reminderText
        )
    }
}
