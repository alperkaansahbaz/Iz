package com.bil403.iz.data.local

import androidx.room.TypeConverter
import com.bil403.iz.domain.model.Feed
import java.time.LocalDate

/** SQLite'ın tanımadığı tipler için iki yönlü köprüler (Hafta 4: @TypeConverter). */
class Converters {
    @TypeConverter
    fun dateToText(value: LocalDate?): String? = value?.toString()      // 2024-02-27

    @TypeConverter
    fun textToDate(value: String?): LocalDate? = value?.let(LocalDate::parse)

    @TypeConverter
    fun idsToText(value: List<Int>): String = value.joinToString(",")   // 878,12

    @TypeConverter
    fun textToIds(value: String): List<Int> = value.split(",").mapNotNull(String::toIntOrNull)

    @TypeConverter
    fun feedToText(value: Feed): String = value.name

    @TypeConverter
    fun textToFeed(value: String): Feed = Feed.valueOf(value)
}
