package com.techquantum.apicallingapp.models.data

import com.techquantum.apicallingapp.models.response.UserResponseItem

sealed interface UserDetailState {
    data object Idle : UserDetailState
    data object Loading : UserDetailState
    data class Success(val user: UserResponseItem) : UserDetailState
    data class Error(val message: String) : UserDetailState
}
