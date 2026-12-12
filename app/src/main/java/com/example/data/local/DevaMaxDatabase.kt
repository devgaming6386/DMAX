package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        MediaItemEntity::class,
        PlaylistEntity::class,
        PlaylistCrossRef::class,
        BookmarkEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class DevaMaxDatabase : RoomDatabase() {
    abstract fun devaMaxDao(): DevaMaxDao

    companion object {
        @Volatile
        private var INSTANCE: DevaMaxDatabase? = null

        fun getInstance(context: Context): DevaMaxDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    DevaMaxDatabase::class.java,
                    "devamax_media.db"
                ).fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
