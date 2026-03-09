package com.newsmxtv.app.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.navArgument
import com.newsmxtv.app.ui.auth.AuthViewModel
import com.newsmxtv.app.ui.auth.LoginScreen
import com.newsmxtv.app.ui.auth.RegisterScreen
import com.newsmxtv.app.ui.bookmarks.BookmarksScreen
import com.newsmxtv.app.ui.bookmarks.BookmarksViewModel
import com.newsmxtv.app.ui.detail.ArticleDetailScreen
import com.newsmxtv.app.ui.detail.ArticleDetailViewModel
import com.newsmxtv.app.ui.home.HomeScreen
import com.newsmxtv.app.ui.home.HomeViewModel
import com.newsmxtv.app.ui.profile.ProfileScreen
import com.newsmxtv.app.ui.profile.ProfileViewModel
import com.newsmxtv.app.ui.search.SearchScreen
import com.newsmxtv.app.ui.search.SearchViewModel

object Routes {
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val HOME = "home"
    const val SEARCH = "search"
    const val BOOKMARKS = "bookmarks"
    const val PROFILE = "profile"
    const val ARTICLE_DETAIL = "article/{slug}"

    fun articleDetail(slug: String) = "article/$slug"
}

sealed class BottomNavItem(val route: String, val label: String, val icon: ImageVector) {
    data object Home : BottomNavItem(Routes.HOME, "Inicio", Icons.Default.Home)
    data object Search : BottomNavItem(Routes.SEARCH, "Buscar", Icons.Default.Search)
    data object Bookmarks : BottomNavItem(Routes.BOOKMARKS, "Guardados", Icons.Default.Bookmark)
    data object Profile : BottomNavItem(Routes.PROFILE, "Perfil", Icons.Default.Person)
}

val bottomNavItems = listOf(
    BottomNavItem.Home,
    BottomNavItem.Search,
    BottomNavItem.Bookmarks,
    BottomNavItem.Profile,
)

@Composable
fun AppNavHost(
    navController: NavHostController,
    startDestination: String,
) {
    val authViewModel: AuthViewModel = hiltViewModel()
    val authState by authViewModel.uiState.collectAsState()

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    // Mostrar bottom bar solo en pantallas principales (autenticado)
    val showBottomBar = currentRoute in listOf(Routes.HOME, Routes.SEARCH, Routes.BOOKMARKS, Routes.PROFILE)

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    bottomNavItems.forEach { item ->
                        val selected = navBackStackEntry?.destination?.hierarchy?.any {
                            it.route == item.route
                        } == true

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
                            icon = { Icon(item.icon, contentDescription = item.label) },
                            label = { Text(item.label) },
                        )
                    }
                }
            }
        },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = Modifier.padding(innerPadding),
        ) {
            composable(Routes.LOGIN) {
                LoginScreen(
                    uiState = authState,
                    onLogin = { email, password -> authViewModel.login(email, password) },
                    onNavigateToRegister = { navController.navigate(Routes.REGISTER) },
                )
                if (authState.isAuthenticated) {
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                }
            }

            composable(Routes.REGISTER) {
                RegisterScreen(
                    uiState = authState,
                    onRegister = { name, email, password -> authViewModel.register(name, email, password) },
                    onNavigateToLogin = { navController.popBackStack() },
                )
                if (authState.isAuthenticated) {
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                }
            }

            composable(Routes.HOME) {
                val homeViewModel: HomeViewModel = hiltViewModel()
                val homeState by homeViewModel.uiState.collectAsState()

                HomeScreen(
                    uiState = homeState,
                    onArticleClick = { slug -> navController.navigate(Routes.articleDetail(slug)) },
                    onLogout = {
                        authViewModel.logout()
                        navController.navigate(Routes.LOGIN) {
                            popUpTo(0) { inclusive = true }
                        }
                    },
                    onLoadMore = { homeViewModel.loadMore() },
                    onSelectCategory = { homeViewModel.selectCategory(it) },
                )
            }

            composable(Routes.SEARCH) {
                val searchViewModel: SearchViewModel = hiltViewModel()
                val searchState by searchViewModel.uiState.collectAsState()

                SearchScreen(
                    uiState = searchState,
                    onQueryChange = { searchViewModel.onQueryChange(it) },
                    onSearch = { searchViewModel.search() },
                    onArticleClick = { slug -> navController.navigate(Routes.articleDetail(slug)) },
                    onBack = { navController.popBackStack() },
                )
            }

            composable(Routes.BOOKMARKS) {
                val bookmarksViewModel: BookmarksViewModel = hiltViewModel()
                val bookmarksState by bookmarksViewModel.uiState.collectAsState()

                BookmarksScreen(
                    uiState = bookmarksState,
                    onArticleClick = { slug -> navController.navigate(Routes.articleDetail(slug)) },
                    onRemoveBookmark = { bookmarksViewModel.removeBookmark(it) },
                    onBack = { navController.popBackStack() },
                )
            }

            composable(Routes.PROFILE) {
                val profileViewModel: ProfileViewModel = hiltViewModel()
                val profileState by profileViewModel.uiState.collectAsState()

                ProfileScreen(
                    uiState = profileState,
                    onSave = { name, bio -> profileViewModel.updateProfile(name, bio) },
                    onBack = { navController.popBackStack() },
                    onClearMessage = { profileViewModel.clearMessage() },
                )
            }

            composable(
                route = Routes.ARTICLE_DETAIL,
                arguments = listOf(navArgument("slug") { type = NavType.StringType }),
            ) {
                val detailViewModel: ArticleDetailViewModel = hiltViewModel()
                val detailState by detailViewModel.uiState.collectAsState()

                ArticleDetailScreen(
                    uiState = detailState,
                    onBack = { navController.popBackStack() },
                    onToggleBookmark = { detailViewModel.toggleBookmark() },
                )
            }
        }
    }
}
