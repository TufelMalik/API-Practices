package com.techquantum.apicallingapp.di

import com.techquantum.apicallingapp.modules.home.ui.HomeViewModel
import com.techquantum.apicallingapp.remote.repository.UserRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
class AppModules {

    @Provides
    @Singleton
    fun provideHomeViewModel(userRepository: UserRepository): HomeViewModel {
        return HomeViewModel(
            repository = userRepository
        )
    }

}