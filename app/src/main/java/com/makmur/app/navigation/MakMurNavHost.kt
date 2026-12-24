package com.makmur.app.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.navArgument
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.makmur.app.ui.screen.admin.AdminCategoriesScreen
import com.makmur.app.ui.screen.admin.AdminHomeScreen
import com.makmur.app.ui.screen.admin.AdminMenusScreen
import com.makmur.app.ui.screen.admin.AdminPlacesScreen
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
    val session by auth.session.collectAsState()
    val user = session?.user

    // Kalau sesi tersimpan masih ada, aplikasi langsung membuka Home akun.
    val startRoute = rememberSaveable { if (user == null) "welcome" else "account_home" }

    // Sesi bisa berakhir dari layar mana saja (logout atau ditolak server), lalu kembali ke awal.
    var signedIn by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(user == null) {
        if (user != null) {
            signedIn = true
        } else if (signedIn) {
            signedIn = false
            nav.navigate("welcome") {
                popUpTo(nav.graph.id) { inclusive = true }
                launchSingleTop = true
            }
        }
    }

    NavHost(navController = nav, startDestination = startRoute) {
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
            LaunchedEffect(user == null) {
                if (user != null) {
                    nav.navigate("account_home") {
                        popUpTo(nav.graph.id) { inclusive = true }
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
            if (user != null) {
                AccountHomeScreen(
                    user = user,
                    onProfile = { nav.navigate("account_profile") },
                    onSearch = { nav.navigate("catalog_search") },
                    onOpenPlace = { nav.navigate("place/" + it) },
                    onAdmin = { nav.navigate("admin_home") }
                )
            }
        }

        composable("account_profile") {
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

        // Layar Admin hanya ditampilkan untuk role admin. Server juga memeriksa role di setiap permintaan.
        composable("admin_home") {
            if (user?.isAdmin == true) AdminHomeScreen(
                onBack = { nav.popBackStack() },
                onPlaces = { nav.navigate("admin_places") },
                onCategories = { nav.navigate("admin_categories") }
            )
        }

        composable("admin_places") {
            if (user?.isAdmin == true) AdminPlacesScreen(
                onBack = { nav.popBackStack() },
                onMenus = { nav.navigate("admin_menus/" + it) }
            )
        }

        composable("admin_categories") {
            if (user?.isAdmin == true) AdminCategoriesScreen(onBack = { nav.popBackStack() })
        }

        composable(
            route = "admin_menus/{placeId}",
            arguments = listOf(navArgument("placeId") { type = NavType.LongType })
        ) {
            if (user?.isAdmin == true) AdminMenusScreen(onBack = { nav.popBackStack() })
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
