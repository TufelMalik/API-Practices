package com.techquantum.apicallingapp.remote.repository

import com.techquantum.apicallingapp.local.UserDao
import com.techquantum.apicallingapp.models.data.ApiStates
import com.techquantum.apicallingapp.models.response.UserResponseItem
import com.techquantum.apicallingapp.remote.api.UserApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlin.collections.orEmpty

class UserRepository(val userApi: UserApi, val userDao: UserDao) {

    suspend fun getAllUsers(): Flow<ApiStates> = flow {
        emit(ApiStates.Loading)
        try {
            val response = userApi.getAllUsers()
            if (response.isSuccessful) {
                userDao.insertUsers(usersList = response.body().orEmpty())

                emit(ApiStates.Success(userDao.getAllUsers()))
            } else {
                val cachedUsers = userDao.getAllUsers()

                if (cachedUsers.isNotEmpty()) {
                    emit(ApiStates.Success(cachedUsers))
                } else emit(ApiStates.Error(response.message()))
            }
        } catch (e: Exception) {
            val cachedUsers = userDao.getAllUsers()

            if (cachedUsers.isNotEmpty())
                emit(ApiStates.Success(cachedUsers))
            else emit(ApiStates.Error(e.message.toString()))
        }
    }

    suspend fun getUserById(userId: Int): Result<UserResponseItem> {
        return try {
            val user = userDao.getUserById(userId).firstOrNull()

            if (user != null) {
                Result.success(user)
            } else
                Result.failure(Exception("User not found"))
        } catch (e: Exception) {
            Result.failure(Exception(e.message))
        }
    }
}