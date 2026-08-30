package br.com.williamfranco.synchealthapp.src.routes

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.DirectionsRun
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalDrink
import androidx.compose.material.icons.filled.DirectionsWalk
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import br.com.williamfranco.synchealthapp.src.features.heart_rate.routes.HeartRateRoute
import br.com.williamfranco.synchealthapp.src.features.home.routes.HomeRoute
import br.com.williamfranco.synchealthapp.src.features.hydration.routes.HydrationRoute
import br.com.williamfranco.synchealthapp.src.features.settings.routes.SettingsRoute
import br.com.williamfranco.synchealthapp.src.features.sleep.routes.SleepRoute
import br.com.williamfranco.synchealthapp.src.features.steps.routes.StepsRoute
import br.com.williamfranco.synchealthapp.src.features.sync.routes.SyncRoute
import br.com.williamfranco.synchealthapp.src.features.workout.routes.WorkoutRoute

private data class BottomNavItem(val route: String, val label: String, val icon: ImageVector)

@Composable
fun RoutesApp(startDestination: String = Routes.HOME) {
    val navController = rememberNavController()
    val bottomItems = listOf(
        BottomNavItem(Routes.HOME, "Home", Icons.Default.Home),
        BottomNavItem(Routes.STEPS, "Passos", Icons.Default.DirectionsWalk),
        BottomNavItem(Routes.HYDRATION, "Água", Icons.Default.LocalDrink),
        BottomNavItem(Routes.HEART_RATE, "Cardíaco", Icons.Default.Favorite),
        BottomNavItem(Routes.SLEEP, "Sono", Icons.Default.Bedtime),
        BottomNavItem(Routes.WORKOUT, "Treinos", Icons.Default.DirectionsRun),
    )

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val showBottomBar = currentRoute in bottomItems.map { it.route }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    bottomItems.forEach { item ->
                        NavigationBarItem(
                            selected = currentRoute == item.route,
                            onClick = {
                                navController.navigate(item.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(item.icon, contentDescription = item.label) },
                            label = { Text(item.label) },
                        )
                    }
                }
            }
        },
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = Modifier.padding(padding),
        ) {
            composable(Routes.HOME) {
                HomeRoute(
                    onOpenSettings = { navController.navigate(Routes.SETTINGS) },
                    onOpenSync = { navController.navigate(Routes.SYNC) },
                )
            }
            composable(Routes.STEPS) { StepsRoute() }
            composable(Routes.HYDRATION) { HydrationRoute() }
            composable(Routes.HEART_RATE) { HeartRateRoute() }
            composable(Routes.SLEEP) { SleepRoute() }
            composable(Routes.WORKOUT) { WorkoutRoute() }
            composable(Routes.SYNC) {
                SyncRoute(onBack = { navController.popBackStack() })
            }
            composable(Routes.SETTINGS) {
                SettingsRoute(onBack = { navController.popBackStack() })
            }
        }
    }
}
