package com.techquantum.apicallingapp.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import com.techquantum.apicallingapp.models.response.UserResponseItem

@Database(
    entities = [UserResponseItem::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converter::class)
abstract class UserDatabase : RoomDatabase() {
    abstract fun getUserDao(): UserDao
}