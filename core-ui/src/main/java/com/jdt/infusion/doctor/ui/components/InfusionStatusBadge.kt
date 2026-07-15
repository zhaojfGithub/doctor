package com.jdt.infusion.doctor.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Help
import androidx.compose.material.icons.filled.LinkOff
import androidx.compose.material.icons.filled.PauseCircle
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.jdt.infusion.doctor.model.InfusionDisplayState
import com.jdt.infusion.doctor.ui.theme.*

@Composable
fun InfusionStatusBadge(
    displayState: InfusionDisplayState,
    alarmLabel: String? = null,
    modifier: Modifier = Modifier
) {
    val (text, icon, bgColor, textColor) = when (displayState) {
        InfusionDisplayState.DEVICE_CONFLICT -> Quadruple(
            "设备冲突",
            Icons.Default.Block,
            ColorConflictPurple.copy(alpha = 0.12f),
            ColorConflictPurple
        )
        InfusionDisplayState.CRITICAL_ALARM -> Quadruple(
            alarmLabel ?: "严重报警",
            Icons.Default.Error,
            ColorCriticalRed.copy(alpha = 0.12f),
            ColorCriticalRed
        )
        InfusionDisplayState.DISCONNECTED -> Quadruple(
            "无线中断",
            Icons.Default.WifiOff,
            ColorOfflineGray.copy(alpha = 0.12f),
            ColorOfflineGray
        )
        InfusionDisplayState.UNBOUND -> Quadruple(
            "未绑定设备",
            Icons.Default.LinkOff,
            ColorOfflineGray.copy(alpha = 0.12f),
            ColorOfflineGray
        )
        InfusionDisplayState.FINISHED -> Quadruple(
            "已结束",
            Icons.Default.CheckCircle,
            ColorSuccessGreen.copy(alpha = 0.12f),
            ColorSuccessGreen
        )
        InfusionDisplayState.PAUSED -> Quadruple(
            "暂停中",
            Icons.Default.PauseCircle,
            ColorWarningOrange.copy(alpha = 0.12f),
            ColorWarningOrange
        )
        InfusionDisplayState.LOW_BATTERY -> Quadruple(
            "设备低电量",
            Icons.Default.Warning,
            ColorWarningOrange.copy(alpha = 0.12f),
            ColorWarningOrange
        )
        InfusionDisplayState.PENDING_END -> Quadruple(
            "待结束",
            Icons.Default.Schedule,
            ColorMutedBlue.copy(alpha = 0.12f),
            ColorMutedBlue
        )
        InfusionDisplayState.RUNNING -> Quadruple(
            "运行中",
            Icons.Default.PlayCircle,
            ColorSuccessGreen.copy(alpha = 0.12f),
            ColorSuccessGreen
        )
        InfusionDisplayState.UNKNOWN -> Quadruple(
            "未知状态",
            Icons.Default.Help,
            ColorOfflineGray.copy(alpha = 0.12f),
            ColorOfflineGray
        )
    }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(bgColor)
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = text,
            tint = textColor,
            modifier = Modifier.width(16.dp)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = text,
            color = textColor,
            style = MaterialTheme.typography.labelMedium
        )
    }
}

private data class Quadruple<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
