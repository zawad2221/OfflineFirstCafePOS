package com.example.offlinefirstcafepos.di

import com.example.offlinefirstcafepos.utils.NetworkHelper
import com.example.offlinefirstcafepos.utils.NetworkMonitor
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class NetworkModule {
    @Binds
    @Singleton
    abstract fun bindNetworkMonitor(networkHelper: NetworkHelper): NetworkMonitor
}