package com.jdt.infusion.doctor.ui.monitor

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jdt.infusion.doctor.ui.monitor.components.*
import com.jdt.infusion.doctor.data.utils.InfusionCalculator
import com.jdt.infusion.doctor.model.InfusionRecord
import com.jdt.infusion.doctor.model.MonitorFilter
import com.jdt.infusion.doctor.model.MonitorSort
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import com.jdt.infusion.doctor.ui.components.LoadingContent
import com.jdt.infusion.doctor.ui.components.EmptyContent
import com.jdt.infusion.doctor.ui.components.ErrorContent
import com.jdt.infusion.doctor.ui.components.OfflineContent

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DoctorMonitorScreen(
    viewModel: DoctorMonitorViewModel,
    onNavigateToDetail: (String) -> Unit,
    onNavigateToCreate: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val selectedFilter by viewModel.selectedFilter.collectAsState()
    val selectedSort by viewModel.selectedSort.collectAsState()
    val selectedWard by viewModel.selectedWard.collectAsState()
    val isMultiBedMode by viewModel.isMultiBedMode.collectAsState()
    val isRefreshing by viewModel.isRefreshing.collectAsState()

    var isSearchActive by remember { mutableStateOf(false) }
    var showSortSheet by remember { mutableStateOf(false) }
    var showInfoDialog by remember { mutableStateOf(false) }

    // Bottom Tab navigation state: 0 = Monitor, 1 = End Management, 2 = System Settings
    var currentTab by remember { mutableStateOf(0) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = Color(0xFFF7F9FB),
        floatingActionButton = {
            if (currentTab == 0) {
                FloatingActionButton(
                    onClick = onNavigateToCreate,
                    containerColor = Color(0xFF0061A4),
                    contentColor = Color.White,
                    modifier = Modifier.padding(bottom = 16.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = "新增通道")
                }
            }
        },
        bottomBar = {}
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            TabRow(selectedTabIndex = currentTab) {
                Tab(
                    selected = currentTab == 0,
                    onClick = { currentTab = 0 },
                    text = { Text("病床监控") }
                )
                Tab(
                    selected = currentTab == 1,
                    onClick = { currentTab = 1 },
                    text = { Text("结束管理") }
                )
                Tab(
                    selected = currentTab == 2,
                    onClick = { currentTab = 2 },
                    text = { Text("模拟设置") }
                )
            }

            when (currentTab) {
                0 -> {
                    val activeCount = if (uiState is MonitorUiState.Success) (uiState as MonitorUiState.Success).activeCount else 0
                    val totalCount = if (uiState is MonitorUiState.Success) (uiState as MonitorUiState.Success).totalCount else 0
                    
                    MonitorTopBar(
                        activeCount = activeCount,
                        totalCount = totalCount,
                        selectedWard = selectedWard,
                        isMultiBedMode = isMultiBedMode,
                        isSearchActive = isSearchActive,
                        onSearchToggle = { isSearchActive = !isSearchActive },
                        onWardSelected = { viewModel.onWardSelected(it) },
                        onToggleLayoutMode = { viewModel.toggleMultiBedMode() },
                        onShowInfo = { showInfoDialog = true }
                    )

                    MonitorSearchBar(
                        query = searchQuery,
                        onQueryChanged = { viewModel.onSearchQueryChanged(it) },
                        visible = isSearchActive
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFFF7F9FB))
                            .padding(horizontal = 16.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = when (selectedSort) {
                                MonitorSort.BED_NUMBER -> "床位号排序"
                                MonitorSort.INPATIENT_NUMBER -> "病案号排序"
                                MonitorSort.MONITOR_DURATION -> "监护时长排序"
                                MonitorSort.REMAINING_TIME -> "剩余时间排序"
                                MonitorSort.PROGRESS -> "输注进度排序"
                            },
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = Color(0xFF475569),
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        )

                        TextButton(
                            onClick = { showSortSheet = true },
                            colors = ButtonDefaults.textButtonColors(contentColor = Color(0xFF0061A4)),
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Icon(Icons.Default.Sort, contentDescription = "排序", modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("更改排序", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }

                    val alarmCount = if (uiState is MonitorUiState.Success) (uiState as MonitorUiState.Success).alarmCount else 0
                    val pendingEndCount = if (uiState is MonitorUiState.Success) (uiState as MonitorUiState.Success).pendingEndCount else 0

                    MonitorFilterBar(
                        selectedFilter = selectedFilter,
                        onFilterSelected = { viewModel.onFilterSelected(it) },
                        totalCount = totalCount,
                        activeCount = activeCount,
                        alarmCount = alarmCount,
                        pendingEndCount = pendingEndCount
                    )

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                    ) {
                        when (val state = uiState) {
                            is MonitorUiState.Loading -> {
                                LoadingContent()
                            }
                            is MonitorUiState.Error -> {
                                ErrorContent(
                                    errorMessage = state.message,
                                    onRetry = { viewModel.refresh() }
                                )
                            }
                            is MonitorUiState.Success -> {
                                if (state.records.isEmpty()) {
                                    EmptyContent(
                                        text = "没有符合筛选条件的病床输注记录"
                                    )
                                } else {
                                    if (isMultiBedMode) {
                                        LazyVerticalGrid(
                                            columns = GridCells.Fixed(2),
                                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                                            verticalArrangement = Arrangement.spacedBy(12.dp),
                                            contentPadding = PaddingValues(vertical = 12.dp),
                                            modifier = Modifier.fillMaxSize()
                                        ) {
                                            items(state.records, key = { it.id }) { record ->
                                                InfusionRecordCard(
                                                    record = record,
                                                    isMultiBedMode = true,
                                                    onClick = { onNavigateToDetail(record.id) }
                                                )
                                            }
                                        }
                                    } else {
                                        LazyColumn(
                                            verticalArrangement = Arrangement.spacedBy(12.dp),
                                            contentPadding = PaddingValues(vertical = 12.dp),
                                            modifier = Modifier.fillMaxSize()
                                        ) {
                                            items(state.records, key = { it.id }) { record ->
                                                InfusionRecordCard(
                                                    record = record,
                                                    isMultiBedMode = false,
                                                    onClick = { onNavigateToDetail(record.id) }
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                
                1 -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp)
                    ) {
                        Text(
                            text = "输注结束/卸载管理",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF001D36),
                                fontSize = 24.sp
                            )
                        )
                        Text(
                            text = "快速处理输注即将完成 (剩余时间≤10分钟) 或已结束的设备床位，执行一键完成及解绑设备操作。",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = Color(0xFF64748B),
                                fontSize = 13.sp
                            )
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        when (val state = uiState) {
                            is MonitorUiState.Loading -> {
                                LoadingContent()
                            }
                            is MonitorUiState.Error -> {
                                ErrorContent(errorMessage = state.message, onRetry = { viewModel.refresh() })
                            }
                            is MonitorUiState.Success -> {
                                val endingRecords = state.records.filter {
                                    InfusionCalculator.isPendingEnd(it) ||
                                    it.status == com.jdt.infusion.doctor.model.DeviceStatus.FINISHED ||
                                    it.alarmType == com.jdt.infusion.doctor.model.AlarmType.INFUSION_FINISHED
                                }

                                if (endingRecords.isEmpty()) {
                                    Box(
                                        modifier = Modifier.weight(1f).fillMaxWidth(),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.CheckCircleOutline,
                                                contentDescription = "全部通畅",
                                                tint = Color(0xFF16A34A),
                                                modifier = Modifier.size(64.dp)
                                            )
                                            Spacer(modifier = Modifier.height(12.dp))
                                            Text(
                                                text = "目前没有待结束或输注完成的床位",
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFF334155)
                                            )
                                            Text(
                                                text = "所有正在输注的药液均剩余通畅时间充足。",
                                                fontSize = 12.sp,
                                                color = Color(0xFF64748B)
                                            )
                                        }
                                    }
                                } else {
                                    LazyColumn(
                                        verticalArrangement = Arrangement.spacedBy(12.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        items(endingRecords) { record ->
                                            Card(
                                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                                border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                                                shape = RoundedCornerShape(16.dp),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clickable { onNavigateToDetail(record.id) }
                                            ) {
                                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.SpaceBetween,
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                                            Box(
                                                                 modifier = Modifier
                                                                     .size(36.dp)
                                                                     .clip(RoundedCornerShape(10.dp))
                                                                     .background(Color(0xFFF1F5F9)),
                                                                 contentAlignment = Alignment.Center
                                                            ) {
                                                                Text(record.bedNumber, fontWeight = FontWeight.Bold, color = Color(0xFF334155))
                                                            }
                                                            Column {
                                                                Text(record.patientName, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A))
                                                                 Text("ID: ${record.inpatientNumber}", fontSize = 11.sp, color = Color(0xFF64748B))
                                                            }
                                                        }

                                                        Box(
                                                            modifier = Modifier
                                                                .clip(RoundedCornerShape(8.dp))
                                                                .background(
                                                                    if (record.status == com.jdt.infusion.doctor.model.DeviceStatus.FINISHED) Color(0xFFDCFCE7) else Color(0xFFFEF3C7)
                                                                )
                                                                .padding(horizontal = 8.dp, vertical = 4.dp)
                                                        ) {
                                                            Text(
                                                                text = if (record.status == com.jdt.infusion.doctor.model.DeviceStatus.FINISHED) "输注结束" else "即将结束",
                                                                fontSize = 11.sp,
                                                                fontWeight = FontWeight.Bold,
                                                                color = if (record.status == com.jdt.infusion.doctor.model.DeviceStatus.FINISHED) Color(0xFF16A34A) else Color(0xFFD97706)
                                                            )
                                                        }
                                                    }

                                                    Divider(color = Color(0xFFF1F5F9))

                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.SpaceBetween,
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Column {
                                                            Text("药液: ${record.medicineName ?: "未开始输注"}", fontSize = 13.sp, color = Color(0xFF334155), fontWeight = FontWeight.SemiBold)
                                                            Text("剩余量: ${String.format("%.1f", record.volumeTotal - record.volumeInfused)} / ${record.volumeTotal} mL", fontSize = 12.sp, color = Color(0xFF64748B))
                                                        }

                                                        Button(
                                                            onClick = { onNavigateToDetail(record.id) },
                                                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0061A4)),
                                                            shape = RoundedCornerShape(10.dp)
                                                        ) {
                                                            Text("详情处理", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                
                2 -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Text(
                            text = "数据设置中心",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF001D36),
                                fontSize = 24.sp
                            )
                        )
                        Text(
                            text = "配置系统底层的数据模拟行为以及离线诊断数据查看。",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = Color(0xFF64748B),
                                fontSize = 13.sp
                            )
                        )

                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Text("模拟控制", fontWeight = FontWeight.Bold, color = Color(0xFF0F172A))
                                Text("开启每 3 秒的设备运行状态物理模拟、递减电池电量和产生预置警报。", fontSize = 12.sp, color = Color(0xFF64748B))
                                
                                Button(
                                    onClick = {
                                        Toast.makeText(context, "自动物理遥测模拟已在后台持续运行", Toast.LENGTH_SHORT).show()
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF16A34A)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(Icons.Default.PlayArrow, contentDescription = "运行中")
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("遥测模拟引擎自动运行中")
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showSortSheet) {
        MonitorSortSheet(
            selectedSort = selectedSort,
            onSortSelected = {
                viewModel.onSortSelected(it)
                showSortSheet = false
            },
            onDismiss = { showSortSheet = false }
        )
    }

    if (showInfoDialog) {
        AlertDialog(
            onDismissRequest = { showInfoDialog = false },
            title = { Text("产品设计理念与系统指标说明", fontWeight = FontWeight.Bold) },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("1. 主色调采用经典的医疗静脉输注保护色 2026 Sleek Slate 医疗蓝（#0061A4），配合圆角、阴影等现代设计语言。", fontSize = 13.sp)
                    Text("2. 数据连接状态说明：若超过 2 分钟未更新物理泵遥测包，APP 会自动判定通道已离线并进入无线中断状态。", fontSize = 13.sp)
                    Text("3. 状态优先级：设备冲突 > 报警异常 > 离线 > 未绑定 > 结束 > 暂停 > 低电量 > 待结束 > 正常运行。", fontSize = 13.sp)
                }
            },
            confirmButton = {
                TextButton(onClick = { showInfoDialog = false }) {
                    Text("我知道了", fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}
