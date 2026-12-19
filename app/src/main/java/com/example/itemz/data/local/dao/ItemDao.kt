package com.example.itemz.data.local.dao

import androidx.room.*
import com.example.itemz.data.local.entity.ItemEntity
import com.example.itemz.data.local.entity.ItemWithCategory
import kotlinx.coroutines.flow.Flow

@Dao
interface ItemDao {
    @Transaction
    @Query("SELECT * FROM items")
    fun getAllItemsWithCategory(): Flow<List<ItemWithCategory>>

    @Query("SELECT * FROM items WHERE id = :id")
    suspend fun getItemById(id: Long): ItemEntity?

    @Query("SELECT * FROM items WHERE categoryId = :categoryId")
    fun getItemsByCategory(categoryId: Long): Flow<List<ItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertItem(item: ItemEntity): Long

    @Update
    suspend fun updateItem(item: ItemEntity)

    @Delete
    suspend fun deleteItem(item: ItemEntity)

    @Query("UPDATE items SET quantity = :newQuantity WHERE id = :id")
    suspend fun updateQuantity(id: Long, newQuantity: Double)

    @Query("UPDATE items SET quantity = 0")
    suspend fun resetAllQuantities()
}
