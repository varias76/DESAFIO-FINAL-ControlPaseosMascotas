package com.vinkarias.controlpaseosmascotas.datos


import androidx.room.TypeConverter
import java.util.Date

class ConvertidoresDeTipo {
    @TypeConverter
    fun fromTimestamp(value: Long?): Date? {
        return value?.let { Date(it) }
    }

    @TypeConverter
    fun dateToTimestamp(date: Date?): Long? {
        return date?.time
    }
}