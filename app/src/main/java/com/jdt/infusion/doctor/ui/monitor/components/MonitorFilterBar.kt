package com.jdt.infusion.doctor.ui.monitor.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jdt.infusion.doctor.model.MonitorFilter

@Composable
fun MonitorFilterBar(
    selectedFilter: MonitorFilter,
    onFilterSelected: (MonitorFilter) -> Unit,
    totalCount: Int,
    activeCount: Int,
    alarmCount: Int,
    pendingEndCount: Int,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(Color(0xFFF7F9FB))
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        FilterChipItem(
            text = "全部",
            count = totalCount,
            isSelected = selectedFilter == MonitorFilter.ALL,
            onClick = { onFilterSelected(MonitorFilter.ALL) }
        )

        FilterChipItem(
            text = "运行中",
            count = activeCount,
            isSelected = selectedFilter == MonitorFilter.RUNNING,
            onClick = { onFilterSelected(MonitorFilter.RUNNING) }
        )

        FilterChipItem(
            text = "报警",
            count = alarmCount,
            isSelected = selectedFilter == MonitorFilter.ALARM,
            onClick = { onFilterSelected(MonitorFilter.ALARM) },
            isAlarm = true
        )

        FilterChipItem(
            text = "待结束",
            count = pendingEndCount,
            isSelected = selectedFilter == MonitorFilter.PENDING_END,
            onClick = { onFilterSelected(MonitorFilter.PENDING_END) }
        )

        FilterChipItem(
            text = "提醒",
            count = null,
            isSelected = selectedFilter == MonitorFilter.REMINDER,
            onClick = { onFilterSelected(MonitorFilter.REMINDER) }
        )

        FilterChipItem(
            text = "居家照护",
            count = null,
            isSelected = selectedFilter == MonitorFilter.HOME_CARE,
            onClick = { onFilterSelected(MonitorFilter.HOME_CARE) }
        )

        FilterChipItem(
            text = "患者异常",
            count = null,
            isSelected = selectedFilter == MonitorFilter.PATIENT_ABNORMAL,
            onClick = { onFilterSelected(MonitorFilter.PATIENT_ABNORMAL) }
        )
    }
}

@Composable
fun FilterChipItem(
    text: String,
    count: Int?,
    isSelected: Boolean,
    onClick: () -> Unit,
    isAlarm: Boolean = false
) {
    val bg = if (isSelected) Color(0xFFD1E4FF) else Color.White
    val borderCol = if (isSelected) Color(0xFFADC9EB) else Color(0xFFE2E8F0)
    val textCol = if (isSelected) {
        if (isAlarm) Color(0xFFBA1A1A) else Color(0xFF001D36)
    } else {
        if (isAlarm) Color(0xFFBA1A1A) else Color(0xFF475569)
    }
    val fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(bg)
            .border(1.dp, borderCol, RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 8.dp)
    ) {
        if (isAlarm) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFBA1A1A))
            )
            Spacer(modifier = Modifier.width(6.dp))
        }

        Text(
            text = text,
            color = textCol,
            fontSize = 13.sp,
            fontWeight = fontWeight
        )

        if (count != null) {
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = count.toString(),
                color = textCol.copy(alpha = 0.6f),
                fontSize = 11.sp,
                fontWeight = FontWeight.Normal
            )
        }
    }
}
