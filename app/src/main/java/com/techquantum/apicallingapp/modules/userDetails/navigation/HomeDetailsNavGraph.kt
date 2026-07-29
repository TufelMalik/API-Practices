package com.techquantum.apicallingapp.modules.userDetails.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import com.techquantum.apicallingapp.modules.userDetails.ui.HomeDetailsScreen

fun NavGraphBuilder.homeDetailsNavGraph(navController: NavHostController) {
    composable<HomeDetailsNavRoutes.HomeDetails> { backStackEntry ->
        val userId = backStackEntry.savedStateHandle.get<Int>("userId")
        userId?.let { HomeDetailsScreen(userId = it, navController = navController) }
    }
}