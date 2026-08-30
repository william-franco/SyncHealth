package br.com.williamfranco.synchealthwear.src.routes

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.wear.compose.material3.AppScaffold
import androidx.wear.compose.material3.Button
import androidx.wear.compose.material3.ScreenScaffold
import androidx.wear.compose.material3.Text
import br.com.williamfranco.synchealthwear.src.design.theme.SyncHealthWearTheme
import br.com.williamfranco.synchealthwear.src.features.heart_rate.views.WearHeartRateScreen
import br.com.williamfranco.synchealthwear.src.features.hydration.views.WearHydrationScreen
import br.com.williamfranco.synchealthwear.src.features.sleep.views.WearSleepScreen
import br.com.williamfranco.synchealthwear.src.features.steps.views.WearStepsScreen
import br.com.williamfranco.synchealthwear.src.features.workout.views.WearWorkoutScreen

@Composable
fun WearRoutesApp() {
    val navController = rememberNavController()

    SyncHealthWearTheme {
        AppScaffold {
            ScreenScaffold { padding ->
                NavHost(
                    navController = navController,
                    startDestination = "menu",
                    modifier = Modifier.fillMaxSize().padding(padding),
                ) {
                    composable("menu") {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text("SyncHealth")
                            Button(onClick = { navController.navigate(WearRoutes.STEPS) }) { Text("Passos") }
                            Button(onClick = { navController.navigate(WearRoutes.HYDRATION) }) { Text("Hidratação") }
                            Button(onClick = { navController.navigate(WearRoutes.HEART_RATE) }) { Text("Cardíaco") }
                            Button(onClick = { navController.navigate(WearRoutes.SLEEP) }) { Text("Sono") }
                            Button(onClick = { navController.navigate(WearRoutes.WORKOUT) }) { Text("Treino") }
                        }
                    }
                    composable(WearRoutes.STEPS) { WearStepsScreen() }
                    composable(WearRoutes.HYDRATION) { WearHydrationScreen() }
                    composable(WearRoutes.HEART_RATE) { WearHeartRateScreen() }
                    composable(WearRoutes.SLEEP) { WearSleepScreen() }
                    composable(WearRoutes.WORKOUT) { WearWorkoutScreen() }
                }
            }
        }
    }
}
