package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface MathStarDao {
    @Query("SELECT * FROM student_profile WHERE id = 1")
    fun observeProfile(): Flow<StudentProfileEntity?>

    @Query("SELECT * FROM student_profile WHERE id = 1")
    suspend fun getProfileOnce(): StudentProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: StudentProfileEntity)

    @Query("SELECT * FROM module_progress")
    fun observeAllModuleProgress(): Flow<List<ModuleProgressEntity>>

    @Query("SELECT * FROM module_progress WHERE moduleId = :moduleId")
    suspend fun getModuleProgressOnce(moduleId: String): ModuleProgressEntity?

    @Query("SELECT * FROM module_progress")
    suspend fun getAllModuleProgressOnce(): List<ModuleProgressEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertModuleProgress(progress: ModuleProgressEntity)

    @Query("SELECT * FROM quiz_results ORDER BY timestampMillis DESC LIMIT 30")
    fun observeRecentQuizResults(): Flow<List<QuizResultEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuizResult(result: QuizResultEntity)

    @Query("SELECT * FROM earned_badges ORDER BY unlockedAtMillis DESC")
    fun observeEarnedBadges(): Flow<List<EarnedBadgeEntity>>

    @Query("SELECT badgeId FROM earned_badges")
    suspend fun getEarnedBadgeIdsOnce(): List<String>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertBadge(badge: EarnedBadgeEntity)

    @Query("DELETE FROM module_progress")
    suspend fun clearModuleProgress()

    @Query("DELETE FROM quiz_results")
    suspend fun clearQuizResults()

    @Query("DELETE FROM earned_badges")
    suspend fun clearBadges()
}
