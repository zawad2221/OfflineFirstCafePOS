package com.example.offlinefirstcafepos.data.repo

import com.example.offlinefirstcafepos.data.db.dao.SummaryDao
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SummaryRepository @Inject constructor(
    private val dao: SummaryDao
) {
    fun totals(d: String) = dao.totals(d)
    fun topItem(d: String) = dao.topItem(d)
    fun byType(d: String) = dao.byType(d)
    fun unsynced(d: String) = dao.unsynced(d)
}