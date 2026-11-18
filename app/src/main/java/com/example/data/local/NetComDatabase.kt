package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [BookmarkEntity::class, HistoryEntity::class, CustomFilterEntity::class],
    version = 1,
    exportSchema = false,
)
abstract class NetComDatabase : RoomDatabase() {
    abstract fun browserDao(): BrowserDao

    companion object {
        @Volatile
        private var INSTANCE: NetComDatabase? = null

        fun getInstance(context: Context): NetComDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    NetComDatabase::class.java,
                    "netcom_browser.db",
                ).build().also { INSTANCE = it }
            }
        }
    }
}
