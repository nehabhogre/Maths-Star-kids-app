package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        StudentProfileEntity::class,
        ModuleProgressEntity::class,
        QuizResultEntity::class,
        EarnedBadgeEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class MathStarDatabase : RoomDatabase() {
    abstract fun mathStarDao(): MathStarDao

    companion object {
        @Volatile
        private var INSTANCE: MathStarDatabase? = null

        fun getInstance(context: Context): MathStarDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    MathStarDatabase::class.java,
                    "math_star_kids.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
