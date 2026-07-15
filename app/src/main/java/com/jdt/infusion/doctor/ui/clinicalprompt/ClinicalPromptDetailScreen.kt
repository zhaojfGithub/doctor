package com.jdt.infusion.doctor.ui.clinicalprompt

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
fun ClinicalPromptDetailScreen(
    promptId: String,
    onBack: () -> Unit
) {
    val prompts by DemoDataStore.clinicalPrompts.collectAsState()
    val prompt = remember(prompts, promptId) { prompts.find { it.id == promptId } }

    val scrollState = rememberScrollState()
    val timeFormat = remember { SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()) }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("提示详情") },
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
        if (prompt == null) {
            Box(modifier = Modifier.padding(paddingValues).fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("未找到该提示记录")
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
                // 1. Status overview
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f))
                ) {
                    Column(modifier = Modifier.padding(16.dp).fillMaxWidth()) {
                        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = prompt.reason,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary
                            )

                            Surface(
                                color = when (prompt.processingStatus) {
                                    "未处理" -> MaterialTheme.colorScheme.errorContainer
                                    "已核实" -> Color(0xFFFFF3E0)
                                    "已处理" -> Color(0xFFE8F5E9)
                                    else -> Color.LightGray
                                },
                                shape = MaterialTheme.shapes.small
                            ) {
                                Text(
                                    text = prompt.processingStatus,
                                    color = when (prompt.processingStatus) {
                                        "未处理" -> MaterialTheme.colorScheme.onErrorContainer
                                        "已核实" -> Color(0xFFE65100)
                                        "已处理" -> Color(0xFF2E7D32)
                                        else -> Color.DarkGray
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Spacer(Modifier.height(8.dp))
                        Text("发生时间: ${timeFormat.format(Date(prompt.receivedAt))}", style = MaterialTheme.typography.bodyMedium)
                    }
                }

                // 2. Details
                Card {
                    Column(modifier = Modifier.padding(16.dp).fillMaxWidth()) {
                        Text("患者与物理通道关联", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.height(12.dp))
                        DetailPromptRow("患者姓名", prompt.patientName)
                        DetailPromptRow("病房床号", "${prompt.wardName} ${prompt.bedNumber}床")
                        DetailPromptRow("绑定设备", prompt.deviceAlias)
                        DetailPromptRow("评估备注", prompt.remarks)
                    }
                }

                // 3. Instruction guide
                Card {
                    Column(modifier = Modifier.padding(16.dp).fillMaxWidth()) {
                        Text("临床建议操作指南", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = when (prompt.reason) {
                                "已建档但未绑定物理泵" -> "请让病区看护护士，携带手持终端PDA，至患者床前，扫描注射泵机身上的二维码，将电子病历处方信息与泵通道实体硬件进行配对关联。"
                                "流量偏低，未检测到工作泵" -> "检测到流速极其微弱或传感器读数异常。请确认滴速管卡扣是否紧闭、泵轴转动轮是否有故障或患者穿刺局部是否有外渗。"
                                "滴速器离线" -> "智能重力滴速传感器蓝牙发生离线，请前往床旁确认滴速计的电池状态、并按下电源键进行重新配对。"
                                "设备信息冲突" -> "当前物理通道硬件与其他活动患者通道发生冲突，请重新扫描物理设备重新配置绑定。"
                                else -> "请参照临床输注规范前往床旁巡视，确保输液安全。"
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(Modifier.height(16.dp))

                // Actions
                Text("提示流操作 (Demo 模拟)", style = MaterialTheme.typography.titleMedium, color = Color.Gray)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            DemoDataStore.updateClinicalPromptStatus(prompt.id, "已核实")
                            kotlinx.coroutines.MainScope().run {
                                scope.launch {
                                    snackbarHostState.showSnackbar("提示已核实，护理团队已被提醒 (Demo模拟)")
                                }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE65100)),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("标记已核实")
                    }

                    Button(
                        onClick = {
                            // Simulation of automatic rebinding
                            DemoDataStore.updateClinicalPromptStatus(prompt.id, "已核实")
                            kotlinx.coroutines.MainScope().run {
                                scope.launch {
                                    snackbarHostState.showSnackbar("已触发床旁一键设备重绑指令 (Demo模拟)")
                                }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("重新绑定设备")
                    }
                }

                Button(
                    onClick = {
                        DemoDataStore.updateClinicalPromptStatus(prompt.id, "已处理")
                        kotlinx.coroutines.MainScope().run {
                            scope.launch {
                                snackbarHostState.showSnackbar("该提示事件已被标记为已关闭 (Demo模拟)")
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("标记已处理")
                }
            }
        }
    }
}

@Composable
fun DetailPromptRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
        Text(value, style = MaterialTheme.typography.bodyMedium)
    }
}
