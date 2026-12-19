package com.example.itemz.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.itemz.data.local.entity.ItemWithCategory
import com.example.itemz.data.repository.InventoryRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class DashboardViewModel(
    private val repository: InventoryRepository
) : ViewModel() {

    private val _trackingStatuses = MutableStateFlow<Map<Long, String>>(emptyMap())
    val trackingStatuses = _trackingStatuses.asStateFlow()

    val items: StateFlow<List<ItemWithCategory>> = repository.getAllItemsWithCategory()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun updateQuantity(item: ItemWithCategory, change: Double) {
        viewModelScope.launch {
            val newQuantity = (item.item.quantity + change).coerceAtLeast(0.0)
            repository.updateQuantity(item.item.id, newQuantity, change)
        }
    }

    fun fetchTrackingStatus(itemId: Long, courier: String, trackingNumber: String) {
        viewModelScope.launch {
            _trackingStatuses.update { it + (itemId to "Updating...") }
            val status = repository.getTrackingStatus(courier, trackingNumber)
            _trackingStatuses.update { it + (itemId to (status ?: "No info")) }
        }
    }
}
