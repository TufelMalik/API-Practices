package com.techquantum.apicallingapp.models.consts

object ApiConsts {
    const val BASE_URL = "https://jsonplaceholder.typicode.com/"
}

object ApiEndpoints {
    const val GET_ALL_USERS = "users"
    const val ENDPOINT_ID = "id"
    const val GET_USER_BY_ID = "users/{$ENDPOINT_ID}"
}