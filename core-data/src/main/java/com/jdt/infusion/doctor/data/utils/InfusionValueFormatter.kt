package com.jdt.infusion.doctor.data.utils

import java.util.Locale

object InfusionValueFormatter {

    fun formatVolume(volume: Double?): String {
        if (volume == null) return "0.0 mL"
        return String.format(Locale.US, "%.1f mL", volume)
    }

    fun formatRate(rate: Double?): String {
        if (rate == null) return "0.0 mL/h"
        return String.format(Locale.US, "%.1f mL/h", rate)
    }

    fun formatPressure(pressure: Double?): String {
        if (pressure == null) return "0.0 kPa"
        return String.format(Locale.US, "%.1f kPa", pressure)
    }

    fun formatPercentage(percentage: Double?): String {
        if (percentage == null) return "0.0%"
        return String.format(Locale.US, "%.1f%%", percentage)
    }

    fun formatDuration(startTime: Long?, lastUpdateTime: Long): String {
        if (startTime == null || startTime <= 0) return "0分钟"
        val diffMs = lastUpdateTime - startTime
        if (diffMs <= 0) return "0分钟"
        val totalMinutes = diffMs / 60000
        val hours = totalMinutes / 60
        val minutes = totalMinutes % 60
        return if (hours > 0) {
            "${hours}小时${minutes}分钟"
        } else {
            "${minutes}分钟"
        }
    }

    fun formatRemainingTime(remainingMinutes: Double?): String {
        if (remainingMinutes == null || remainingMinutes.isInfinite() || remainingMinutes.isNaN() || remainingMinutes <= 0) {
            return "无法计算"
        }
        val totalMinutes = remainingMinutes.toLong()
        val hours = totalMinutes / 60
        val minutes = totalMinutes % 60
        return if (hours > 0) {
            "${hours}小时${minutes}分钟"
        } else {
            "${minutes}分钟"
        }
    }
}
