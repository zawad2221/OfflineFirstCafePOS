package com.example.offlinefirstcafepos.sync

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkRequest
import androidx.work.WorkerParameters
import com.example.offlinefirstcafepos.data.db.PosDatabase
import com.example.offlinefirstcafepos.data.db.entities.OrderState
import com.example.offlinefirstcafepos.data.remote.api.PosApi
import com.example.offlinefirstcafepos.time.ServerClock
import com.example.offlinefirstcafepos.utils.NetworkMonitor
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.IOException
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException

class SyncScheduler @Inject constructor(@ApplicationContext private val context: Context) {
    fun schedule() {
        val request = OneTimeWorkRequestBuilder<SyncWorker>()
            .setConstraints(
                Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build()
            )
            .setBackoffCriteria(
                BackoffPolicy.EXPONENTIAL, WorkRequest.MIN_BACKOFF_MILLIS,
                TimeUnit.MILLISECONDS
            )
            .build()
        WorkManager.getInstance(context)
            .enqueueUniqueWork("sync", ExistingWorkPolicy.APPEND_OR_REPLACE, request)
    }
}

@HiltWorker
class SyncWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val db: PosDatabase,
    private val api: PosApi,
    private val clock: ServerClock,
    private val networkMonitor: NetworkMonitor
) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        if (!networkMonitor.isCurrentlyOnline()) {
            return Result.retry()
        }
        val dao = db.dao()
        while (true) {
            val order = dao.nextUnsynced() ?: return Result.success()
            dao.update(order.copy(state = OrderState.SYNCING))
            try {
                val ack = api.postOrder(order, dao.lines(order.id), dao.payments(order.id))
                clock.sync(ack.serverMillis)
                dao.update(order.copy(state = OrderState.SYNCED))
            } catch (e: CancellationException) {
                dao.update(order.copy(state = OrderState.PENDING_SYNC))
                throw e
            } catch (e: IOException) {
                val attempts = order.attempts + 1
                val failed = attempts >= 5
                dao.update(
                    order.copy(
                        attempts = attempts,
                        state = if (failed) OrderState.SYNC_FAILED else OrderState.PENDING_SYNC
                    )
                )
                if (!failed) return Result.retry()
            }
        }
    }
}
