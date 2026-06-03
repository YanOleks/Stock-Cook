package com.yanoleks.stockcook.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.yanoleks.stockcook.R
import com.yanoleks.stockcook.ui.screens.InventoryScreen
import com.yanoleks.stockcook.ui.screens.RecipeScreen
import com.yanoleks.stockcook.ui.screens.ShoppingScreen
import com.yanoleks.stockcook.ui.viewmodel.InventoryViewModel

object NavRoutes {
    const val INVENTORY = "inventory"
    const val SHOPPING_LIST = "shopping_list"
    const val RECIPE_AI = "recipe_ai"
}

// Defines the tabs for the Bottom Navigation Bar
sealed class BottomNavItem(val route: String, val icon: ImageVector, val labelResId: Int) {
    object Pantry : BottomNavItem(NavRoutes.INVENTORY,
        Icons.AutoMirrored.Filled.List, R.string.nav_pantry)
    object Shopping : BottomNavItem(NavRoutes.SHOPPING_LIST, Icons.Filled.ShoppingCart, R.string.nav_shopping)
    object AiChef : BottomNavItem(NavRoutes.RECIPE_AI, Icons.Filled.AutoAwesome, R.string.nav_ai_chef)
}

@Composable
fun MainNavGraph() {
    val navController = rememberNavController()
    val inventoryViewModel: InventoryViewModel = hiltViewModel()
    val currentSystem by inventoryViewModel.userSystem.collectAsState()

    val items = listOf(
        BottomNavItem.Pantry,
        BottomNavItem.Shopping,
        BottomNavItem.AiChef
    )

    Scaffold(
        bottomBar = {
            NavigationBar {
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentDestination = navBackStackEntry?.destination

                items.forEach { item ->
                    NavigationBarItem(
                        icon = { Icon(item.icon, contentDescription = stringResource(id = item.labelResId)) },
                        label = { Text(stringResource(id = item.labelResId)) },
                        selected = currentDestination?.hierarchy?.any { it.route == item.route } == true,
                        onClick = {
                            navController.navigate(item.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = NavRoutes.INVENTORY,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(NavRoutes.INVENTORY) {
                InventoryScreen(
                    viewModel = inventoryViewModel,
                    onNavigateToAiChef = { navController.navigate(NavRoutes.RECIPE_AI) }
                )
            }

            composable(NavRoutes.SHOPPING_LIST) {
                ShoppingScreen(userSystem = currentSystem)
            }

            composable(NavRoutes.RECIPE_AI) {
                RecipeScreen(
                    userSystem = currentSystem,
                    onNavigateBack = { navController.popBackStack() }
                )
            }
        }
    }
}