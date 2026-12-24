package com.example.offlinefirstcafepos.di

import android.content.Context
import android.content.SharedPreferences
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Qualifier
import javax.inject.Singleton

@Qualifier
@Retention(AnnotationRetention.BINARY) annotation class ClockPrefs
@Qualifier @Retention(AnnotationRetention.BINARY) annotation class CatalogPrefs
@Qualifier @Retention(AnnotationRetention.BINARY) annotation class ServerOrderPrefs
@Qualifier @Retention(AnnotationRetention.BINARY) annotation class ServerStatePrefs

object PrefKeys {
    object Clock {
        const val FILE = "clock_prefs"
        const val SERVER_TIME = "server_time"
        const val ELAPSED = "elapsed"
        const val BOOT = "boot"
    }
    object CatalogCache {
        const val FILE = "catalog_cache_prefs"
        const val JSON = "catalog_json"
        const val VERSION = "catalog_version"
    }
    object FakeServer {
        const val ORDERS_FILE = "fake_server_orders_prefs"
        const val STATE_FILE = "state_shared_pref_key"
        const val BOOT = "fake_server_boot"
        const val TIME = "fake_server_time"
        const val ELAPSED = "fake_server_elapsed"
    }
}

@Module
@InstallIn(SingletonComponent::class)
object PrefsModule {
    @Provides @Singleton @ClockPrefs
    fun clock(@ApplicationContext context: Context): SharedPreferences =
        context.getSharedPreferences(PrefKeys.Clock.FILE, Context.MODE_PRIVATE)

    @Provides @Singleton @CatalogPrefs
    fun catalog(@ApplicationContext context: Context): SharedPreferences =
        context.getSharedPreferences(PrefKeys.CatalogCache.FILE, Context.MODE_PRIVATE)

    @Provides @Singleton @ServerOrderPrefs
    fun serverOrders(@ApplicationContext context: Context): SharedPreferences =
        context.getSharedPreferences(PrefKeys.FakeServer.ORDERS_FILE, Context.MODE_PRIVATE)

    @Provides @Singleton @ServerStatePrefs
    fun serverState(@ApplicationContext context: Context): SharedPreferences =
        context.getSharedPreferences(PrefKeys.FakeServer.STATE_FILE, Context.MODE_PRIVATE)
}
