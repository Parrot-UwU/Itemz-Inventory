package com.example.itemz.data.local.dao

import androidx.room.*
import com.example.itemz.data.local.entity.HistoryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface HistoryDao {
    @Query("SELECT * FROM history WHERE itemId = :itemId ORDER BY timestamp DESC")
    fun getHistoryByItemId(itemId: Long): Flow<List<HistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHistory(history: HistoryEntity): Long

    @Query("DELETE FROM history WHERE itemId = :itemId")
    suspend fun deleteHistoryByItemId(itemId: Long)

    @Query("DELETE FROM history")
    suspend fun deleteAllHistory()
}
