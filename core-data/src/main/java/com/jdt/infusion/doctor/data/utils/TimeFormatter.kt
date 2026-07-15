package com.jdt.infusion.doctor.data.utils

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object TimeFormatter {

    fun formatRelativeTime(timestamp: Long): String {
        val current = System.currentTimeMillis()
        val diff = current - timestamp
        
        if (diff < 0) {
            val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
            return sdf.format(Date(timestamp))
        }

        val seconds = diff / 1000
        val minutes = seconds / 60

        return when {
            seconds < 15 -> "刚刚"
            seconds < 60 -> "${seconds} 秒前"
            minutes < 60 -> "${minutes} 分钟前"
            else -> {
                val calCurrent = Calendar.getInstance()
                calCurrent.timeInMillis = current
                
                val calMsg = Calendar.getInstance()
                calMsg.timeInMillis = timestamp

                val isSameYear = calCurrent.get(Calendar.YEAR) == calMsg.get(Calendar.YEAR)
                val isSameDay = isSameYear && calCurrent.get(Calendar.DAY_OF_YEAR) == calMsg.get(Calendar.DAY_OF_YEAR)
                
                val sdfTime = SimpleDateFormat("HH:mm", Locale.getDefault())
                val timeStr = sdfTime.format(Date(timestamp))

                if (isSameDay) {
                    "今天 $timeStr"
                } else {
                    // Set calendar to yesterday
                    val calYesterday = Calendar.getInstance()
                    calYesterday.timeInMillis = current
                    calYesterday.add(Calendar.DAY_OF_YEAR, -1)
                    val isYesterday = calYesterday.get(Calendar.YEAR) == calMsg.get(Calendar.YEAR) && 
                            calYesterday.get(Calendar.DAY_OF_YEAR) == calMsg.get(Calendar.DAY_OF_YEAR)
                    
                    if (isYesterday) {
                        "昨天 $timeStr"
                    } else if (isSameYear) {
                        val sdfMD = SimpleDateFormat("MM-dd HH:mm", Locale.getDefault())
                        sdfMD.format(Date(timestamp))
                    } else {
                        val sdfYMD = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
                        sdfYMD.format(Date(timestamp))
                    }
                }
            }
        }
    }
}
