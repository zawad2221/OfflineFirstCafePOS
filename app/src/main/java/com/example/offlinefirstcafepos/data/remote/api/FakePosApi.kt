package com.example.offlinefirstcafepos.data.remote.api

import android.content.Context
import android.content.SharedPreferences
import android.os.SystemClock
import android.provider.Settings
import com.example.offlinefirstcafepos.core.fakeData.fakeCatalog
import com.example.offlinefirstcafepos.data.db.entities.LineEntity
import com.example.offlinefirstcafepos.data.db.entities.OrderEntity
import com.example.offlinefirstcafepos.data.db.entities.PaymentEntity
import com.example.offlinefirstcafepos.data.remote.models.Ack
import com.example.offlinefirstcafepos.data.remote.models.CatalogResponse
import com.example.offlinefirstcafepos.di.PrefKeys
import com.example.offlinefirstcafepos.di.ServerStatePrefs
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.delay
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.random.Random
import kotlin.time.Duration.Companion.milliseconds

@Singleton
class FakePosApi @Inject constructor(
    @ApplicationContext private val context: Context,
    @ServerStatePrefs private val state: SharedPreferences
) : PosApi {

    @Volatile
    var random: Random = Random.Default

    @Volatile
    var chaos = true

    @Volatile
    var failNext = 0

    fun setServerTime(millis: Long) {
        state.edit().putLong(PrefKeys.FakeServer.TIME, millis)
            .putLong(PrefKeys.FakeServer.ELAPSED, SystemClock.elapsedRealtime())
            .putInt(PrefKeys.FakeServer.BOOT, boot()).commit()
    }

    private fun now(): Long {
        if (!state.contains(PrefKeys.FakeServer.TIME) || state.getInt(PrefKeys.FakeServer.BOOT, -1) != boot()) {
            setServerTime(System.currentTimeMillis() + 150_000)
        }
        return state.getLong(PrefKeys.FakeServer.TIME, 0) + SystemClock.elapsedRealtime() - state.getLong(
            PrefKeys.FakeServer.ELAPSED,
            0
        )
    }

    private fun boot() =
        Settings.Global.getInt(context.contentResolver, Settings.Global.BOOT_COUNT, 0)

    override suspend fun getCatalog(): CatalogResponse {
        network()
        val version = state.getInt("version", 1)
        return CatalogResponse(version, now(), fakeCatalog(version))
    }

    override suspend fun postOrder(
        order: OrderEntity,
        lines: List<LineEntity>,
        payments: List<PaymentEntity>
    ): Ack {
        return Ack(
            serverOrderNo = "",
            serverMillis = 22,
            duplicate = true
        )
    }

    private suspend fun network() {
        delay(random.nextLong(300, 2001).milliseconds)
        synchronized(this) {
            if (failNext > 0) {
                failNext--
                throw IOException("Forced failure")
            }
        }
        if (chaos && random.nextInt(100) < 20) throw IOException("Simulated network failure")
    }
}
