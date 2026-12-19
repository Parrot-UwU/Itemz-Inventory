package com.example.itemz.data.repository

import androidx.room.Transaction
import com.example.itemz.data.local.dao.CategoryDao
import com.example.itemz.data.local.dao.HistoryDao
import com.example.itemz.data.local.dao.ItemDao
import com.example.itemz.data.local.entity.*
import com.example.itemz.data.remote.TrackingApiService
import kotlinx.coroutines.flow.Flow

class InventoryRepositoryImpl(
    private val itemDao: ItemDao,
    private val categoryDao: CategoryDao,
    private val historyDao: HistoryDao,
    private val trackingApiService: TrackingApiService
) : InventoryRepository {

    override fun getAllItemsWithCategory(): Flow<List<ItemWithCategory>> =
        itemDao.getAllItemsWithCategory()

    override fun getItemsByCategory(categoryId: Long): Flow<List<ItemEntity>> =
        itemDao.getItemsByCategory(categoryId)

    override suspend fun getItemById(id: Long): ItemEntity? =
        itemDao.getItemById(id)

    override suspend fun insertItem(item: ItemEntity): Long =
        itemDao.insertItem(item)

    override suspend fun updateItem(item: ItemEntity) =
        itemDao.updateItem(item)

    override suspend fun deleteItem(item: ItemEntity) =
        itemDao.deleteItem(item)

    @Transaction
    override suspend fun updateQuantity(itemId: Long, newQuantity: Double, change: Double) {
        itemDao.updateQuantity(itemId, newQuantity)
        historyDao.insertHistory(HistoryEntity(itemId = itemId, quantityChange = change))
    }

    override fun getAllCategories(): Flow<List<CategoryEntity>> =
        categoryDao.getAllCategories()

    override suspend fun getCategoryById(id: Long): CategoryEntity? =
        categoryDao.getCategoryById(id)

    override suspend fun insertCategory(category: CategoryEntity): Long =
        categoryDao.insertCategory(category)

    override suspend fun updateCategory(category: CategoryEntity) =
        categoryDao.updateCategory(category)

    override suspend fun deleteCategory(category: CategoryEntity) =
        categoryDao.deleteCategory(category)

    override fun getHistoryByItemId(itemId: Long): Flow<List<HistoryEntity>> =
        historyDao.getHistoryByItemId(itemId)

    override suspend fun clearHistoryForItem(itemId: Long) =
        historyDao.deleteHistoryByItemId(itemId)

    override suspend fun resetAllQuantities() =
        itemDao.resetAllQuantities()

    override suspend fun getTrackingStatus(courier: String, trackingNumber: String): String? {
        return try {
            val response = trackingApiService.trackPackage(
                apiKey = com.example.itemz.BuildConfig.TRACKING_API_KEY,
                courier = courier,
                trackingNumber = trackingNumber
            )
            if (response.isSuccessful) {
                response.body()?.status ?: "Unknown Status"
            } else {
                "Error: ${response.code()}"
            }
        } catch (e: Exception) {
            "Network Error"
        }
    }
}
