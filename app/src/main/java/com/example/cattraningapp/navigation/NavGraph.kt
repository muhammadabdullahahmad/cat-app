package com.example.cattraningapp.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.cattraningapp.data.repository.CatRepository
import com.example.cattraningapp.data.repository.TrainingRepository
import com.example.cattraningapp.ui.screens.cats.AddEditCatScreen
import com.example.cattraningapp.ui.screens.clicker.ClickerScreen
import com.example.cattraningapp.ui.screens.home.HomeScreen
import com.example.cattraningapp.ui.screens.progress.ProgressScreen
import com.example.cattraningapp.ui.screens.tutorials.TutorialDetailScreen
import com.example.cattraningapp.ui.screens.tutorials.TutorialsScreen

@Composable
fun NavGraph(
    navController: NavHostController,
    catRepository: CatRepository,
    trainingRepository: TrainingRepository,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Home.route,
        modifier = modifier
    ) {
        composable(Screen.Home.route) {
            HomeScreen(
                catRepository = catRepository,
                trainingRepository = trainingRepository,
                onAddCat = { navController.navigate(Screen.AddCat.route) },
                onCatClick = { catId -> navController.navigate(Screen.EditCat.createRoute(catId)) }
            )
        }

        composable(Screen.Tutorials.route) {
            TutorialsScreen(
                catRepository = catRepository,
                trainingRepository = trainingRepository,
                onTrickClick = { trickId ->
                    navController.navigate(Screen.TutorialDetail.createRoute(trickId))
                }
            )
        }

        composable(
            route = Screen.TutorialDetail.route,
            arguments = listOf(navArgument("trickId") { type = NavType.StringType })
        ) { backStackEntry ->
            val trickId = backStackEntry.arguments?.getString("trickId") ?: return@composable
            TutorialDetailScreen(
                trickId = trickId,
                catRepository = catRepository,
                trainingRepository = trainingRepository,
                onBack = { navController.popBackStack() },
                onStartTraining = { navController.navigate(Screen.Clicker.route) }
            )
        }

        composable(Screen.Clicker.route) {
            ClickerScreen(
                catRepository = catRepository,
                trainingRepository = trainingRepository
            )
        }

        composable(Screen.Progress.route) {
            ProgressScreen(
                catRepository = catRepository,
                trainingRepository = trainingRepository
            )
        }

        composable(Screen.AddCat.route) {
            AddEditCatScreen(
                catRepository = catRepository,
                onSaved = { navController.popBackStack() },
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.EditCat.route,
            arguments = listOf(navArgument("catId") { type = NavType.LongType })
        ) { backStackEntry ->
            val catId = backStackEntry.arguments?.getLong("catId") ?: return@composable
            AddEditCatScreen(
                catRepository = catRepository,
                catId = catId,
                onSaved = { navController.popBackStack() },
                onBack = { navController.popBackStack() },
                onDeleted = { navController.popBackStack() }
            )
        }
    }
}
