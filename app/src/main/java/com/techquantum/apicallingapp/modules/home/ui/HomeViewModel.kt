package com.techquantum.apicallingapp.modules.home.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.techquantum.apicallingapp.models.data.ApiStates
import com.techquantum.apicallingapp.remote.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val repository: UserRepository,
) : ViewModel() {

    private var _apiStates: MutableStateFlow<ApiStates> = MutableStateFlow(ApiStates.Idle)
    val apiStates: StateFlow<ApiStates> = _apiStates.asStateFlow()

    fun getAllUsers() {
        viewModelScope.launch(Dispatchers.IO) {
            repository.getAllUsers().collect { users ->
                _apiStates.update { users }
            }
        }
    }

    fun getUserById(userId: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            _apiStates.update { ApiStates.Loading }

            repository.getUserById(userId)
                .onSuccess { result ->
                    _apiStates.update { ApiStates.Success(listOf(result)) }
                }
                .onFailure { exception ->
                    _apiStates.update { ApiStates.Error(exception.message ?: "Unknown Error") }
                }
        }
    }
}