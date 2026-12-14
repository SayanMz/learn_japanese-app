package com.sayan.learnjapanese.data.local

import androidx.room.TypeConverter

class RoomConverters {
    @TypeConverter
    fun fromSet(values: Set<String>?): String = values.orEmpty().joinToString(ITEM_SEPARATOR)

    @TypeConverter
    fun toSet(value: String?): Set<String> = value.orEmpty().split(ITEM_SEPARATOR).filter(String::isNotEmpty).toSet()

    private companion object {
        const val ITEM_SEPARATOR = "\u001F"
    }
}
