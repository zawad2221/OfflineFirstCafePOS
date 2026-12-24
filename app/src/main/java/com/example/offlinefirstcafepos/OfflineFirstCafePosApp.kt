package com.example.offlinefirstcafepos

import android.app.Application
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import com.example.offlinefirstcafepos.data.repo.CatalogRepository
import com.example.offlinefirstcafepos.di.ApplicationScope
import com.example.offlinefirstcafepos.sync.SyncScheduler
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltAndroidApp
class OfflineFirstCafePosApp : Application(), Configuration.Provider {
    @Inject
    lateinit var catalogs: CatalogRepository
    @Inject
    lateinit var workers: HiltWorkerFactory
    @Inject
    lateinit var sync: SyncScheduler

    @Inject
    @ApplicationScope
    lateinit var scope: CoroutineScope

    override fun onCreate() {
        super.onCreate()
        sync.schedule()
        scope.launch(Dispatchers.IO) { catalogs.refresh() }
    }

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder().setWorkerFactory(workers).build()

}
