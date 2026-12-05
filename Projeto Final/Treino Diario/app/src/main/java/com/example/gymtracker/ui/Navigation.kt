package com.example.gymtracker.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.gymtracker.GymApp
import com.example.gymtracker.data.GymRepository

private data class Tab(val route: String, val label: String, val icon: ImageVector)

private val tabs = listOf(
    Tab("plans", "Treinos", Icons.Default.FitnessCenter),
    Tab("exercises", "Exercícios", Icons.AutoMirrored.Filled.List),
    Tab("progress", "Evolução", Icons.Default.BarChart)
)

@Composable
fun rememberRepository(): GymRepository =
    (LocalContext.current.applicationContext as GymApp).repository

@Composable
fun GymNavHost() {
    val nav = rememberNavController()
    val backStack by nav.currentBackStackEntryAsState()
    val route = backStack?.destination?.route

    Scaffold(
        bottomBar = {
            if (tabs.any { it.route == route }) {
                NavigationBar {
                    tabs.forEach { tab ->
                        NavigationBarItem(
                            selected = route == tab.route,
                            onClick = {
                                nav.navigate(tab.route) {
                                    popUpTo("plans") { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(tab.icon, tab.label) },
                            label = { Text(tab.label) }
                        )
                    }
                }
            }
        }
    ) { padding ->
        NavHost(nav, startDestination = "plans", modifier = Modifier.padding(padding)) {
            composable("plans") { PlansScreen(onOpenPlan = { nav.navigate("plan/$it") }) }
            composable("exercises") { ExercisesScreen() }
            composable("progress") {
                ProgressScreen(onOpenSession = { nav.navigate("history/$it") })
            }
            composable(
                "history/{sessionId}",
                arguments = listOf(navArgument("sessionId") { type = NavType.LongType })
            ) { entry ->
                SessionDetailScreen(
                    sessionId = entry.arguments!!.getLong("sessionId"),
                    onBack = { nav.popBackStack() }
                )
            }
            composable(
                "plan/{planId}",
                arguments = listOf(navArgument("planId") { type = NavType.LongType })
            ) { entry ->
                val planId = entry.arguments!!.getLong("planId")
                PlanDetailScreen(
                    planId = planId,
                    onBack = { nav.popBackStack() },
                    onStart = { nav.navigate("session/$planId") }
                )
            }
            composable(
                "session/{planId}",
                arguments = listOf(navArgument("planId") { type = NavType.LongType })
            ) { entry ->
                SessionScreen(
                    planId = entry.arguments!!.getLong("planId"),
                    onFinish = { nav.popBackStack("plans", inclusive = false) }
                )
            }
        }
    }
}
