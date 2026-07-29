package com.techquantum.apicallingapp.navigation

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import com.techquantum.apicallingapp.modules.home.navigation.HomeNavRoutes
import com.techquantum.apicallingapp.modules.home.navigation.homeNavGraph
import com.techquantum.apicallingapp.modules.userDetails.navigation.homeDetailsNavGraph

@Composable
fun AppNavigation(
    innerPadding: PaddingValues,
    navController: NavHostController
) {
    NavHost(
        navController = navController,
        startDestination = HomeNavRoutes.Home
    ){
        homeNavGraph(navController = navController)

        homeDetailsNavGraph(navController = navController)
    }

}