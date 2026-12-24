package com.example.offlinefirstcafepos.di

import android.content.Context
import androidx.room.Room.databaseBuilder
import com.example.offlinefirstcafepos.data.db.PosDatabase
import com.example.offlinefirstcafepos.data.db.dao.PosDao
import com.example.offlinefirstcafepos.data.db.dao.SummaryDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
class DatabaseModule {
    @Provides
    @Singleton
    fun database(@ApplicationContext context: Context): PosDatabase =
        databaseBuilder(context, PosDatabase::class.java, "pos.db").build()

    @Provides
    @Singleton
    fun providePosDao(db: PosDatabase): PosDao = db.dao()

    @Provides
    @Singleton
    fun provideSummaryDao(db: PosDatabase): SummaryDao = db.summaryDao()
}