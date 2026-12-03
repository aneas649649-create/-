package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.local.CinemaDatabase
import com.example.data.local.SessionPreferences
import com.example.data.model.UserEntity
import com.example.data.repository.AuthRepository
import com.example.data.repository.CatalogRepository
import com.example.ui.screens.AdminScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.FavoritesScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.PlayerScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.ShowDetailScreen
import com.example.ui.theme.CinemaPlusTheme
import com.example.ui.viewmodel.AppViewModel

object Routes {
    const val HOME = "home"
    const val FAVORITES = "favorites"
    const val ADMIN = "admin"
    const val PROFILE = "profile"
    const val DETAIL = "detail/{showId}"
    const val PLAYER = "player/{episodeId}"

    fun detail(showId: Long) = "detail/$showId"
    fun player(episodeId: Long) = "player/$episodeId"
}

private data class BottomTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CinemaPlusTheme {
                CinemaPlusRoot()
            }
        }
    }
}

@Composable
fun CinemaPlusRoot() {
    val context = LocalContext.current.applicationContext
    val database = remember { CinemaDatabase.getInstance(context) }
    val sessionPrefs = remember { SessionPreferences(context) }
    val authRepository = remember { AuthRepository(database.cinemaDao(), sessionPrefs) }
    val catalogRepository = remember { CatalogRepository(database.cinemaDao()) }

    val viewModel: AppViewModel = viewModel(
        factory = AppViewModel.Factory(authRepository, catalogRepository)
    )

    val isInitialized by viewModel.isInitialized.collectAsStateWithLifecycle()
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val authLoading by viewModel.authLoading.collectAsStateWithLifecycle()
    val authError by viewModel.authError.collectAsStateWithLifecycle()

    if (!isInitialized) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
        }
        return
    }

    val user = currentUser
    if (user == null) {
        AuthScreen(
            isLoading = authLoading,
            errorMessage = authError,
            onLogin = viewModel::login,
            onRegisterViewer = viewModel::registerViewer,
            onClearError = viewModel::clearAuthError
        )
    } else {
        AuthenticatedAppShell(
            currentUser = user,
            viewModel = viewModel
        )
    }
}

@Composable
private fun AuthenticatedAppShell(
    currentUser: UserEntity,
    viewModel: AppViewModel
) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val allShows by viewModel.allShows.collectAsStateWithLifecycle()
    val filteredShows by viewModel.filteredShows.collectAsStateWithLifecycle()
    val allSeasons by viewModel.allSeasons.collectAsStateWithLifecycle()
    val allEpisodes by viewModel.allEpisodes.collectAsStateWithLifecycle()
    val favoriteShowIds by viewModel.favoriteShowIds.collectAsStateWithLifecycle()
    val watchHistory by viewModel.watchHistory.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val mediaFilter by viewModel.mediaFilter.collectAsStateWithLifecycle()
    val selectedGenre by viewModel.selectedGenre.collectAsStateWithLifecycle()
    val statusMessage by viewModel.statusMessage.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(statusMessage) {
        val msg = statusMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatusMessage()
        }
    }

    val tabs = buildList {
        add(BottomTab(Routes.HOME, "الرئيسية", Icons.Filled.Home, Icons.Outlined.Home))
        add(BottomTab(Routes.FAVORITES, "المفضلة", Icons.Filled.Bookmark, Icons.Outlined.BookmarkBorder))
        if (currentUser.isAdmin) {
            add(BottomTab(Routes.ADMIN, "الإدارة", Icons.Filled.AdminPanelSettings, Icons.Outlined.AdminPanelSettings))
        }
        add(BottomTab(Routes.PROFILE, "حسابي", Icons.Filled.Person, Icons.Outlined.Person))
    }

    val showBottomBar = currentRoute in tabs.map { it.route }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    tonalElevation = 6.dp,
                    modifier = Modifier.navigationBarsPadding()
                ) {
                    tabs.forEach { tab ->
                        val selected = currentRoute == tab.route
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                navController.navigate(tab.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                    contentDescription = tab.label
                                )
                            },
                            label = {
                                Text(
                                    text = tab.label,
                                    style = MaterialTheme.typography.labelSmall
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            modifier = Modifier.testTag("nav_tab_${tab.route}")
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Routes.HOME,
            modifier = Modifier.fillMaxSize()
        ) {
            composable(Routes.HOME) {
                HomeScreen(
                    currentUser = currentUser,
                    allShows = allShows,
                    filteredShows = filteredShows,
                    allSeasons = allSeasons,
                    favoriteShowIds = favoriteShowIds,
                    searchQuery = searchQuery,
                    mediaFilter = mediaFilter,
                    selectedGenre = selectedGenre,
                    onSearchQueryChange = viewModel::updateSearchQuery,
                    onMediaFilterChange = viewModel::updateMediaFilter,
                    onGenreChange = viewModel::updateSelectedGenre,
                    onShowClick = { showId -> navController.navigate(Routes.detail(showId)) },
                    onToggleFavorite = viewModel::toggleFavorite,
                    onOpenAdmin = {
                        if (currentUser.isAdmin) {
                            navController.navigate(Routes.ADMIN) {
                                launchSingleTop = true
                            }
                        }
                    },
                    modifier = Modifier
                        .statusBarsPadding()
                        .padding(bottom = innerPadding.calculateBottomPadding())
                )
            }

            composable(Routes.FAVORITES) {
                FavoritesScreen(
                    allShows = allShows,
                    allSeasons = allSeasons,
                    allEpisodes = allEpisodes,
                    favoriteShowIds = favoriteShowIds,
                    watchHistory = watchHistory,
                    onShowClick = { showId -> navController.navigate(Routes.detail(showId)) },
                    onEpisodeClick = { episodeId -> navController.navigate(Routes.player(episodeId)) },
                    onToggleFavorite = viewModel::toggleFavorite,
                    modifier = Modifier
                        .statusBarsPadding()
                        .padding(bottom = innerPadding.calculateBottomPadding())
                )
            }

            composable(Routes.ADMIN) {
                AdminScreen(
                    currentUser = currentUser,
                    shows = allShows,
                    seasons = allSeasons,
                    episodes = allEpisodes,
                    onSaveShow = { show -> viewModel.saveShow(show) },
                    onDeleteShow = viewModel::deleteShow,
                    onAddSeason = { showId, number, title, year ->
                        viewModel.addSeason(showId, number, title, year)
                    },
                    onDeleteSeason = viewModel::deleteSeason,
                    onSaveEpisode = { ep -> viewModel.saveEpisode(ep) },
                    onDeleteEpisode = viewModel::deleteEpisode,
                    modifier = Modifier
                        .statusBarsPadding()
                        .padding(bottom = innerPadding.calculateBottomPadding())
                )
            }

            composable(Routes.PROFILE) {
                ProfileScreen(
                    currentUser = currentUser,
                    favoritesCount = favoriteShowIds.size,
                    watchedEpisodesCount = watchHistory.count { it.completed },
                    onOpenAdmin = {
                        if (currentUser.isAdmin) {
                            navController.navigate(Routes.ADMIN) {
                                launchSingleTop = true
                            }
                        }
                    },
                    onLogout = viewModel::logout,
                    modifier = Modifier
                        .statusBarsPadding()
                        .padding(bottom = innerPadding.calculateBottomPadding())
                )
            }

            composable(
                route = Routes.DETAIL,
                arguments = listOf(navArgument("showId") { type = NavType.LongType })
            ) { backStackEntry ->
                val showId = backStackEntry.arguments?.getLong("showId") ?: 0L
                ShowDetailScreen(
                    showId = showId,
                    viewModel = viewModel,
                    onBack = { navController.popBackStack() },
                    onPlayEpisode = { episodeId -> navController.navigate(Routes.player(episodeId)) }
                )
            }

            composable(
                route = Routes.PLAYER,
                arguments = listOf(navArgument("episodeId") { type = NavType.LongType })
            ) { backStackEntry ->
                val episodeId = backStackEntry.arguments?.getLong("episodeId") ?: 0L
                PlayerScreen(
                    episodeId = episodeId,
                    viewModel = viewModel,
                    onBack = { navController.popBackStack() },
                    onSelectEpisode = { nextEpisodeId ->
                        navController.navigate(Routes.player(nextEpisodeId)) {
                            popUpTo(Routes.PLAYER) { inclusive = true }
                        }
                    }
                )
            }
        }
    }
}
