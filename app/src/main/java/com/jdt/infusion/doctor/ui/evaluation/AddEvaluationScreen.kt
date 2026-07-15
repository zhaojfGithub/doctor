package com.jdt.infusion.doctor.ui.evaluation

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.jdt.infusion.doctor.data.repository.DemoDataStore
import com.jdt.infusion.doctor.model.EvaluationRecord
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEvaluationScreen(
    infusionId: String,
    onBack: () -> Unit
) {
    val scrollState = rememberScrollState()

    // 7 symptom items
    var fever by remember { mutableStateOf(0) }
    var vomiting by remember { mutableStateOf(0) }
    var nausea by remember { mutableStateOf(0) }
    var fatigue by remember { mutableStateOf(0) }
    var mouthUlcers by remember { mutableStateOf(0) }
    var handFootSkin by remember { mutableStateOf(0) }
    var shortnessOfBreath by remember { mutableStateOf(0) }

    var evaluator by remember { mutableStateOf("陈医生") }
    var summaryText by remember { mutableStateOf("") }

    // Calculated fields
    val totalScore = fever + vomiting + nausea + fatigue + mouthUlcers + handFootSkin + shortnessOfBreath
    val stars = when {
        totalScore == 0 -> 5
        totalScore in 1..3 -> 4
        totalScore in 4..7 -> 3
        totalScore in 8..12 -> 2
        else -> 1
    }

    val riskLevel = when {
        totalScore <= 3 -> "极低风险"
        totalScore <= 12 -> "中度风险"
        else -> "高风险"
    }

    val isHighRisk = totalScore > 12

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("新增访视评价") },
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
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
                .padding(16.dp)
                .verticalScroll(scrollState),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Real-time Score Panel
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = if (isHighRisk) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.secondaryContainer
                )
            ) {
                Column(modifier = Modifier.padding(16.dp).fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "临床安全性实时评分",
                            style = MaterialTheme.typography.titleMedium,
                            color = if (isHighRisk) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        
                        Text(
                            text = riskLevel,
                            style = MaterialTheme.typography.titleLarge,
                            color = if (isHighRisk) Color.Red else MaterialTheme.colorScheme.primary
                        )
                    }

                    Spacer(Modifier.height(8.dp))
                    Text("累计总分: $totalScore 分", style = MaterialTheme.typography.bodyLarge)
                    Text("评估星级: " + "★".repeat(stars) + "☆".repeat(5 - stars), style = MaterialTheme.typography.bodyMedium)

                    if (isHighRisk) {
                        Spacer(Modifier.height(8.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Warning, contentDescription = null, tint = Color.Red)
                            Spacer(Modifier.width(4.dp))
                            Text("高风险预警：患者副反应极大，强烈建议暂停或终止本次输注处方！", style = MaterialTheme.typography.labelSmall, color = Color.Red)
                        }
                    }
                }
            }

            // Symptom Items
            Text("反应评定项目", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)

            SymptomSelector("发热", fever, maxScore = 4) { fever = it }
            SymptomSelector("呕吐", vomiting, maxScore = 3) { vomiting = it }
            SymptomSelector("恶心", nausea, maxScore = 3) { nausea = it }
            SymptomSelector("疲乏", fatigue, maxScore = 3) { fatigue = it }
            SymptomSelector("口腔溃疡", mouthUlcers, maxScore = 3) { mouthUlcers = it }
            SymptomSelector("手足皮肤改变", handFootSkin, maxScore = 4) { handFootSkin = it }
            SymptomSelector("气短", shortnessOfBreath, maxScore = 3) { shortnessOfBreath = it }

            HorizontalDivider()

            // Inspector inputs
            OutlinedTextField(
                value = evaluator,
                onValueChange = { evaluator = it },
                label = { Text("评价人 / 巡查护士") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = summaryText,
                onValueChange = { summaryText = it },
                label = { Text("临床评估意见摘要 (选填)") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3
            )

            Spacer(Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                OutlinedButton(
                    onClick = onBack,
                    modifier = Modifier.weight(1.dp.value)
                ) {
                    Text("取消")
                }

                Button(
                    onClick = {
                        val evaluations = DemoDataStore.evaluationRecords.value.filter { it.infusionId == infusionId }
                        val index = evaluations.size + 1
                        val record = EvaluationRecord(
                            id = "eval_" + UUID.randomUUID().toString().take(6),
                            infusionId = infusionId,
                            visitIndex = index,
                            visitTime = System.currentTimeMillis(),
                            evaluator = evaluator,
                            totalScore = totalScore,
                            stars = stars,
                            riskLevel = riskLevel,
                            feverScore = fever,
                            vomitingScore = vomiting,
                            nauseaScore = nausea,
                            fatigueScore = fatigue,
                            mouthUlcersScore = mouthUlcers,
                            handFootSkinScore = handFootSkin,
                            shortnessOfBreathScore = shortnessOfBreath,
                            summary = summaryText.ifBlank { "已执行临床床旁访视，患者生命体征平稳，无主诉明显不适。" }
                        )
                        DemoDataStore.addEvaluationRecord(record)
                        onBack()
                    },
                    modifier = Modifier.weight(1.dp.value)
                ) {
                    Text("提交评价")
                }
            }
        }
    }
}

@Composable
fun SymptomSelector(
    name: String,
    currentScore: Int,
    maxScore: Int,
    onScoreChanged: (Int) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(name, style = MaterialTheme.typography.titleSmall)
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                for (score in 0..maxScore) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(end = 4.dp)
                    ) {
                        RadioButton(
                            selected = currentScore == score,
                            onClick = { onScoreChanged(score) }
                        )
                        Text("$score 分", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}
