package com.example.cattraningapp.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.cattraningapp.data.model.Cat
import com.example.cattraningapp.data.model.TrickProgress
import com.example.cattraningapp.data.model.TrainingSession

@Database(
    entities = [Cat::class, TrickProgress::class, TrainingSession::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun catDao(): CatDao
    abstract fun trickProgressDao(): TrickProgressDao
    abstract fun trainingSessionDao(): TrainingSessionDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "cat_training_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
