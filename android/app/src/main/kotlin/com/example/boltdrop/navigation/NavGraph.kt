package com.example.boltdrop.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.boltdrop.ui.screens.HomeScreen
import com.example.boltdrop.ui.screens.ReceiveScreen
import com.example.boltdrop.ui.screens.SendScreen
import com.example.boltdrop.ui.screens.SplashScreen

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Home : Screen("home")
    object Send : Screen("send")
    object Receive : Screen("receive")
}

@Composable
fun BoltDropNavGraph(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = Screen.Splash.route
    ) {
        composable(Screen.Splash.route) {
            SplashScreen(onAnimationFinished = {
                navController.navigate(Screen.Home.route) {
                    popUpTo(Screen.Splash.route) { inclusive = true }
                }
            })
        }
        composable(Screen.Home.route) {
            HomeScreen(
                onSendClick = { navController.navigate(Screen.Send.route) },
                onReceiveClick = { navController.navigate(Screen.Receive.route) },
                onHistoryClick = { /* This is handled inside HomeScreen tabs now, but keeping for compatibility if needed */ }
            )
        }
        composable(Screen.Send.route) {
            SendScreen(onBackClick = { navController.popBackStack() })
        }
        composable(Screen.Receive.route) {
            ReceiveScreen(onBackClick = { navController.popBackStack() })
        }
    }
}
