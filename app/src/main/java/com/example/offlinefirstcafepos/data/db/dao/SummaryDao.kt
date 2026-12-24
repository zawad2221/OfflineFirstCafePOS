package com.example.offlinefirstcafepos.data.db.dao

import androidx.room.Dao
import androidx.room.Query
import com.example.offlinefirstcafepos.data.models.TopItem
import com.example.offlinefirstcafepos.data.models.Totals
import com.example.offlinefirstcafepos.data.models.TypeTotal
import kotlinx.coroutines.flow.Flow

@Dao
interface SummaryDao {
    @Query("SELECT COALESCE(SUM(payable), 0) AS total, COUNT(*) AS orderCount FROM orders WHERE businessDay = :day")
    fun totals(day: String): Flow<Totals>

    @Query("""SELECT l.name AS name, SUM(l.quantity) AS units FROM lines l JOIN orders o ON o.id = l.orderId
        WHERE o.businessDay = :day GROUP BY l.productId ORDER BY units DESC, name LIMIT 1""")
    fun topItem(day: String): Flow<TopItem?>

    @Query("""SELECT p.type AS type, SUM(p.amount) AS amount FROM payments p JOIN orders o ON o.id = p.orderId
        WHERE o.businessDay = :day AND p.status = 'APPROVED' GROUP BY p.type""")
    fun byType(day: String): Flow<List<TypeTotal>>

    @Query("SELECT COUNT(*) FROM orders WHERE businessDay = :day AND state != 'SYNCED'")
    fun unsynced(day: String): Flow<Int>
}