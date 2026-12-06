package com.example

import com.example.data.EarnedBadgeEntity
import com.example.data.MathStarDao
import com.example.data.MathStarRepository
import com.example.data.ModuleProgressEntity
import com.example.data.QuizResultEntity
import com.example.data.StudentProfileEntity
import com.example.domain.MathCurriculum
import com.example.domain.MathModule
import com.example.domain.QuestionGenerator
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class MathStarUnitTest {
    private val generator = QuestionGenerator(Random(42))

    @Test
    fun numbers1To20HaveCorrectEnglishSpellings() {
        val expected = listOf(
            "ONE", "TWO", "THREE", "FOUR", "FIVE",
            "SIX", "SEVEN", "EIGHT", "NINE", "TEN",
            "ELEVEN", "TWELVE", "THIRTEEN", "FOURTEEN", "FIFTEEN",
            "SIXTEEN", "SEVENTEEN", "EIGHTEEN", "NINETEEN", "TWENTY"
        )
        assertEquals(20, MathCurriculum.numbers1To20.size)
        expected.forEachIndexed { index, word ->
            val item = MathCurriculum.numbers1To20[index]
            assertEquals(index + 1, item.number)
            assertEquals(word, item.spelling)
        }
    }

    @Test
    fun eachMainModuleHasAtLeast20ValidPredefinedQuestions() {
        MathModule.entries.forEach { module ->
            val questions = generator.predefinedQuestionsFor(module)
            assertTrue("Expected >= 20 predefined questions for $module", questions.size >= 20)
            questions.forEach { q ->
                assertEquals("Question ${q.id} must have 4 options", 4, q.options.size)
                assertEquals("Question ${q.id} options must be unique", 4, q.options.toSet().size)
                assertEquals("Question ${q.id} must contain exact 1 correct answer", 1, q.options.count { it == q.correctAnswer })
            }
        }
    }

    @Test
    fun additionNeverExceeds20AndCalculatesAccurately() {
        repeat(100) { idx ->
            val level = if (idx < 50) 1 else 2
            val q = generator.generateAdditionQuestion(level = level, pictureMode = level == 1, missingNumberMode = false)
            val answer = q.correctAnswer.toInt()
            assertEquals(q.primaryNumber + q.secondaryNumber, answer)
            assertTrue("Sum must stay within 20, got $answer", answer in 2..20)
            assertEquals(4, q.options.toSet().size)
            assertTrue(q.correctAnswer in q.options)
        }
    }

    @Test
    fun subtractionNeverBorrowsAndNeverGoesNegative() {
        repeat(200) { idx ->
            val level = if (idx < 100) 1 else 2
            val q = generator.generateSubtractionQuestion(level = level, pictureMode = level == 1)
            val a = q.primaryNumber
            val b = q.secondaryNumber
            val diff = q.correctAnswer.toInt()
            assertEquals(a - b, diff)
            assertTrue("Subtraction cannot be negative: $a - $b", diff >= 0)
            assertTrue("Subtraction cannot require borrowing: $a - $b", (a % 10) >= (b % 10))
            assertEquals(4, q.options.toSet().size)
            assertTrue(q.correctAnswer in q.options)
        }
    }

    @Test
    fun multiplicationAndFractionsAreMathematicallyAccurate() {
        repeat(60) { idx ->
            val q = generator.generateMultiplicationQuestion(level = if (idx < 30) 1 else 2)
            assertEquals(q.primaryNumber * q.secondaryNumber, q.correctAnswer.toInt())
            assertEquals(4, q.options.toSet().size)
        }
        repeat(40) {
            val fq = generator.generateFractionQuestion()
            assertTrue(fq.fractionTotalParts == 2 || fq.fractionTotalParts == 4)
            assertTrue(fq.fractionShadedParts in 1..fq.fractionTotalParts)
            assertEquals("${fq.fractionShadedParts}/${fq.fractionTotalParts}", fq.correctAnswer)
            assertEquals(4, fq.options.toSet().size)
        }
    }

    @Test
    fun dailyQuizHas10ValidQuestions() {
        val quiz = generator.generateDailyQuiz()
        assertEquals(10, quiz.size)
        quiz.forEach { q ->
            assertEquals(4, q.options.toSet().size)
            assertTrue(q.correctAnswer in q.options)
        }
    }

    @Test
    fun repositoryTracksProfileStarsBadgesAndQuizScores() = runTest {
        val repo = MathStarRepository(FakeMathStarDao())
        repo.saveProfile("Emma", 5, "girl", markOnboarded = true)
        val profile = repo.profileFlow.first()!!
        assertEquals("Emma", profile.name)
        assertEquals(5, profile.age)
        assertTrue(profile.hasCompletedOnboarding)

        val unlocked = mutableListOf<String>()
        repeat(5) {
            unlocked.addAll(repo.recordAnswer(MathModule.ADDITION, isCorrect = true))
        }
        assertTrue("addition_champion" in unlocked)
        assertEquals(10, repo.profileFlow.first()!!.totalStars)

        val (quizResult, quizBadges) = repo.recordQuizCompletion("DAILY_QUIZ", 10, 9)
        assertEquals(90, quizResult.percentageScore)
        assertEquals(1, quizResult.incorrectAnswers)
        assertTrue("maths_genius" in quizBadges)

        val savedQuizzes = repo.quizResultsFlow.first()
        assertEquals(1, savedQuizzes.size)
        assertEquals(90, savedQuizzes.first().percentageScore)
    }
}

private class FakeMathStarDao : MathStarDao {
    private val profile = MutableStateFlow<StudentProfileEntity?>(null)
    private val modules = MutableStateFlow<Map<String, ModuleProgressEntity>>(emptyMap())
    private val quizzes = MutableStateFlow<List<QuizResultEntity>>(emptyList())
    private val badges = MutableStateFlow<Map<String, EarnedBadgeEntity>>(emptyMap())

    override fun observeProfile(): Flow<StudentProfileEntity?> = profile
    override suspend fun getProfileOnce(): StudentProfileEntity? = profile.value
    override suspend fun upsertProfile(profile: StudentProfileEntity) {
        this.profile.value = profile
    }

    override fun observeAllModuleProgress(): Flow<List<ModuleProgressEntity>> =
        MutableStateFlow(modules.value.values.toList())

    override suspend fun getModuleProgressOnce(moduleId: String): ModuleProgressEntity? =
        modules.value[moduleId]

    override suspend fun getAllModuleProgressOnce(): List<ModuleProgressEntity> =
        modules.value.values.toList()

    override suspend fun upsertModuleProgress(progress: ModuleProgressEntity) {
        modules.value = modules.value + (progress.moduleId to progress)
    }

    override fun observeRecentQuizResults(): Flow<List<QuizResultEntity>> = quizzes
    override suspend fun insertQuizResult(result: QuizResultEntity) {
        quizzes.value = listOf(result.copy(id = quizzes.value.size + 1L)) + quizzes.value
    }

    override fun observeEarnedBadges(): Flow<List<EarnedBadgeEntity>> =
        MutableStateFlow(badges.value.values.toList())

    override suspend fun getEarnedBadgeIdsOnce(): List<String> = badges.value.keys.toList()
    override suspend fun insertBadge(badge: EarnedBadgeEntity) {
        if (badge.badgeId !in badges.value) {
            badges.value = badges.value + (badge.badgeId to badge)
        }
    }

    override suspend fun clearModuleProgress() { modules.value = emptyMap() }
    override suspend fun clearQuizResults() { quizzes.value = emptyList() }
    override suspend fun clearBadges() { badges.value = emptyMap() }
}
