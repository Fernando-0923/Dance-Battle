package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ui.screens.*
import com.example.ui.theme.DanceBattlesTheme
import com.example.viewmodel.DanceViewModel

class MainActivity : ComponentActivity() {
    private val viewModel: DanceViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DanceBattlesTheme {
                MainAppContainer(viewModel = viewModel)
            }
        }
    }
}

// Sealed class representing bottom navigation destinations
sealed class BottomBarItem(
    val route: String,
    val title: String,
    val icon: ImageVector,
    val testTag: String
) {
    object Feed : BottomBarItem("feed", "Highlights", Icons.Filled.VideoLibrary, "nav_feed")
    object Challenges : BottomBarItem("challenges", "Challenges", Icons.Filled.Explore, "nav_challenges")
    object Battles : BottomBarItem("battles", "Battles", Icons.Filled.LocalFireDepartment, "nav_battles")
    object Messages : BottomBarItem("messages", "Direct Inbox", Icons.Filled.Chat, "nav_messages")
    object Profile : BottomBarItem("profile/self", "My Profile", Icons.Filled.Person, "nav_profile")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppContainer(viewModel: DanceViewModel) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    // Navigation items
    val bottomItems = listOf(
        BottomBarItem.Feed,
        BottomBarItem.Challenges,
        BottomBarItem.Battles,
        BottomBarItem.Messages,
        BottomBarItem.Profile
    )

    // Dynamically check if active route is fullbleed (No bottom bar / top bar)
    val currentRoute = currentDestination?.route ?: ""
    val isFullBleed = currentRoute.startsWith("recorder") || currentRoute == "live"

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            if (!isFullBleed) {
                CenterAlignedTopAppBar(
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Filled.SelfImprovement,
                                contentDescription = "Active Logo",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                "DANCE BATTLES",
                                fontWeight = FontWeight.Black,
                                letterSpacing = 1.sp,
                                fontSize = 16.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    },
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    actions = {
                        // Leaderboard shortcut in top bar
                        IconButton(
                            onClick = { navController.navigate("leaderboard") },
                            modifier = Modifier
                                .padding(end = 12.dp)
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f), CircleShape)
                                .testTag("top_bar_leaderboard_btn")
                        ) {
                            Icon(
                                Icons.Filled.EmojiEvents,
                                contentDescription = "Divisions Leaderboard",
                                tint = MaterialTheme.colorScheme.tertiary
                            )
                        }
                    }
                )
            }
        },
        bottomBar = {
            if (!isFullBleed) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    windowInsets = WindowInsets.navigationBars // Satisfy design rules
                ) {
                    bottomItems.forEach { item ->
                        val selected = currentDestination?.hierarchy?.any { it.route == item.route } == true
                        
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                navController.navigate(item.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector = item.icon,
                                    contentDescription = item.title,
                                    modifier = Modifier.testTag(item.testTag)
                                )
                            },
                            label = {
                                Text(
                                    item.title,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Color.Black,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                indicatorColor = MaterialTheme.colorScheme.secondary,
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = BottomBarItem.Feed.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(BottomBarItem.Feed.route) {
                FeedScreen(
                    viewModel = viewModel,
                    onNavigateToProfile = { username ->
                        navController.navigate("profile/$username")
                    },
                    onNavigateToRecord = { challengeId ->
                        navController.navigate("recorder/$challengeId")
                    }
                )
            }

            composable(BottomBarItem.Challenges.route) {
                ChallengesScreen(
                    viewModel = viewModel,
                    onNavigateToRecord = { challengeId ->
                        navController.navigate("recorder/$challengeId")
                    }
                )
            }

            composable(BottomBarItem.Battles.route) {
                BattlesScreen(
                    viewModel = viewModel,
                    onNavigateToLiveStream = {
                        navController.navigate("live")
                    },
                    onNavigateToProfile = { username ->
                        navController.navigate("profile/$username")
                    }
                )
            }

            composable(BottomBarItem.Messages.route) {
                MessagesScreen(
                    viewModel = viewModel,
                    onNavigateToBattleLobby = {
                        navController.navigate("battles")
                    }
                )
            }

            // Profile Screen supporting both own ("self") and competitor viewing
            composable(
                route = "profile/{username}",
                arguments = listOf(navArgument("username") { type = NavType.StringType })
            ) { backStackEntry ->
                val username = backStackEntry.arguments?.getString("username") ?: "self"
                ProfileScreen(
                    viewModel = viewModel,
                    username = username,
                    onChatClicked = {
                        navController.navigate("messages")
                    }
                )
            }

            composable("leaderboard") {
                LeaderboardScreen(
                    viewModel = viewModel,
                    onNavigateToProfile = { username ->
                        navController.navigate("profile/$username")
                    }
                )
            }

            // Recorder screen
            composable(
                route = "recorder/{challengeId}",
                arguments = listOf(navArgument("challengeId") { type = NavType.IntType })
            ) { backStackEntry ->
                val challengeId = backStackEntry.arguments?.getInt("challengeId") ?: 1
                RecorderScreen(
                    viewModel = viewModel,
                    challengeId = challengeId,
                    onNavigateBack = {
                        navController.popBackStack()
                    }
                )
            }

            // Multi-dancer Live streams simulator
            composable("live") {
                LiveBattleScreen(
                    viewModel = viewModel,
                    onNavigateBack = {
                        navController.popBackStack()
                    }
                )
            }
        }
    }
}
