package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.GymDatabase
import com.example.data.GymRepository
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.GymViewModel
import com.example.viewmodel.GymViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        // Instantiate Database and Repository
        val database = GymDatabase.getDatabase(this)
        val repository = GymRepository(database.gymDao())

        setContent {
            MyApplicationTheme {
                // Initialize GymViewModel using AndroidViewModelFactory with repository parameter
                val gymViewModel: GymViewModel = viewModel(
                    factory = GymViewModelFactory(application, repository)
                )

                val userProfile by gymViewModel.userProfile.collectAsState()
                val navController = rememberNavController()

                // Check onboarding completion status
                val startDestination = remember(userProfile) {
                    if (userProfile?.isCompleted == true) "dashboard" else "onboarding"
                }

                // Whenever starting destination changes based on profile initialization,
                // navigate cleanly if the controller is ready.
                LaunchedEffect(userProfile) {
                    if (userProfile?.isCompleted == true) {
                        val currentRoute = navController.currentBackStackEntry?.destination?.route
                        if (currentRoute == "onboarding") {
                            navController.navigate("dashboard") {
                                popUpTo("onboarding") { inclusive = true }
                            }
                        }
                    }
                }

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    bottomBar = {
                        // Display bottom bar only if the user is onboarded and not on onboarding screen
                        val navBackStackEntry by navController.currentBackStackEntryAsState()
                        val currentRoute = navBackStackEntry?.destination?.route
                        if (userProfile?.isCompleted == true && currentRoute != "onboarding") {
                            NavigationBar(
                                containerColor = com.example.ui.theme.SurfaceLighter,
                                modifier = Modifier.testTag("app_bottom_nav_bar")
                            ) {
                                listOf(
                                    NavigationItem("dashboard", "الرئيسية", "🏠"),
                                    NavigationItem("workouts", "التمارين", "🏋️‍♂️"),
                                    NavigationItem("diet", "الغذاء", "🍎"),
                                    NavigationItem("progress", "التقدم", "📈"),
                                    NavigationItem("community", "المجتمع", "🤝"),
                                    NavigationItem("coach_chat", "المدرب كوتش", "💬")
                                ).forEach { item ->
                                    val isSelected = currentRoute == item.route
                                    NavigationBarItem(
                                        selected = isSelected,
                                        onClick = {
                                            if (currentRoute != item.route) {
                                                navController.navigate(item.route) {
                                                    popUpTo("dashboard") { saveState = true }
                                                    launchSingleTop = true
                                                    restoreState = true
                                                }
                                            }
                                        },
                                        icon = { Text(item.emoji, fontSize = 20.sp) },
                                        label = { Text(item.label, fontSize = 10.sp, fontWeight = if (isSelected) androidx.compose.ui.text.font.FontWeight.Bold else null) },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = com.example.ui.theme.SecondaryGold,
                                            selectedTextColor = com.example.ui.theme.SecondaryGold,
                                            indicatorColor = com.example.ui.theme.TertiarySteel,
                                            unselectedIconColor = com.example.ui.theme.TextGray,
                                            unselectedTextColor = com.example.ui.theme.TextGray
                                        ),
                                        modifier = Modifier.testTag("nav_item_${item.route}")
                                    )
                                }
                            }
                        }
                    }
                ) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = startDestination,
                        modifier = Modifier.padding(innerPadding)
                    ) {
                        composable("onboarding") {
                            OnboardingScreen(
                                viewModel = gymViewModel,
                                onOnboardingComplete = {
                                    navController.navigate("dashboard") {
                                        popUpTo("onboarding") { inclusive = true }
                                    }
                                }
                            )
                        }
                        composable("dashboard") {
                            userProfile?.let { profile ->
                                DashboardScreen(
                                    viewModel = gymViewModel,
                                    userProfile = profile,
                                    onNavigateToWorkouts = { navController.navigate("workouts") },
                                    onNavigateToDiet = { navController.navigate("diet") }
                                )
                            } ?: OnboardingScreen(
                                viewModel = gymViewModel,
                                onOnboardingComplete = {
                                    navController.navigate("dashboard") {
                                        popUpTo("onboarding") { inclusive = true }
                                    }
                                }
                            )
                        }
                        composable("workouts") {
                            WorkoutScreen(viewModel = gymViewModel)
                        }
                        composable("diet") {
                            userProfile?.let { profile ->
                                DietScreen(viewModel = gymViewModel, userProfile = profile)
                            }
                        }
                        composable("progress") {
                            userProfile?.let { profile ->
                                ProgressScreen(viewModel = gymViewModel, userProfile = profile)
                            }
                        }
                        composable("community") {
                            val userName = userProfile?.name ?: "بطل ضخامة"
                            CommunityScreen(viewModel = gymViewModel, userName = userName)
                        }
                        composable("coach_chat") {
                            CoachChatScreen(viewModel = gymViewModel)
                        }
                    }
                }
            }
        }
    }
}

data class NavigationItem(
    val route: String,
    val label: String,
    val emoji: String
)
