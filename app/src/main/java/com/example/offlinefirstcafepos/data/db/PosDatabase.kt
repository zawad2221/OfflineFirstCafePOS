package com.example.offlinefirstcafepos.data.db

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.offlinefirstcafepos.data.db.dao.PosDao
import com.example.offlinefirstcafepos.data.db.dao.SummaryDao
import com.example.offlinefirstcafepos.data.db.entities.LineEntity
import com.example.offlinefirstcafepos.data.db.entities.OrderEntity
import com.example.offlinefirstcafepos.data.db.entities.PaymentEntity
import com.example.offlinefirstcafepos.data.db.entities.ReceiptCounter

@Database(
    entities = [OrderEntity::class, LineEntity::class, PaymentEntity::class, ReceiptCounter::class],
    version = 3
)
abstract class PosDatabase : RoomDatabase() {
    abstract fun dao(): PosDao
    abstract fun summaryDao(): SummaryDao
}