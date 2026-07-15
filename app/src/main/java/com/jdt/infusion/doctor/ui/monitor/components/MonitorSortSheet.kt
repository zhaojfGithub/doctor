package com.jdt.infusion.doctor.ui.monitor.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jdt.infusion.doctor.model.MonitorSort

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MonitorSortSheet(
    selectedSort: MonitorSort,
    onSortSelected: (MonitorSort) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surface,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 32.dp)
        ) {
            Text(
                text = "排序方式",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                ),
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)
            )
            
            Divider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))

            val options = listOf(
                MonitorSort.BED_NUMBER to "按床位号 (从小到大)",
                MonitorSort.INPATIENT_NUMBER to "按住院号 (升序)",
                MonitorSort.MONITOR_DURATION to "按监控时长 (最长优先)",
                MonitorSort.REMAINING_TIME to "按剩余时间 (即将结束优先)",
                MonitorSort.PROGRESS to "按输注进度 (进度最高优先)"
            )

            LazyColumn {
                items(options) { (sort, label) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onSortSelected(sort)
                                onDismiss()
                             }
                            .padding(horizontal = 20.dp, vertical = 16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = if (selectedSort == sort) FontWeight.Bold else FontWeight.Normal,
                                color = if (selectedSort == sort) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                            )
                        )
                        if (selectedSort == sort) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = "已选择",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }
    }
}
