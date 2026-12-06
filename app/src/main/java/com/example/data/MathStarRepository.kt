package com.example.data

import com.example.domain.MathModule
import kotlinx.coroutines.flow.Flow

class MathStarRepository(private val dao: MathStarDao) {
    val profileFlow: Flow<StudentProfileEntity?> = dao.observeProfile()
    val moduleProgressFlow: Flow<List<ModuleProgressEntity>> = dao.observeAllModuleProgress()
    val quizResultsFlow: Flow<List<QuizResultEntity>> = dao.observeRecentQuizResults()
    val earnedBadgesFlow: Flow<List<EarnedBadgeEntity>> = dao.observeEarnedBadges()

    private fun currentEpochDay(): Long = System.currentTimeMillis() / 86_400_000L

    suspend fun ensureInitialized() {
        val today = currentEpochDay()
        val existingProfile = dao.getProfileOnce()
        if (existingProfile == null) {
            dao.upsertProfile(
                StudentProfileEntity(
                    id = 1,
                    name = "Little Star",
                    age = 5,
                    avatarId = "girl",
                    hasCompletedOnboarding = false,
                    totalStars = 0,
                    streakDays = 1,
                    lastActiveEpochDay = today,
                    dailyLessonsCompleted = 0,
                    dailyGoalTarget = 3,
                    totalTimeSpentSeconds = 0L,
                    soundEnabled = true
                )
            )
        } else {
            val diff = today - existingProfile.lastActiveEpochDay
            if (diff == 1L) {
                dao.upsertProfile(
                    existingProfile.copy(
                        streakDays = existingProfile.streakDays + 1,
                        lastActiveEpochDay = today,
                        dailyLessonsCompleted = 0
                    )
                )
            } else if (diff > 1L) {
                dao.upsertProfile(
                    existingProfile.copy(
                        streakDays = 1,
                        lastActiveEpochDay = today,
                        dailyLessonsCompleted = 0
                    )
                )
            }
        }

        MathModule.entries.forEach { module ->
            if (dao.getModuleProgressOnce(module.id) == null) {
                dao.upsertModuleProgress(ModuleProgressEntity(moduleId = module.id))
            }
        }
    }

    suspend fun saveProfile(name: String, age: Int, avatarId: String, markOnboarded: Boolean = true) {
        ensureInitialized()
        val current = dao.getProfileOnce() ?: StudentProfileEntity()
        val cleanName = name.trim().ifEmpty { "Little Star" }
        dao.upsertProfile(
            current.copy(
                name = cleanName,
                age = age.coerceIn(3, 10),
                avatarId = avatarId,
                hasCompletedOnboarding = markOnboarded || current.hasCompletedOnboarding,
                lastActiveEpochDay = currentEpochDay()
            )
        )
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        ensureInitialized()
        val current = dao.getProfileOnce() ?: StudentProfileEntity()
        dao.upsertProfile(current.copy(soundEnabled = enabled))
    }

    suspend fun recordTimeSpent(moduleId: String?, seconds: Long) {
        if (seconds <= 0L) return
        ensureInitialized()
        val current = dao.getProfileOnce() ?: StudentProfileEntity()
        dao.upsertProfile(current.copy(totalTimeSpentSeconds = current.totalTimeSpentSeconds + seconds))
        if (moduleId != null) {
            val progress = dao.getModuleProgressOnce(moduleId) ?: ModuleProgressEntity(moduleId = moduleId)
            dao.upsertModuleProgress(progress.copy(timeSpentSeconds = progress.timeSpentSeconds + seconds))
        }
    }

    suspend fun recordNumberLearned(number: Int): List<String> {
        ensureInitialized()
        val currentModule = dao.getModuleProgressOnce(MathModule.NUMBERS.id)
            ?: ModuleProgressEntity(moduleId = MathModule.NUMBERS.id)
        val isNewHigh = number > currentModule.highestNumberLearned
        val updatedModule = currentModule.copy(
            highestNumberLearned = maxOf(currentModule.highestNumberLearned, number),
            lessonsCompleted = if (isNewHigh && number % 5 == 0) currentModule.lessonsCompleted + 1 else currentModule.lessonsCompleted,
            starsEarned = if (isNewHigh) currentModule.starsEarned + 1 else currentModule.starsEarned
        )
        dao.upsertModuleProgress(updatedModule)
        if (isNewHigh) {
            val profile = dao.getProfileOnce() ?: StudentProfileEntity()
            dao.upsertProfile(
                profile.copy(
                    totalStars = profile.totalStars + 1,
                    dailyLessonsCompleted = if (number % 5 == 0) profile.dailyLessonsCompleted + 1 else profile.dailyLessonsCompleted
                )
            )
        }
        return evaluateAndUnlockBadges()
    }

    /**
     * Records a practice/game answer, updates real accuracy, stars, level unlocking, and returns
     * any newly unlocked badge IDs.
     */
    suspend fun recordAnswer(
        module: MathModule,
        isCorrect: Boolean,
        starsForCorrect: Int = 2,
        completedLesson: Boolean = false
    ): List<String> {
        ensureInitialized()
        val mod = dao.getModuleProgressOnce(module.id) ?: ModuleProgressEntity(moduleId = module.id)
        val newCorrect = mod.correctAnswers + if (isCorrect) 1 else 0
        val newAttempted = mod.questionsAttempted + 1
        val earned = if (isCorrect) starsForCorrect else 0
        val unlockedLevel = if (newCorrect >= 5) maxOf(mod.highestUnlockedLevel, 2) else mod.highestUnlockedLevel
        val lessonIncrement = if (completedLesson || (isCorrect && newCorrect % 5 == 0)) 1 else 0

        dao.upsertModuleProgress(
            mod.copy(
                questionsAttempted = newAttempted,
                correctAnswers = newCorrect,
                starsEarned = mod.starsEarned + earned,
                highestUnlockedLevel = unlockedLevel,
                lessonsCompleted = mod.lessonsCompleted + lessonIncrement
            )
        )

        val profile = dao.getProfileOnce() ?: StudentProfileEntity()
        dao.upsertProfile(
            profile.copy(
                totalStars = profile.totalStars + earned,
                dailyLessonsCompleted = profile.dailyLessonsCompleted + lessonIncrement,
                lastActiveEpochDay = currentEpochDay()
            )
        )
        return evaluateAndUnlockBadges()
    }

    suspend fun recordQuizCompletion(
        moduleId: String,
        totalQuestions: Int,
        correctAnswers: Int
    ): Pair<QuizResultEntity, List<String>> {
        ensureInitialized()
        val safeTotal = totalQuestions.coerceAtLeast(1)
        val safeCorrect = correctAnswers.coerceIn(0, safeTotal)
        val incorrect = safeTotal - safeCorrect
        val pct = (safeCorrect * 100) / safeTotal
        val stars = safeCorrect * 3 + if (pct >= 80) 5 else 0

        val result = QuizResultEntity(
            moduleId = moduleId,
            totalQuestions = safeTotal,
            correctAnswers = safeCorrect,
            incorrectAnswers = incorrect,
            percentageScore = pct,
            starsEarned = stars,
            timestampMillis = System.currentTimeMillis()
        )
        dao.insertQuizResult(result)

        val profile = dao.getProfileOnce() ?: StudentProfileEntity()
        dao.upsertProfile(
            profile.copy(
                totalStars = profile.totalStars + stars,
                dailyLessonsCompleted = profile.dailyLessonsCompleted + 1,
                lastActiveEpochDay = currentEpochDay()
            )
        )

        val unlocked = evaluateAndUnlockBadges(latestQuizPct = pct)
        return result to unlocked
    }

    suspend fun evaluateAndUnlockBadges(latestQuizPct: Int = 0): List<String> {
        val alreadyEarned = dao.getEarnedBadgeIdsOnce().toSet()
        val allProgress = dao.getAllModuleProgressOnce().associateBy { it.moduleId }
        val profile = dao.getProfileOnce() ?: StudentProfileEntity()
        val newlyUnlocked = mutableListOf<String>()

        suspend fun checkAndAward(badgeId: String, condition: Boolean) {
            if (condition && badgeId !in alreadyEarned) {
                dao.insertBadge(EarnedBadgeEntity(badgeId = badgeId))
                newlyUnlocked.add(badgeId)
            }
        }

        val numCorrect = (allProgress[MathModule.NUMBERS.id]?.correctAnswers ?: 0) +
            (allProgress[MathModule.COUNTING.id]?.correctAnswers ?: 0)
        val addCorrect = allProgress[MathModule.ADDITION.id]?.correctAnswers ?: 0
        val subCorrect = allProgress[MathModule.SUBTRACTION.id]?.correctAnswers ?: 0
        val mulCorrect = allProgress[MathModule.MULTIPLICATION.id]?.correctAnswers ?: 0
        val fracCorrect = allProgress[MathModule.FRACTIONS.id]?.correctAnswers ?: 0

        checkAndAward("number_explorer", numCorrect >= 5)
        checkAndAward("addition_champion", addCorrect >= 5)
        checkAndAward("subtraction_star", subCorrect >= 5)
        checkAndAward("multiplication_master", mulCorrect >= 5)
        checkAndAward("fraction_explorer", fracCorrect >= 5)
        checkAndAward("maths_genius", profile.totalStars >= 50 || latestQuizPct >= 80)

        return newlyUnlocked
    }

    suspend fun resetProgress() {
        dao.clearModuleProgress()
        dao.clearQuizResults()
        dao.clearBadges()
        val current = dao.getProfileOnce() ?: StudentProfileEntity()
        dao.upsertProfile(
            current.copy(
                totalStars = 0,
                streakDays = 1,
                dailyLessonsCompleted = 0,
                totalTimeSpentSeconds = 0L,
                lastActiveEpochDay = currentEpochDay()
            )
        )
        MathModule.entries.forEach { module ->
            dao.upsertModuleProgress(ModuleProgressEntity(moduleId = module.id))
        }
    }
}
