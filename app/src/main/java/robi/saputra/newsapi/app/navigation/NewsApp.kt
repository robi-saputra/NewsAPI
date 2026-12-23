package robi.saputra.newsapi.app.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.navigation.NavType
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.navArgument
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.NavGraph.Companion.findStartDestination
import robi.saputra.newsapi.core.designsystem.component.NewsBottomBar
import robi.saputra.newsapi.domain.model.NewsArticle
import robi.saputra.newsapi.feature.bookmark.BookmarkScreen
import robi.saputra.newsapi.feature.history.HistoryScreen
import robi.saputra.newsapi.feature.home.HomeRoute
import robi.saputra.newsapi.feature.detail.NewsDetailRoute
import robi.saputra.newsapi.feature.setting.SettingScreen

fun shouldNavigateToTopLevel(
    currentRoute: String?,
    target: TopLevelDestination,
): Boolean = currentRoute != target.route

fun navigateToTopLevelDestination(
    navController: NavHostController,
    target: TopLevelDestination,
) {
    if (shouldNavigateToTopLevel(
            currentRoute = navController.currentBackStackEntry?.destination?.route,
            target = target,
        )
    ) {
        navController.navigate(target.route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }
}

@Composable
fun NewsApp(
    modifier: Modifier = Modifier,
    darkTheme: Boolean = false,
    onThemeChanged: (Boolean) -> Unit = {},
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showBottomBar = shouldShowBottomBar(currentRoute)
    val selectedDestination = TopLevelDestination.fromRoute(currentRoute)
        ?: TopLevelDestination.HOME

    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = if (showBottomBar) {
            {
                NewsBottomBar(
                    destinations = TopLevelDestination.entries,
                    selectedDestination = selectedDestination,
                    onDestinationSelected = { target ->
                        navigateToTopLevelDestination(navController, target)
                    },
                )
            }
        } else {
            {}
        },
    ) { innerPadding ->
        NewsNavHost(
            navController = navController,
            darkTheme = darkTheme,
            onThemeChanged = onThemeChanged,
            modifier = if (showBottomBar) {
                Modifier.padding(innerPadding)
            } else {
                Modifier.padding(bottom = innerPadding.calculateBottomPadding())
            },
        )
    }
}

@Suppress("EffectKeys")
@Composable
private fun NewsNavHost(
    navController: NavHostController,
    darkTheme: Boolean,
    onThemeChanged: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    NavHost(
        navController = navController,
        startDestination = TopLevelDestination.HOME.route,
        modifier = modifier,
    ) {
        composable(TopLevelDestination.HOME.route) {
            HomeRoute(
                onNavigateToBookmarks = {
                    navigateToTopLevelDestination(navController, TopLevelDestination.BOOKMARK)
                },
                onArticleClick = { data -> navController.navigate(data.toRoute()) },
            )
        }
        composable(TopLevelDestination.HISTORY.route) {
            HistoryScreen(
                onArticleClick = { article ->
                    navController.navigate(article.toDetailRouteData().toRoute())
                },
            )
        }
        composable(TopLevelDestination.BOOKMARK.route) {
            BookmarkScreen(
                onArticleClick = { article ->
                    navController.navigate(article.toDetailRouteData().toRoute())
                },
            )
        }
        composable(TopLevelDestination.SETTING.route) {
            SettingScreen(
                darkTheme = darkTheme,
                onThemeChanged = onThemeChanged,
            )
        }
        composable(
            route = "$NEWS_DETAIL_ROUTE/{payload}",
            arguments = listOf(navArgument("payload") { type = NavType.StringType }),
        ) { entry ->
            val data = decodeNewsDetailRoute(
                "$NEWS_DETAIL_ROUTE/${entry.arguments?.getString("payload").orEmpty()}",
            )
            if (data == null) {
                androidx.compose.runtime.LaunchedEffect(Unit) {
                    navController.popBackStack()
                }
            } else {
                NewsDetailRoute(
                    data = data,
                    onBack = { navController.popBackStack() },
                )
            }
        }
    }
}

private fun NewsArticle.toDetailRouteData() = NewsDetailRouteData(
    title = title,
    imageUrl = imageUrl,
    source = source,
    publishedAt = publishedAt,
    description = description,
    articleUrl = url,
    category = topic.name,
)
