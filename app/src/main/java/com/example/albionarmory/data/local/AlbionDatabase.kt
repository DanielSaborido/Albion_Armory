package com.example.albionarmory.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.albionarmory.data.local.dao.BuildDao
import com.example.albionarmory.data.local.entity.BuildEntity

@Database(
    entities = [BuildEntity::class],
    version = 1,
    exportSchema = true
)

abstract class AlbionDatabase : RoomDatabase() {
    abstract fun buildDao(): BuildDao

    companion object {
        @Volatile
        private var INSTANCE: AlbionDatabase? = null

        fun getDatabase(context: Context): AlbionDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AlbionDatabase::class.java,
                    "albion_armory_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}