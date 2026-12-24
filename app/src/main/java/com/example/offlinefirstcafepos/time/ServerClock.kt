package com.example.offlinefirstcafepos.time

import android.content.Context
import android.content.SharedPreferences
import android.os.SystemClock
import android.provider.Settings
import com.example.offlinefirstcafepos.di.ClockPrefs
import com.example.offlinefirstcafepos.di.PrefKeys
import dagger.hilt.android.qualifiers.ApplicationContext
import java.time.Instant
import javax.inject.Inject
import javax.inject.Singleton

data class ServerTime(val instant: Instant, val estimated: Boolean)

@Singleton
class ServerClock @Inject constructor(
    @ApplicationContext private val context: Context,
    @ClockPrefs private val prefs: SharedPreferences,
) {
    private fun boot() = Settings.Global.getInt(context.contentResolver, Settings.Global.BOOT_COUNT, 0)

    fun sync(serverMillis: Long) {
        prefs.edit()
            .putLong(PrefKeys.Clock.SERVER_TIME, serverMillis)
            .putLong(PrefKeys.Clock.ELAPSED, SystemClock.elapsedRealtime())
            .putInt(PrefKeys.Clock.BOOT, boot())
            .apply()
    }

    fun now(): ServerTime {
        check(prefs.contains(PrefKeys.Clock.SERVER_TIME)) { "Server time never synced" }
        val sameBoot = prefs.getInt(PrefKeys.Clock.BOOT, -1) == boot()
        val since = SystemClock.elapsedRealtime() - if (sameBoot) prefs.getLong(PrefKeys.Clock.ELAPSED, 0) else 0L
        return ServerTime(Instant.ofEpochMilli(prefs.getLong(PrefKeys.Clock.SERVER_TIME, 0) + since), !sameBoot)
    }
}
