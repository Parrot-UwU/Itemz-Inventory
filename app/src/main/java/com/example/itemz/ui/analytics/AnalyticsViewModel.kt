package com.example.itemz.ui.analytics

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.itemz.data.local.entity.ItemWithCategory
import com.example.itemz.data.repository.InventoryRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class CategorySpending(
    val categoryName: String,
    val totalValue: Double,
    val hexColor: String
)

data class AnalyticsState(
    val totalValue: Double = 0.0,
    val categorySpendings: List<CategorySpending> = emptyList()
)

class AnalyticsViewModel(
    private val repository: InventoryRepository
) : ViewModel() {

    val state: StateFlow<AnalyticsState> = repository.getAllItemsWithCategory()
        .map { items ->
            val total = items.sumOf { it.item.price * it.item.quantity }
            val spendings = items.groupBy { it.category?.name ?: "Uncategorized" }
                .map { (name, itemsInCategory) ->
                    CategorySpending(
                        categoryName = name,
                        totalValue = itemsInCategory.sumOf { it.item.price * it.item.quantity },
                        hexColor = itemsInCategory.firstOrNull()?.category?.hexColor ?: "#E0E0E0"
                    )
                }
                .sortedByDescending { it.totalValue }
            
            AnalyticsState(totalValue = total, categorySpendings = spendings)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = AnalyticsState()
        )
}
