package com.example.offlinefirstcafepos.data.db

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.offlinefirstcafepos.data.db.dao.PosDao
import com.example.offlinefirstcafepos.data.db.entities.LineEntity
import com.example.offlinefirstcafepos.data.db.entities.OrderEntity
import com.example.offlinefirstcafepos.data.db.entities.PaymentEntity
import com.example.offlinefirstcafepos.data.db.entities.ReceiptCounter

@Database(entities = [OrderEntity::class, LineEntity::class, PaymentEntity::class, ReceiptCounter::class], version = 1)
abstract class PosDatabase : RoomDatabase() {
    abstract fun dao(): PosDao
}