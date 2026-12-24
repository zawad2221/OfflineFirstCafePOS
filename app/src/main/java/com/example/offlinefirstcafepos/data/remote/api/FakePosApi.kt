package com.example.offlinefirstcafepos.data.remote.api

import android.content.Context
import android.content.SharedPreferences
import android.os.SystemClock
import android.provider.Settings
import com.example.offlinefirstcafepos.core.fakeData.fakeCatalog
import com.example.offlinefirstcafepos.data.db.entities.LineEntity
import com.example.offlinefirstcafepos.data.db.entities.OrderEntity
import com.example.offlinefirstcafepos.data.db.entities.PayStatus
import com.example.offlinefirstcafepos.data.db.entities.PaymentEntity
import com.example.offlinefirstcafepos.data.remote.models.Ack
import com.example.offlinefirstcafepos.data.remote.models.CatalogResponse
import com.example.offlinefirstcafepos.data.remote.models.OrderEvent
import com.example.offlinefirstcafepos.di.PrefKeys
import com.example.offlinefirstcafepos.di.ServerOrderPrefs
import com.example.offlinefirstcafepos.di.ServerStatePrefs
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.random.Random
import kotlin.time.Duration.Companion.milliseconds

class Http500 : IOException("HTTP 500")

@Singleton
class FakePosApi @Inject constructor(
    @ApplicationContext private val context: Context,
    @ServerStatePrefs private val state: SharedPreferences,
    @ServerOrderPrefs private val orders: SharedPreferences,
) : PosApi {

    @Volatile
    var random: Random = Random.Default

    @Volatile
    var chaos = false

    @Volatile
    var forceFailedNext = false

    private val _events = MutableSharedFlow<OrderEvent>(extraBufferCapacity = 2)
    override val events = _events.asSharedFlow()

    private fun setServerTime(millis: Long) {
        state.edit().putLong(PrefKeys.FakeServer.TIME, millis)
            .putLong(PrefKeys.FakeServer.ELAPSED, SystemClock.elapsedRealtime())
            .putInt(PrefKeys.FakeServer.BOOT, boot()).commit()
    }

    private fun now(): Long {
        if (!state.contains(PrefKeys.FakeServer.TIME) || state.getInt(
                PrefKeys.FakeServer.BOOT,
                -1
            ) != boot()
        ) {
            setServerTime(System.currentTimeMillis() + 150_000)
        }
        return state.getLong(
            PrefKeys.FakeServer.TIME,
            0
        ) + SystemClock.elapsedRealtime() - state.getLong(
            PrefKeys.FakeServer.ELAPSED,
            0
        )
    }

    private fun boot() =
        Settings.Global.getInt(context.contentResolver, Settings.Global.BOOT_COUNT, 0)

    fun bumpCatalog() {
        state.edit().putInt(PrefKeys.CatalogCache.VERSION, 2).commit()
    }

    override suspend fun getCatalog(): CatalogResponse {
        network()
        val version = state.getInt(PrefKeys.CatalogCache.VERSION, 1)
        return CatalogResponse(version, now(), fakeCatalog(version))
    }

    override suspend fun postOrder(
        order: OrderEntity,
        lines: List<LineEntity>,
        payments: List<PaymentEntity>
    ): Ack {
        network()
        val (number, duplicate) = synchronized(this) {
            val existing = orders.getString(order.clientId, null)
            if (existing != null) {
                JSONObject(existing).getString("serverOrderNo") to true
            } else {
                val number = "S-${orders.all.size + 1}"
                val saved =
                    orders.edit().putString(order.clientId, json(number, order, lines, payments))
                        .commit()
                if (!saved) throw IOException("Server write failed")
                number to false
            }
        }
        if (!duplicate) _events.tryEmit(OrderEvent(order.clientId, number))
        if (chaos && random.nextInt(100) < 10) throw Http500()
        return Ack(number, now(), duplicate)
    }

    private fun json(
        number: String,
        o: OrderEntity,
        lines: List<LineEntity>,
        payments: List<PaymentEntity>
    ) = JSONObject()
        .put("serverOrderNo", number)
        .put("clientId", o.clientId)
        .put("receiptNo", o.receiptNo)
        .put("paidAt", o.paidAt)
        .put("payable", o.payable)
        .put("couponCode", o.couponCode)
        .put("discountAmount", o.discountAmount)
        .put("lines", JSONArray(lines.map {
            JSONObject().put("productId", it.productId).put("name", it.name)
                .put("detail", it.detail)
                .put("qty", it.quantity).put("unitPrice", it.unitPrice)
        }))
        .put("payments", JSONArray(payments.filter { it.status == PayStatus.APPROVED }.map {
            JSONObject().put("ref", it.ref).put("type", it.type.name).put("amount", it.amount)
        }))
        .toString()

    private suspend fun network() {
        delay(random.nextLong(1300, 5001).milliseconds)
        synchronized(this) {
            if (forceFailedNext) {
                forceFailedNext = false
                throw IOException("Forced failure")
            }
        }
        if (chaos && random.nextInt(100) < 20) throw IOException("Simulated network failure")
    }
}
