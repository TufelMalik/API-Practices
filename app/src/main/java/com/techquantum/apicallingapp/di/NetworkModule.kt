package com.techquantum.apicallingapp.di

import android.content.Context
import androidx.room.Room
import com.techquantum.apicallingapp.local.UserDao
import com.techquantum.apicallingapp.local.UserDatabase
import com.techquantum.apicallingapp.models.consts.ApiConsts
import com.techquantum.apicallingapp.modules.home.ui.HomeViewModel
import com.techquantum.apicallingapp.remote.api.UserApi
import com.techquantum.apicallingapp.remote.repository.UserRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    fun provideRetrofit(): Retrofit {
        return Retrofit.Builder()
            .baseUrl(ApiConsts.BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    @Provides
    @Singleton
    fun provideUserApi(
        retrofit: Retrofit
    ): UserApi {
        return retrofit.create(UserApi::class.java)
    }

    @Provides
    @Singleton
    fun provideUserRepository(
        userApi: UserApi,
        userDao: UserDao
    ): UserRepository {
        return UserRepository(
            userApi = userApi,
            userDao = userDao
        )
    }

}