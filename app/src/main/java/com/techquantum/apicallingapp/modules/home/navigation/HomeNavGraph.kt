package com.techquantum.apicallingapp.modules.home.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import com.techquantum.apicallingapp.modules.home.ui.HomeScreen

fun NavGraphBuilder.homeNavGraph(navController: NavHostController) {
    composable<HomeNavRoutes.Home> {
        HomeScreen(navController = navController)
    }
}