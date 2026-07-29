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

    suspend fun getAllUsers(): Flow<UserListState> = flow {
        emit(UserListState.Loading)
        try {
            val response = userApi.getAllUsers()
            if (response.isSuccessful) {
                userDao.insertUsers(usersList = response.body().orEmpty())

                emit(UserListState.Success(userDao.getAllUsers()))
            } else {
                val cachedUsers = userDao.getAllUsers()

                if (cachedUsers.isNotEmpty()) {
                    emit(UserListState.Success(cachedUsers))
                } else emit(UserListState.Error(response.message()))
            }
        } catch (e: Exception) {
            val cachedUsers = userDao.getAllUsers()

            if (cachedUsers.isNotEmpty())
                emit(UserListState.Success(cachedUsers))
            else emit(UserListState.Error(e.message ?: "Failed to fetch users"))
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
                    Result.failure(Exception("User not found"))
                }
            }
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Unknown error occurred"))
        }
    }
}