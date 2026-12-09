package com.example.delifoodcompose

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.delifoodcompose.ui.screens.CartScreen
import com.example.delifoodcompose.ui.screens.DetailScreen
import com.example.delifoodcompose.ui.screens.HomeScreen
import com.example.delifoodcompose.ui.screens.LoginScreen
import com.example.delifoodcompose.ui.screens.RegisterScreen
import com.example.delifoodcompose.ui.theme.DeliFoodComposeTheme
import com.example.delifoodcompose.viewmodel.FoodViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            DeliFoodComposeTheme {
                val navController = rememberNavController()
                val foodViewModel: FoodViewModel = viewModel()

                NavHost(navController = navController, startDestination = "login") {
                    composable("login") {
                        LoginScreen(
                            viewModel = foodViewModel,
                            onLoginSuccess = {
                                navController.navigate("home") {
                                    popUpTo("login") { inclusive = true }
                                }
                            },
                            onNavigateToRegister = {
                                navController.navigate("register")
                            }
                        )
                    }
                    composable("register") {
                        RegisterScreen(
                            viewModel = foodViewModel,
                            onRegisterSuccess = {
                                navController.popBackStack()
                            },
                            onNavigateToLogin = {
                                navController.popBackStack()
                            }
                        )
                    }
                    composable("home") {
                        HomeScreen(
                            viewModel = foodViewModel,
                            onFoodClick = { food ->
                                navController.navigate("detail/${food.id}")
                            },
                            onCartClick = {
                                navController.navigate("cart")
                            },
                            onLogoutClick = {
                                foodViewModel.logout()
                                navController.navigate("login") {
                                    popUpTo("home") { inclusive = true }
                                }
                            }
                        )
                    }
                    composable("detail/{foodId}") { backStackEntry ->
                        val foodId = backStackEntry.arguments?.getString("foodId") ?: ""
                        val food = foodViewModel.getFoodById(foodId)
                        if (food != null) {
                            DetailScreen(
                                food = food,
                                onBackClick = { navController.popBackStack() },
                                onAddToCart = { foodItem, qty ->
                                    foodViewModel.addToCart(foodItem, qty)
                                    navController.popBackStack()
                                }
                            )
                        }
                    }
                    composable("cart") {
                        CartScreen(
                            viewModel = foodViewModel,
                            onBack = { navController.popBackStack() },
                            onOrderSuccess = {
                                navController.popBackStack("home", inclusive = false)
                            }
                        )
                    }
                }
            }
        }
    }
}