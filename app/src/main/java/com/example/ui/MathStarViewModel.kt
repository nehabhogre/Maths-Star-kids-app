package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.VoiceFeedbackManager
import com.example.data.EarnedBadgeEntity
import com.example.data.MathStarDatabase
import com.example.data.MathStarRepository
import com.example.data.ModuleProgressEntity
import com.example.data.QuizResultEntity
import com.example.data.StudentProfileEntity
import com.example.data.ThemeMode
import com.example.data.ThemePreferences
import com.example.domain.BadgeDefinition
import com.example.domain.MathCurriculum
import com.example.domain.MathModule
import com.example.domain.QuestionGenerator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface AppRoute {
    data object Welcome : AppRoute
    data class Profile(val isEditing: Boolean = false) : AppRoute
    data object Home : AppRoute
    data object LearnHub : AppRoute
    data object Progress : AppRoute
    data object Parent : AppRoute
    data object Numbers : AppRoute
    data object Counting : AppRoute
    data object Addition : AppRoute
    data object Subtraction : AppRoute
    data object Multiplication : AppRoute
    data object Fractions : AppRoute
    data object DailyQuiz : AppRoute
    data object FunGames : AppRoute
    data object Rewards : AppRoute
}

data class MathStarUiState(
    val isLoaded: Boolean = false,
    val profile: StudentProfileEntity = StudentProfileEntity(),
    val moduleProgress: Map<MathModule, ModuleProgressEntity> = emptyMap(),
    val quizResults: List<QuizResultEntity> = emptyList(),
    val earnedBadgeIds: Set<String> = emptySet(),
    val newlyUnlockedBadge: BadgeDefinition? = null,
    val themeMode: ThemeMode = ThemeMode.SYSTEM
) {
    val totalLessonsCompleted: Int
        get() = moduleProgress.values.sumOf { it.lessonsCompleted }

    val totalQuestionsAttempted: Int
        get() = moduleProgress.values.sumOf { it.questionsAttempted }

    val totalCorrectAnswers: Int
        get() = moduleProgress.values.sumOf { it.correctAnswers }

    val overallAccuracyPercent: Int
        get() = if (totalQuestionsAttempted == 0) 0 else (totalCorrectAnswers * 100) / totalQuestionsAttempted

    val currentLevel: Int
        get() = (profile.totalStars / 25) + 1

    val starsIntoCurrentLevel: Int
        get() = profile.totalStars % 25

    fun modulePercent(module: MathModule): Int {
        val p = moduleProgress[module] ?: return 0
        if (module == MathModule.NUMBERS) {
            val learnedScore = ((p.highestNumberLearned - 1).coerceAtLeast(0) * 50) / 19
            val practiceScore = (p.correctAnswers.coerceAtMost(10) * 50) / 10
            return (learnedScore + practiceScore).coerceIn(0, 100)
        }
        return ((p.correctAnswers * 100) / 15).coerceIn(0, 100)
    }

    val overallProgressPercent: Int
        get() {
            val sum = MathModule.entries.sumOf { modulePercent(it) }
            return sum / MathModule.entries.size
        }
}

class MathStarViewModel(application: Application) : AndroidViewModel(application) {
    private val database = MathStarDatabase.getInstance(application)
    private val themePreferences = ThemePreferences(application)
    val repository = MathStarRepository(database.mathStarDao())
    val questionGenerator = QuestionGenerator()
    val voiceManager = VoiceFeedbackManager(application)

    private val _newlyUnlockedBadge = MutableStateFlow<BadgeDefinition?>(null)
    private val _themeMode = MutableStateFlow(themePreferences.loadThemeMode())
    private val _backStack = MutableStateFlow<List<AppRoute>>(listOf(AppRoute.Welcome))
    val backStack: StateFlow<List<AppRoute>> = _backStack.asStateFlow()

    private var hasRoutedInitially = false

    val uiState: StateFlow<MathStarUiState> = combine(
        repository.profileFlow,
        repository.moduleProgressFlow,
        repository.quizResultsFlow,
        repository.earnedBadgesFlow,
        combine(_newlyUnlockedBadge, _themeMode) { badge, mode -> badge to mode }
    ) { profile, modules, quizzes, badges, (newBadge, mode) ->
        val resolvedProfile = profile ?: StudentProfileEntity()
        voiceManager.setSoundEnabled(resolvedProfile.soundEnabled)

        if (!hasRoutedInitially && profile != null) {
            hasRoutedInitially = true
            if (profile.hasCompletedOnboarding) {
                _backStack.value = listOf(AppRoute.Home)
            }
        }

        val moduleMap = MathModule.entries.associateWith { mod ->
            modules.firstOrNull { it.moduleId == mod.id } ?: ModuleProgressEntity(moduleId = mod.id)
        }
        MathStarUiState(
            isLoaded = profile != null,
            profile = resolvedProfile,
            moduleProgress = moduleMap,
            quizResults = quizzes,
            earnedBadgeIds = badges.map { it.badgeId }.toSet(),
            newlyUnlockedBadge = newBadge,
            themeMode = mode
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = MathStarUiState(themeMode = themePreferences.loadThemeMode())
    )

    fun setThemeMode(mode: ThemeMode) {
        _themeMode.value = mode
        themePreferences.saveThemeMode(mode)
    }

    fun toggleDarkMode(currentlyDark: Boolean) {
        setThemeMode(if (currentlyDark) ThemeMode.LIGHT else ThemeMode.DARK)
    }

    init {
        viewModelScope.launch {
            repository.ensureInitialized()
        }
    }

    fun navigateTo(route: AppRoute) {
        val current = _backStack.value
        if (current.lastOrNull() == route) return
        val topLevelTabs = setOf(AppRoute.Home, AppRoute.LearnHub, AppRoute.Progress, AppRoute.Parent)
        if (route in topLevelTabs) {
            _backStack.value = if (route == AppRoute.Home) {
                listOf(AppRoute.Home)
            } else {
                listOf(AppRoute.Home, route)
            }
        } else {
            _backStack.value = current + route
        }
    }

    fun replaceWithHome() {
        _backStack.value = listOf(AppRoute.Home)
    }

    fun popBack(): Boolean {
        val current = _backStack.value
        if (current.size <= 1) return false
        _backStack.value = current.dropLast(1)
        return true
    }

    fun saveProfile(name: String, age: Int, avatarId: String, navigateHome: Boolean) {
        viewModelScope.launch {
            repository.saveProfile(name = name, age = age, avatarId = avatarId, markOnboarded = true)
            if (navigateHome) {
                replaceWithHome()
            } else {
                popBack()
            }
        }
    }

    fun toggleSound() {
        val next = !uiState.value.profile.soundEnabled
        voiceManager.setSoundEnabled(next)
        viewModelScope.launch {
            repository.setSoundEnabled(next)
        }
    }

    fun speak(text: String) {
        voiceManager.speak(text)
    }

    fun recordNumberLearned(number: Int) {
        viewModelScope.launch {
            val unlocked = repository.recordNumberLearned(number)
            showFirstBadge(unlocked)
        }
    }

    fun recordAnswer(
        module: MathModule,
        isCorrect: Boolean,
        starsForCorrect: Int = 2,
        completedLesson: Boolean = false
    ) {
        viewModelScope.launch {
            val unlocked = repository.recordAnswer(
                module = module,
                isCorrect = isCorrect,
                starsForCorrect = starsForCorrect,
                completedLesson = completedLesson
            )
            showFirstBadge(unlocked)
        }
    }

    fun recordQuizCompletion(
        moduleId: String,
        totalQuestions: Int,
        correctAnswers: Int,
        onResult: (QuizResultEntity) -> Unit
    ) {
        viewModelScope.launch {
            val (result, unlocked) = repository.recordQuizCompletion(
                moduleId = moduleId,
                totalQuestions = totalQuestions,
                correctAnswers = correctAnswers
            )
            onResult(result)
            showFirstBadge(unlocked)
        }
    }

    fun recordTimeSpent(module: MathModule?, seconds: Long) {
        if (seconds <= 0L) return
        viewModelScope.launch {
            repository.recordTimeSpent(module?.id, seconds)
        }
    }

    fun resetAllProgress() {
        viewModelScope.launch {
            repository.resetProgress()
        }
    }

    fun dismissBadgeDialog() {
        _newlyUnlockedBadge.value = null
    }

    private fun showFirstBadge(unlockedIds: List<String>) {
        val firstId = unlockedIds.firstOrNull() ?: return
        val badge = MathCurriculum.badges.firstOrNull { it.id == firstId }
        if (badge != null) {
            _newlyUnlockedBadge.value = badge
            voiceManager.speak("Wow! You unlocked the ${badge.title} badge!")
        }
    }

    override fun onCleared() {
        super.onCleared()
        voiceManager.shutdown()
    }
}
