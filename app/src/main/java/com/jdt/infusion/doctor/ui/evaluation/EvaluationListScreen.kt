package com.jdt.infusion.doctor.ui.evaluation

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.jdt.infusion.doctor.data.repository.DemoDataStore
import com.jdt.infusion.doctor.model.EvaluationRecord
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EvaluationListScreen(
    infusionId: String,
    onBack: () -> Unit,
    onNavigateToAddEvaluation: () -> Unit,
    onNavigateToEvaluationDetail: (String) -> Unit
) {
    val evaluations by DemoDataStore.evaluationRecords.collectAsState()
    val record = remember(infusionId) {
        DemoDataStore.infusionRecords.value.find { it.id == infusionId }
    }

    val recordEvaluations = remember(evaluations, infusionId) {
        evaluations.filter { it.infusionId == infusionId }.sortedByDescending { it.visitTime }
    }

    val timeFormat = remember { SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(record?.let { "${it.patientName} 的访视记录" } ?: "临床访视评价") },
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
        floatingActionButton = {
            FloatingActionButton(
                onClick = onNavigateToAddEvaluation,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(Icons.Default.Add, contentDescription = "新增访视评价")
            }
        }
    ) { paddingValues ->
        if (recordEvaluations.isEmpty()) {
            Box(
                modifier = Modifier
                    .padding(paddingValues)
                    .fillMaxSize()
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("当前暂无访视评价记录", color = Color.Gray)
                    Spacer(Modifier.height(8.dp))
                    Text("点击右下角按钮，记录一次床头访视反应吧！", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .padding(paddingValues)
                    .fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(recordEvaluations) { eval ->
                    EvaluationCardItem(
                        eval = eval,
                        timeStr = timeFormat.format(Date(eval.visitTime)),
                        onClick = { onNavigateToEvaluationDetail(eval.id) }
                    )
                }
            }
        }
    }
}

@Composable
fun EvaluationCardItem(
    eval: EvaluationRecord,
    timeStr: String,
    onClick: () -> Unit
) {
    val riskColor = when (eval.riskLevel) {
        "高风险" -> MaterialTheme.colorScheme.error
        "中度风险" -> Color(0xFFE65100)
        else -> Color(0xFF2E7D32)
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
                    text = "第 ${eval.visitIndex} 次临床访视",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                
                Surface(
                    color = riskColor.copy(alpha = 0.1f),
                    shape = MaterialTheme.shapes.small
                ) {
                    Text(
                        text = eval.riskLevel,
                        color = riskColor,
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(Modifier.height(8.dp))
            
            // Star ratings
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("星级: ", style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
                repeat(5) { index ->
                    Icon(
                        imageVector = if (index < eval.stars) Icons.Default.Star else Icons.Default.StarBorder,
                        contentDescription = null,
                        tint = if (index < eval.stars) Color(0xFFFFB300) else Color.LightGray,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(Modifier.width(16.dp))
                Text("总评分: ${eval.totalScore} 分", style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
            }

            Spacer(Modifier.height(8.dp))
            Text(
                text = "评估摘要: ${eval.summary}",
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 2,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "访视人: ${eval.evaluator}",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray
                )
                Text(
                    text = timeStr,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray
                )
            }
        }
    }
}
