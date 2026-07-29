package com.techquantum.apicallingapp.modules.userDetails.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.techquantum.apicallingapp.models.data.UserDetailState
import com.techquantum.apicallingapp.remote.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class UserDetailViewModel @Inject constructor(
    private val repository: UserRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<UserDetailState>(UserDetailState.Idle)
    val uiState: StateFlow<UserDetailState> = _uiState.asStateFlow()

    private var currentUserId: Int? = null

    fun getUserById(userId: Int, forceRefresh: Boolean = false) {
        if (!forceRefresh && currentUserId == userId && _uiState.value is UserDetailState.Success) {
            return
        }
        currentUserId = userId
        viewModelScope.launch(Dispatchers.IO) {
            _uiState.value = UserDetailState.Loading

            repository.getUserById(userId)
                .onSuccess { result ->
                    _uiState.value = UserDetailState.Success(result)
                }
                .onFailure { exception ->
                    _uiState.value = UserDetailState.Error(exception.message ?: "Unknown Error")
                }
        }
    }

    fun retry(userId: Int) {
        getUserById(userId, forceRefresh = true)
    }
}
