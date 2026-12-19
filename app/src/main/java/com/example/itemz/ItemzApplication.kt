package com.example.itemz

import android.app.Application
import com.example.itemz.data.local.database.AppDatabase
import com.example.itemz.data.remote.TrackingApiService
import com.example.itemz.data.repository.InventoryRepository
import com.example.itemz.data.repository.InventoryRepositoryImpl
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob

class ItemzApplication : Application() {
    private val applicationScope = CoroutineScope(SupervisorJob())

    val database by lazy { AppDatabase.getDatabase(this, applicationScope) }
    private val trackingApiService by lazy { TrackingApiService.create() }
    val repository by lazy { 
        InventoryRepositoryImpl(
            database.itemDao(),
            database.categoryDao(),
            database.historyDao(),
            trackingApiService
        ) 
    }
}
