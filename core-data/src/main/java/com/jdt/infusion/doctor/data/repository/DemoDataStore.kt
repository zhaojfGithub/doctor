package com.jdt.infusion.doctor.data.repository

import com.jdt.infusion.doctor.model.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

object DemoDataStore {

    private val currentTime = System.currentTimeMillis()

    // 1. Infusion Records (17 items)
    private val _infusionRecords = MutableStateFlow<List<InfusionRecord>>(emptyList())
    val infusionRecords: StateFlow<List<InfusionRecord>> = _infusionRecords.asStateFlow()

    // 2. Alarm Records (8 items)
    private val _alarmRecords = MutableStateFlow<List<AlarmRecord>>(emptyList())
    val alarmRecords: StateFlow<List<AlarmRecord>> = _alarmRecords.asStateFlow()

    // 3. Clinical Prompts (4 items)
    private val _clinicalPrompts = MutableStateFlow<List<ClinicalPrompt>>(emptyList())
    val clinicalPrompts: StateFlow<List<ClinicalPrompt>> = _clinicalPrompts.asStateFlow()

    // 4. Device Conflicts (2 items)
    private val _deviceConflicts = MutableStateFlow<List<DeviceConflict>>(emptyList())
    val deviceConflicts: StateFlow<List<DeviceConflict>> = _deviceConflicts.asStateFlow()

    // 5. History Records (10 items)
    private val _historyRecords = MutableStateFlow<List<HistoryRecord>>(emptyList())
    val historyRecords: StateFlow<List<HistoryRecord>> = _historyRecords.asStateFlow()

    // 6. Evaluation Records (6 items)
    private val _evaluationRecords = MutableStateFlow<List<EvaluationRecord>>(emptyList())
    val evaluationRecords: StateFlow<List<EvaluationRecord>> = _evaluationRecords.asStateFlow()

    // 7. Telemetry records cache
    private val _telemetryCache = MutableStateFlow<Map<String, List<TelemetryRecord>>>(emptyMap())
    val telemetryCache: StateFlow<Map<String, List<TelemetryRecord>>> = _telemetryCache.asStateFlow()

    init {
        resetToDefaults()
    }

    fun resetToDefaults() {
        val now = System.currentTimeMillis()
        
        // Populate 17 Infusion Records
        val baseRecords = MockData.getInitialRecords(now)
        _infusionRecords.value = baseRecords

        // Populate 8 Alarm Records
        _alarmRecords.value = listOf(
            AlarmRecord("alarm_1", "赵铁柱", "0201", "急诊外科病区", "外科01号泵", AlarmType.OCCLUSION, now - 300000, AlarmProcessingStatus.UNPROCESSED, "管道发生物理折叠，输注受阻"),
            AlarmRecord("alarm_2", "钱雪梅", "0202", "急诊外科病区", "外科02号泵", AlarmType.AIR_BUBBLE, now - 600000, AlarmProcessingStatus.PROCESSING, "输液管内检测到 0.5ml 气泡"),
            AlarmRecord("alarm_3", "孙立人", "0203", "急诊外科病区", "外科03号泵", AlarmType.WIRELESS_DISCONNECTED, now - 900000, AlarmProcessingStatus.UNPROCESSED, "网关通信超时超过 30 秒"),
            AlarmRecord("alarm_4", "周润发", "0204", "急诊外科病区", "外科04号泵", AlarmType.BATTERY_DEPLETED, now - 1200000, AlarmProcessingStatus.MUTED, "内置锂电池电量耗尽，即将关机"),
            AlarmRecord("alarm_5", "陈小龙", "0105", "急诊内科病区", "内科05号泵", AlarmType.INFUSION_FINISHED, now - 1500000, AlarmProcessingStatus.RESOLVED, "预设输注量已全部输注完成"),
            AlarmRecord("alarm_6", "李素华", "0102", "急诊内科病区", "内科02号泵", AlarmType.BATTERY_DEPLETED, now - 1800000, AlarmProcessingStatus.PROCESSED, "电量过低警告，请连接电源"),
            AlarmRecord("alarm_7", "张明远", "0101", "急诊内科病区", "内科01号泵", AlarmType.OCCLUSION, now - 2400000, AlarmProcessingStatus.RESOLVED, "测试：自动复位阻塞报警"),
            AlarmRecord("alarm_8", "刘红梅", "0104", "急诊内科病区", "内科04号泵", AlarmType.AIR_BUBBLE, now - 3600000, AlarmProcessingStatus.RESOLVED, "测试：已排除气泡报警")
        )

        // Populate 4 Clinical Prompts
        _clinicalPrompts.value = listOf(
            ClinicalPrompt("prompt_1", "林青霞", "0107", "急诊内科病区", now - 400000, "已建档但未绑定物理泵", "未处理", "未绑定", "责任护士未执行扫码绑定物理设备"),
            ClinicalPrompt("prompt_2", "王建国", "0103", "急诊内科病区", now - 800000, "流量偏低，未检测到工作泵", "已核实", "内科03号泵", "设置流速与实测流量存在显著偏差"),
            ClinicalPrompt("prompt_3", "冯小刚", "H002", "居家照护部", now - 1200000, "滴速器离线", "未处理", "居家02号泵", "重力滴速传感器蓝牙信号中断"),
            ClinicalPrompt("prompt_4", "郭富城", "0205", "急诊外科病区", now - 1600000, "设备信息冲突", "已处理", "外科05号泵", "多个通道绑定了同一个设备物理卡槽")
        )

        // Populate 2 Device Conflicts
        _deviceConflicts.value = listOf(
            DeviceConflict("conflict_1", "PUMP-2026-005", "外科05号泵 / 内科05号泵", "陈小龙", "0105", "record_5", "郭富城", "0205", "record_14", now - 500000, false),
            DeviceConflict("conflict_2", "PUMP-2026-001", "内科01号泵 / 备用泵", "张明远", "0101", "record_1", "虚拟患者", "0999", "record_none", now - 1000000, true)
        )

        // Populate 10 History Records
        _historyRecords.value = listOf(
            HistoryRecord("hist_1", "赵大宝", "0109", "ZY001091", "5% 葡萄糖注射液 250ml", 250.0, 250.0, "已结束", false, now - 12 * 3600000, now - 10 * 3600000, "输注完成"),
            HistoryRecord("hist_2", "钱小红", "0110", "ZY001092", "0.9% 氯化钠注射液 100ml + 青霉素", 100.0, 100.0, "已结束", true, now - 24 * 3600000, now - 22 * 3600000, "输注完成"),
            HistoryRecord("hist_3", "孙立功", "0208", "ZY001093", "生理盐水 500ml", 500.0, 120.0, "已结束", true, now - 2 * 24 * 3600000, now - 2 * 24 * 3600000 + 7200000, "医嘱终止"),
            HistoryRecord("hist_4", "李爱国", "0209", "ZY001094", "5% 葡萄糖 500ml", 500.0, 500.0, "已结束", false, now - 3 * 24 * 3600000, now - 3 * 24 * 3600000 + 4 * 3600000, "输注完成"),
            HistoryRecord("hist_5", "周铁梅", "0305", "ZY001095", "10% 氯化钾 10ml + 葡萄糖", 100.0, 100.0, "已结束", false, now - 4 * 24 * 3600000, now - 4 * 24 * 3600000 + 3600000, "输注完成"),
            HistoryRecord("hist_6", "吴大勇", "H004", "ZY001096", "营养液 1000ml", 1000.0, 950.0, "已结束", true, now - 5 * 24 * 3600000, now - 5 * 24 * 3600000 + 10 * 3600000, "换袋"),
            HistoryRecord("hist_7", "郑美兰", "0112", "ZY001097", "右旋糖酐 500ml", 500.0, 500.0, "已结束", false, now - 6 * 24 * 3600000, now - 6 * 24 * 3600000 + 3 * 3600000, "出院停用"),
            HistoryRecord("hist_8", "王利民", "0215", "ZY001098", "左氧氟沙星 100ml", 100.0, 100.0, "已结束", false, now - 7 * 24 * 3600000, now - 7 * 24 * 3600000 + 3600000, "输注完成"),
            HistoryRecord("hist_9", "冯建华", "0216", "ZY001099", "生理盐水 250ml", 250.0, 250.0, "已结束", true, now - 8 * 24 * 3600000, now - 8 * 24 * 3600000 + 2 * 3600000, "其他"),
            HistoryRecord("hist_10", "陈国庆", "0115", "ZY001100", "5% 葡萄糖 250ml", 250.0, 150.0, "已结束", false, now - 9 * 24 * 3600000, now - 9 * 24 * 3600000 + 2 * 3600000, "医嘱终止")
        )

        // Populate 6 Evaluation Records
        _evaluationRecords.value = listOf(
            EvaluationRecord("eval_1", "record_1", 1, now - 4 * 3600000, "陈医生", 0, 5, "极低风险", 0, 0, 0, 0, 0, 0, 0, "患者精神状态良好，输注区域皮肤无红肿，诉无明显不适。"),
            EvaluationRecord("eval_2", "record_1", 2, now - 2 * 3600000, "陈医生", 2, 4, "极低风险", 0, 1, 1, 0, 0, 0, 0, "轻度恶心呕吐，已交待注意饮食，输注速度适中。"),
            EvaluationRecord("eval_3", "record_1", 3, now - 300000, "陈医生", 5, 3, "中度风险", 1, 1, 1, 2, 0, 0, 0, "患者感到轻度疲乏、恶心，发热 37.4°C，予以物理降温及心理安慰。"),
            EvaluationRecord("eval_4", "record_2", 1, now - 5 * 3600000, "林医生", 1, 4, "极低风险", 0, 0, 0, 1, 0, 0, 0, "首诊访视，生命体征平稳，留置针固定完好。"),
            EvaluationRecord("eval_5", "record_2", 2, now - 3 * 3600000, "林医生", 9, 2, "中度风险", 2, 2, 1, 2, 1, 1, 0, "患者手足开始出现轻度红斑与脱屑，口腔黏膜微痛。"),
            EvaluationRecord("eval_6", "record_2", 3, now - 360000, "林医生", 13, 1, "高风险", 3, 2, 2, 3, 2, 1, 0, "发热 38.5°C 伴剧烈呕吐、乏力，建议立即临床对症处理或暂停输注。")
        )

        // Generate 15 telemetry records for each active record
        val telMap = mutableMapOf<String, List<TelemetryRecord>>()
        baseRecords.forEach { record ->
            val list = mutableListOf<TelemetryRecord>()
            val baseTime = record.startTime ?: (now - 3600000)
            val steps = 15
            val rate = if (record.infusionRate > 0) record.infusionRate else 50.0
            
            for (i in 0 until steps) {
                val progressRatio = i.toDouble() / steps.toDouble()
                val infused = record.volumeTotal * (record.volumeInfused / record.volumeTotal) * progressRatio
                list.add(
                    TelemetryRecord(
                        id = "tel_${record.id}_$i",
                        infusionRecordId = record.id,
                        remainingVolume = maxOf(0.0, record.volumeTotal - infused),
                        infusedVolume = infused,
                        batteryLevel = minOf(100, maxOf(0, record.batteryLevel - (steps - i) / 2)),
                        infusionRate = rate,
                        runningPressure = (record.runningPressure ?: 12.0) + (if (i % 3 == 0) 1.2 else -0.5),
                        signalStrength = record.signalStrength,
                        receivedAt = baseTime + (i * 120000)
                    )
                )
            }
            telMap[record.id] = list
        }
        _telemetryCache.value = telMap
    }

    // --- Actions ---

    // 1. Add record
    fun addInfusionRecord(record: InfusionRecord) {
        _infusionRecords.update { list ->
            list + record
        }
        // Add default telemetry
        val tList = mutableListOf<TelemetryRecord>()
        val now = System.currentTimeMillis()
        for (i in 0 until 10) {
            tList.add(
                TelemetryRecord(
                    id = "tel_${record.id}_$i",
                    infusionRecordId = record.id,
                    remainingVolume = record.volumeTotal - (record.volumeInfused * (i / 10.0)),
                    infusedVolume = record.volumeInfused * (i / 10.0),
                    batteryLevel = record.batteryLevel,
                    infusionRate = record.infusionRate,
                    runningPressure = record.runningPressure ?: 10.0,
                    signalStrength = record.signalStrength,
                    receivedAt = now - (10 - i) * 100000
                )
            )
        }
        _telemetryCache.update { map ->
            map + (record.id to tList)
        }
    }

    // 2. Update record
    fun updateInfusionRecord(record: InfusionRecord) {
        _infusionRecords.update { list ->
            list.map { if (it.id == record.id) record else it }
        }
    }

    // 3. Pause / Resume record
    fun setInfusionStatus(id: String, status: DeviceStatus) {
        _infusionRecords.update { list ->
            list.map {
                if (it.id == id) {
                    it.copy(
                        status = status,
                        infusionRate = if (status == DeviceStatus.PAUSED) 0.0 else it.infusionRate,
                        lastUpdateTime = System.currentTimeMillis()
                    )
                } else it
            }
        }
    }

    // 4. Update rate
    fun updateInfusionRate(id: String, newRate: Double) {
        _infusionRecords.update { list ->
            list.map {
                if (it.id == id) {
                    it.copy(
                        infusionRate = newRate,
                        lastUpdateTime = System.currentTimeMillis()
                    )
                } else it
            }
        }
    }

    // 5. Finish / End management
    fun endInfusionRecord(id: String, endReason: String) {
        var completedRecord: InfusionRecord? = null
        _infusionRecords.update { list ->
            list.map {
                if (it.id == id) {
                    val finished = it.copy(
                        status = DeviceStatus.FINISHED,
                        lastUpdateTime = System.currentTimeMillis()
                    )
                    completedRecord = finished
                    finished
                } else it
            }
        }

        // Add history record
        completedRecord?.let { rec ->
            val now = System.currentTimeMillis()
            val hist = HistoryRecord(
                id = "hist_${rec.id}_${now}",
                patientName = rec.patientName,
                bedNumber = rec.bedNumber,
                inpatientNumber = rec.inpatientNumber,
                medicineName = rec.medicineName,
                volumeTotal = rec.volumeTotal,
                volumeInfused = rec.volumeInfused,
                status = "已结束",
                alarmOccurred = rec.alarmType != AlarmType.NONE,
                startTime = rec.startTime ?: (now - 3600000),
                endTime = now,
                endReason = endReason
            )
            _historyRecords.update { it + hist }
        }
    }

    // 6. Update alarm status
    fun updateAlarmStatus(alarmId: String, status: AlarmProcessingStatus) {
        _alarmRecords.update { list ->
            list.map { alarm ->
                if (alarm.id == alarmId) {
                    alarm.copy(processingStatus = status)
                } else alarm
            }
        }

        // If alarm belongs to a record and is resolved, update the record's alarm state too!
        if (status == AlarmProcessingStatus.RESOLVED || status == AlarmProcessingStatus.PROCESSED) {
            val alarm = _alarmRecords.value.find { it.id == alarmId }
            if (alarm != null) {
                _infusionRecords.update { list ->
                    list.map { record ->
                        if (record.patientName == alarm.patientName && record.bedNumber == alarm.bedNumber) {
                            record.copy(alarmType = AlarmType.NONE, alarmProcessingStatus = status)
                        } else record
                    }
                }
            }
        }
    }

    // 7. Update clinical prompt status
    fun updateClinicalPromptStatus(promptId: String, status: String) {
        _clinicalPrompts.update { list ->
            list.map {
                if (it.id == promptId) {
                    it.copy(processingStatus = status)
                } else it
            }
        }
    }

    // 8. Resolve device conflict
    fun resolveDeviceConflict(conflictId: String) {
        _deviceConflicts.update { list ->
            list.map {
                if (it.id == conflictId) {
                    it.copy(resolved = true)
                } else it
            }
        }
        val conflict = _deviceConflicts.value.find { it.id == conflictId }
        if (conflict != null) {
            _infusionRecords.update { list ->
                list.map { record ->
                    if (record.id == conflict.channelBId) {
                        record.copy(hasDeviceConflict = false)
                    } else if (record.id == conflict.channelAId) {
                        record.copy(hasDeviceConflict = false)
                    } else record
                }
            }
        }
    }

    // 9. Add Evaluation record
    fun addEvaluationRecord(record: EvaluationRecord) {
        _evaluationRecords.update { list ->
            list + record
        }
    }
}
