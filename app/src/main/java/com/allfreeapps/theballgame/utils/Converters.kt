package com.allfreeapps.theballgame.utils

import android.util.Log
import androidx.room.TypeConverter
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.util.Date
import java.util.Locale

class Converters {

    companion object {
        private const val TAG = "Converters"
        private val NEW_FORMATTER: DateTimeFormatter =
            DateTimeFormatter.ofPattern("MMM dd yyyy", Locale.US)
        private val OLD_FORMATTER: DateTimeFormatter =
            DateTimeFormatter.ofPattern("EEE MMM dd HH:mm:ss zzz yyyy", Locale.US)
    }

    @TypeConverter
    fun dateToString(date: Date): String {
        val localDate = date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate()
        return NEW_FORMATTER.format(localDate)
    }

    @TypeConverter
    fun stringToDate(value: String?): Date? {
        if (value.isNullOrBlank()) return null
        return try {
            val localDate = LocalDate.parse(value, NEW_FORMATTER)
            Date.from(localDate.atStartOfDay(ZoneId.systemDefault()).toInstant())
        } catch (_: DateTimeParseException) {
            try {
                val zonedDateTime = ZonedDateTime.parse(value, OLD_FORMATTER)
                Date.from(zonedDateTime.toInstant())
            } catch (e: DateTimeParseException) {
                Log.e(TAG, "Failed to parse date: '$value'", e)
                null
            }
        }
    }
}
