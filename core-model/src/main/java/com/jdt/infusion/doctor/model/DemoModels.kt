package com.jdt.infusion.doctor.model

data class AlarmRecord(
    val id: String,
    val patientName: String,
    val bedNumber: String,
    val wardName: String,
    val pumpAlias: String,
    val alarmType: AlarmType,
    val receivedAt: Long,
    val processingStatus: AlarmProcessingStatus,
    val details: String
)

data class ClinicalPrompt(
    val id: String,
    val patientName: String,
    val bedNumber: String,
    val wardName: String,
    val receivedAt: Long,
    val reason: String, // e.g. "已建档但未绑定物理泵", "流量偏低，未检测到工作泵", "滴速器离线", "设备信息冲突"
    val processingStatus: String, // "未处理", "已核实", "已处理"
    val deviceAlias: String = "未绑定",
    val remarks: String = ""
)

data class DeviceConflict(
    val id: String,
    val deviceNumber: String,
    val pumpAlias: String,
    val patientA: String,
    val bedA: String,
    val channelAId: String,
    val patientB: String,
    val bedB: String,
    val channelBId: String,
    val receivedAt: Long,
    val resolved: Boolean
)

data class HistoryRecord(
    val id: String,
    val patientName: String,
    val bedNumber: String,
    val inpatientNumber: String,
    val medicineName: String,
    val volumeTotal: Double,
    val volumeInfused: Double,
    val status: String, // "已结束", "医嘱终止", etc.
    val alarmOccurred: Boolean,
    val startTime: Long,
    val endTime: Long,
    val endReason: String // "输注完成", "换袋", "出院停用", "医嘱终止", "其他"
)

data class EvaluationRecord(
    val id: String,
    val infusionId: String,
    val visitIndex: Int,
    val visitTime: Long,
    val evaluator: String,
    val totalScore: Int,
    val stars: Int,
    val riskLevel: String, // "极低风险", "中度风险", "高风险"
    val feverScore: Int,
    val vomitingScore: Int,
    val nauseaScore: Int,
    val fatigueScore: Int,
    val mouthUlcersScore: Int,
    val handFootSkinScore: Int,
    val shortnessOfBreathScore: Int,
    val summary: String
)
