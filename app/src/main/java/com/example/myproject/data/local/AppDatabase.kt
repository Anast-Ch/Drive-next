package com.example.myproject.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.myproject.data.local.dao.BookingDao
import com.example.myproject.data.local.entity.BookingEntity

@Database(entities = [BookingEntity::class], version = 2, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun bookingDao(): BookingDao

    companion object {
        @Volatile private var instance: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(
                context.applicationContext, AppDatabase::class.java, "drivenext.db"
            ).fallbackToDestructiveMigration(true)
                .build()
                .also { instance = it }
        }
    }
}
