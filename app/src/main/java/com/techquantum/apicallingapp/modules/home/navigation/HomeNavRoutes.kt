package com.techquantum.apicallingapp.modules.home.navigation

import kotlinx.serialization.Serializable

@Serializable
sealed class HomeNavRoutes {

    @Serializable
    data object Home : HomeNavRoutes()
}