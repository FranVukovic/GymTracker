package com.example.gymtracker

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.runtime.toMutableStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.gymtracker.ui.theme.GymTrackerTheme

// All screen routes in one place, so they are not typed by hand everywhere.
object Routes {
    const val HOME = "home"
    const val SETTINGS = "settings"
    const val ADD_WORKOUT = "addWorkout"
    const val CALENDAR = "calendar"
    const val DAILY_GOALS = "dailyGoals"
    const val CHALLENGES = "challenges"
}

// Pages opened from the Home cards. The Home item stays selected on them.
private val homePages = listOf(Routes.HOME, Routes.CALENDAR, Routes.DAILY_GOALS, Routes.CHALLENGES)

// Lets rememberSaveable keep a mutableStateListOf when the phone is rotated.
private fun <T : Any> stateListSaver() = listSaver<SnapshotStateList<T>, T>(
    save = { list -> list.toList() },
    restore = { saved -> saved.toMutableStateList() }
)

@Composable
fun AppShell(
    isDarkMode: Boolean,
    onDarkModeChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    // Kept here (not inside a page) so Home and the Daily goals page show the same list.
    // Starts with 2 sample goals.
    // TODO: load and save goals with the database.
    val dailyGoals = rememberSaveable(saver = stateListSaver<DailyGoal>()) {
        mutableStateListOf(
            DailyGoal(id = 1, name = "Protein", target = 150, unit = "g", current = 90),
            DailyGoal(id = 2, name = "Water", target = 3, unit = "L", current = 1)
        )
    }

    // Names of the challenges that are ticked off. Shared by Home and the Challenges page.
    // TODO: save completed challenges with the database.
    val completedChallenges = rememberSaveable(saver = stateListSaver<String>()) {
        mutableStateListOf()
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        bottomBar = {
            // The bar is visible on every screen.
            GymBottomBar(
                isHomeSelected = currentRoute in homePages,
                isSettingsSelected = currentRoute == Routes.SETTINGS,
                onHomeClick = { navController.navigateToTab(Routes.HOME) },
                onAddWorkoutClick = { navController.navigateToTab(Routes.ADD_WORKOUT) },
                onSettingsClick = { navController.navigateToTab(Routes.SETTINGS) }
            )
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Routes.HOME,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Routes.HOME) {
                HomeScreen(
                    goals = dailyGoals,
                    completedChallenges = completedChallenges,
                    onToggleGoal = { id -> dailyGoals.toggleDone(id) },
                    onCalendarClick = { navController.openPage(Routes.CALENDAR) },
                    onDailyGoalsClick = { navController.openPage(Routes.DAILY_GOALS) },
                    onChallengesClick = { navController.openPage(Routes.CHALLENGES) }
                )
            }
            composable(Routes.CALENDAR) {
                CalendarPage(onBack = { navController.goBack() })
            }
            composable(Routes.DAILY_GOALS) {
                DailyGoalsPage(
                    goals = dailyGoals,
                    onAddGoal = { name, target, unit ->
                        val nextId = (dailyGoals.maxOfOrNull { it.id } ?: 0) + 1
                        dailyGoals.add(
                            DailyGoal(id = nextId, name = name, target = target, unit = unit, current = 0)
                        )
                    },
                    onToggleGoal = { id -> dailyGoals.toggleDone(id) },
                    onBack = { navController.goBack() }
                )
            }
            composable(Routes.CHALLENGES) {
                ChallengesPage(
                    completed = completedChallenges,
                    onToggle = { name ->
                        if (name in completedChallenges) {
                            completedChallenges.remove(name)
                        } else {
                            completedChallenges.add(name)
                        }
                    },
                    onBack = { navController.goBack() }
                )
            }
            composable(Routes.SETTINGS) {
                SettingsScreen(
                    isDarkMode = isDarkMode,
                    onDarkModeChange = onDarkModeChange
                )
            }
            composable(Routes.ADD_WORKOUT) {
                AddWorkoutScreen(
                    // Cancel and Save both close the screen and go back to Home.
                    // TODO: after saving, go to Home with the new template selected.
                    onClose = { navController.goBack() }
                )
            }
        }
    }
}

// Ticks a goal on or off. Replacing the item (copy) tells Compose to redraw it.
private fun MutableList<DailyGoal>.toggleDone(id: Int) {
    val index = indexOfFirst { it.id == id }
    if (index != -1) {
        this[index] = this[index].copy(isDone = !this[index].isDone)
    }
}

// Opens a bottom-bar screen: everything above Home is cleared first,
// and launchSingleTop stops the same screen from being stacked twice.
private fun NavController.navigateToTab(route: String) {
    navigate(route) {
        popUpTo(graph.findStartDestination().id)
        launchSingleTop = true
    }
}

// Opens a page from a Home card. launchSingleTop stops a double tap from opening it twice.
private fun NavController.openPage(route: String) {
    navigate(route) {
        launchSingleTop = true
    }
}

// popBackStack(), but only if there is a screen to go back to.
// Without this check, tapping back twice quickly could remove Home and leave a blank screen.
private fun NavController.goBack() {
    if (previousBackStackEntry != null) {
        popBackStack()
    }
}

@Composable
fun GymBottomBar(
    isHomeSelected: Boolean,
    isSettingsSelected: Boolean,
    onHomeClick: () -> Unit,
    onAddWorkoutClick: () -> Unit,
    onSettingsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Selected item: red icon and label on a gray indicator.
    val itemColors = NavigationBarItemDefaults.colors(
        selectedIconColor = MaterialTheme.colorScheme.primary,
        selectedTextColor = MaterialTheme.colorScheme.primary,
        indicatorColor = MaterialTheme.colorScheme.surfaceVariant,
        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
    )

    NavigationBar(modifier = modifier) {
        // Left: Home
        NavigationBarItem(
            selected = isHomeSelected,
            onClick = onHomeClick,
            icon = { Icon(Icons.Default.Home, contentDescription = null) },
            label = { Text("Home") },
            colors = itemColors
        )

        // Center: big Add Workout button
        Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.Center
        ) {
            FloatingActionButton(
                onClick = onAddWorkoutClick,
                modifier = Modifier.size(64.dp),
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Add workout",
                    modifier = Modifier.size(32.dp)
                )
            }
        }

        // Right: Settings
        NavigationBarItem(
            selected = isSettingsSelected,
            onClick = onSettingsClick,
            icon = { Icon(Icons.Default.Settings, contentDescription = null) },
            label = { Text("Settings") },
            colors = itemColors
        )
    }
}

@Preview(showBackground = true)
@Composable
fun AppShellPreview() {
    GymTrackerTheme {
        AppShell(isDarkMode = false, onDarkModeChange = {})
    }
}
