package com.example.login

import CartScreen
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.foodapp.ui.theme.HomeScreen
import com.example.login.Theme.AdminScreen
import com.example.login.Theme.ProfileScreen
import com.example.login.Theme.LoginScreen
import com.example.login.Theme.SignUpScreen
import com.example.login.ViewModel.AuthViewModel
import com.example.login.ViewModel.ProductViewModel


@Composable
fun AppNewsScreen(authViewModel: AuthViewModel, navController: NavHostController = rememberNavController())  {
    val loginState by authViewModel.loginState.collectAsState()
    val registeredRole by authViewModel.registeredRole.collectAsState()
    val onSignUpClicked: () -> Unit = {
        navController.navigate(Screen.signup.route)
    }
    val onHomeClicked: () -> Unit = {
        navController.navigate(Screen.Home.route)
    }
    val onProfileClicked: () -> Unit = {
        navController.navigate(Screen.Profile.route)
    }


    // Kiểm tra loginState

    LaunchedEffect(loginState, registeredRole) {
        if (loginState) {
            if (registeredRole == "admin") {
                navController.navigate(Screen.Admin.route) {
                    popUpTo(Screen.Login.route) { inclusive = true }
                }
            } else {
                navController.navigate(Screen.Home.route) {
                    popUpTo(Screen.Login.route) { inclusive = true }
                }
            }
        }
    }

    NavHost(navController = navController, startDestination = Screen.Login.route) {
        composable(Screen.Login.route) {
            LoginScreen(
                authViewModel = authViewModel,
                onSignUpClicked = { navController.navigate(Screen.signup.route) }
            )
        }
        composable(Screen.signup.route) {
            SignUpScreen(authViewModel = authViewModel)
        }
        composable(Screen.Home.route) {
            HomeScreen(navController,productViewModel = viewModel())
        }
        composable(Screen.Cart.route) {
            CartScreen(navController = navController,authViewModel = authViewModel)
        }
        composable(Screen.Profile.route) {
            ProfileScreen(
                onLogoutClick = { authViewModel.logout() },
                onEditProfileClick = { /* TODO: Navigate to Edit Profile */ },

                onChangePasswordClick = { /* TODO: Navigate to Change Password */ },
                onHomeClick = { navController.navigate(Screen.Home.route) },
                onFavoritesClick  = { navController.navigate(Screen.Cart.route) },
                onProfileClick = {},
                authViewModel = authViewModel
            )
        }
//        composable(Screen.Favorites.route) {
//            FavoritesScreen()
//        }
        composable(Screen.Admin.route) {
            AdminScreen(navController,authViewModel = authViewModel)
        }
        composable(
            "productDetails/{name}",
            arguments = listOf(
                navArgument("name") { type = NavType.StringType },
            )
        ) { backStackEntry ->
            val name = backStackEntry.arguments?.getString("name") ?: ""
            val productViewModel: ProductViewModel = viewModel()
            ProductScreen(
                name = name,

                navController = navController
            )
        }
    }
}

enum class Screen(val route: String) {
    Login("login"),
    Home("home"),
    Profile("profile"),
    Cart("cart"),
    signup("signup"),
    Admin("admin")

}
