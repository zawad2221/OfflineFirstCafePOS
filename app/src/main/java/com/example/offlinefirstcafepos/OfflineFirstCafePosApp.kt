package com.example.offlinefirstcafepos

import android.app.Application
import com.example.offlinefirstcafepos.data.repo.CatalogRepository
import com.example.offlinefirstcafepos.di.ApplicationScope
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltAndroidApp
class OfflineFirstCafePosApp : Application() {
    @Inject
    lateinit var catalogs: CatalogRepository

    @Inject
    @ApplicationScope
    lateinit var scope: CoroutineScope

    override fun onCreate() {
        super.onCreate()
        scope.launch(Dispatchers.IO) { catalogs.refresh() }
    }

}
