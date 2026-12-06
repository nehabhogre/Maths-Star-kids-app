package com.example

import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.ThemeMode
import com.example.domain.MathModule
import com.example.ui.AppRoute
import com.example.ui.MathStarViewModel
import com.example.ui.components.BadgeUnlockedCelebrationDialog
import com.example.ui.components.PastelSkyContainer
import com.example.ui.screens.AdditionModuleScreen
import com.example.ui.screens.CountingModuleScreen
import com.example.ui.screens.DailyQuizScreen
import com.example.ui.screens.FractionsModuleScreen
import com.example.ui.screens.FunGamesScreen
import com.example.ui.screens.HomeDashboardScreen
import com.example.ui.screens.LearnHubScreen
import com.example.ui.screens.MultiplicationModuleScreen
import com.example.ui.screens.NumbersModuleScreen
import com.example.ui.screens.ParentDashboardScreen
import com.example.ui.screens.ProfileSetupScreen
import com.example.ui.screens.ProgressScreen
import com.example.ui.screens.RewardsScreen
import com.example.ui.screens.SubtractionModuleScreen
import com.example.ui.screens.WelcomeScreen
import com.example.ui.theme.MathStarKidsTheme
import com.example.ui.theme.MathStarTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: MathStarViewModel = viewModel()
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val systemDark = isSystemInDarkTheme()
            val isDarkTheme = when (uiState.themeMode) {
                ThemeMode.SYSTEM -> systemDark
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }

            SideEffect {
                enableEdgeToEdge(
                    statusBarStyle = if (isDarkTheme) {
                        SystemBarStyle.dark(AndroidColor.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
                    },
                    navigationBarStyle = if (isDarkTheme) {
                        SystemBarStyle.dark(AndroidColor.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
                    }
                )
            }

            MathStarKidsTheme(darkTheme = isDarkTheme) {
                MathStarKidsApp(
                    viewModel = viewModel,
                    isDarkTheme = isDarkTheme
                )
            }
        }
    }
}

private data class NavTabItem(
    val route: AppRoute,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val mainTabs = listOf(
    NavTabItem(AppRoute.Home, "Home", Icons.Rounded.Home, Icons.Outlined.Home, "nav_tab_home"),
    NavTabItem(AppRoute.LearnHub, "Learn", Icons.Rounded.MenuBook, Icons.Outlined.MenuBook, "nav_tab_learn"),
    NavTabItem(AppRoute.Progress, "Progress", Icons.Rounded.BarChart, Icons.Outlined.BarChart, "nav_tab_progress"),
    NavTabItem(AppRoute.Parent, "Parent", Icons.Rounded.Person, Icons.Outlined.Person, "nav_tab_parent")
)

@Composable
fun MathStarKidsApp(
    viewModel: MathStarViewModel,
    isDarkTheme: Boolean
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val backStack by viewModel.backStack.collectAsStateWithLifecycle()
    val currentRoute = backStack.lastOrNull() ?: AppRoute.Home
    val themeColors = MathStarTheme.colors

    val activeModuleForTimer = when (currentRoute) {
        AppRoute.Numbers -> MathModule.NUMBERS
        AppRoute.Counting -> MathModule.COUNTING
        AppRoute.Addition -> MathModule.ADDITION
        AppRoute.Subtraction -> MathModule.SUBTRACTION
        AppRoute.Multiplication -> MathModule.MULTIPLICATION
        AppRoute.Fractions -> MathModule.FRACTIONS
        else -> null
    }
    DisposableEffect(currentRoute) {
        val startedAt = System.currentTimeMillis()
        onDispose {
            val elapsedSec = ((System.currentTimeMillis() - startedAt) / 1000L).coerceAtMost(3600L)
            if (elapsedSec >= 1L && currentRoute !is AppRoute.Welcome && currentRoute !is AppRoute.Profile) {
                viewModel.recordTimeSpent(activeModuleForTimer, elapsedSec)
            }
        }
    }

    val isMainTab = currentRoute == AppRoute.Home ||
        currentRoute == AppRoute.LearnHub ||
        currentRoute == AppRoute.Progress ||
        currentRoute == AppRoute.Parent

    BackHandler(enabled = isMainTab && currentRoute != AppRoute.Home) {
        viewModel.replaceWithHome()
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavigationRail = isMainTab && maxWidth >= 700.dp

        if (isMainTab) {
            Scaffold(
                containerColor = Color.Transparent,
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                bottomBar = {
                    if (!useNavigationRail) {
                        NavigationBar(
                            containerColor = themeColors.cardSurface,
                            tonalElevation = 6.dp
                        ) {
                            mainTabs.forEach { tab ->
                                val selected = currentRoute == tab.route
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { viewModel.navigateTo(tab.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.label
                                        )
                                    },
                                    label = { Text(tab.label, style = MaterialTheme.typography.labelSmall) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = themeColors.purpleAccent,
                                        selectedTextColor = themeColors.purpleAccent,
                                        indicatorColor = themeColors.purpleSoft,
                                        unselectedIconColor = themeColors.inkSecondary,
                                        unselectedTextColor = themeColors.inkSecondary
                                    ),
                                    modifier = Modifier.testTag(tab.testTag)
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                PastelSkyContainer {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        if (useNavigationRail) {
                            NavigationRail(
                                containerColor = themeColors.cardSurface,
                                modifier = Modifier.fillMaxHeight()
                            ) {
                                mainTabs.forEach { tab ->
                                    val selected = currentRoute == tab.route
                                    NavigationRailItem(
                                        selected = selected,
                                        onClick = { viewModel.navigateTo(tab.route) },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                contentDescription = tab.label
                                            )
                                        },
                                        label = { Text(tab.label, style = MaterialTheme.typography.labelSmall) },
                                        colors = NavigationRailItemDefaults.colors(
                                            selectedIconColor = themeColors.purpleAccent,
                                            selectedTextColor = themeColors.purpleAccent,
                                            indicatorColor = themeColors.purpleSoft,
                                            unselectedIconColor = themeColors.inkSecondary,
                                            unselectedTextColor = themeColors.inkSecondary
                                        ),
                                        modifier = Modifier.testTag(tab.testTag)
                                    )
                                }
                            }
                        }
                        Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                            when (currentRoute) {
                                AppRoute.Home -> HomeDashboardScreen(
                                    state = uiState,
                                    isDarkTheme = isDarkTheme,
                                    onNavigate = { viewModel.navigateTo(it) },
                                    onToggleSound = { viewModel.toggleSound() },
                                    onToggleDarkMode = { viewModel.toggleDarkMode(isDarkTheme) },
                                    onSpeakGreeting = { viewModel.speak(it) }
                                )
                                AppRoute.LearnHub -> LearnHubScreen(
                                    state = uiState,
                                    onNavigate = { viewModel.navigateTo(it) }
                                )
                                AppRoute.Progress -> ProgressScreen(
                                    state = uiState,
                                    showTopBackBar = false,
                                    onBack = { viewModel.replaceWithHome() },
                                    onToggleSound = { viewModel.toggleSound() }
                                )
                                AppRoute.Parent -> ParentDashboardScreen(
                                    state = uiState,
                                    isDarkTheme = isDarkTheme,
                                    onEditProfile = { viewModel.navigateTo(AppRoute.Profile(isEditing = true)) },
                                    onToggleSound = { viewModel.toggleSound() },
                                    onSelectThemeMode = { viewModel.setThemeMode(it) },
                                    onResetProgress = { viewModel.resetAllProgress() }
                                )
                                else -> Unit
                            }
                        }
                    }
                }
            }
        } else {
            when (currentRoute) {
                AppRoute.Welcome -> WelcomeScreen(
                    isDarkTheme = isDarkTheme,
                    onToggleDarkMode = { viewModel.toggleDarkMode(isDarkTheme) },
                    onGetStarted = { viewModel.navigateTo(AppRoute.Profile(isEditing = false)) }
                )
                is AppRoute.Profile -> ProfileSetupScreen(
                    initialName = uiState.profile.name,
                    initialAge = uiState.profile.age,
                    initialAvatarId = uiState.profile.avatarId,
                    isEditing = currentRoute.isEditing,
                    soundEnabled = uiState.profile.soundEnabled,
                    onToggleSound = { viewModel.toggleSound() },
                    onBack = { viewModel.popBack() },
                    onSave = { name, age, avatar ->
                        viewModel.saveProfile(
                            name = name,
                            age = age,
                            avatarId = avatar,
                            navigateHome = !currentRoute.isEditing
                        )
                    }
                )
                AppRoute.Numbers -> NumbersModuleScreen(
                    questionGenerator = viewModel.questionGenerator,
                    soundEnabled = uiState.profile.soundEnabled,
                    onBack = { viewModel.popBack() },
                    onToggleSound = { viewModel.toggleSound() },
                    onSpeak = { viewModel.speak(it) },
                    onNumberLearned = { viewModel.recordNumberLearned(it) },
                    onRecordAnswer = { mod, correct -> viewModel.recordAnswer(mod, correct) }
                )
                AppRoute.Counting -> CountingModuleScreen(
                    questionGenerator = viewModel.questionGenerator,
                    soundEnabled = uiState.profile.soundEnabled,
                    onBack = { viewModel.popBack() },
                    onToggleSound = { viewModel.toggleSound() },
                    onSpeak = { viewModel.speak(it) },
                    onRecordAnswer = { mod, correct -> viewModel.recordAnswer(mod, correct) }
                )
                AppRoute.Addition -> AdditionModuleScreen(
                    questionGenerator = viewModel.questionGenerator,
                    unlockedLevel = uiState.moduleProgress[MathModule.ADDITION]?.highestUnlockedLevel ?: 1,
                    soundEnabled = uiState.profile.soundEnabled,
                    onBack = { viewModel.popBack() },
                    onToggleSound = { viewModel.toggleSound() },
                    onSpeak = { viewModel.speak(it) },
                    onRecordAnswer = { mod, correct -> viewModel.recordAnswer(mod, correct) }
                )
                AppRoute.Subtraction -> SubtractionModuleScreen(
                    questionGenerator = viewModel.questionGenerator,
                    unlockedLevel = uiState.moduleProgress[MathModule.SUBTRACTION]?.highestUnlockedLevel ?: 1,
                    soundEnabled = uiState.profile.soundEnabled,
                    onBack = { viewModel.popBack() },
                    onToggleSound = { viewModel.toggleSound() },
                    onSpeak = { viewModel.speak(it) },
                    onRecordAnswer = { mod, correct -> viewModel.recordAnswer(mod, correct) }
                )
                AppRoute.Multiplication -> MultiplicationModuleScreen(
                    questionGenerator = viewModel.questionGenerator,
                    unlockedLevel = uiState.moduleProgress[MathModule.MULTIPLICATION]?.highestUnlockedLevel ?: 1,
                    soundEnabled = uiState.profile.soundEnabled,
                    onBack = { viewModel.popBack() },
                    onToggleSound = { viewModel.toggleSound() },
                    onSpeak = { viewModel.speak(it) },
                    onRecordAnswer = { mod, correct -> viewModel.recordAnswer(mod, correct) }
                )
                AppRoute.Fractions -> FractionsModuleScreen(
                    questionGenerator = viewModel.questionGenerator,
                    soundEnabled = uiState.profile.soundEnabled,
                    onBack = { viewModel.popBack() },
                    onToggleSound = { viewModel.toggleSound() },
                    onSpeak = { viewModel.speak(it) },
                    onRecordAnswer = { mod, correct -> viewModel.recordAnswer(mod, correct) }
                )
                AppRoute.DailyQuiz -> DailyQuizScreen(
                    studentName = uiState.profile.name,
                    questionGenerator = viewModel.questionGenerator,
                    soundEnabled = uiState.profile.soundEnabled,
                    onBack = { viewModel.popBack() },
                    onGoHome = { viewModel.replaceWithHome() },
                    onToggleSound = { viewModel.toggleSound() },
                    onSpeak = { viewModel.speak(it) },
                    onRecordQuestionAnswer = { mod, correct -> viewModel.recordAnswer(mod, correct, starsForCorrect = 0) },
                    onQuizCompleted = { total, correct, onSaved ->
                        viewModel.recordQuizCompletion("DAILY_QUIZ", total, correct, onSaved)
                    }
                )
                AppRoute.FunGames -> FunGamesScreen(
                    questionGenerator = viewModel.questionGenerator,
                    soundEnabled = uiState.profile.soundEnabled,
                    onBack = { viewModel.popBack() },
                    onToggleSound = { viewModel.toggleSound() },
                    onSpeak = { viewModel.speak(it) },
                    onRecordAnswer = { mod, correct -> viewModel.recordAnswer(mod, correct) }
                )
                AppRoute.Rewards -> RewardsScreen(
                    state = uiState,
                    onBack = { viewModel.popBack() },
                    onToggleSound = { viewModel.toggleSound() }
                )
                else -> Unit
            }
        }
    }

    uiState.newlyUnlockedBadge?.let { badge ->
        BadgeUnlockedCelebrationDialog(
            badge = badge,
            onDismiss = { viewModel.dismissBadgeDialog() }
        )
    }
}
