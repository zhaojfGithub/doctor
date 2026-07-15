package com.jdt.infusion.doctor.model

enum class DeviceStatus {
    OUT_OF_SERVICE,
    PAUSED,
    POWER_ON,
    RUNNING,
    FINISHED
}

enum class AlarmType {
    NONE,
    INFUSION_FINISHED,
    BATTERY_DEPLETED,
    AIR_BUBBLE,
    OCCLUSION,
    WIRELESS_DISCONNECTED
}

enum class AlarmProcessingStatus {
    UNPROCESSED,
    PROCESSING,
    MUTED,
    RESOLVED,
    PROCESSED
}

enum class MonitorFilter {
    ALL,
    RUNNING,
    PENDING_END,
    ALARM,
    REMINDER,
    HOME_CARE,
    PATIENT_ABNORMAL
}

enum class MonitorSort {
    BED_NUMBER,
    INPATIENT_NUMBER,
    MONITOR_DURATION,
    REMAINING_TIME,
    PROGRESS
}

enum class InfusionDisplayState {
    DEVICE_CONFLICT,
    CRITICAL_ALARM,
    DISCONNECTED,
    UNBOUND,
    FINISHED,
    PAUSED,
    LOW_BATTERY,
    PENDING_END,
    RUNNING,
    UNKNOWN
}
