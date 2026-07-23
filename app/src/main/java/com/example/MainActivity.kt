package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.example.ui.components.GaneshaMediaControlDock
import com.example.ui.screens.*
import com.example.ui.theme.GaneshaTheme
import com.example.ui.viewmodel.DevotionalViewModel

import androidx.compose.ui.res.stringResource

sealed class Screen(val route: String, val title: String, val iconFilled: ImageVector, val iconOutlined: ImageVector) {
    object Home : Screen("home", "Home", Icons.Filled.Home, Icons.Outlined.Home)
    object Wallpaper : Screen("wallpaper", "Wallpapers", Icons.Filled.Wallpaper, Icons.Outlined.Wallpaper)
    object Jap : Screen("jap", "Mandir", Icons.Filled.TempleHindu, Icons.Outlined.TempleHindu)
    object Favorites : Screen("favorites", "Favorites", Icons.Filled.Favorite, Icons.Outlined.FavoriteBorder)
    object Settings : Screen("settings", "Settings", Icons.Filled.Settings, Icons.Outlined.Settings)
}

class MainActivity : ComponentActivity() {
    override fun getAttributionTag(): String? {
        return "devotional_attribution"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: DevotionalViewModel = viewModel()
            val isDarkTheme by viewModel.isDarkTheme.collectAsState()
            val langCode by viewModel.languageCode.collectAsState()

            val locale = remember(langCode) {
                val parts = langCode.split("-")
                if (parts.size > 1) {
                    java.util.Locale(parts[0], parts[1])
                } else {
                    java.util.Locale(langCode)
                }
            }

            val context = androidx.compose.ui.platform.LocalContext.current
            
            // Sync current and application resources context for immediate string resolution
            LaunchedEffect(locale) {
                java.util.Locale.setDefault(locale)
                val resources = context.resources
                val configuration = resources.configuration
                configuration.setLocale(locale)
                resources.updateConfiguration(configuration, resources.displayMetrics)

                val appResources = context.applicationContext.resources
                val appConfig = appResources.configuration
                appConfig.setLocale(locale)
                appResources.updateConfiguration(appConfig, appResources.displayMetrics)
            }

            val config = remember(locale) {
                android.content.res.Configuration(context.resources.configuration).apply {
                    setLocale(locale)
                    setLayoutDirection(locale)
                }
            }
            val localizedContext = remember(locale) {
                context.createConfigurationContext(config)
            }

            androidx.compose.runtime.CompositionLocalProvider(
                androidx.compose.ui.platform.LocalConfiguration provides config,
                androidx.compose.ui.platform.LocalContext provides localizedContext
            ) {
                GaneshaTheme(darkTheme = isDarkTheme, dynamicColor = false) {
                    val navController = rememberNavController()
                    val navBackStackEntry by navController.currentBackStackEntryAsState()
                    val currentDestination = navBackStackEntry?.destination

                    // Hide bottom navigation on detail Content screen
                    val showBottomBar = currentDestination?.route != "content/{contentId}"

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    bottomBar = {
                        if (showBottomBar) {
                            Column {
                                GaneshaMediaControlDock(
                                    onNavigateToContent = { contentId ->
                                        navController.navigate("content/$contentId")
                                    },
                                    isDarkTheme = isDarkTheme
                                )
                                NavigationBar(
                                    modifier = Modifier.testTag("bottom_nav_bar")
                                ) {
                                    val items = listOf(
                                        Screen.Home,
                                        Screen.Jap,
                                        Screen.Favorites,
                                        Screen.Settings
                                    )
                                    items.forEach { screen ->
                                        val isSelected = currentDestination?.hierarchy?.any { it.route == screen.route } == true
                                        val labelResId = when (screen.route) {
                                            "home" -> R.string.tab_home
                                            "wallpaper" -> R.string.tab_wallpaper
                                            "jap" -> R.string.tab_mandir
                                            "favorites" -> R.string.tab_favorites
                                            "settings" -> R.string.tab_settings
                                            else -> R.string.tab_home
                                        }
                                        NavigationBarItem(
                                            icon = {
                                                Icon(
                                                    imageVector = if (isSelected) screen.iconFilled else screen.iconOutlined,
                                                    contentDescription = stringResource(labelResId)
                                                )
                                            },
                                            label = { Text(stringResource(labelResId)) },
                                            selected = isSelected,
                                            onClick = {
                                                navController.navigate(screen.route) {
                                                    popUpTo(navController.graph.findStartDestination().id) {
                                                        saveState = true
                                                    }
                                                    launchSingleTop = true
                                                    restoreState = true
                                                }
                                            },
                                            modifier = Modifier.testTag("nav_item_${screen.route}")
                                        )
                                    }
                                }
                            }
                        }
                    }
                ) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = Screen.Home.route,
                        modifier = Modifier.padding(innerPadding)
                    ) {
                        composable(Screen.Home.route) {
                            HomeScreen(
                                viewModel = viewModel,
                                onNavigateToRoute = { route ->
                                    navController.navigate(route)
                                },
                                onNavigateToContent = { contentId ->
                                    navController.navigate("content/$contentId")
                                }
                            )
                        }

                        composable(Screen.Wallpaper.route) {
                            WallpaperScreen(viewModel = viewModel)
                        }

                        composable("explore") {
                            ExploreScreen(
                                viewModel = viewModel,
                                onNavigateToContent = { contentId ->
                                    navController.navigate("content/$contentId")
                                }
                            )
                        }

                        composable(Screen.Jap.route) {
                            TempleScreen(
                                viewModel = viewModel,
                                onNavigateToContent = { contentId ->
                                    navController.navigate("content/$contentId")
                                }
                            )
                        }

                        composable(Screen.Favorites.route) {
                            FavoritesScreen(
                                viewModel = viewModel,
                                onNavigateToContent = { contentId ->
                                    navController.navigate("content/$contentId")
                                }
                            )
                        }

                        composable(Screen.Settings.route) {
                            SettingsScreen(viewModel = viewModel)
                        }

                        // Sub-screen: Festival Info
                        composable("festival") {
                            FestivalScreen()
                        }

                        // Sub-screen: Prayers/Mantras Detail View
                        composable(
                            route = "content/{contentId}",
                            arguments = listOf(navArgument("contentId") { type = NavType.StringType })
                        ) { backStackEntry ->
                            val contentId = backStackEntry.arguments?.getString("contentId") ?: ""
                            ContentScreen(
                                viewModel = viewModel,
                                contentId = contentId,
                                onBack = { navController.popBackStack() }
                            )
                        }
                    }
                }
            }
        }
    }
}
}
