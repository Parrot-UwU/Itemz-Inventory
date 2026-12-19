package com.example.itemz.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "items",
    foreignKeys = [
        ForeignKey(
            entity = CategoryEntity::class,
            parentColumns = ["id"],
            childColumns = ["categoryId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [Index("categoryId")]
)
data class ItemEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val categoryId: Long?,
    val quantity: Double,
    val unitPrimary: String,
    val unitSecondary: String?,
    val unitConversionRate: Double,
    val isUnitSecondaryActive: Boolean = false,
    val flag: ItemFlag = ItemFlag.NONE,
    val imagePath: String? = null,
    val trackingId: String? = null,
    val carrier: String? = null,
    val price: Double = 0.0
)
