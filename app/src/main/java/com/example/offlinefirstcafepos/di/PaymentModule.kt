package com.example.offlinefirstcafepos.di

import com.devsstream.terminal.LegacyCardTerminal
import com.example.offlinefirstcafepos.payment.CardTerminal
import com.example.offlinefirstcafepos.payment.CardTerminalManager
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object PaymentModule {
    @Provides
    @Singleton
    fun provideLegacyCardTerminal(): CardTerminal = CardTerminalManager(LegacyCardTerminal())
}
