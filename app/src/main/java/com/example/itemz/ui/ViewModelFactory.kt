package com.example.itemz.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.itemz.data.repository.InventoryRepository
import com.example.itemz.ui.analytics.AnalyticsViewModel
import com.example.itemz.ui.dashboard.DashboardViewModel

import com.example.itemz.ui.management.ManagementViewModel

class ViewModelFactory(
    private val repository: InventoryRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(DashboardViewModel::class.java) -> {
                DashboardViewModel(repository) as T
            }
            modelClass.isAssignableFrom(AnalyticsViewModel::class.java) -> {
                AnalyticsViewModel(repository) as T
            }
            modelClass.isAssignableFrom(ManagementViewModel::class.java) -> {
                ManagementViewModel(repository) as T
            }
            else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
