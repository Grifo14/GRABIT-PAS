package com.example.grabt

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument

import com.example.grabt.view.InitialScreen
import com.example.grabt.view.LoginScreen
import com.example.grabt.view.RoleSelectionScreen
import com.example.grabt.view.ClientSignInScreen
import com.example.grabt.view.DeliverySignInScreen
import com.example.grabt.view.RestaurantSignInScreen

import com.example.grabt.view.client.ClientHomeScreen
import com.example.grabt.view.client.RestaurantListScreen
import com.example.grabt.view.client.RestaurantMenuScreen
import com.example.grabt.view.client.CartScreen
import com.example.grabt.view.client.ProfileScreen
import com.example.grabt.view.client.PromoScreen
import com.example.grabt.view.client.OrdersScreen

import com.example.grabt.view.restaurant.RestaurantHomeScreen
import com.example.grabt.view.restaurant.RestaurantOrdersScreen
import com.example.grabt.view.restaurant.RestaurantMenuManagerScreen
import com.example.grabt.view.restaurant.RestaurantProfileScreen

import com.example.grabt.view.delivery.DeliveryHomeScreen
import com.example.grabt.view.delivery.DeliveryProfileScreen

import com.example.grabt.viewmodel.CartViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    val navController = rememberNavController()
                    val cartViewModel: CartViewModel = viewModel()

                    // App navigation graph (all screens now use Firebase Auth + Retrofit Laravel API)
                    NavHost(navController = navController, startDestination = "initial_screen") {
                        // Public / Auth routes
                        composable("initial_screen") { InitialScreen(navController = navController) }
                        composable("login_screen") { LoginScreen(navController = navController) }
                        composable("role_selection") { RoleSelectionScreen(navController = navController) }
                        composable("client_sign_in") { ClientSignInScreen(onNavigateBack = { navController.popBackStack() }) }
                        composable("delivery_sign_in") { DeliverySignInScreen(onNavigateBack = { navController.popBackStack() }) }
                        composable("restaurant_sign_in") { RestaurantSignInScreen(onNavigateBack = { navController.popBackStack() }) }

                        // Client routes
                        composable("client_home") { ClientHomeScreen(navController = navController) }
                        composable("profile_screen") { ProfileScreen(navController = navController, clientId = UserSession.currentClientId) }
                        composable("restaurant_list") { RestaurantListScreen(navController = navController) }
                        composable(
                            route = "restaurant_menu/{restaurantId}",
                            arguments = listOf(navArgument("restaurantId") { type = NavType.IntType })
                        ) { backStackEntry ->
                            val restaurantId = backStackEntry.arguments?.getInt("restaurantId") ?: 0
                            RestaurantMenuScreen(
                                navController = navController,
                                restaurantId = restaurantId,
                                cartViewModel = cartViewModel
                            )
                        }
                        composable("cart_screen") {
                            CartScreen(
                                navController = navController,
                                cartViewModel = cartViewModel,
                                clientId = UserSession.currentClientId
                            )
                        }
                        composable("promo_screen") { PromoScreen(navController = navController) }
                        composable("orders_screen") {
                            OrdersScreen(
                                navController = navController,
                                clientId = UserSession.currentClientId
                            )
                        }

                        // Restaurant routes
                        composable("restaurant_home") {
                            RestaurantHomeScreen(
                                navController = navController,
                                restaurantId = UserSession.currentRestaurantId
                            )
                        }
                        composable("restaurant_orders") {
                            RestaurantOrdersScreen(
                                navController = navController,
                                restaurantId = UserSession.currentRestaurantId
                            )
                        }
                        composable("restaurant_menu_manager") {
                            RestaurantMenuManagerScreen(
                                navController = navController,
                                restaurantId = UserSession.currentRestaurantId
                            )
                        }
                        composable("restaurant_profile") {
                            RestaurantProfileScreen(
                                navController = navController,
                                restaurantId = UserSession.currentRestaurantId
                            )
                        }

                        // Delivery courier routes
                        composable("delivery_home") {
                            DeliveryHomeScreen(
                                navController = navController,
                                deliveryId = UserSession.currentDeliveryId
                            )
                        }
                        composable("delivery_profile") {
                            DeliveryProfileScreen(
                                navController = navController,
                                deliveryId = UserSession.currentDeliveryId
                            )
                        }
                    }
                }
            }
        }
    }
}
