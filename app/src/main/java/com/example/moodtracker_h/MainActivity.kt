package com.example.moodtracker_h

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.moodtracker_h.data.MoodDatabase
import com.example.moodtracker_h.ui.screens.DetailScreen
import com.example.moodtracker_h.ui.screens.MainScreen
import com.example.moodtracker_h.ui.screens.WeeklyReportScreen
import com.example.moodtracker_h.ui.theme.MoodTrackerTheme
import com.example.moodtracker_h.ui.viewmodel.MoodViewModel
import com.example.moodtracker_h.ui.viewmodel.MoodViewModelFactory

class MainActivity : ComponentActivity() {
    private val database by lazy { MoodDatabase.getDatabase(this) }
    private val viewModel by viewModels<MoodViewModel> {
        MoodViewModelFactory(database.moodDao())
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MoodTrackerTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()

                    NavHost(
                        navController = navController,
                        startDestination = "main"
                    ) {
                        composable("main") {
                            MainScreen(
                                viewModel = viewModel,
                                onEntryClick = { entry ->
                                    navController.navigate("detail/${entry.id}")
                                },
                                onWeeklyReportClick = {
                                    navController.navigate("weeklyReport")
                                }
                            )
                        }
                        composable("detail/{entryId}") { backStackEntry ->
                            val entryId = backStackEntry.arguments?.getString("entryId")?.toLongOrNull()
                            val entry = viewModel.moodEntries.value.find { it.id == entryId }
                            if (entry != null) {
                                DetailScreen(
                                    entry = entry,
                                    viewModel = viewModel,
                                    onNavigateBack = { navController.popBackStack() }
                                )
                            }
                        }
                        composable("weeklyReport") {
                            WeeklyReportScreen(
                                viewModel = viewModel,
                                onNavigateBack = { navController.popBackStack() }
                            )
                        }
                    }
                }
            }
        }
    }
}