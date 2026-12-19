package com.example.itemz.data.repository

import com.example.itemz.data.local.entity.*
import kotlinx.coroutines.flow.Flow

interface InventoryRepository {
    // Items
    fun getAllItemsWithCategory(): Flow<List<ItemWithCategory>>
    fun getItemsByCategory(categoryId: Long): Flow<List<ItemEntity>>
    suspend fun getItemById(id: Long): ItemEntity?
    suspend fun insertItem(item: ItemEntity): Long
    suspend fun updateItem(item: ItemEntity)
    suspend fun deleteItem(item: ItemEntity)
    suspend fun updateQuantity(itemId: Long, newQuantity: Double, change: Double)

    // Categories
    fun getAllCategories(): Flow<List<CategoryEntity>>
    suspend fun getCategoryById(id: Long): CategoryEntity?
    suspend fun insertCategory(category: CategoryEntity): Long
    suspend fun updateCategory(category: CategoryEntity)
    suspend fun deleteCategory(category: CategoryEntity)

    // History
    fun getHistoryByItemId(itemId: Long): Flow<List<HistoryEntity>>
    suspend fun clearHistoryForItem(itemId: Long)

    // Bulk Actions
    suspend fun resetAllQuantities()

    suspend fun getTrackingStatus(courier: String, trackingNumber: String): String?
}
