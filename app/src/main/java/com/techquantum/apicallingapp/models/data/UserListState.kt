package com.techquantum.apicallingapp.models.data

import com.techquantum.apicallingapp.models.response.UserResponseItem

sealed interface UserListState {
    data object Idle : UserListState
    data object Loading : UserListState
    data class Success(
        val data: List<UserResponseItem>,
        val isOffline: Boolean = false
    ) : UserListState
    data class Error(val message: String) : UserListState
}