package com.example.acopiados.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.acopiados.ui.auth.AuthViewModel
import com.example.acopiados.ui.notifications.NotificationViewModel
import com.example.acopiados.ui.notifications.NotificationsScreen

sealed class Screen(val route: String) {
    object Login : Screen("login")
    object Register : Screen("register")
    object ForgotPassword : Screen("forgot_password")
    object Home : Screen("home")
    object Donate : Screen("donate?centroId={centroId}") {
        fun createRoute(centroId: Long? = null) = if (centroId != null) "donate?centroId=$centroId" else "donate"
    }
    object SearchCentros : Screen("search_centros")
    object SearchRecursos : Screen("search_recursos")
    object SolicitarRecursos : Screen("solicitar_recursos?centroId={centroId}") {
        fun createRoute(centroId: Long? = null) = if (centroId != null) "solicitar_recursos?centroId=$centroId" else "solicitar_recursos"
    }
    object VistaCentro : Screen("vista_centro/{centroId}") {
        fun createRoute(centroId: Long) = "vista_centro/$centroId"
    }
    object Map : Screen("map")
    object Profile : Screen("profile")
    object Config : Screen("config")
    object Feed : Screen("feed")
    object Notifications : Screen("notifications")
}

@Composable
fun AppNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
    authViewModel: AuthViewModel = hiltViewModel()
) {
    val isLoggedIn by authViewModel.isLoggedIn.collectAsState(initial = null)
    val notificationViewModel: NotificationViewModel = hiltViewModel()
    val unreadCount by notificationViewModel.unreadCount.collectAsState()

    if (isLoggedIn == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    val startDestination = if (isLoggedIn == true) Screen.Home.route else Screen.Login.route

    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    ) {
        composable(Screen.Login.route) {
            LoginScreen(
                onLogin = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                },
                onRegister = { navController.navigate(Screen.Register.route) },
                onForgotPassword = { navController.navigate(Screen.ForgotPassword.route) }
            )
        }
        composable(Screen.ForgotPassword.route) {
            ForgotPasswordScreen(onBack = { navController.popBackStack() })
        }
        composable(Screen.Register.route) {
            RegisterScreen(
                onRegister = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                },
                onBack = { navController.popBackStack() }
            )
        }
        composable(Screen.Home.route) {
            HomeScreen(
                onOpenDonate = { navController.navigate(Screen.Donate.createRoute()) },
                onOpenSolicitar = { navController.navigate(Screen.SolicitarRecursos.createRoute()) },
                onOpenSearchCentros = { navController.navigate(Screen.SearchCentros.route) },
                onOpenSearchRecursos = { navController.navigate(Screen.SearchRecursos.route) },
                onOpenMap = { navController.navigate(Screen.Map.route) },
                onOpenProfile = { navController.navigate(Screen.Profile.route) },
                onOpenConfig = { navController.navigate(Screen.Config.route) },
                onOpenFeed = { navController.navigate(Screen.Feed.route) },
                onOpenNotifications = { navController.navigate(Screen.Notifications.route) },
                unreadCount = unreadCount
            )
        }
        composable(
            route = Screen.Donate.route,
            arguments = listOf(navArgument("centroId") {
                type = NavType.LongType
                defaultValue = 0L
            })
        ) { backStackEntry ->
            val centroId = backStackEntry.arguments?.getLong("centroId") ?: 0L
            val actualId = if (centroId == 0L) null else centroId
            DonateScreen(
                centroId = actualId,
                onBack = { navController.popBackStack() },
                onOpenProfile = { navController.navigate(Screen.Profile.route) }
            )
        }
        composable(Screen.SearchCentros.route) {
            SearchCentrosScreen(
                onCentroClick = { centroId -> navController.navigate(Screen.VistaCentro.createRoute(centroId)) },
                onProfile = { navController.navigate(Screen.Profile.route) },
                onBack = { navController.popBackStack() },
                onConfig = { navController.navigate(Screen.Config.route) },
                onNotifications = { navController.navigate(Screen.Notifications.route) },
                unreadCount = unreadCount
            )
        }
        composable(Screen.SearchRecursos.route) {
            SearchRecursosScreen(
                onProfile = { navController.navigate(Screen.Profile.route) },
                onBack = { navController.popBackStack() },
                onConfig = { navController.navigate(Screen.Config.route) },
                onNotifications = { navController.navigate(Screen.Notifications.route) },
                unreadCount = unreadCount
            )
        }
        composable(
            route = Screen.SolicitarRecursos.route,
            arguments = listOf(navArgument("centroId") {
                type = NavType.LongType
                defaultValue = 0L
            })
        ) { backStackEntry ->
            val centroId = backStackEntry.arguments?.getLong("centroId") ?: 0L
            val actualId = if (centroId == 0L) null else centroId
            SolicitarRecursosScreen(
                centroId = actualId,
                onBack = { navController.popBackStack() },
                onOpenProfile = { navController.navigate(Screen.Profile.route) }
            )
        }
        composable(
            route = Screen.VistaCentro.route,
            arguments = listOf(navArgument("centroId") { type = NavType.LongType })
        ) { backStackEntry ->
            val centroId = backStackEntry.arguments?.getLong("centroId") ?: 0L
            VistaCentroScreen(
                centroId = centroId,
                onDonar = { id -> navController.navigate(Screen.Donate.createRoute(id)) },
                onSolicitar = { id -> navController.navigate(Screen.SolicitarRecursos.createRoute(id)) },
                onBack = { navController.popBackStack() }
            )
        }
        composable(Screen.Map.route) {
            MapScreen(
                onCentroClick = { centroId -> navController.navigate(Screen.VistaCentro.createRoute(centroId)) },
                onBack = { navController.popBackStack() }
            )
        }
        composable(Screen.Profile.route) {
            ProfileScreen(
                onBack = { navController.popBackStack() },
                onLogout = {
                    authViewModel.logout()
                    navController.navigate(Screen.Login.route) {
                        popUpTo(navController.graph.id) { inclusive = true }
                    }
                }
            )
        }
        composable(Screen.Feed.route) {
            FeedScreen(
                onBack = { navController.popBackStack() },
                onProfile = { navController.navigate(Screen.Profile.route) },
                onConfig = { navController.navigate(Screen.Config.route) },
                onNotifications = { navController.navigate(Screen.Notifications.route) },
                unreadCount = unreadCount
            )
        }
        composable(Screen.Notifications.route) {
            NotificationsScreen(onBack = { navController.popBackStack() })
        }
        composable(Screen.Config.route) {
            ConfigScreen(
                onBack = { navController.popBackStack() },
                onProfile = { navController.navigate(Screen.Profile.route) },
                onLogout = {
                    authViewModel.logout()
                    navController.navigate(Screen.Login.route) {
                        popUpTo(navController.graph.id) { inclusive = true }
                    }
                },
                onNotifications = { navController.navigate(Screen.Notifications.route) },
                unreadCount = unreadCount
            )
        }
    }
}
