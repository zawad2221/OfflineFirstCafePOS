package com.example.offlinefirstcafepos.data.repo

import android.content.SharedPreferences
import com.example.offlinefirstcafepos.core.Catalog
import com.example.offlinefirstcafepos.data.remote.api.PosApi
import com.example.offlinefirstcafepos.di.CatalogPrefs
import com.example.offlinefirstcafepos.di.PrefKeys
import com.example.offlinefirstcafepos.time.ServerClock
import com.example.offlinefirstcafepos.utils.NetworkMonitor
import com.google.gson.Gson
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.time.Duration.Companion.milliseconds

@Singleton
class CatalogRepository @Inject constructor(
    @CatalogPrefs private val prefs: SharedPreferences,
    private val api: PosApi,
    private val clock: ServerClock,
    private val gson: Gson,
    private val networkMonitor: NetworkMonitor
) {
    private val _catalog = MutableStateFlow(
        prefs.getString(PrefKeys.CatalogCache.JSON, null)?.let { gson.fromJson(it, Catalog::class.java) }
    )
    val catalog = _catalog.asStateFlow()

    suspend fun refresh() {
        var wait = 1_000L
        while (true) {
            if (!networkMonitor.isCurrentlyOnline()) {
                delay(wait.milliseconds)
                wait = minOf(wait * 2, 60_000L)
                continue
            }
            try {
                val response = api.getCatalog()
                clock.sync(response.serverTime)
                prefs.edit().putString(PrefKeys.CatalogCache.JSON, gson.toJson(response.catalog)).apply()
                _catalog.value = response.catalog
                return
            } catch (e: IOException) {
                delay(wait.milliseconds)
                wait = minOf(wait * 2, 60_000L)
            }
        }
    }
}
