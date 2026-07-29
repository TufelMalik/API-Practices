package com.techquantum.apicallingapp.modules.home.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.techquantum.apicallingapp.models.data.UserListState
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
    private val repository: UserRepository
) : ViewModel() {

    private val _userListState = MutableStateFlow<UserListState>(UserListState.Idle)
    val userListState: StateFlow<UserListState> = _userListState.asStateFlow()

    init {
        getAllUsers()
    }

    fun getAllUsers() {
        viewModelScope.launch(Dispatchers.IO) {
            repository.getAllUsers().collect { state ->
                _userListState.update { state }
            }
        }
    }

    fun refresh() {
        getAllUsers()
    }
}