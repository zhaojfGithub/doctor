package com.jdt.infusion.doctor.data.local

import com.jdt.infusion.doctor.model.InfusionRecord

object InfusionMapper {

    fun mapToDomain(entity: InfusionEntity): InfusionRecord {
        return InfusionRecord(
            id = entity.id,
            inpatientNumber = entity.inpatientNumber,
            patientName = entity.patientName,
            gender = entity.gender,
            age = entity.age,
            wardId = entity.wardId,
            wardName = entity.wardName,
            bedNumber = entity.bedNumber,
            doctorName = entity.doctorName,
            deviceType = entity.deviceType,
            pumpAlias = entity.pumpAlias,
            productNumber = entity.productNumber,
            medicineName = entity.medicineName,
            prescriptionText = entity.prescriptionText,
            punctureMethod = entity.punctureMethod,
            status = entity.status,
            alarmType = entity.alarmType,
            alarmProcessingStatus = entity.alarmProcessingStatus,
            volumeTotal = entity.volumeTotal,
            volumeInfused = entity.volumeInfused,
            infusionRate = entity.infusionRate,
            batteryLevel = entity.batteryLevel,
            signalStrength = entity.signalStrength,
            runningPressure = entity.runningPressure,
            isHomeCare = entity.isHomeCare,
            isPatientAbnormal = entity.isPatientAbnormal,
            isDeviceBound = entity.isDeviceBound,
            hasDeviceConflict = entity.hasDeviceConflict,
            startTime = entity.startTime,
            lastUpdateTime = entity.lastUpdateTime,
            dataConnectionStatus = entity.dataConnectionStatus
        )
    }

    fun mapToEntity(domain: InfusionRecord): InfusionEntity {
        return InfusionEntity(
            id = domain.id,
            inpatientNumber = domain.inpatientNumber,
            patientName = domain.patientName,
            gender = domain.gender,
            age = domain.age,
            wardId = domain.wardId,
            wardName = domain.wardName,
            bedNumber = domain.bedNumber,
            doctorName = domain.doctorName,
            deviceType = domain.deviceType,
            pumpAlias = domain.pumpAlias,
            productNumber = domain.productNumber,
            medicineName = domain.medicineName,
            prescriptionText = domain.prescriptionText,
            punctureMethod = domain.punctureMethod,
            status = domain.status,
            alarmType = domain.alarmType,
            alarmProcessingStatus = domain.alarmProcessingStatus,
            volumeTotal = domain.volumeTotal,
            volumeInfused = domain.volumeInfused,
            infusionRate = domain.infusionRate,
            batteryLevel = domain.batteryLevel,
            signalStrength = domain.signalStrength,
            runningPressure = domain.runningPressure,
            isHomeCare = domain.isHomeCare,
            isPatientAbnormal = domain.isPatientAbnormal,
            isDeviceBound = domain.isDeviceBound,
            hasDeviceConflict = domain.hasDeviceConflict,
            startTime = domain.startTime,
            lastUpdateTime = domain.lastUpdateTime,
            dataConnectionStatus = domain.dataConnectionStatus
        )
    }
}
