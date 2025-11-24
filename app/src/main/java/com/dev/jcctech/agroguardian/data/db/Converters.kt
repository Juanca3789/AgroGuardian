package com.dev.jcctech.agroguardian.data.db

import androidx.room.TypeConverter
import kotlinx.serialization.json.Json

object Converters {
    private val json = Json { encodeDefaults = true; ignoreUnknownKeys = true }

    @TypeConverter
    fun fromIntList(value: List<Int>?): String {
        return if (value == null) "" else json.encodeToString(value)
    }

    @TypeConverter
    fun toIntList(value: String): List<Int> {
        return if (value.isBlank()) emptyList() else json.decodeFromString(value)
    }
}