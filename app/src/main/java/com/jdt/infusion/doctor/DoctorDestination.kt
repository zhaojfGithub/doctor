package com.jdt.infusion.doctor

sealed class DoctorDestination(val route: String) {
    object Monitor : DoctorDestination("monitor")
    
    object InfusionDetail : DoctorDestination("infusion/{infusionId}") {
        fun createRoute(infusionId: String) = "infusion/$infusionId"
    }
    
    object InfusionCreate : DoctorDestination("infusion/create") {
        fun createRoute() = "infusion/create"
    }
    
    object InfusionEdit : DoctorDestination("infusion/{infusionId}/edit") {
        fun createRoute(infusionId: String) = "infusion/$infusionId/edit"
    }
    
    object InfusionEvaluation : DoctorDestination("infusion/{infusionId}/evaluation") {
        fun createRoute(infusionId: String) = "infusion/$infusionId/evaluation"
    }
    
    object InfusionEvaluationCreate : DoctorDestination("infusion/{infusionId}/evaluation/create") {
        fun createRoute(infusionId: String) = "infusion/$infusionId/evaluation/create"
    }
    
    object EvaluationDetail : DoctorDestination("evaluation/{evaluationId}") {
        fun createRoute(evaluationId: String) = "evaluation/$evaluationId"
    }
    
    object Alarms : DoctorDestination("alarms")
    
    object AlarmDetail : DoctorDestination("alarm/{alarmId}") {
        fun createRoute(alarmId: String) = "alarm/$alarmId"
    }
    
    object ClinicalPrompts : DoctorDestination("clinical-prompts")
    
    object ClinicalPromptDetail : DoctorDestination("clinical-prompt/{promptId}") {
        fun createRoute(promptId: String) = "clinical-prompt/$promptId"
    }
    
    object DeviceConflictDetail : DoctorDestination("device-conflict/{conflictId}") {
        fun createRoute(conflictId: String) = "device-conflict/$conflictId"
    }
    
    object Records : DoctorDestination("records")
    
    object RecordDetail : DoctorDestination("record/{recordId}") {
        fun createRoute(recordId: String) = "record/$recordId"
    }
}

