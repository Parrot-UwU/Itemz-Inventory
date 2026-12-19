package com.example.itemz.ui.management

import com.example.itemz.data.local.entity.ItemEntity

object OrderParser {
    /**
     * Basic parser to extract item details from order text.
     * Looks for common patterns like "Item:", "Qty:", "Tracking:", "Price:".
     */
    fun parse(text: String): ItemEntity {
        val nameRegex = Regex("(?i)(?:Item|Product|Name):\\s*(.*)")
        val qtyRegex = Regex("(?i)(?:Qty|Quantity|Amount):\\s*(\\d+)")
        val trackingRegex = Regex("(?i)(?:Tracking|ID|Number):\\s*(\\w+)")
        val priceRegex = Regex("(?i)(?:Price|Cost|Total):\\s*\\$?(\\d+\\.?\\d*)")

        val name = nameRegex.find(text)?.groupValues?.get(1)?.trim() ?: "Unknown Item"
        val qty = qtyRegex.find(text)?.groupValues?.get(1)?.toDoubleOrNull() ?: 1.0
        val tracking = trackingRegex.find(text)?.groupValues?.get(1)?.trim()
        val price = priceRegex.find(text)?.groupValues?.get(1)?.toDoubleOrNull() ?: 0.0

        return ItemEntity(
            name = name,
            categoryId = null,
            quantity = qty,
            unitPrimary = "pcs",
            unitSecondary = null,
            unitConversionRate = 1.0,
            trackingId = tracking,
            price = price
        )
    }
}
