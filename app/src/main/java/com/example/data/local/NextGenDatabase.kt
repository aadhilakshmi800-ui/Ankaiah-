package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        StudentProfileEntity::class,
        CourseProgressEntity::class,
        ExperimentEntity::class,
        AiInteractionEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class NextGenDatabase : RoomDatabase() {
    abstract fun studentProfileDao(): StudentProfileDao
    abstract fun courseProgressDao(): CourseProgressDao
    abstract fun experimentDao(): ExperimentDao
    abstract fun aiInteractionDao(): AiInteractionDao

    companion object {
        @Volatile
        private var INSTANCE: NextGenDatabase? = null

        fun getInstance(context: Context): NextGenDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    NextGenDatabase::class.java,
                    "nextgen_ai_hub.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
