package com.jdt.infusion.doctor.ui.monitor.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jdt.infusion.doctor.data.utils.InfusionCalculator
import com.jdt.infusion.doctor.model.AlarmType
import com.jdt.infusion.doctor.model.InfusionDisplayState
import com.jdt.infusion.doctor.model.InfusionRecord
import com.jdt.infusion.doctor.ui.components.BatteryIndicator
import com.jdt.infusion.doctor.ui.components.InfusionStatusBadge
import com.jdt.infusion.doctor.ui.components.SignalIndicator

@Composable
fun InfusionRecordCard(
    record: InfusionRecord,
    isMultiBedMode: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val currentTime = System.currentTimeMillis()
    val displayState = InfusionCalculator.resolveDisplayState(record, currentTime)
    val progress = InfusionCalculator.calculateProgress(record.volumeInfused, record.volumeTotal)
    val remainingMinutes = InfusionCalculator.calculateRemainingMinutes(record.volumeInfused, record.volumeTotal, record.infusionRate)

    val (cardBorderColor, bedBg, bedTextCol) = when (displayState) {
        InfusionDisplayState.DEVICE_CONFLICT -> Triple(
            Color(0xFFE9D5FF), 
            Color(0xFFF3E8FF), 
            Color(0xFF581C87)  
        )
        InfusionDisplayState.CRITICAL_ALARM -> Triple(
            Color(0xFFFFDAD6), 
            Color(0xFFFFDAD6), 
            Color(0xFF410002)  
        )
        InfusionDisplayState.LOW_BATTERY, InfusionDisplayState.PAUSED -> Triple(
            Color(0xFFFFECB3), 
            Color(0xFFFFF8E1), 
            Color(0xFF7D5800)  
        )
        else -> Triple(
            Color(0xFFE2E8F0), 
            Color(0xFFE3F2FD), 
            Color(0xFF001E2F)  
        )
    }

    if (isMultiBedMode) {
        Card(
            modifier = modifier
                .fillMaxWidth()
                .border(1.dp, cardBorderColor, RoundedCornerShape(20.dp))
                .clickable { onClick() },
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(20.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(bedBg),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = record.bedNumber.takeLast(2),
                            color = bedTextCol,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }
                    
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(RoundedCornerShape(5.dp))
                            .background(
                                when (displayState) {
                                    InfusionDisplayState.DEVICE_CONFLICT -> Color(0xFF6A1B9A)
                                    InfusionDisplayState.CRITICAL_ALARM -> Color(0xFFBA1A1A)
                                    InfusionDisplayState.LOW_BATTERY, InfusionDisplayState.PAUSED -> Color(0xFFE65100)
                                    InfusionDisplayState.RUNNING -> Color(0xFF2E7D32)
                                    InfusionDisplayState.FINISHED -> Color(0xFF2E7D32)
                                    else -> Color(0xFF757575)
                                }
                            )
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = record.patientName,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = Color(0xFF0F172A)
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = record.medicineName ?: "未绑定药品",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = Color(0xFF64748B),
                            fontSize = 11.sp
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    LinearProgressIndicator(
                        progress = progress.toFloat(),
                        color = when (displayState) {
                            InfusionDisplayState.CRITICAL_ALARM -> Color(0xFFBA1A1A)
                            InfusionDisplayState.LOW_BATTERY, InfusionDisplayState.PAUSED -> Color(0xFFE65100)
                            else -> Color(0xFF0061A4)
                        },
                        trackColor = Color(0xFFF1F5F9),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp))
                    )
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${(progress * 100).toInt()}%",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF334155),
                                fontSize = 10.sp
                            )
                        )
                        
                        Text(
                            text = if (remainingMinutes != null) {
                                "${remainingMinutes.toInt()}分"
                            } else "--",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF334155),
                                fontSize = 10.sp
                            )
                        )
                    }
                }
            }
        }
    } else {
        Card(
            modifier = modifier
                .fillMaxWidth()
                .border(1.dp, cardBorderColor, RoundedCornerShape(24.dp))
                .clickable { onClick() },
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(24.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(bedBg),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = record.bedNumber,
                                    color = bedTextCol,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    lineHeight = 16.sp
                                )
                                Text(
                                    text = "床",
                                    color = bedTextCol.copy(alpha = 0.7f),
                                    fontSize = 9.sp,
                                    lineHeight = 10.sp
                                )
                            }
                        }

                        Column {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = record.patientName,
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 18.sp,
                                        color = Color(0xFF0F172A)
                                    )
                                )
                                Text(
                                    text = "ID: ${record.inpatientNumber}",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = Color(0xFF64748B),
                                        fontSize = 12.sp
                                    )
                                )
                                
                                if (record.isHomeCare) {
                                    Icon(
                                        imageVector = Icons.Default.Home,
                                        contentDescription = "居家照护",
                                        tint = Color(0xFF0284C7),
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                if (record.isPatientAbnormal) {
                                    Icon(
                                        imageVector = Icons.Default.NotificationsActive,
                                        contentDescription = "患者异常",
                                        tint = Color(0xFFBA1A1A),
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = record.medicineName ?: "未绑定药品医嘱",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    color = Color(0xFF334155),
                                    fontSize = 14.sp
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Column(
                        horizontalAlignment = Alignment.End,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        InfusionStatusBadge(
                            displayState = displayState,
                            alarmLabel = when (record.alarmType) {
                                AlarmType.OCCLUSION -> "⚠️ 阻塞报警"
                                AlarmType.AIR_BUBBLE -> "⚠️ 气泡报警"
                                AlarmType.BATTERY_DEPLETED -> "⚠️ 电量耗尽"
                                AlarmType.WIRELESS_DISCONNECTED -> "⚠️ 离线中断"
                                AlarmType.INFUSION_FINISHED -> "⚠️ 输注结束"
                                else -> null
                            }
                        )
                    }
                }

                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "流速: ${record.infusionRate} ml/h",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = Color(0xFF475569),
                                fontSize = 13.sp
                            )
                        )
                        
                        Text(
                            text = when {
                                displayState == InfusionDisplayState.CRITICAL_ALARM -> "已停止"
                                remainingMinutes != null -> "剩余 ${remainingMinutes.toInt()} 分钟"
                                else -> "剩余 -- 分钟"
                            },
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = if (displayState == InfusionDisplayState.CRITICAL_ALARM) Color(0xFFBA1A1A) else Color(0xFF1E293B),
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp
                            )
                        )
                    }

                    LinearProgressIndicator(
                        progress = progress.toFloat(),
                        color = when (displayState) {
                            InfusionDisplayState.CRITICAL_ALARM -> Color(0xFFBA1A1A)
                            InfusionDisplayState.LOW_BATTERY, InfusionDisplayState.PAUSED -> Color(0xFFD97706)
                            else -> Color(0xFF0061A4)
                        },
                        trackColor = Color(0xFFF1F5F9),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(5.dp))
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "已输: ${record.volumeInfused.toInt()}ml",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = Color(0xFF64748B),
                                fontSize = 11.sp
                            )
                        )
                        Text(
                            text = "总量: ${record.volumeTotal.toInt()}ml",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = Color(0xFF64748B),
                                fontSize = 11.sp
                            )
                        )

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (record.isDeviceBound) {
                                BatteryIndicator(batteryLevel = record.batteryLevel)
                                SignalIndicator(signalStrength = record.signalStrength)
                            } else {
                                Text(
                                    text = "设备未关联",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFF94A3B8)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
