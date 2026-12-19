package com.example.itemz.data.local.database

import androidx.room.TypeConverter
import com.example.itemz.data.local.entity.ItemFlag

class Converters {
    @TypeConverter
    fun fromItemFlag(value: ItemFlag): String {
        return value.name
    }

    @TypeConverter
    fun toItemFlag(value: String): ItemFlag {
        return try {
            ItemFlag.valueOf(value)
        } catch (e: IllegalArgumentException) {
            ItemFlag.NONE
        }
    }
}
