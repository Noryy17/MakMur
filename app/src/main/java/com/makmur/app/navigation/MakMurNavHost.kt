package com.makmur.app.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.navArgument
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.makmur.app.ui.screen.auth.AuthFormScreen
import com.makmur.app.ui.screen.auth.AuthViewModel
import com.makmur.app.ui.screen.auth.WelcomeScreen
import com.makmur.app.ui.screen.catalog.CatalogSearchScreen
import com.makmur.app.ui.screen.catalog.PlaceDetailScreen
import com.makmur.app.ui.screen.home.AccountHomeScreen
import com.makmur.app.ui.screen.home.AccountProfileScreen
import com.makmur.app.ui.screen.home.GuestHomeScreen

@Composable
fun MakMurNavHost() {
    val nav = rememberNavController()
    val auth: AuthViewModel = viewModel()

    NavHost(navController = nav, startDestination = "welcome") {
        composable("welcome") {
            WelcomeScreen(
                onLoginClick = {
                    auth.clearErrors()
                    nav.navigate("login")
                },
                onRegisterClick = {
                    auth.clearErrors()
                    nav.navigate("register")
                },
                onGuestClick = { nav.navigate("guest_home") }
            )
        }

        composable("login") {
            LaunchedEffect(auth.user) {
                if (auth.user != null) {
                    nav.navigate("account_home") {
                        popUpTo("welcome") { inclusive = true }
                        launchSingleTop = true
                    }
                }
            }

            AuthFormScreen(
                isRegister = false,
                onBack = { nav.popBackStack() },
                initialEmail = auth.loginEmail,
                busy = auth.busy,
                fieldErrors = auth.fieldErrors,
                serverMessage = auth.message,
                successMessage = auth.successMessage,
                onEdited = auth::clearErrors,
                onSubmit = { _, email, password -> auth.login(email, password) }
            )
        }

        composable("register") {
            LaunchedEffect(auth.registeredEmail) {
                if (auth.registeredEmail != null) {
                    nav.navigate("login") {
                        popUpTo("register") { inclusive = true }
                        launchSingleTop = true
                    }
                    auth.clearRegistration()
                }
            }

            AuthFormScreen(
                isRegister = true,
                onBack = { nav.popBackStack() },
                busy = auth.busy,
                fieldErrors = auth.fieldErrors,
                serverMessage = auth.message,
                onEdited = auth::clearErrors,
                onSubmit = auth::register
            )
        }

        composable("guest_home") {
            GuestHomeScreen(
                onBack = { nav.popBackStack() },
                onSearch = { nav.navigate("catalog_search") },
                onOpenPlace = { nav.navigate("place/" + it) }
            )
        }

        composable("account_home") {
            val user = auth.user
            LaunchedEffect(user) {
                if (user == null && nav.currentDestination?.route == "account_home") {
                    nav.navigate("welcome") {
                        popUpTo("account_home") { inclusive = true }
                        launchSingleTop = true
                    }
                }
            }
            if (user != null) {
                AccountHomeScreen(
                    user = user,
                    onProfile = { nav.navigate("account_profile") },
                    onSearch = { nav.navigate("catalog_search") },
                    onOpenPlace = { nav.navigate("place/" + it) }
                )
            }
        }

        composable("account_profile") {
            val user = auth.user
            LaunchedEffect(user) {
                if (user == null && nav.currentDestination?.route == "account_profile") {
                    nav.navigate("welcome") {
                        popUpTo("account_home") { inclusive = true }
                        launchSingleTop = true
                    }
                }
            }
            if (user != null) {
                AccountProfileScreen(
                    user = user,
                    busy = auth.busy,
                    error = auth.message,
                    onBack = { nav.popBackStack() },
                    onLogout = auth::logout
                )
            }
        }

        composable("catalog_search") {
            CatalogSearchScreen(
                onBack = { nav.popBackStack() },
                onOpenPlace = { nav.navigate("place/" + it) }
            )
        }

        composable(
            route = "place/{placeId}",
            arguments = listOf(navArgument("placeId") { type = NavType.LongType })
        ) { entry ->
            val placeId = requireNotNull(entry.arguments).getLong("placeId")
            PlaceDetailScreen(placeId, onBack = { nav.popBackStack() })
        }
    }
}
