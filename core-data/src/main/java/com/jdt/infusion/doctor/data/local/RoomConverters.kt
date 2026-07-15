package com.jdt.infusion.doctor.data.local

import androidx.room.TypeConverter
import com.jdt.infusion.doctor.model.AlarmProcessingStatus
import com.jdt.infusion.doctor.model.AlarmType
import com.jdt.infusion.doctor.model.DeviceStatus

class RoomConverters {

    @TypeConverter
    fun fromDeviceStatus(value: DeviceStatus): String {
        return value.name
    }

    @TypeConverter
    fun toDeviceStatus(value: String): DeviceStatus {
        return try {
            DeviceStatus.valueOf(value)
        } catch (e: Exception) {
            DeviceStatus.OUT_OF_SERVICE
        }
    }

    @TypeConverter
    fun fromAlarmType(value: AlarmType): String {
        return value.name
    }

    @TypeConverter
    fun toAlarmType(value: String): AlarmType {
        return try {
            AlarmType.valueOf(value)
        } catch (e: Exception) {
            AlarmType.NONE
        }
    }

    @TypeConverter
    fun fromAlarmProcessingStatus(value: AlarmProcessingStatus): String {
        return value.name
    }

    @TypeConverter
    fun toAlarmProcessingStatus(value: String): AlarmProcessingStatus {
        return try {
            AlarmProcessingStatus.valueOf(value)
        } catch (e: Exception) {
            AlarmProcessingStatus.UNPROCESSED
        }
    }
}
