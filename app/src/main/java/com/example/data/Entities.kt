package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "student_profile")
data class StudentProfileEntity(
    @PrimaryKey val id: Int = 1,
    val name: String = "Little Star",
    val age: Int = 5,
    val avatarId: String = "girl",
    val hasCompletedOnboarding: Boolean = false,
    val totalStars: Int = 0,
    val streakDays: Int = 1,
    val lastActiveEpochDay: Long = 0L,
    val dailyLessonsCompleted: Int = 0,
    val dailyGoalTarget: Int = 3,
    val totalTimeSpentSeconds: Long = 0L,
    val soundEnabled: Boolean = true
)

@Entity(tableName = "module_progress")
data class ModuleProgressEntity(
    @PrimaryKey val moduleId: String,
    val lessonsCompleted: Int = 0,
    val questionsAttempted: Int = 0,
    val correctAnswers: Int = 0,
    val highestUnlockedLevel: Int = 1,
    val highestNumberLearned: Int = 1,
    val starsEarned: Int = 0,
    val timeSpentSeconds: Long = 0L
)

@Entity(tableName = "quiz_results")
data class QuizResultEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val moduleId: String,
    val totalQuestions: Int,
    val correctAnswers: Int,
    val incorrectAnswers: Int,
    val percentageScore: Int,
    val starsEarned: Int,
    val timestampMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "earned_badges")
data class EarnedBadgeEntity(
    @PrimaryKey val badgeId: String,
    val unlockedAtMillis: Long = System.currentTimeMillis()
)
