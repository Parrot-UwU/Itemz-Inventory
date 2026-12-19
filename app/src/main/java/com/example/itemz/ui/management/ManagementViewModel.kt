package com.example.itemz.ui.management

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.itemz.data.local.entity.CategoryEntity
import com.example.itemz.data.local.entity.HistoryEntity
import com.example.itemz.data.local.entity.ItemEntity
import com.example.itemz.data.repository.InventoryRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream

class ManagementViewModel(
    private val repository: InventoryRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ManagementUiState())
    val uiState: StateFlow<ManagementUiState> = _uiState.asStateFlow()

    val categories: StateFlow<List<CategoryEntity>> = repository.getAllCategories()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun onOrderTextChanged(text: String) {
        _uiState.update { it.copy(orderText = text) }
    }

    fun parseOrder() {
        val parsedItem = OrderParser.parse(_uiState.value.orderText)
        _uiState.update { it.copy(parsedPreview = parsedItem) }
    }

    fun saveParsedItem() {
        val item = _uiState.value.parsedPreview ?: return
        viewModelScope.launch {
            repository.insertItem(item)
            _uiState.update { it.copy(orderText = "", parsedPreview = null, message = "Item imported successfully") }
        }
    }

    fun resetMessage() {
        _uiState.update { it.copy(message = null) }
    }

    fun resetAllQuantities() {
        viewModelScope.launch {
            repository.resetAllQuantities()
            _uiState.update { it.copy(message = "All quantities reset to zero") }
        }
    }

    fun exportToCsv(context: Context, items: List<com.example.itemz.data.local.entity.ItemWithCategory>) {
        viewModelScope.launch {
            val file = File(context.cacheDir, "inventory_export.csv")
            FileOutputStream(file).use { out ->
                out.write("ID,Name,Category,Quantity,Unit,Price,TrackingID\n".toByteArray())
                items.forEach {
                    val line = "${it.item.id},${it.item.name},${it.category?.name ?: ""},${it.item.quantity},${it.item.unitPrimary},${it.item.price},${it.item.trackingId ?: ""}\n"
                    out.write(line.toByteArray())
                }
            }
            _uiState.update { it.copy(message = "CSV exported to cache") }
        }
    }

    suspend fun getItemHistory(itemId: Long): Flow<List<HistoryEntity>> {
        return repository.getHistoryByItemId(itemId)
    }
    
    fun saveItem(item: ItemEntity) {
        viewModelScope.launch {
            if (item.id == 0L) {
                repository.insertItem(item)
            } else {
                repository.updateItem(item)
            }
            _uiState.update { it.copy(message = "Item saved") }
        }
    }
}

data class ManagementUiState(
    val orderText: String = "",
    val parsedPreview: ItemEntity? = null,
    val message: String? = null
)
