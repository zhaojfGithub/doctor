package com.jdt.infusion.doctor.data.utils

import com.jdt.infusion.doctor.model.AlarmType
import com.jdt.infusion.doctor.model.DeviceStatus
import com.jdt.infusion.doctor.model.InfusionDisplayState
import com.jdt.infusion.doctor.model.InfusionRecord

object InfusionCalculator {

    fun calculateProgress(volumeInfused: Double, volumeTotal: Double): Double {
        if (volumeTotal <= 0.0) return 0.0
        val infused = if (volumeInfused < 0.0) 0.0 else volumeInfused
        val progress = infused / volumeTotal
        return progress.coerceIn(0.0, 1.0)
    }

    fun calculateRemainingVolume(volumeInfused: Double, volumeTotal: Double): Double {
        val remaining = volumeTotal - volumeInfused
        return if (remaining < 0.0) 0.0 else remaining
    }

    fun calculateRemainingMinutes(volumeInfused: Double, volumeTotal: Double, infusionRate: Double): Double? {
        if (infusionRate <= 0.0) return null
        val remainingVol = calculateRemainingVolume(volumeInfused, volumeTotal)
        val minutes = (remainingVol / infusionRate) * 60.0
        return if (minutes < 0.0) 0.0 else minutes
    }

    fun isPendingEnd(record: InfusionRecord): Boolean {
        // Exclude: 已结束, 未绑定物理泵, 设备冲突, 无线中断
        if (record.status == DeviceStatus.FINISHED) return false
        if (!record.isDeviceBound) return false
        if (record.hasDeviceConflict) return false
        if (!record.dataConnectionStatus || record.alarmType == AlarmType.WIRELESS_DISCONNECTED) return false
        
        val progress = calculateProgress(record.volumeInfused, record.volumeTotal)
        if (progress >= 1.0) return true
        
        val remainingMinutes = calculateRemainingMinutes(record.volumeInfused, record.volumeTotal, record.infusionRate)
        return if (remainingMinutes != null) {
            remainingMinutes in 0.0..300.0
        } else {
            false
        }
    }

    fun isStaleData(lastUpdateTime: Long, currentTime: Long): Boolean {
        return (currentTime - lastUpdateTime) > 2 * 60 * 1000 // > 2 minutes
    }

    fun resolveDisplayState(record: InfusionRecord, currentTime: Long): InfusionDisplayState {
        // Priority:
        // 1. 设备冲突
        if (record.hasDeviceConflict) {
            return InfusionDisplayState.DEVICE_CONFLICT
        }
        
        // 2. 严重报警 (Exclude wireless disconnect, which has its own status, and finished)
        if (record.alarmType != AlarmType.NONE && 
            record.alarmType != AlarmType.WIRELESS_DISCONNECTED &&
            record.alarmType != AlarmType.INFUSION_FINISHED) {
            return InfusionDisplayState.CRITICAL_ALARM
        }
        
        // If alarmType is INFUSION_FINISHED, it's also a critical alarm unless the status is already FINISHED
        if (record.alarmType == AlarmType.INFUSION_FINISHED && record.status != DeviceStatus.FINISHED) {
            return InfusionDisplayState.CRITICAL_ALARM
        }
        
        // 3. 无线中断 (Disconnected)
        if (!record.dataConnectionStatus || record.alarmType == AlarmType.WIRELESS_DISCONNECTED || isStaleData(record.lastUpdateTime, currentTime)) {
            return InfusionDisplayState.DISCONNECTED
        }
        
        // 4. 未绑定设备
        if (!record.isDeviceBound) {
            return InfusionDisplayState.UNBOUND
        }
        
        // 5. 已结束
        if (record.status == DeviceStatus.FINISHED || calculateProgress(record.volumeInfused, record.volumeTotal) >= 1.0) {
            return InfusionDisplayState.FINISHED
        }
        
        // 6. 暂停
        if (record.status == DeviceStatus.PAUSED) {
            return InfusionDisplayState.PAUSED
        }
        
        // 7. 低电量 (Battery low: 1% to 20%)
        // Note: 0% is BATTERY_DEPLETED alarm, which goes to CRITICAL_ALARM.
        if (record.batteryLevel in 1..20) {
            return InfusionDisplayState.LOW_BATTERY
        }
        
        // 8. 待结束
        if (isPendingEnd(record)) {
            return InfusionDisplayState.PENDING_END
        }
        
        // 9. 正常运行
        if (record.status == DeviceStatus.RUNNING || record.status == DeviceStatus.POWER_ON) {
            return InfusionDisplayState.RUNNING
        }
        
        return InfusionDisplayState.UNKNOWN
    }
}
