package com.jdt.infusion.doctor

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.jdt.infusion.doctor.ui.detail.InfusionDetailScreen
import com.jdt.infusion.doctor.ui.detail.InfusionDetailViewModel
import com.jdt.infusion.doctor.ui.monitor.DoctorMonitorScreen
import com.jdt.infusion.doctor.ui.monitor.DoctorMonitorViewModel
import com.jdt.infusion.doctor.ui.infusionform.InfusionFormScreen
import com.jdt.infusion.doctor.ui.alarm.AlarmCenterScreen
import com.jdt.infusion.doctor.ui.alarm.AlarmDetailScreen
import com.jdt.infusion.doctor.ui.clinicalprompt.ClinicalPromptDetailScreen
import com.jdt.infusion.doctor.ui.conflict.DeviceConflictDetailScreen
import com.jdt.infusion.doctor.ui.history.HistoryRecordsScreen
import com.jdt.infusion.doctor.ui.history.HistoryDetailScreen
import com.jdt.infusion.doctor.ui.evaluation.EvaluationListScreen
import com.jdt.infusion.doctor.ui.evaluation.AddEvaluationScreen
import com.jdt.infusion.doctor.ui.evaluation.EvaluationDetailScreen

@Composable
fun DoctorNavHost(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = DoctorDestination.Monitor.route,
        modifier = modifier
    ) {
        // 1. Monitor list
        composable(DoctorDestination.Monitor.route) {
            val viewModel: DoctorMonitorViewModel = hiltViewModel()
            DoctorMonitorScreen(
                viewModel = viewModel,
                onNavigateToDetail = { id ->
                    navController.navigate(DoctorDestination.InfusionDetail.createRoute(id))
                },
                onNavigateToCreate = {
                    navController.navigate(DoctorDestination.InfusionCreate.createRoute())
                }
            )
        }

        // 2. Infusion detail
        composable(
            route = DoctorDestination.InfusionDetail.route,
            arguments = listOf(
                navArgument("infusionId") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val infusionId = backStackEntry.arguments?.getString("infusionId").orEmpty()
            val viewModel: InfusionDetailViewModel = hiltViewModel()
            InfusionDetailScreen(
                infusionId = infusionId,
                viewModel = viewModel,
                onBack = { navController.popBackStack() },
                onNavigateToEvaluation = { id ->
                    navController.navigate(DoctorDestination.InfusionEvaluation.createRoute(id))
                }
            )
        }

        // 3. Create channel
        composable(DoctorDestination.InfusionCreate.route) {
            InfusionFormScreen(
                infusionId = null,
                onBack = { navController.popBackStack() }
            )
        }

        // 4. Edit channel
        composable(
            route = DoctorDestination.InfusionEdit.route,
            arguments = listOf(
                navArgument("infusionId") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val infusionId = backStackEntry.arguments?.getString("infusionId").orEmpty()
            InfusionFormScreen(
                infusionId = infusionId,
                onBack = { navController.popBackStack() }
            )
        }

        // 5. Evaluation List
        composable(
            route = DoctorDestination.InfusionEvaluation.route,
            arguments = listOf(
                navArgument("infusionId") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val infusionId = backStackEntry.arguments?.getString("infusionId").orEmpty()
            EvaluationListScreen(
                infusionId = infusionId,
                onBack = { navController.popBackStack() },
                onNavigateToAddEvaluation = {
                    navController.navigate(DoctorDestination.InfusionEvaluationCreate.createRoute(infusionId))
                },
                onNavigateToEvaluationDetail = { evalId ->
                    navController.navigate(DoctorDestination.EvaluationDetail.createRoute(evalId))
                }
            )
        }

        // 6. Create Evaluation
        composable(
            route = DoctorDestination.InfusionEvaluationCreate.route,
            arguments = listOf(
                navArgument("infusionId") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val infusionId = backStackEntry.arguments?.getString("infusionId").orEmpty()
            AddEvaluationScreen(
                infusionId = infusionId,
                onBack = { navController.popBackStack() }
            )
        }

        // 7. Evaluation Detail
        composable(
            route = DoctorDestination.EvaluationDetail.route,
            arguments = listOf(
                navArgument("evaluationId") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val evaluationId = backStackEntry.arguments?.getString("evaluationId").orEmpty()
            EvaluationDetailScreen(
                evaluationId = evaluationId,
                onBack = { navController.popBackStack() }
            )
        }

        // 8. Alarms Center
        composable(DoctorDestination.Alarms.route) {
            AlarmCenterScreen(
                onNavigateToAlarmDetail = { alarmId ->
                    navController.navigate(DoctorDestination.AlarmDetail.createRoute(alarmId))
                },
                onNavigateToPromptDetail = { promptId ->
                    navController.navigate(DoctorDestination.ClinicalPromptDetail.createRoute(promptId))
                }
            )
        }

        // 9. Alarm Detail
        composable(
            route = DoctorDestination.AlarmDetail.route,
            arguments = listOf(
                navArgument("alarmId") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val alarmId = backStackEntry.arguments?.getString("alarmId").orEmpty()
            AlarmDetailScreen(
                alarmId = alarmId,
                onBack = { navController.popBackStack() }
            )
        }

        // 10. Clinical Prompt Detail
        composable(
            route = DoctorDestination.ClinicalPromptDetail.route,
            arguments = listOf(
                navArgument("promptId") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val promptId = backStackEntry.arguments?.getString("promptId").orEmpty()
            ClinicalPromptDetailScreen(
                promptId = promptId,
                onBack = { navController.popBackStack() }
            )
        }

        // 11. Device Conflict Detail
        composable(
            route = DoctorDestination.DeviceConflictDetail.route,
            arguments = listOf(
                navArgument("conflictId") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val conflictId = backStackEntry.arguments?.getString("conflictId").orEmpty()
            DeviceConflictDetailScreen(
                conflictId = conflictId,
                onBack = { navController.popBackStack() }
            )
        }

        // 12. Records List
        composable(DoctorDestination.Records.route) {
            HistoryRecordsScreen(
                onNavigateToDetail = { recordId ->
                    navController.navigate(DoctorDestination.RecordDetail.createRoute(recordId))
                }
            )
        }

        // 13. Record Detail
        composable(
            route = DoctorDestination.RecordDetail.route,
            arguments = listOf(
                navArgument("recordId") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val recordId = backStackEntry.arguments?.getString("recordId").orEmpty()
            HistoryDetailScreen(
                recordId = recordId,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
