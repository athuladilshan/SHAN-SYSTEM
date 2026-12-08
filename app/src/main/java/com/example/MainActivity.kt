package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.model.Drama
import com.example.data.model.Episode
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonViolet
import com.example.viewmodel.AppViewModel

class MainActivity : ComponentActivity() {
    
    private val viewModel: AppViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                MainContainer(viewModel)
            }
        }
    }
}

// Global Routing Enum helper
enum class AppScreen {
    HOME, CATEGORIES, DOWNLOADS, PROFILE, NOTIF_INBOX, ADMIN_PANEL
}

@Composable
fun MainContainer(viewModel: AppViewModel) {
    val profileState by viewModel.userProfile.collectAsState()
    val activeWallpaper by viewModel.currentWallpaper.collectAsState()

    var activeTab by remember { mutableStateOf(AppScreen.HOME) }
    var selectedDrama by remember { mutableStateOf<Drama?>(null) }
    var activeEpisodeForPlayer by remember { mutableStateOf<Episode?>(null) }

    // Dynamic Gradient background builder based on Wallpaper selection state
    val startGradientBgColor = remember(activeWallpaper) {
        try {
            Color(android.graphics.Color.parseColor(activeWallpaper?.colorHex ?: "#0A0A16"))
        } catch (e: Exception) {
            Color(0xFF0A0A16)
        }
    }
    val endGradientBgColor = remember(activeWallpaper) {
        try {
            Color(android.graphics.Color.parseColor(activeWallpaper?.secondColorHex ?: "#14002A"))
        } catch (e: Exception) {
            Color(0xFF14002A)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(startGradientBgColor, endGradientBgColor)
                )
            )
    ) {
        val isLoggedIn = profileState?.isLoggedIn == true

        if (!isLoggedIn) {
            // Lock UI behind signup verification
            LoginScreen(
                viewModel = viewModel,
                onSubmit = {
                    activeTab = AppScreen.HOME
                }
            )
        } else if (activeEpisodeForPlayer != null) {
            // Fullscreen specialized video player
            val ep = activeEpisodeForPlayer!!
            SHANVideoPlayer(
                episode = ep,
                dramaTitle = selectedDrama?.titleSinhala ?: "SHAN K DRAMA",
                onBack = { activeEpisodeForPlayer = null },
                onSaveProgress = { pos, dur ->
                    viewModel.saveWatchProgress(
                        dramaId = ep.dramaId,
                        episodeId = ep.id,
                        currentPositionMs = pos,
                        totalDurationMs = dur
                    )
                }
            )
        } else if (selectedDrama != null) {
            // Drama detail screen
            DramaDetailScreen(
                drama = selectedDrama!!,
                viewModel = viewModel,
                onBack = { selectedDrama = null },
                onWatchEpisode = { episode ->
                    activeEpisodeForPlayer = episode
                }
            )
        } else {
            // Central dashboard with navigation controller
            Scaffold(
                modifier = Modifier.fillMaxSize(),
                containerColor = Color.Transparent, // Transparent sheet lets background gradients shine through!
                bottomBar = {
                    NavigationBar(
                        containerColor = Color.Black.copy(alpha = 0.85f),
                        tonalElevation = 8.dp,
                        modifier = Modifier
                            .windowInsetsPadding(WindowInsets.navigationBars)
                            .testTag("app_navigation_bar")
                    ) {
                        NavigationBarItem(
                            selected = activeTab == AppScreen.HOME,
                            onClick = { activeTab = AppScreen.HOME },
                            icon = { Icon(Icons.Default.Home, contentDescription = "මුල් පිටුව") },
                            label = { Text("මුල් පිටුව", style = MaterialTheme.typography.labelSmall) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = NeonCyan,
                                selectedTextColor = NeonCyan,
                                indicatorColor = NeonCyan.copy(alpha = 0.15f),
                                unselectedIconColor = Color.Gray,
                                unselectedTextColor = Color.Gray
                            )
                        )
                        NavigationBarItem(
                            selected = activeTab == AppScreen.CATEGORIES,
                            onClick = { activeTab = AppScreen.CATEGORIES },
                            icon = { Icon(Icons.Default.Category, contentDescription = "වර්ග") },
                            label = { Text("වර්ග", style = MaterialTheme.typography.labelSmall) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = NeonCyan,
                                selectedTextColor = NeonCyan,
                                indicatorColor = NeonCyan.copy(alpha = 0.15f),
                                unselectedIconColor = Color.Gray,
                                unselectedTextColor = Color.Gray
                            )
                        )
                        NavigationBarItem(
                            selected = activeTab == AppScreen.DOWNLOADS,
                            onClick = { activeTab = AppScreen.DOWNLOADS },
                            icon = { Icon(Icons.Default.Download, contentDescription = "බාගැනීම්") },
                            label = { Text("බාගැනීම්", style = MaterialTheme.typography.labelSmall) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = NeonCyan,
                                selectedTextColor = NeonCyan,
                                indicatorColor = NeonCyan.copy(alpha = 0.15f),
                                unselectedIconColor = Color.Gray,
                                unselectedTextColor = Color.Gray
                            )
                        )
                        NavigationBarItem(
                            selected = activeTab == AppScreen.PROFILE,
                            onClick = { activeTab = AppScreen.PROFILE },
                            icon = { Icon(Icons.Default.Person, contentDescription = "ගිණුම") },
                            label = { Text("ගිණුම", style = MaterialTheme.typography.labelSmall) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = NeonCyan,
                                selectedTextColor = NeonCyan,
                                indicatorColor = NeonCyan.copy(alpha = 0.15f),
                                unselectedIconColor = Color.Gray,
                                unselectedTextColor = Color.Gray
                            )
                        )
                    }
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    when (activeTab) {
                        AppScreen.HOME -> HomeScreen(
                            viewModel = viewModel,
                            onSelectDrama = { selectedDrama = it },
                            onOpenNotifications = { activeTab = AppScreen.NOTIF_INBOX },
                            onNavigateToAdmin = { activeTab = AppScreen.ADMIN_PANEL }
                        )
                        AppScreen.CATEGORIES -> CategoriesScreen(
                            viewModel = viewModel,
                            onSelectDrama = { selectedDrama = it }
                        )
                        AppScreen.DOWNLOADS -> DownloadsScreen(
                            viewModel = viewModel,
                            onWatchDownloadedEpisode = { ep ->
                                activeEpisodeForPlayer = ep
                            }
                        )
                        AppScreen.PROFILE -> ProfileScreen(
                            viewModel = viewModel,
                            onSignOut = {
                                activeTab = AppScreen.HOME
                            }
                        )
                        AppScreen.NOTIF_INBOX -> NotificationsScreen(
                            viewModel = viewModel,
                            onBack = { activeTab = AppScreen.HOME }
                        )
                        AppScreen.ADMIN_PANEL -> AdminPanelScreen(
                            viewModel = viewModel,
                            onBack = { activeTab = AppScreen.HOME }
                        )
                    }
                }
            }
        }
    }
}
