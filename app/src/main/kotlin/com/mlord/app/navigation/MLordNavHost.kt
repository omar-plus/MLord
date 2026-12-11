package com.mlord.app.navigation

import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CollectionsBookmark
import androidx.compose.material.icons.outlined.DynamicFeed
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.mlord.app.R
import com.mlord.app.ui.ExploreScreen
import com.mlord.app.ui.ReaderPlaceholderScreen
import com.mlord.domain.model.AppSettings
import com.mlord.feature.details.DetailsRoute
import com.mlord.feature.feed.FeedRoute
import com.mlord.feature.history.HistoryRoute
import com.mlord.feature.library.LibraryRoute
import com.mlord.feature.search.SearchRoute
import com.mlord.feature.settings.SettingsRoute

object Routes {
    const val HISTORY = "history"
    const val LIBRARY = "library"
    const val FEED = "feed"
    const val SETTINGS = "settings"
    const val SEARCH = "search"
    const val EXPLORE = "explore"
    const val DETAILS = "details/{mangaId}"
    const val READER = "reader/{mangaId}"

    fun details(mangaId: String): String = "details/$mangaId"

    fun reader(mangaId: String): String = "reader/$mangaId"
}

private data class TabItem(
    val route: String,
    val label: Int,
    val icon: ImageVector,
)

@Composable
fun MLordNavHost(
    settings: AppSettings,
    versionName: String,
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val tabs = listOf(
        TabItem(Routes.HISTORY, R.string.nav_history, Icons.Outlined.History),
        TabItem(Routes.LIBRARY, R.string.nav_library, Icons.Outlined.CollectionsBookmark),
        TabItem(Routes.FEED, R.string.nav_feed, Icons.Outlined.DynamicFeed),
        TabItem(Routes.SETTINGS, R.string.nav_settings, Icons.Outlined.Settings),
    )

    SharedTransitionLayout {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            bottomBar = {
                if (tabs.any { it.route == currentRoute }) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                        tonalElevation = 0.dp,
                    ) {
                        tabs.forEach { tab ->
                            val selected = currentRoute == tab.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    if (!selected) {
                                        navController.navigate(tab.route) {
                                            popUpTo(navController.graph.findStartDestination().id) {
                                                saveState = true
                                            }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = tab.icon,
                                        contentDescription = stringResource(tab.label),
                                    )
                                },
                                label = { Text(stringResource(tab.label)) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                    selectedTextColor = MaterialTheme.colorScheme.onSurface,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                ),
                            )
                        }
                    }
                }
            },
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = Routes.HISTORY,
                modifier = Modifier.padding(innerPadding),
                enterTransition = {
                    fadeIn(tween(220)) + scaleIn(initialScale = 0.98f, animationSpec = tween(220))
                },
                exitTransition = { fadeOut(tween(160)) },
                popEnterTransition = { fadeIn(tween(220)) },
                popExitTransition = { fadeOut(tween(160)) },
            ) {
                composable(Routes.HISTORY) {
                    HistoryRoute(
                        sharedTransitionScope = this@SharedTransitionLayout,
                        animatedVisibilityScope = this,
                        onOpenManga = { navController.navigate(Routes.details(it)) },
                        onExplore = { navController.navigate(Routes.EXPLORE) },
                        onSearch = { navController.navigate(Routes.SEARCH) },
                    )
                }
                composable(Routes.LIBRARY) {
                    LibraryRoute(
                        sharedTransitionScope = this@SharedTransitionLayout,
                        animatedVisibilityScope = this,
                        onOpenManga = { navController.navigate(Routes.details(it)) },
                        onExplore = { navController.navigate(Routes.EXPLORE) },
                    )
                }
                composable(Routes.FEED) {
                    FeedRoute(
                        sharedTransitionScope = this@SharedTransitionLayout,
                        animatedVisibilityScope = this,
                        onOpenManga = { navController.navigate(Routes.details(it)) },
                        onExplore = { navController.navigate(Routes.EXPLORE) },
                    )
                }
                composable(Routes.SETTINGS) {
                    SettingsRoute(versionName = versionName)
                }
                composable(Routes.SEARCH) {
                    SearchRoute(
                        sharedTransitionScope = this@SharedTransitionLayout,
                        animatedVisibilityScope = this,
                        onOpenManga = { navController.navigate(Routes.details(it)) },
                        onBack = { navController.popBackStack() },
                    )
                }
                composable(Routes.EXPLORE) {
                    ExploreScreen(onBack = { navController.popBackStack() })
                }
                composable(
                    route = Routes.DETAILS,
                    arguments = listOf(navArgument("mangaId") { type = NavType.StringType }),
                ) {
                    DetailsRoute(
                        sharedTransitionScope = this@SharedTransitionLayout,
                        animatedVisibilityScope = this,
                        onBack = { navController.popBackStack() },
                        onStartReading = { navController.navigate(Routes.reader(it)) },
                    )
                }
                composable(
                    route = Routes.READER,
                    arguments = listOf(navArgument("mangaId") { type = NavType.StringType }),
                ) {
                    ReaderPlaceholderScreen(onBack = { navController.popBackStack() })
                }
            }
        }
    }
}
