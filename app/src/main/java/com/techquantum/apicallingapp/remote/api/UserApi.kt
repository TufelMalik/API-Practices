package com.techquantum.apicallingapp.remote.api

import com.techquantum.apicallingapp.models.consts.ApiEndpoints.ENDPOINT_ID
import com.techquantum.apicallingapp.models.consts.ApiEndpoints.GET_ALL_USERS
import com.techquantum.apicallingapp.models.consts.ApiEndpoints.GET_USER_BY_ID
import com.techquantum.apicallingapp.models.response.UserResponseItem
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path

interface UserApi {

    @GET(GET_ALL_USERS)
    suspend fun getAllUsers(): Response<List<UserResponseItem>>

    @GET(GET_USER_BY_ID)
    suspend fun getUserById(@Path(ENDPOINT_ID) userId: Int): Response<UserResponseItem>
}