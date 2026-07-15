package com.jdt.infusion.doctor.ui.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jdt.infusion.doctor.data.repository.InfusionRepository
import com.jdt.infusion.doctor.data.repository.TelemetryRepository
import com.jdt.infusion.doctor.model.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface DetailUiState {
    object Loading : DetailUiState
    data class Success(
        val record: InfusionRecord,
        val telemetryHistory: List<TelemetryRecord>
    ) : DetailUiState
    data class Error(val message: String) : DetailUiState
}

@HiltViewModel
class InfusionDetailViewModel @Inject constructor(
    private val infusionRepository: InfusionRepository,
    private val telemetryRepository: TelemetryRepository
) : ViewModel() {

    fun getUiState(infusionId: String): StateFlow<DetailUiState> {
        return combine(
            infusionRepository.observeRecordById(infusionId),
            telemetryRepository.observeTelemetryByInfusionId(infusionId)
        ) { record, history ->
            if (record != null) {
                DetailUiState.Success(record, history)
            } else {
                DetailUiState.Error("找不到该输注记录")
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = DetailUiState.Loading
        )
    }

    fun silenceAlarm(recordId: String) {
        viewModelScope.launch {
            infusionRepository.getRecordById(recordId)?.let { record ->
                val updated = record.copy(
                    alarmProcessingStatus = AlarmProcessingStatus.MUTED,
                    alarmType = if (record.alarmType == AlarmType.WIRELESS_DISCONNECTED) AlarmType.NONE else record.alarmType,
                    dataConnectionStatus = true,
                    lastUpdateTime = System.currentTimeMillis()
                )
                infusionRepository.updateRecord(updated)
            }
        }
    }

    fun resolveAlarm(recordId: String) {
        viewModelScope.launch {
            infusionRepository.getRecordById(recordId)?.let { record ->
                val updated = record.copy(
                    alarmType = AlarmType.NONE,
                    alarmProcessingStatus = AlarmProcessingStatus.RESOLVED,
                    dataConnectionStatus = true,
                    runningPressure = if (record.alarmType == AlarmType.OCCLUSION) 12.0 else record.runningPressure,
                    lastUpdateTime = System.currentTimeMillis()
                )
                infusionRepository.updateRecord(updated)
            }
        }
    }

    fun bindDevice(recordId: String, pumpAlias: String, productNumber: String, deviceType: String) {
        viewModelScope.launch {
            infusionRepository.getRecordById(recordId)?.let { record ->
                val allRecords = infusionRepository.observeRecords().first()
                val isConflicting = allRecords.any { it.isDeviceBound && it.productNumber == productNumber && it.id != recordId }

                val updated = record.copy(
                    isDeviceBound = true,
                    pumpAlias = pumpAlias,
                    productNumber = productNumber,
                    deviceType = deviceType,
                    hasDeviceConflict = isConflicting,
                    dataConnectionStatus = true,
                    signalStrength = 4,
                    batteryLevel = 90,
                    runningPressure = 12.5,
                    lastUpdateTime = System.currentTimeMillis()
                )
                infusionRepository.updateRecord(updated)

                if (isConflicting) {
                    allRecords.filter { it.isDeviceBound && it.productNumber == productNumber && it.id != recordId }.forEach { otherRecord ->
                        infusionRepository.updateRecord(otherRecord.copy(hasDeviceConflict = true))
                    }
                }
            }
        }
    }

    fun unbindDevice(recordId: String) {
        viewModelScope.launch {
            infusionRepository.getRecordById(recordId)?.let { record ->
                val updated = record.copy(
                    isDeviceBound = false,
                    pumpAlias = null,
                    productNumber = null,
                    deviceType = null,
                    runningPressure = null,
                    signalStrength = 0,
                    hasDeviceConflict = false,
                    lastUpdateTime = System.currentTimeMillis()
                )
                infusionRepository.updateRecord(updated)
            }
        }
    }

    fun associatePrescription(
        recordId: String,
        medicineName: String,
        prescriptionText: String,
        volumeTotal: Double,
        infusionRate: Double,
        punctureMethod: String
    ) {
        viewModelScope.launch {
            infusionRepository.getRecordById(recordId)?.let { record ->
                val updated = record.copy(
                    medicineName = medicineName,
                    prescriptionText = prescriptionText,
                    volumeTotal = volumeTotal,
                    volumeInfused = 0.0,
                    infusionRate = infusionRate,
                    punctureMethod = punctureMethod,
                    status = DeviceStatus.RUNNING,
                    startTime = System.currentTimeMillis(),
                    lastUpdateTime = System.currentTimeMillis()
                )
                infusionRepository.updateRecord(updated)
            }
        }
    }

    fun resolveConflict(recordId: String) {
        viewModelScope.launch {
            infusionRepository.getRecordById(recordId)?.let { record ->
                if (record.hasDeviceConflict) {
                    val updated = record.copy(
                        hasDeviceConflict = false,
                        productNumber = "PUMP-2026-REG-" + (100..999).random()
                    )
                    infusionRepository.updateRecord(updated)

                    val allRecords = infusionRepository.observeRecords().first()
                    val sameProductRecords = allRecords.filter { it.isDeviceBound && it.productNumber == record.productNumber && it.id != recordId }
                    if (sameProductRecords.size <= 1) {
                        sameProductRecords.forEach { other ->
                            infusionRepository.updateRecord(other.copy(hasDeviceConflict = false))
                        }
                    }
                }
            }
        }
    }

    fun simulateAlarm(recordId: String, alarmType: AlarmType) {
        viewModelScope.launch {
            infusionRepository.getRecordById(recordId)?.let { record ->
                val updated = record.copy(
                    alarmType = alarmType,
                    alarmProcessingStatus = AlarmProcessingStatus.UNPROCESSED,
                    runningPressure = if (alarmType == AlarmType.OCCLUSION) 38.2 else record.runningPressure,
                    signalStrength = if (alarmType == AlarmType.WIRELESS_DISCONNECTED) 0 else record.signalStrength,
                    dataConnectionStatus = alarmType != AlarmType.WIRELESS_DISCONNECTED,
                    lastUpdateTime = System.currentTimeMillis()
                )
                infusionRepository.updateRecord(updated)
            }
        }
    }
}
