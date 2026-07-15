package com.jdt.infusion.doctor.ui.history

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
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryDetailScreen(
    recordId: String,
    onBack: () -> Unit
) {
    val historyRecords by DemoDataStore.historyRecords.collectAsState()
    val record = remember(historyRecords, recordId) { historyRecords.find { it.id == recordId } }

    val scrollState = rememberScrollState()
    val timeFormat = remember { SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("历史病案详情") },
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
        }
    ) { paddingValues ->
        if (record == null) {
            Box(modifier = Modifier.padding(paddingValues).fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("未找到该历史档案")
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
                // 1. Completion Banner
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9)),
                    border = CardDefaults.cardBorder(selected = true, selectedBorderColor = Color(0xFF2E7D32))
                ) {
                    Column(modifier = Modifier.padding(16.dp).fillMaxWidth()) {
                        Text("病案已归档", style = MaterialTheme.typography.titleMedium, color = Color(0xFF2E7D32))
                        Spacer(Modifier.height(4.dp))
                        Text("结束原因为: ${record.endReason}", style = MaterialTheme.typography.bodyLarge)
                        Text("归档时间: ${timeFormat.format(Date(record.endTime))}", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                    }
                }

                // 2. Patient Profile
                Card {
                    Column(modifier = Modifier.padding(16.dp).fillMaxWidth()) {
                        Text("患者基本情况", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.height(12.dp))
                        HistoryDetailRow("患者姓名", record.patientName)
                        HistoryDetailRow("住院号", record.inpatientNumber)
                        HistoryDetailRow("床号", "${record.bedNumber}床")
                        HistoryDetailRow("病区", "急诊病区")
                    }
                }

                // 3. Treatment detail
                Card {
                    Column(modifier = Modifier.padding(16.dp).fillMaxWidth()) {
                        Text("治疗与用药结算", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.height(12.dp))
                        HistoryDetailRow("药物处方", record.medicineName)
                        HistoryDetailRow("配方总量", "${record.volumeTotal} ml")
                        HistoryDetailRow("结算已输入量", "${record.volumeInfused} ml")
                        HistoryDetailRow("结算输入进度", "${((record.volumeInfused / record.volumeTotal) * 100).toInt()}%")
                        HistoryDetailRow("开始时间", timeFormat.format(Date(record.startTime)))
                        HistoryDetailRow("归档时间", timeFormat.format(Date(record.endTime)))
                    }
                }

                // 4. Clinical Safety
                Card {
                    Column(modifier = Modifier.padding(16.dp).fillMaxWidth()) {
                        Text("医疗安全情况", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.height(12.dp))
                        HistoryDetailRow("过程报警记录", if (record.alarmOccurred) "曾触发高危阻塞/气泡等报警" else "未见异常报警")
                        HistoryDetailRow("不良反应记录", "无过敏、无重度输注反应 (极低风险)")
                        HistoryDetailRow("责任医师签名", "系统授权主诊陈医生审核归档")
                    }
                }
            }
        }
    }
}

@Composable
fun HistoryDetailRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = Color.Gray, modifier = Modifier.weight(1f))
        Text(value, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(2f))
    }
}
