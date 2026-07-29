package com.techquantum.apicallingapp.modules.userDetails.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.techquantum.apicallingapp.modules.userDetails.ui.HomeDetailsScreen

fun NavGraphBuilder.homeDetailsNavGraph(navController: NavHostController) {
    composable<HomeDetailsNavRoutes.HomeDetails> { backStackEntry ->
        val route: HomeDetailsNavRoutes.HomeDetails = backStackEntry.toRoute()
        HomeDetailsScreen(userId = route.userId, navController = navController)
    }
}