package com.jdt.infusion.doctor.ui.infusionform

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.jdt.infusion.doctor.data.repository.DemoDataStore
import com.jdt.infusion.doctor.model.DeviceStatus
import com.jdt.infusion.doctor.model.AlarmType
import com.jdt.infusion.doctor.model.AlarmProcessingStatus
import com.jdt.infusion.doctor.model.InfusionRecord
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InfusionFormScreen(
    infusionId: String?,
    onBack: () -> Unit
) {
    val isEdit = !infusionId.isNullOrEmpty()
    val record = remember(infusionId) {
        DemoDataStore.infusionRecords.value.find { it.id == infusionId }
    }

    // Form fields
    var wardName by remember { mutableStateOf(record?.wardName ?: "急诊内科病区") }
    var bedNumber by remember { mutableStateOf(record?.bedNumber ?: "") }
    var inpatientNumber by remember { mutableStateOf(record?.inpatientNumber ?: "") }
    var patientName by remember { mutableStateOf(record?.patientName ?: "") }
    var gender by remember { mutableStateOf(record?.gender ?: "男") }
    var ageStr by remember { mutableStateOf(record?.age?.toString() ?: "") }
    var doctorName by remember { mutableStateOf(record?.doctorName ?: "陈医生") }
    var deviceType by remember { mutableStateOf(record?.deviceType ?: "智能输液泵") }
    var pumpAlias by remember { mutableStateOf(record?.pumpAlias ?: "") }
    var productNumber by remember { mutableStateOf(record?.productNumber ?: "") }
    var medicineName by remember { mutableStateOf(record?.medicineName ?: "") }
    var prescriptionText by remember { mutableStateOf(record?.prescriptionText ?: "静脉滴注, QD") }
    var punctureMethod by remember { mutableStateOf(record?.punctureMethod ?: "留置针") }
    var volumeTotalStr by remember { mutableStateOf(record?.volumeTotal?.toString() ?: "500.0") }
    var infusionRateStr by remember { mutableStateOf(record?.infusionRate?.toString() ?: "80.0") }

    var showErrorMsg by remember { mutableStateOf<String?>(null) }
    val scrollState = rememberScrollState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isEdit) "编辑输注通道" else "新增输注通道") },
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
            if (showErrorMsg != null) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
                ) {
                    Text(
                        text = showErrorMsg ?: "",
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(16.dp),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            // 1. Patient info section
            Text("患者基本信息", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
            
            OutlinedTextField(
                value = patientName,
                onValueChange = { patientName = it },
                label = { Text("患者姓名") },
                modifier = Modifier.fillMaxWidth()
            )

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = ageStr,
                    onValueChange = { ageStr = it },
                    label = { Text("年龄") },
                    modifier = Modifier.weight(1f)
                )
                
                // Gender Selection Simple Box
                Box(modifier = Modifier.weight(1f)) {
                    OutlinedTextField(
                        value = gender,
                        onValueChange = { gender = it },
                        label = { Text("性别 (男/女)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = bedNumber,
                    onValueChange = { bedNumber = it },
                    label = { Text("床号 (必填)") },
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = inpatientNumber,
                    onValueChange = { inpatientNumber = it },
                    label = { Text("住院号 (必填)") },
                    modifier = Modifier.weight(1f)
                )
            }

            OutlinedTextField(
                value = wardName,
                onValueChange = { wardName = it },
                label = { Text("病区") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = doctorName,
                onValueChange = { doctorName = it },
                label = { Text("责任医生") },
                modifier = Modifier.fillMaxWidth()
            )

            HorizontalDivider()

            // 2. Treatment info
            Text("治疗与药物信息", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
            
            OutlinedTextField(
                value = medicineName,
                onValueChange = { medicineName = it },
                label = { Text("药物名称") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = prescriptionText,
                onValueChange = { prescriptionText = it },
                label = { Text("处方说明") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = punctureMethod,
                onValueChange = { punctureMethod = it },
                label = { Text("穿刺方式 (PICC/留置针/CVC)") },
                modifier = Modifier.fillMaxWidth()
            )

            HorizontalDivider()

            // 3. Device info
            Text("设备配置", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
            
            OutlinedTextField(
                value = deviceType,
                onValueChange = { deviceType = it },
                label = { Text("设备类型") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = pumpAlias,
                onValueChange = { pumpAlias = it },
                label = { Text("泵别名") },
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = productNumber,
                    onValueChange = { productNumber = it },
                    label = { Text("产品编号") },
                    modifier = Modifier.weight(1f)
                )

                Button(
                    onClick = {
                        // Scan QR simulation
                        productNumber = "PUMP-2026-M" + (100..999).random()
                        pumpAlias = "智能模拟泵" + (1..10).random() + "号"
                    },
                    contentPadding = PaddingValues(horizontal = 8.dp),
                    modifier = Modifier.height(56.dp)
                ) {
                    Icon(Icons.Default.QrCodeScanner, contentDescription = "扫描设备码")
                    Spacer(Modifier.width(4.dp))
                    Text("扫描", style = MaterialTheme.typography.bodySmall)
                }
            }

            HorizontalDivider()

            // 4. Running parameters
            Text("运行参数", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = volumeTotalStr,
                    onValueChange = { volumeTotalStr = it },
                    label = { Text("输注总量 (ml)") },
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = infusionRateStr,
                    onValueChange = { infusionRateStr = it },
                    label = { Text("流速 (ml/h)") },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                OutlinedButton(
                    onClick = onBack,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("取消")
                }

                Button(
                    onClick = {
                        val vol = volumeTotalStr.toDoubleOrNull() ?: 0.0
                        val rate = infusionRateStr.toDoubleOrNull() ?: 0.0
                        if (bedNumber.isBlank()) {
                            showErrorMsg = "床号不能为空"
                            return@Button
                        }
                        if (inpatientNumber.isBlank()) {
                            showErrorMsg = "住院号不能为空"
                            return@Button
                        }
                        if (vol <= 0.0) {
                            showErrorMsg = "输注总量必须大于 0"
                            return@Button
                        }
                        if (rate <= 0.0) {
                            showErrorMsg = "流速必须大于 0"
                            return@Button
                        }

                        val age = ageStr.toIntOrNull() ?: 45
                        if (isEdit && record != null) {
                            // Update record
                            val updated = record.copy(
                                wardName = wardName,
                                bedNumber = bedNumber,
                                inpatientNumber = inpatientNumber,
                                patientName = patientName.ifBlank { "未知患者" },
                                gender = gender,
                                age = age,
                                doctorName = doctorName,
                                deviceType = deviceType,
                                pumpAlias = pumpAlias,
                                productNumber = productNumber,
                                medicineName = medicineName,
                                prescriptionText = prescriptionText,
                                punctureMethod = punctureMethod,
                                volumeTotal = vol,
                                infusionRate = rate
                            )
                            DemoDataStore.updateInfusionRecord(updated)
                        } else {
                            // Create record
                            val newId = "record_" + UUID.randomUUID().toString().take(6)
                            val newRec = InfusionRecord(
                                id = newId,
                                inpatientNumber = inpatientNumber,
                                patientName = patientName.ifBlank { "未建档患者" },
                                gender = gender,
                                age = age,
                                wardId = "W_01",
                                wardName = wardName,
                                bedNumber = bedNumber,
                                doctorName = doctorName,
                                deviceType = deviceType,
                                pumpAlias = pumpAlias.ifBlank { "智能模拟泵" },
                                productNumber = productNumber.ifBlank { "PUMP-NEW" },
                                medicineName = medicineName.ifBlank { "5%葡萄糖注射液" },
                                prescriptionText = prescriptionText,
                                punctureMethod = punctureMethod,
                                status = DeviceStatus.RUNNING,
                                alarmType = AlarmType.NONE,
                                alarmProcessingStatus = AlarmProcessingStatus.UNPROCESSED,
                                volumeTotal = vol,
                                volumeInfused = 0.0,
                                infusionRate = rate,
                                batteryLevel = 90,
                                signalStrength = 4,
                                runningPressure = 12.0,
                                isHomeCare = false,
                                isPatientAbnormal = false,
                                isDeviceBound = productNumber.isNotBlank(),
                                hasDeviceConflict = false,
                                startTime = System.currentTimeMillis(),
                                lastUpdateTime = System.currentTimeMillis(),
                                dataConnectionStatus = true
                            )
                            DemoDataStore.addInfusionRecord(newRec)
                        }
                        onBack()
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("保存")
                }
            }
        }
    }
}
