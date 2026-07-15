package com.jdt.infusion.doctor.ui.conflict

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
fun DeviceConflictDetailScreen(
    conflictId: String,
    onBack: () -> Unit
) {
    val conflicts by DemoDataStore.deviceConflicts.collectAsState()
    val conflict = remember(conflicts, conflictId) { conflicts.find { it.id == conflictId } }

    val scrollState = rememberScrollState()
    val timeFormat = remember { SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()) }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("设备绑定冲突") },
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
        if (conflict == null) {
            Box(modifier = Modifier.padding(paddingValues).fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("未找到冲突记录")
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
                // 1. Overview card
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.2f)),
                    border = CardDefaults.cardBorder(selected = true, selectedBorderColor = MaterialTheme.colorScheme.error)
                ) {
                    Column(modifier = Modifier.padding(16.dp).fillMaxWidth()) {
                        Text(
                            text = if (conflict.resolved) "冲突已解决" else "设备冲突中",
                            style = MaterialTheme.typography.titleLarge,
                            color = if (conflict.resolved) Color(0xFF2E7D32) else MaterialTheme.colorScheme.error
                        )
                        Spacer(Modifier.height(8.dp))
                        Text("冲突设备编号: ${conflict.deviceNumber}", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.error)
                        Text("泵别名: ${conflict.pumpAlias}", style = MaterialTheme.typography.bodyMedium)
                        Text("首次冲突时间: ${timeFormat.format(Date(conflict.receivedAt))}", style = MaterialTheme.typography.bodySmall)
                    }
                }

                // 2. Patient A information
                Card {
                    Column(modifier = Modifier.padding(16.dp).fillMaxWidth()) {
                        Text("已占用该设备的通道 (通道 A)", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.height(12.dp))
                        ConflictInfoRow("占用患者", conflict.patientA)
                        ConflictInfoRow("占用床号", conflict.bedA)
                        ConflictInfoRow("通道编号", conflict.channelAId)
                    }
                }

                // 3. Patient B information
                Card {
                    Column(modifier = Modifier.padding(16.dp).fillMaxWidth()) {
                        Text("请求绑定的通道 (通道 B)", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.height(12.dp))
                        ConflictInfoRow("请求患者", conflict.patientB)
                        ConflictInfoRow("请求床号", conflict.bedB)
                        ConflictInfoRow("通道编号", conflict.channelBId)
                    }
                }

                // 4. Detailed explanation
                Card {
                    Column(modifier = Modifier.padding(16.dp).fillMaxWidth()) {
                        Text("为什么会有冲突？", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "临床医护人员通过 PDA 执行了错误的物理扫码，或者有多名护士在不同的班次中将同一台输注泵硬件重复指派给了两个不同的住院病历。为避免用药和监控状态发生错乱，系统已经自动暂停该遥测绑定，需要医生或护士人工进行核实和重新分配绑定。",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(Modifier.height(16.dp))

                // Actions Section
                Text("冲突化解动作 (Demo 模拟)", style = MaterialTheme.typography.titleMedium, color = Color.Gray)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            kotlinx.coroutines.MainScope().run {
                                scope.launch {
                                    snackbarHostState.showSnackbar("已触发设备编号修改Dialog，等待硬件卡号重分配 (Demo模拟)")
                                }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("修改设备号", style = MaterialTheme.typography.bodySmall)
                    }

                    Button(
                        onClick = {
                            kotlinx.coroutines.MainScope().run {
                                scope.launch {
                                    snackbarHostState.showSnackbar("已发出重新绑定指令，请在床头重新扫码设备 (Demo模拟)")
                                }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("重新绑定设备", style = MaterialTheme.typography.bodySmall)
                    }
                }

                Button(
                    onClick = {
                        DemoDataStore.resolveDeviceConflict(conflict.id)
                        kotlinx.coroutines.MainScope().run {
                            scope.launch {
                                snackbarHostState.showSnackbar("冲突问题已解决，受影响的患者通道均已恢复健康 (Demo模拟)")
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("标记冲突已解决")
                }
            }
        }
    }
}

@Composable
fun ConflictInfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
        Text(value, style = MaterialTheme.typography.bodyMedium)
    }
}
