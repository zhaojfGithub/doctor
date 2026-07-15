package com.jdt.infusion.doctor.ui.monitor.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ViewAgenda
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun MonitorTopBar(
    activeCount: Int,
    totalCount: Int,
    selectedWard: String,
    isMultiBedMode: Boolean,
    isSearchActive: Boolean,
    onSearchToggle: () -> Unit,
    onWardSelected: (String) -> Unit,
    onToggleLayoutMode: () -> Unit,
    onShowInfo: () -> Unit,
    modifier: Modifier = Modifier
) {
    val wardName = when (selectedWard) {
        "W_01" -> "急诊内科病区"
        "W_02" -> "急诊外科病区"
        "W_03" -> "居家照护部"
        else -> "全部病区"
    }

    var showWardMenu by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(Color(0xFFF7F9FB))
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable { showWardMenu = true }
                ) {
                    Text(
                        text = "输注监控",
                        style = MaterialTheme.typography.titleLarge.copy(
                            color = Color(0xFF001D36),
                            fontWeight = FontWeight.Bold,
                            fontSize = 24.sp
                        )
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Box {
                        Text(
                            text = "▼",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFF001D36).copy(alpha = 0.6f)
                        )
                        DropdownMenu(
                            expanded = showWardMenu,
                            onDismissRequest = { showWardMenu = false },
                            modifier = Modifier.background(Color.White)
                        ) {
                            DropdownMenuItem(
                                text = { Text("全部病区") },
                                onClick = { onWardSelected("ALL"); showWardMenu = false }
                            )
                            DropdownMenuItem(
                                text = { Text("急诊内科病区") },
                                onClick = { onWardSelected("W_01"); showWardMenu = false }
                            )
                            DropdownMenuItem(
                                text = { Text("急诊外科病区") },
                                onClick = { onWardSelected("W_02"); showWardMenu = false }
                            )
                            DropdownMenuItem(
                                text = { Text("居家照护部") },
                                onClick = { onWardSelected("W_03"); showWardMenu = false }
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "$wardName ($activeCount/$totalCount 正在输注)",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = Color(0xFF64748B),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onToggleLayoutMode,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                ) {
                    Icon(
                        imageVector = if (isMultiBedMode) Icons.Default.ViewAgenda else Icons.Default.GridView,
                        contentDescription = "切换视图",
                        tint = Color(0xFF475569)
                    )
                }

                IconButton(
                    onClick = onSearchToggle,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(if (isSearchActive) Color(0xFFD1E4FF) else Color.White)
                ) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "搜索",
                        tint = if (isSearchActive) Color(0xFF001D36) else Color(0xFF475569)
                    )
                }

                IconButton(
                    onClick = onShowInfo,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = "系统信息",
                        tint = Color(0xFF475569)
                    )
                }
            }
        }
    }
}
