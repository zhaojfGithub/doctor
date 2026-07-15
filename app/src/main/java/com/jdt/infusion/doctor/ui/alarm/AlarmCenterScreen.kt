package com.jdt.infusion.doctor.ui.alarm

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.jdt.infusion.doctor.data.repository.DemoDataStore
import com.jdt.infusion.doctor.model.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlarmCenterScreen(
    onNavigateToAlarmDetail: (String) -> Unit,
    onNavigateToPromptDetail: (String) -> Unit
) {
    val alarms by DemoDataStore.alarmRecords.collectAsState()
    val prompts by DemoDataStore.clinicalPrompts.collectAsState()

    var selectedTab by remember { mutableStateOf(0) } // 0 = Device Alarms, 1 = Clinical Prompts
    var selectedFilter by remember { mutableStateOf("全部") } // 全部, 未处理, 处理中, 已处理

    val timeFormat = remember { SimpleDateFormat("MM-dd HH:mm", Locale.getDefault()) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("安全报警与提示中心") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { paddingValues ->
        Column(modifier = Modifier.padding(paddingValues).fillMaxSize()) {
            // Tabs
            TabRow(selectedTabIndex = selectedTab) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Warning, contentDescription = null, tint = if (selectedTab == 0) MaterialTheme.colorScheme.error else Color.Gray)
                            Spacer(Modifier.width(4.dp))
                            Text("设备报警 (${alarms.count { it.processingStatus != AlarmProcessingStatus.RESOLVED && it.processingStatus != AlarmProcessingStatus.PROCESSED }})")
                        }
                    }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Info, contentDescription = null, tint = if (selectedTab == 1) MaterialTheme.colorScheme.primary else Color.Gray)
                            Spacer(Modifier.width(4.dp))
                            Text("临床提示 (${prompts.count { it.processingStatus != "已处理" }})")
                        }
                    }
                )
            }

            if (selectedTab == 0) {
                // Device Alarms Filter Chips
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val filters = listOf("全部", "未处理", "处理中", "已处理")
                    filters.forEach { filter ->
                        FilterChip(
                            selected = selectedFilter == filter,
                            onClick = { selectedFilter = filter },
                            label = { Text(filter) }
                        )
                    }
                }

                val filteredAlarms = remember(alarms, selectedFilter) {
                    when (selectedFilter) {
                        "全部" -> alarms
                        "未处理" -> alarms.filter { it.processingStatus == AlarmProcessingStatus.UNPROCESSED }
                        "处理中" -> alarms.filter { it.processingStatus == AlarmProcessingStatus.PROCESSING || it.processingStatus == AlarmProcessingStatus.MUTED }
                        "已处理" -> alarms.filter { it.processingStatus == AlarmProcessingStatus.RESOLVED || it.processingStatus == AlarmProcessingStatus.PROCESSED }
                        else -> alarms
                    }
                }

                if (filteredAlarms.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("无符合条件的设备报警记录", color = Color.Gray)
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(filteredAlarms) { alarm ->
                            AlarmItemCard(
                                alarm = alarm,
                                timeStr = timeFormat.format(Date(alarm.receivedAt)),
                                onClick = { onNavigateToAlarmDetail(alarm.id) }
                            )
                        }
                    }
                }
            } else {
                // Clinical Prompts Screen
                val activePrompts = prompts // All of them
                if (activePrompts.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("当前无临床提示信息", color = Color.Gray)
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(activePrompts) { prompt ->
                            PromptItemCard(
                                prompt = prompt,
                                timeStr = timeFormat.format(Date(prompt.receivedAt)),
                                onClick = { onNavigateToPromptDetail(prompt.id) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AlarmItemCard(
    alarm: AlarmRecord,
    timeStr: String,
    onClick: () -> Unit
) {
    val severityColor = when (alarm.alarmType) {
        AlarmType.BATTERY_DEPLETED, AlarmType.AIR_BUBBLE, AlarmType.OCCLUSION -> MaterialTheme.colorScheme.error
        AlarmType.WIRELESS_DISCONNECTED -> Color(0xFFE65100)
        else -> MaterialTheme.colorScheme.outline
    }

    val typeChinese = when (alarm.alarmType) {
        AlarmType.OCCLUSION -> "阻塞报警"
        AlarmType.AIR_BUBBLE -> "气泡报警"
        AlarmType.BATTERY_DEPLETED -> "电量耗尽"
        AlarmType.WIRELESS_DISCONNECTED -> "无线中断"
        AlarmType.INFUSION_FINISHED -> "输液结束"
        else -> "未知报警"
    }

    val statusText = when (alarm.processingStatus) {
        AlarmProcessingStatus.UNPROCESSED -> "未处理"
        AlarmProcessingStatus.PROCESSING -> "处理中"
        AlarmProcessingStatus.MUTED -> "已静音"
        AlarmProcessingStatus.RESOLVED, AlarmProcessingStatus.PROCESSED -> "已处理"
    }

    val statusColor = when (alarm.processingStatus) {
        AlarmProcessingStatus.UNPROCESSED -> MaterialTheme.colorScheme.errorContainer
        AlarmProcessingStatus.PROCESSING, AlarmProcessingStatus.MUTED -> Color(0xFFFFF3E0)
        AlarmProcessingStatus.RESOLVED, AlarmProcessingStatus.PROCESSED -> Color(0xFFE8F5E9)
    }

    val statusTextColor = when (alarm.processingStatus) {
        AlarmProcessingStatus.UNPROCESSED -> MaterialTheme.colorScheme.onErrorContainer
        AlarmProcessingStatus.PROCESSING, AlarmProcessingStatus.MUTED -> Color(0xFFE65100)
        AlarmProcessingStatus.RESOLVED, AlarmProcessingStatus.PROCESSED -> Color(0xFF2E7D32)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("alarm_item_${alarm.id}")
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = CardDefaults.cardBorder(selected = true, selectedBorderColor = severityColor.copy(alpha = 0.5f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        color = severityColor,
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier.size(8.dp)
                    ) {}
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "${alarm.bedNumber}床 ${alarm.patientName}",
                        style = MaterialTheme.typography.titleMedium
                    )
                }
                
                Surface(
                    color = statusColor,
                    shape = MaterialTheme.shapes.small
                ) {
                    Text(
                        text = statusText,
                        color = statusTextColor,
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(
                    text = "类型: $typeChinese",
                    style = MaterialTheme.typography.bodyMedium,
                    color = severityColor
                )
                Text(
                    text = timeStr,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray
                )
            }

            Spacer(Modifier.height(4.dp))
            Text(
                text = "病区: ${alarm.wardName}  |  设备: ${alarm.pumpAlias}",
                style = MaterialTheme.typography.bodySmall,
                color = Color.Gray
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "说明: ${alarm.details}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun PromptItemCard(
    prompt: ClinicalPrompt,
    timeStr: String,
    onClick: () -> Unit
) {
    val statusColor = when (prompt.processingStatus) {
        "未处理" -> MaterialTheme.colorScheme.errorContainer
        "已核实" -> Color(0xFFFFF3E0)
        "已处理" -> Color(0xFFE8F5E9)
        else -> Color.LightGray
    }

    val statusTextColor = when (prompt.processingStatus) {
        "未处理" -> MaterialTheme.colorScheme.onErrorContainer
        "已核实" -> Color(0xFFE65100)
        "已处理" -> Color(0xFF2E7D32)
        else -> Color.DarkGray
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${prompt.bedNumber}床 ${prompt.patientName}",
                    style = MaterialTheme.typography.titleMedium
                )
                
                Surface(
                    color = statusColor,
                    shape = MaterialTheme.shapes.small
                ) {
                    Text(
                        text = prompt.processingStatus,
                        color = statusTextColor,
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            Text(
                text = "原因: ${prompt.reason}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary
            )

            Spacer(Modifier.height(4.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(
                    text = "发生于: $timeStr",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray
                )
                Text(
                    text = "病区: ${prompt.wardName}",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray
                )
            }
        }
    }
}
