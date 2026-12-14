package com.makmur.app.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.makmur.app.ui.screen.auth.AuthFormScreen
import com.makmur.app.ui.screen.auth.WelcomeScreen
import com.makmur.app.ui.screen.home.GuestHomeScreen

@Composable
fun MakMurNavHost() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "welcome"
    ) {
        composable("welcome") {
            WelcomeScreen(
                onLoginClick = { navController.navigate("login") },
                onRegisterClick = { navController.navigate("register") },
                onGuestClick = { navController.navigate("guest_home") }
            )
        }

        composable("login") {
            AuthFormScreen(
                isRegister = false,
                onBack = { navController.popBackStack() }
            )
        }

        composable("register") {
            AuthFormScreen(
                isRegister = true,
                onBack = { navController.popBackStack() }
            )
        }

        composable("guest_home") {
            GuestHomeScreen(
                onBack = { navController.popBackStack() }
            )
        }
    }
}