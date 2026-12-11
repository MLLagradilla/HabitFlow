package com.example.habitflow.data.typeconverter

import androidx.room.TypeConverter
import com.example.habitflow.domain.model.ItemType

/**
 * Type converters allowing Room to persist complex Kotlin types (ItemType enum and List<String>).
 */
class Converters {

    @TypeConverter
    fun fromItemType(type: ItemType): String {
        return type.name
    }

    @TypeConverter
    fun toItemType(value: String): ItemType {
        return try {
            ItemType.valueOf(value)
        } catch (e: Exception) {
            ItemType.TASK
        }
    }

    @TypeConverter
    fun fromStringList(list: List<String>): String {
        return list.joinToString(",")
    }

    @TypeConverter
    fun toStringList(value: String): List<String> {
        if (value.isBlank()) return emptyList()
        return value.split(",").map { it.trim() }.filter { it.isNotEmpty() }
    }
}
