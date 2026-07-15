package com.jdt.infusion.doctor.ui.detail

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jdt.infusion.doctor.data.utils.InfusionCalculator
import com.jdt.infusion.doctor.data.utils.InfusionValueFormatter
import com.jdt.infusion.doctor.model.*
import com.jdt.infusion.doctor.ui.components.BatteryIndicator
import com.jdt.infusion.doctor.ui.components.InfusionStatusBadge
import com.jdt.infusion.doctor.ui.components.SignalIndicator
import com.jdt.infusion.doctor.ui.components.LoadingContent
import com.jdt.infusion.doctor.ui.components.ErrorContent

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InfusionDetailScreen(
    infusionId: String,
    viewModel: InfusionDetailViewModel,
    onBack: () -> Unit,
    onNavigateToEvaluation: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val uiStateFlow = remember(infusionId) { viewModel.getUiState(infusionId) }
    val uiState by uiStateFlow.collectAsState()
    val evaluations by DemoDataStore.evaluationRecords.collectAsState()

    Scaffold(
        topBar = {
            val titleText = when (val state = uiState) {
                is DetailUiState.Success -> "${state.record.bedNumber}床 输注详情"
                else -> "输注详情"
            }
            CenterAlignedTopAppBar(
                title = { Text(titleText, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Color(0xFF0F172A)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "返回", tint = Color(0xFF0F172A))
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = Color.White)
            )
        },
        containerColor = Color(0xFFF7F9FB),
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        when (val state = uiState) {
            is DetailUiState.Loading -> {
                LoadingContent(modifier = Modifier.padding(innerPadding))
            }
            is DetailUiState.Error -> {
                ErrorContent(
                    errorMessage = state.message,
                    onRetry = onBack,
                    modifier = Modifier.padding(innerPadding)
                )
            }
            is DetailUiState.Success -> {
                val record = state.record
                val history = state.telemetryHistory
                val currentTime = System.currentTimeMillis()
                val displayState = InfusionCalculator.resolveDisplayState(record, currentTime)
                val progress = InfusionCalculator.calculateProgress(record.volumeInfused, record.volumeTotal)
                val remainingMinutes = InfusionCalculator.calculateRemainingMinutes(record.volumeInfused, record.volumeTotal, record.infusionRate)

                val stateColors = when (displayState) {
                    InfusionDisplayState.DEVICE_CONFLICT, InfusionDisplayState.CRITICAL_ALARM -> Color(0xFFBA1A1A)
                    InfusionDisplayState.LOW_BATTERY, InfusionDisplayState.PAUSED -> Color(0xFFD97706)
                    else -> Color(0xFF0061A4)
                }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // 1. Dynamic Hero Banner Card
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(24.dp),
                        border = BorderStroke(1.dp, stateColors.copy(alpha = 0.3f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Circular Progress
                            Box(
                                modifier = Modifier.size(110.dp),
                                contentAlignment = Alignment.Center
                              ) {
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    drawCircle(
                                        color = Color(0xFFF1F5F9),
                                        style = Stroke(width = 8.dp.toPx())
                                    )
                                    drawArc(
                                        color = stateColors,
                                        startAngle = -90f,
                                        sweepAngle = progress.toFloat() * 360f,
                                        useCenter = false,
                                        style = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round)
                                    )
                                }
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = InfusionValueFormatter.formatPercentage(progress * 100),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 20.sp,
                                        color = Color(0xFF0F172A)
                                    )
                                    Text(
                                        text = "已输量",
                                        fontSize = 10.sp,
                                        color = Color(0xFF64748B)
                                    )
                                }
                            }

                            // Info details
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                InfusionStatusBadge(displayState = displayState)
                                Text(
                                    text = record.medicineName ?: "未绑定药品医嘱",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = Color(0xFF0F172A),
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "流速: ${InfusionValueFormatter.formatRate(record.infusionRate)}",
                                    fontSize = 13.sp,
                                    color = Color(0xFF475569)
                                )
                                Text(
                                    text = "剩余量: ${InfusionValueFormatter.formatVolume(record.volumeTotal - record.volumeInfused)} / ${InfusionValueFormatter.formatVolume(record.volumeTotal)}",
                                    fontSize = 12.sp,
                                    color = Color(0xFF64748B)
                                )
                                if (remainingMinutes != null) {
                                    Text(
                                        text = "剩余时长: ${InfusionValueFormatter.formatRemainingTime(remainingMinutes)}",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        color = stateColors
                                    )
                                }
                            }
                        }
                    }

                    // 2. Alarm Control Panel (Read-only Alarm status, no mute/clear buttons)
                    AnimatedVisibility(
                        visible = record.alarmType != AlarmType.NONE,
                        enter = expandVertically(),
                        exit = shrinkVertically()
                    ) {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFFEF2F2)),
                            border = BorderStroke(1.dp, Color(0xFFFCA5A5)),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Default.Error, contentDescription = "报警", tint = Color(0xFFBA1A1A))
                                    Text(
                                        text = "异常报警: " + when (record.alarmType) {
                                            AlarmType.OCCLUSION -> "管路阻塞压力极高"
                                            AlarmType.AIR_BUBBLE -> "发现输注管内含气泡"
                                            AlarmType.BATTERY_DEPLETED -> "电池电量耗尽警告"
                                            AlarmType.WIRELESS_DISCONNECTED -> "物联网数据传输离线中断"
                                            AlarmType.INFUSION_FINISHED -> "输注过程已全部结束"
                                            else -> "其它报警"
                                        },
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF991B1B),
                                        fontSize = 14.sp
                                    )
                                }
                                Text(
                                    text = "处理状态: " + when (record.alarmProcessingStatus) {
                                        AlarmProcessingStatus.UNPROCESSED -> "未处理（本地扬声器呼叫中）"
                                        AlarmProcessingStatus.PROCESSING -> "正在前往处理"
                                        AlarmProcessingStatus.MUTED -> "已远程静音暂停"
                                        AlarmProcessingStatus.RESOLVED -> "已解除故障恢复"
                                        AlarmProcessingStatus.PROCESSED -> "处理完毕已归档"
                                    },
                                    fontSize = 12.sp,
                                    color = Color(0xFF7F1D1D)
                                )
                                Text(
                                    text = "本页面已调整为只读监控状态。如需处理该设备故障，请至床旁进行物理确认与人工操作。",
                                    fontSize = 11.sp,
                                    color = Color(0xFFBA1A1A)
                                )
                            }
                        }
                    }

                    // 3. Telemetry Smooth Line Chart (Read-only)
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(20.dp),
                        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("智能遥测物理变化折线图 (已输量)", fontWeight = FontWeight.Bold, color = Color(0xFF0F172A))
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Color(0xFFF1F5F9))
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text("实时采样率: 3s", fontSize = 10.sp, color = Color(0xFF475569))
                                }
                            }

                            TelemetryLineChart(
                                telemetryList = history,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(140.dp)
                            )
                        }
                    }

                    // 4. Patient & Prescription Information block (No edit buttons)
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(20.dp),
                        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("病床输注与处方方案", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color(0xFF0F172A))
                            }

                            Divider(color = Color(0xFFF1F5F9))

                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                DetailRow("床位号码", record.bedNumber + " 床")
                                DetailRow("患者姓名", record.patientName)
                                DetailRow("住院案号", record.inpatientNumber)
                                DetailRow("患者性别", record.gender ?: "未录入")
                                DetailRow("患者年龄", if (record.age != null) "${record.age} 岁" else "未录入")
                                DetailRow("责任病区", record.wardName)
                                DetailRow("主治医生", record.doctorName ?: "未录入")
                                DetailRow("穿刺方式", record.punctureMethod ?: "未录入")
                                DetailRow("当前处方", record.prescriptionText ?: "待录入")
                            }
                        }
                    }

                    // 5. IoT Device details block (No link/unlink actions)
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(20.dp),
                        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("智能物理泵绑定参数", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color(0xFF0F172A))
                            }

                            Divider(color = Color(0xFFF1F5F9))

                            if (record.isDeviceBound) {
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    DetailRow("设备型号", record.deviceType ?: "未知型号")
                                    DetailRow("设备别名", record.pumpAlias ?: "未命名")
                                    DetailRow("序列号(SN)", record.productNumber ?: "未录入")
                                    
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("物理压强值", fontSize = 13.sp, color = Color(0xFF64748B))
                                        Text(
                                            text = InfusionValueFormatter.formatPressure(record.runningPressure),
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 13.sp,
                                            color = if ((record.runningPressure ?: 0.0) > 30.0) Color(0xFFBA1A1A) else Color(0xFF0F172A)
                                        )
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("剩余电量", fontSize = 13.sp, color = Color(0xFF64748B))
                                        BatteryIndicator(batteryLevel = record.batteryLevel)
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("通信无线信号", fontSize = 13.sp, color = Color(0xFF64748B))
                                        SignalIndicator(signalStrength = record.signalStrength)
                                    }

                                    if (record.hasDeviceConflict) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(Color(0xFFFFDAD6))
                                                .padding(12.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                "⚠️ 序列号已被其它病床抢占绑定！",
                                                color = Color(0xFF410002),
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                    }
                                }
                            } else {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 12.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Icon(Icons.Default.HourglassEmpty, contentDescription = "未绑定", tint = Color(0xFF94A3B8), modifier = Modifier.size(36.dp))
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text("此病床暂未绑定智能输液注射泵物理硬件", fontSize = 12.sp, color = Color(0xFF94A3B8))
                                    }
                                }
                            }
                        }
                    }

                    // 6. Clinical Evaluation Entry Card
                    val recordEvals = remember(evaluations, record.id) {
                        evaluations.filter { it.infusionId == record.id }
                    }
                    val evalCount = recordEvals.size

                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF0061A4)),
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onNavigateToEvaluation(record.id) }
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp).fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("床头临床访视管理", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 15.sp)
                                Text("当前已记录访视: $evalCount 次", color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp)
                            }
                            Icon(Icons.Default.ChevronRight, contentDescription = "查看访视记录", tint = Color.White)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, fontSize = 13.sp, color = Color(0xFF64748B))
        Text(value, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = Color(0xFF0F172A))
    }
}

@Composable
fun TelemetryLineChart(
    telemetryList: List<TelemetryRecord>,
    modifier: Modifier = Modifier
) {
    if (telemetryList.isEmpty()) {
        Box(
            modifier = modifier.background(Color(0xFFF8FAFC), RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text("暂无遥测历史数据\n（物理通道开始运行后会自动收集并刷新记录）", fontSize = 11.sp, color = Color(0xFF94A3B8), textAlign = TextAlign.Center)
        }
        return
    }

    val sorted = telemetryList.sortedBy { it.receivedAt }
    val points = sorted.map { it.infusedVolume.toFloat() }
    val maxVal = points.maxOrNull()?.coerceAtLeast(10f) ?: 100f
    val minVal = points.minOrNull() ?: 0f

    Canvas(modifier = modifier.background(Color(0xFFFAFAFA), RoundedCornerShape(12.dp))) {
        val width = size.width
        val height = size.height
        val paddingX = 24.dp.toPx()
        val paddingY = 16.dp.toPx()

        val drawWidth = width - 2 * paddingX
        val drawHeight = height - 2 * paddingY

        val path = Path()
        val stepX = if (points.size > 1) drawWidth / (points.size - 1) else drawWidth

        points.forEachIndexed { index, value ->
            val ratioY = if (maxVal != minVal) (value - minVal) / (maxVal - minVal) else 0.5f
            val x = paddingX + index * stepX
            val y = paddingY + drawHeight - (ratioY * drawHeight)

            if (index == 0) {
                path.moveTo(x, y)
            } else {
                path.lineTo(x, y)
            }
        }

        drawPath(
            path = path,
            color = Color(0xFF0061A4),
            style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        )

        // Draw points
        points.forEachIndexed { index, value ->
            val ratioY = if (maxVal != minVal) (value - minVal) / (maxVal - minVal) else 0.5f
            val x = paddingX + index * stepX
            val y = paddingY + drawHeight - (ratioY * drawHeight)

            drawCircle(
                color = Color.White,
                radius = 5.dp.toPx(),
                center = Offset(x, y)
            )
            drawCircle(
                color = Color(0xFF0061A4),
                radius = 3.dp.toPx(),
                center = Offset(x, y)
            )
        }
    }
}
