package com.jdt.infusion.doctor.ui.history

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.jdt.infusion.doctor.data.repository.DemoDataStore
import com.jdt.infusion.doctor.model.HistoryRecord
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryRecordsScreen(
    onNavigateToDetail: (String) -> Unit
) {
    val historyRecords by DemoDataStore.historyRecords.collectAsState()

    var searchQuery by remember { mutableStateOf("") }
    var selectedReasonFilter by remember { mutableStateOf("全部") } // 全部, 输注完成, 医嘱终止, 其他

    val timeFormat = remember { SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()) }

    val filteredRecords = remember(historyRecords, searchQuery, selectedReasonFilter) {
        historyRecords.filter { record ->
            val matchQuery = record.patientName.contains(searchQuery, ignoreCase = true) ||
                    record.bedNumber.contains(searchQuery, ignoreCase = true) ||
                    record.inpatientNumber.contains(searchQuery, ignoreCase = true) ||
                    record.medicineName.contains(searchQuery, ignoreCase = true)

            val matchFilter = if (selectedReasonFilter == "全部") {
                true
            } else {
                record.endReason == selectedReasonFilter
            }

            matchQuery && matchFilter
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("历史输注病案记录") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
        ) {
            // Search field
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                label = { Text("搜索患者姓名/住院号/床号/药物") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                singleLine = true
            )

            // Reason Filters Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val filterOptions = listOf("全部", "输注完成", "医嘱终止", "其他")
                filterOptions.forEach { option ->
                    FilterChip(
                        selected = selectedReasonFilter == option,
                        onClick = { selectedReasonFilter = option },
                        label = { Text(option) }
                    )
                }
            }

            // Record List
            if (filteredRecords.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("无符合条件的历史输注记录", color = Color.Gray)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(filteredRecords) { record ->
                        HistoryRecordCard(
                            record = record,
                            timeStr = timeFormat.format(Date(record.endTime)),
                            onClick = { onNavigateToDetail(record.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun HistoryRecordCard(
    record: HistoryRecord,
    timeStr: String,
    onClick: () -> Unit
) {
    val progressPercent = ((record.volumeInfused / record.volumeTotal) * 100).toInt()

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
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "${record.bedNumber}床 ${record.patientName}",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = record.inpatientNumber,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Gray
                    )
                }
                
                Surface(
                    color = when (record.endReason) {
                        "输注完成" -> Color(0xFFE8F5E9)
                        "医嘱终止" -> Color(0xFFFFF3E0)
                        else -> Color(0xFFECEFF1)
                    },
                    shape = MaterialTheme.shapes.small
                ) {
                    Text(
                        text = record.endReason,
                        color = when (record.endReason) {
                            "输注完成" -> Color(0xFF2E7D32)
                            "医嘱终止" -> Color(0xFFE65100)
                            else -> Color.DarkGray
                        },
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(Modifier.height(8.dp))
            Text(
                text = "药物: ${record.medicineName}",
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 1
            )
            
            Spacer(Modifier.height(4.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(
                    text = "已输注量: ${record.volumeInfused} ml / 总量: ${record.volumeTotal} ml ($progressPercent%)",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.DarkGray
                )
                
                if (record.alarmOccurred) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = "有报警",
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(Modifier.width(2.dp))
                        Text(
                            text = "有报警",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
            Text(
                text = "结束时间: $timeStr",
                style = MaterialTheme.typography.bodySmall,
                color = Color.Gray
            )
        }
    }
}
