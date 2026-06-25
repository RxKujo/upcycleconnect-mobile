package com.upcycleconnect.mobile.ui.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.upcycleconnect.mobile.ui.RootViewModel
import com.upcycleconnect.mobile.ui.SessionState
import com.upcycleconnect.mobile.ui.auth.LoginScreen
import com.upcycleconnect.mobile.ui.auth.RegisterScreen
import com.upcycleconnect.mobile.ui.common.LoadingState
import com.upcycleconnect.mobile.ui.marketplace.AnnonceDetailScreen

@Composable
fun AppNavGraph(
    rootViewModel: RootViewModel = viewModel(),
) {
    val navController = rememberNavController()
    val session by rootViewModel.session.collectAsState()

    // Navigation pilotée par l'état de session (login réussi, logout, 401...).
    // Le NavHost reste monté en permanence ; on part d'un écran "splash".
    LaunchedEffect(session) {
        when (session) {
            is SessionState.LoggedIn ->
                navController.navigate(Routes.HOME) {
                    popUpTo(navController.graph.id) { inclusive = true }
                    launchSingleTop = true
                }
            is SessionState.LoggedOut ->
                navController.navigate(Routes.LOGIN) {
                    popUpTo(navController.graph.id) { inclusive = true }
                    launchSingleTop = true
                }
            is SessionState.Loading -> Unit
        }
    }

    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        NavHost(
            navController = navController,
            startDestination = Routes.SPLASH,
        ) {
            composable(Routes.SPLASH) {
                LoadingState()
            }
            composable(Routes.LOGIN) {
                LoginScreen(
                    onLoggedIn = { rootViewModel.onLoggedIn() },
                    onGoToRegister = { navController.navigate(Routes.REGISTER) },
                )
            }
            composable(Routes.REGISTER) {
                RegisterScreen(
                    onRegistered = { navController.popBackStack() },
                    onBackToLogin = { navController.popBackStack() },
                )
            }
            composable(Routes.HOME) {
                when (val s = session) {
                    is SessionState.LoggedIn -> HomeScreen(
                        profile = s.profile,
                        onOpenDetail = { id -> navController.navigate(Routes.annonceDetail(id)) },
                        onLogout = { rootViewModel.logout() },
                    )
                    else -> LoadingState()
                }
            }
            composable(
                route = Routes.ANNONCE_DETAIL,
                arguments = listOf(navArgument(Routes.ARG_ID) { type = NavType.LongType }),
            ) { backStackEntry ->
                val id = backStackEntry.arguments?.getLong(Routes.ARG_ID) ?: -1L
                AnnonceDetailScreen(
                    annonceId = id,
                    onBack = { navController.popBackStack() },
                )
            }
        }
    }
}
