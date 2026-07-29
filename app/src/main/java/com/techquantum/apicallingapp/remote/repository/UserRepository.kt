package com.techquantum.apicallingapp.remote.repository

import com.techquantum.apicallingapp.local.UserDao
import com.techquantum.apicallingapp.models.data.UserListState
import com.techquantum.apicallingapp.models.response.UserResponseItem
import com.techquantum.apicallingapp.remote.api.UserApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlin.collections.orEmpty

class UserRepository(
    private val userApi: UserApi,
    private val userDao: UserDao
) {

    fun getAllUsers(): Flow<UserListState> = flow {
        emit(UserListState.Loading)
        try {
            val response = userApi.getAllUsers()
            if (response.isSuccessful && response.body() != null) {
                val usersList = response.body().orEmpty()
                userDao.insertUsers(usersList = usersList)
                val updatedCache = userDao.getAllUsers()
                emit(UserListState.Success(data = updatedCache, isOffline = false))
            } else {
                val cachedUsers = userDao.getAllUsers()
                if (cachedUsers.isNotEmpty()) {
                    emit(UserListState.Success(data = cachedUsers, isOffline = true))
                } else {
                    emit(UserListState.Error(response.message().ifBlank { "Failed to fetch users from server" }))
                }
            }
        } catch (e: Exception) {
            val cachedUsers = userDao.getAllUsers()
            if (cachedUsers.isNotEmpty()) {
                emit(UserListState.Success(data = cachedUsers, isOffline = true))
            } else {
                val errorMessage = when (e) {
                    is java.io.IOException -> "No internet connection. Please check your network."
                    else -> e.message ?: "An unexpected error occurred."
                }
                emit(UserListState.Error(errorMessage))
            }
        }
    }

    suspend fun getUserById(userId: Int): Result<UserResponseItem> {
        return try {
            val cachedUser = userDao.getUserById(userId)
            if (cachedUser != null) {
                Result.success(cachedUser)
            } else {
                val response = userApi.getUserById(userId)
                if (response.isSuccessful && response.body() != null) {
                    val user = response.body()!!
                    userDao.insertUsers(listOf(user))
                    Result.success(user)
                } else {
                    Result.failure(Exception("User not found on server"))
                }
            }
        } catch (e: Exception) {
            val cachedUser = userDao.getUserById(userId)
            if (cachedUser != null) {
                Result.success(cachedUser)
            } else {
                val errorMessage = when (e) {
                    is java.io.IOException -> "No internet connection and no cached details available."
                    else -> e.message ?: "Unknown error occurred"
                }
                Result.failure(Exception(errorMessage))
            }
        }
    }
}