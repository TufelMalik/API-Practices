package com.techquantum.apicallingapp.modules.userDetails.navigation

import kotlinx.serialization.Serializable

@Serializable
sealed class HomeDetailsNavRoutes {

    @Serializable
    data class HomeDetails(val userId: Int) : HomeDetailsNavRoutes()
}