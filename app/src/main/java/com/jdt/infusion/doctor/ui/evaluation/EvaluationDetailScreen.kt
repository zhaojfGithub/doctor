package com.jdt.infusion.doctor.ui.evaluation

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
fun EvaluationDetailScreen(
    evaluationId: String,
    onBack: () -> Unit
) {
    val evaluations by DemoDataStore.evaluationRecords.collectAsState()
    val eval = remember(evaluations, evaluationId) { evaluations.find { it.id == evaluationId } }

    val scrollState = rememberScrollState()
    val timeFormat = remember { SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("访视评价详情") },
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
        if (eval == null) {
            Box(modifier = Modifier.padding(paddingValues).fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("未找到该访视记录")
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
                // 1. Header Risk Card
                val riskColor = when (eval.riskLevel) {
                    "高风险" -> MaterialTheme.colorScheme.error
                    "中度风险" -> Color(0xFFE65100)
                    else -> Color(0xFF2E7D32)
                }

                Card(
                    colors = CardDefaults.cardColors(containerColor = riskColor.copy(alpha = 0.1f)),
                    border = CardDefaults.cardBorder(selected = true, selectedBorderColor = riskColor)
                ) {
                    Column(modifier = Modifier.padding(16.dp).fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "第 ${eval.visitIndex} 次访视评价报告",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            
                            Text(
                                text = eval.riskLevel,
                                style = MaterialTheme.typography.titleLarge,
                                color = riskColor
                            )
                        }

                        Spacer(Modifier.height(8.dp))
                        Text("评估得分: ${eval.totalScore} 分 (总和)", style = MaterialTheme.typography.bodyLarge)
                        Text("推荐等级: " + "★".repeat(eval.stars) + "☆".repeat(5 - eval.stars), style = MaterialTheme.typography.bodyMedium)
                        Text("评估时间: ${timeFormat.format(Date(eval.visitTime))}", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                    }
                }

                // 2. Symptom Scores List
                Card {
                    Column(modifier = Modifier.padding(16.dp).fillMaxWidth()) {
                        Text("细分临床症状评分", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.height(12.dp))
                        
                        SymptomScoreRow("发热", eval.feverScore)
                        SymptomScoreRow("呕吐", eval.vomitingScore)
                        SymptomScoreRow("恶心", eval.nauseaScore)
                        SymptomScoreRow("疲乏", eval.fatigueScore)
                        SymptomScoreRow("口腔溃疡", eval.mouthUlcersScore)
                        SymptomScoreRow("手足皮肤改变", eval.handFootSkinScore)
                        SymptomScoreRow("气短", eval.shortnessOfBreathScore)
                    }
                }

                // 3. Narrative summary
                Card {
                    Column(modifier = Modifier.padding(16.dp).fillMaxWidth()) {
                        Text("临床诊断与评估意见", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = eval.summary,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // 4. Sign-off
                Card {
                    Row(
                        modifier = Modifier.padding(16.dp).fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("评价签章:", style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
                        Text(eval.evaluator, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }
    }
}

@Composable
fun SymptomScoreRow(label: String, score: Int) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium)
        Text("$score 分", style = MaterialTheme.typography.bodyMedium, color = if (score > 1) MaterialTheme.colorScheme.error else Color.DarkGray)
    }
    HorizontalDivider(modifier = Modifier.padding(vertical = 2.dp))
}
