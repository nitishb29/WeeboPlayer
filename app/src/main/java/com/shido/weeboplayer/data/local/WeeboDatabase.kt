package com.shido.weeboplayer.data.local

import android.content.Context
import androidx.room3.Database
import androidx.room3.Room
import androidx.room3.RoomDatabase

@Database(
    entities = [WatchHistoryEntity::class, UserSettingsEntity::class],
    version = 2,
    exportSchema = false
)
abstract class WeeboDatabase : RoomDatabase() {
    abstract fun weeboDao(): WeeboDao

    companion object {
        @Volatile
        private var INSTANCE: WeeboDatabase? = null

        fun getInstance(context: Context): WeeboDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder<WeeboDatabase>(
                    context = context.applicationContext,
                    name = "weebo_player.db"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}