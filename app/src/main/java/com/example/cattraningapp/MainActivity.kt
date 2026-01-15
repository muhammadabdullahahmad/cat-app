package com.example.cattraningapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.cattraningapp.data.database.AppDatabase
import com.example.cattraningapp.data.repository.CatRepository
import com.example.cattraningapp.data.repository.TrainingRepository
import com.example.cattraningapp.navigation.NavGraph
import com.example.cattraningapp.navigation.Screen
import com.example.cattraningapp.ui.components.BottomNavBar
import com.example.cattraningapp.ui.components.bottomNavItems
import com.example.cattraningapp.ui.theme.CatTraningAppTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Initialize database and repositories
        val database = AppDatabase.getDatabase(applicationContext)
        val catRepository = CatRepository(database.catDao())
        val trainingRepository = TrainingRepository(
            database.trickProgressDao(),
            database.trainingSessionDao()
        )

        setContent {
            CatTraningAppTheme {
                val navController = rememberNavController()
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = navBackStackEntry?.destination?.route

                // Determine if we should show the bottom bar
                val showBottomBar = currentRoute in bottomNavItems.map { it.route }

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    bottomBar = {
                        if (showBottomBar) {
                            BottomNavBar(
                                currentRoute = currentRoute,
                                onNavigate = { route ->
                                    navController.navigate(route) {
                                        // Pop up to the start destination to avoid building up a large stack
                                        popUpTo(Screen.Home.route) {
                                            saveState = true
                                        }
                                        // Avoid multiple copies of the same destination
                                        launchSingleTop = true
                                        // Restore state when reselecting a previously selected item
                                        restoreState = true
                                    }
                                }
                            )
                        }
                    }
                ) { innerPadding ->
                    NavGraph(
                        navController = navController,
                        catRepository = catRepository,
                        trainingRepository = trainingRepository,
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}
