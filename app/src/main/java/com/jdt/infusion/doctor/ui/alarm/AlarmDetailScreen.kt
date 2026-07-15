package com.jdt.infusion.doctor.ui.alarm

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.jdt.infusion.doctor.data.repository.DemoDataStore
import com.jdt.infusion.doctor.model.AlarmProcessingStatus
import com.jdt.infusion.doctor.model.AlarmType
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlarmDetailScreen(
    alarmId: String,
    onBack: () -> Unit
) {
    val alarms by DemoDataStore.alarmRecords.collectAsState()
    val alarm = remember(alarms, alarmId) { alarms.find { it.id == alarmId } }

    val scrollState = rememberScrollState()
    val timeFormat = remember { SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()) }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("报警详情") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        if (alarm == null) {
            Box(modifier = Modifier.padding(paddingValues).fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("未找到该报警记录")
            }
        } else {
            Column(
                modifier = Modifier
                    .padding(paddingValues)
                    .fillMaxSize()
                    .padding(16.dp)
                    .verticalScroll(scrollState),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // 1. Status header card
                val severityColor = when (alarm.alarmType) {
                    AlarmType.BATTERY_DEPLETED, AlarmType.AIR_BUBBLE, AlarmType.OCCLUSION -> MaterialTheme.colorScheme.error
                    else -> Color(0xFFE65100)
                }

                Card(
                    colors = CardDefaults.cardColors(containerColor = severityColor.copy(alpha = 0.1f)),
                    border = CardDefaults.cardBorder(selected = true, selectedBorderColor = severityColor)
                ) {
                    Column(modifier = Modifier.padding(16.dp).fillMaxWidth()) {
                        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = when (alarm.alarmType) {
                                    AlarmType.OCCLUSION -> "管道阻塞报警"
                                    AlarmType.AIR_BUBBLE -> "气泡侵入报警"
                                    AlarmType.BATTERY_DEPLETED -> "锂电池电量耗尽"
                                    AlarmType.WIRELESS_DISCONNECTED -> "网关连接中断"
                                    AlarmType.INFUSION_FINISHED -> "输液安全结束"
                                    else -> "医疗安全报警"
                                },
                                style = MaterialTheme.typography.titleLarge,
                                color = severityColor
                            )

                            Surface(
                                color = when (alarm.processingStatus) {
                                    AlarmProcessingStatus.UNPROCESSED -> MaterialTheme.colorScheme.errorContainer
                                    AlarmProcessingStatus.PROCESSING, AlarmProcessingStatus.MUTED -> Color(0xFFFFF3E0)
                                    AlarmProcessingStatus.RESOLVED, AlarmProcessingStatus.PROCESSED -> Color(0xFFE8F5E9)
                                },
                                shape = MaterialTheme.shapes.small
                            ) {
                                Text(
                                    text = when (alarm.processingStatus) {
                                        AlarmProcessingStatus.UNPROCESSED -> "未处理"
                                        AlarmProcessingStatus.PROCESSING -> "处理中"
                                        AlarmProcessingStatus.MUTED -> "仅静音"
                                        AlarmProcessingStatus.RESOLVED, AlarmProcessingStatus.PROCESSED -> "已处理"
                                    },
                                    color = when (alarm.processingStatus) {
                                        AlarmProcessingStatus.UNPROCESSED -> MaterialTheme.colorScheme.onErrorContainer
                                        AlarmProcessingStatus.PROCESSING, AlarmProcessingStatus.MUTED -> Color(0xFFE65100)
                                        AlarmProcessingStatus.RESOLVED, AlarmProcessingStatus.PROCESSED -> Color(0xFF2E7D32)
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Spacer(Modifier.height(8.dp))
                        Text("发生时间: ${timeFormat.format(Date(alarm.receivedAt))}", style = MaterialTheme.typography.bodyMedium)
                        Text("报警说明: ${alarm.details}", style = MaterialTheme.typography.bodyMedium)
                    }
                }

                // 2. Patient info
                Card {
                    Column(modifier = Modifier.padding(16.dp).fillMaxWidth()) {
                        Text("患者与病房信息", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.height(12.dp))
                        DetailRow("患者姓名", alarm.patientName)
                        DetailRow("病区床号", "${alarm.wardName}  ${alarm.bedNumber}床")
                        DetailRow("监控通道", alarm.pumpAlias)
                    }
                }

                // 3. Treatment Logs / history
                Card {
                    Column(modifier = Modifier.padding(16.dp).fillMaxWidth()) {
                        Text("处理历史记录", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.height(12.dp))
                        TimelineItem("系统触发", timeFormat.format(Date(alarm.receivedAt)), "检测到异常, 触发设备最高级声光声光报警。")
                        if (alarm.processingStatus != AlarmProcessingStatus.UNPROCESSED) {
                            TimelineItem(
                                "医生/护士确认",
                                timeFormat.format(Date(alarm.receivedAt + 120000)),
                                "本地医生端执行 [${when (alarm.processingStatus) {
                                    AlarmProcessingStatus.PROCESSING -> "标记处理中"
                                    AlarmProcessingStatus.MUTED -> "仅静音"
                                    else -> "标记已处理"
                                }}] 操作，记录已被系统审计。"
                            )
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))

                // Actions Section
                Text("报警介入操作 (Demo 模拟)", style = MaterialTheme.typography.titleMedium, color = Color.Gray)
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            DemoDataStore.updateAlarmStatus(alarm.id, AlarmProcessingStatus.PROCESSING)
                            kotlinx.coroutines.MainScope().run {
                                scope.launch {
                                    snackbarHostState.showSnackbar("已将报警状态标记为: 处理中 (Demo模拟)")
                                }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("标记处理中", style = MaterialTheme.typography.bodySmall)
                    }

                    Button(
                        onClick = {
                            DemoDataStore.updateAlarmStatus(alarm.id, AlarmProcessingStatus.MUTED)
                            kotlinx.coroutines.MainScope().run {
                                scope.launch {
                                    snackbarHostState.showSnackbar("已执行静音，泵端喇叭静音 2 分钟 (Demo模拟)")
                                }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE65100)),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("仅静音", style = MaterialTheme.typography.bodySmall)
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            DemoDataStore.updateAlarmStatus(alarm.id, AlarmProcessingStatus.RESOLVED)
                            kotlinx.coroutines.MainScope().run {
                                scope.launch {
                                    snackbarHostState.showSnackbar("物理故障已排除，设备已恢复正常 (Demo模拟)")
                                }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("故障已解除", style = MaterialTheme.typography.bodySmall)
                    }

                    Button(
                        onClick = {
                            DemoDataStore.updateAlarmStatus(alarm.id, AlarmProcessingStatus.PROCESSED)
                            kotlinx.coroutines.MainScope().run {
                                scope.launch {
                                    snackbarHostState.showSnackbar("报警标记为已处理 (Demo模拟)")
                                }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("标记已处理", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}

@Composable
fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
        Text(value, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
fun TimelineItem(title: String, time: String, desc: String) {
    Column(modifier = Modifier.padding(vertical = 6.dp)) {
        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
            Text(title, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
            Text(time, style = MaterialTheme.typography.bodySmall, color = Color.Gray)
        }
        Text(desc, style = MaterialTheme.typography.bodySmall, color = Color.DarkGray)
        HorizontalDivider(modifier = Modifier.padding(top = 8.dp))
    }
}
