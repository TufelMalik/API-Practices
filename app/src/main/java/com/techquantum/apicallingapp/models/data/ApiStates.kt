package com.techquantum.apicallingapp.models.data

import com.techquantum.apicallingapp.models.response.UserResponseItem

sealed interface ApiStates {
    data object Idle : ApiStates
    data object Loading : ApiStates
    data class Success(val data: List<UserResponseItem>) : ApiStates
    data class Error(val message: String) : ApiStates
}