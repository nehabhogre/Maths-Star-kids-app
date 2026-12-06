package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BrightnessAuto
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.ThemeMode
import com.example.domain.AvatarOption
import com.example.domain.MathCurriculum
import com.example.domain.MathModule
import com.example.ui.MathStarUiState
import com.example.ui.components.ModuleTopBar
import com.example.ui.components.OverallProgressRing
import com.example.ui.components.PastelCard
import com.example.ui.components.PastelSkyContainer
import com.example.ui.components.StudentAvatarBadge
import com.example.ui.theme.CoralPink
import com.example.ui.theme.CorrectGreen
import com.example.ui.theme.MathStarTheme
import com.example.ui.theme.MintGreen
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.StarPurple
import com.example.ui.theme.StarYellow
import com.example.ui.theme.SunsetOrange
import com.example.ui.theme.WrongOrange

@Composable
fun RewardsScreen(
    state: MathStarUiState,
    onBack: () -> Unit,
    onToggleSound: () -> Unit
) {
    BackHandler { onBack() }
    val colors = MathStarTheme.colors

    PastelSkyContainer {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            ModuleTopBar(
                title = "My Rewards",
                soundEnabled = state.profile.soundEnabled,
                onBack = onBack,
                onToggleSound = onToggleSound
            )

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .widthIn(max = 640.dp),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    PastelCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(62.dp)
                                        .clip(CircleShape)
                                        .background(colors.yellowSoft),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Rounded.Star, contentDescription = null, tint = StarYellow, modifier = Modifier.size(38.dp))
                                }
                                Column {
                                    Text(
                                        text = "${state.profile.totalStars} Total Stars",
                                        style = MaterialTheme.typography.headlineSmall,
                                        color = colors.inkPrimary
                                    )
                                    Text(
                                        text = "Level ${state.currentLevel} Math Star",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = colors.purpleAccent
                                    )
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = colors.orangeSoft
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(Icons.Rounded.LocalFireDepartment, contentDescription = null, tint = SunsetOrange, modifier = Modifier.size(20.dp))
                                    Text("${state.profile.streakDays}d", style = MaterialTheme.typography.titleMedium, color = colors.inkPrimary)
                                }
                            }
                        }

                        Spacer(Modifier.height(14.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Next Level Progress", style = MaterialTheme.typography.bodySmall, color = colors.inkSecondary)
                            Text("${state.starsIntoCurrentLevel} / 25 Stars", style = MaterialTheme.typography.labelMedium, color = colors.purpleAccent)
                        }
                        Spacer(Modifier.height(6.dp))
                        LinearProgressIndicator(
                            progress = { state.starsIntoCurrentLevel / 25f },
                            color = StarYellow,
                            trackColor = colors.yellowSoft,
                            strokeCap = StrokeCap.Round,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(12.dp)
                                .clip(RoundedCornerShape(50))
                        )
                    }
                }

                item {
                    Text(
                        text = "Achievement Badges (${state.earnedBadgeIds.size} / ${MathCurriculum.badges.size})",
                        style = MaterialTheme.typography.titleLarge,
                        color = colors.inkPrimary
                    )
                }

                val badgeRows = MathCurriculum.badges.chunked(2)
                items(badgeRows.size) { rowIdx ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        badgeRows[rowIdx].forEach { badge ->
                            val unlocked = badge.id in state.earnedBadgeIds
                            PastelCard(
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("badge_${badge.id}"),
                                containerColor = if (unlocked) colors.cardSurface else colors.lockedCardBg,
                                borderColor = if (unlocked) StarYellow else colors.cardBorder,
                                contentPadding = PaddingValues(14.dp)
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(56.dp)
                                            .clip(CircleShape)
                                            .background(if (unlocked) colors.yellowSoft else colors.purpleSoft),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = if (unlocked) Icons.Rounded.EmojiEvents else Icons.Rounded.Lock,
                                            contentDescription = if (unlocked) "Unlocked" else "Locked",
                                            tint = if (unlocked) Color(0xFFF59E0B) else colors.inkSecondary,
                                            modifier = Modifier.size(30.dp)
                                        )
                                    }
                                    Text(
                                        text = badge.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = colors.inkPrimary,
                                        textAlign = TextAlign.Center
                                    )
                                    Text(
                                        text = if (unlocked) "Unlocked!" else badge.requirementLabel,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = if (unlocked) CorrectGreen else colors.inkSecondary,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ProgressScreen(
    state: MathStarUiState,
    showTopBackBar: Boolean,
    onBack: () -> Unit,
    onToggleSound: () -> Unit
) {
    if (showTopBackBar) {
        BackHandler { onBack() }
    }
    val colors = MathStarTheme.colors

    val moduleColors = mapOf(
        MathModule.NUMBERS to SkyBlue,
        MathModule.COUNTING to CoralPink,
        MathModule.ADDITION to Color(0xFFEC407A),
        MathModule.SUBTRACTION to SunsetOrange,
        MathModule.MULTIPLICATION to RoyalBlue,
        MathModule.FRACTIONS to MintGreen
    )

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (showTopBackBar) {
            ModuleTopBar(
                title = "My Progress",
                soundEnabled = state.profile.soundEnabled,
                onBack = onBack,
                onToggleSound = onToggleSound
            )
        }

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .widthIn(max = 640.dp)
                .then(if (!showTopBackBar) Modifier.windowInsetsPadding(WindowInsets.statusBars) else Modifier),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (!showTopBackBar) {
                item {
                    Text(
                        text = "My Progress",
                        style = MaterialTheme.typography.headlineMedium,
                        color = colors.inkPrimary
                    )
                }
            }

            item {
                PastelCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OverallProgressRing(percent = state.overallProgressPercent)
                        Text(
                            text = "Level ${state.currentLevel} • ${state.profile.totalStars} Stars • ${state.profile.dailyLessonsCompleted}/${state.profile.dailyGoalTarget} Daily Goal",
                            style = MaterialTheme.typography.titleSmall,
                            color = colors.purpleAccent,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ProgressMetricTile("Lessons Done", state.totalLessonsCompleted.toString(), colors.purpleAccent, Modifier.weight(1f))
                    ProgressMetricTile("Attempted", state.totalQuestionsAttempted.toString(), SkyBlue, Modifier.weight(1f))
                }
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ProgressMetricTile("Correct", state.totalCorrectAnswers.toString(), CorrectGreen, Modifier.weight(1f))
                    ProgressMetricTile("Accuracy", "${state.overallAccuracyPercent}%", SunsetOrange, Modifier.weight(1f))
                }
            }

            item {
                PastelCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Module-Wise Progress",
                        style = MaterialTheme.typography.titleLarge,
                        color = colors.inkPrimary
                    )
                    Spacer(Modifier.height(12.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        MathModule.entries.forEach { module ->
                            val pct = state.modulePercent(module)
                            val modProgress = state.moduleProgress[module]
                            val accent = moduleColors[module] ?: colors.purpleAccent
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = module.shortTitle,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = colors.inkPrimary
                                    )
                                    Text(
                                        text = "$pct% (${modProgress?.correctAnswers ?: 0}/${modProgress?.questionsAttempted ?: 0} right)",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = colors.inkSecondary
                                    )
                                }
                                LinearProgressIndicator(
                                    progress = { pct / 100f },
                                    color = accent,
                                    trackColor = accent.copy(alpha = 0.2f),
                                    strokeCap = StrokeCap.Round,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(10.dp)
                                        .clip(RoundedCornerShape(50))
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProgressMetricTile(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    val colors = MathStarTheme.colors
    PastelCard(
        modifier = modifier,
        contentPadding = PaddingValues(14.dp)
    ) {
        Text(text = value, style = MaterialTheme.typography.headlineMedium, color = accent)
        Text(text = label, style = MaterialTheme.typography.bodySmall, color = colors.inkSecondary)
    }
}

@Composable
fun ParentDashboardScreen(
    state: MathStarUiState,
    isDarkTheme: Boolean,
    onEditProfile: () -> Unit,
    onToggleSound: () -> Unit,
    onSelectThemeMode: (ThemeMode) -> Unit,
    onResetProgress: () -> Unit
) {
    val colors = MathStarTheme.colors
    var showResetConfirm by remember { mutableStateOf(false) }

    val strongTopics = MathModule.entries.filter { mod ->
        val p = state.moduleProgress[mod]
        p != null && p.questionsAttempted >= 2 && (p.correctAnswers * 100 / p.questionsAttempted) >= 75
    }
    val needsPracticeTopics = MathModule.entries.filter { mod ->
        val p = state.moduleProgress[mod]
        p == null || p.questionsAttempted < 2 || (p.correctAnswers * 100 / p.questionsAttempted) < 75
    }

    val totalSeconds = state.profile.totalTimeSpentSeconds
    val timeLabel = if (totalSeconds >= 60) "${totalSeconds / 60}m ${totalSeconds % 60}s" else "${totalSeconds}s"
    val completedTopicsCount = MathModule.entries.count { state.modulePercent(it) >= 50 }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
                .windowInsetsPadding(WindowInsets.statusBars),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Text(
                    text = "Parent Dashboard",
                    style = MaterialTheme.typography.headlineMedium,
                    color = colors.inkPrimary
                )
                Text(
                    text = "Learning summary, insights & settings for ${state.profile.name}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.inkSecondary
                )
            }

            item {
                PastelCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        StudentAvatarBadge(
                            avatarOption = AvatarOption.fromId(state.profile.avatarId),
                            size = 58.dp,
                            selected = true
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(state.profile.name, style = MaterialTheme.typography.titleLarge, color = colors.inkPrimary)
                            Text("Age: ${state.profile.age} Years • Level ${state.currentLevel}", style = MaterialTheme.typography.bodyMedium, color = colors.inkSecondary)
                        }
                        OutlinedButton(
                            onClick = onEditProfile,
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.5.dp, colors.cardBorder),
                            modifier = Modifier.testTag("parent_edit_profile_button")
                        ) {
                            Icon(Icons.Rounded.Edit, contentDescription = null, tint = colors.purpleAccent, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Edit", color = colors.inkPrimary)
                        }
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    PastelCard(modifier = Modifier.weight(1f), contentPadding = PaddingValues(14.dp)) {
                        Icon(Icons.Rounded.Schedule, contentDescription = null, tint = colors.purpleAccent)
                        Spacer(Modifier.height(4.dp))
                        Text(timeLabel, style = MaterialTheme.typography.titleLarge, color = colors.inkPrimary)
                        Text("Time Spent", style = MaterialTheme.typography.bodySmall, color = colors.inkSecondary)
                    }
                    PastelCard(modifier = Modifier.weight(1f), contentPadding = PaddingValues(14.dp)) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = CorrectGreen)
                        Spacer(Modifier.height(4.dp))
                        Text("$completedTopicsCount / 6", style = MaterialTheme.typography.titleLarge, color = colors.inkPrimary)
                        Text("Topics Mastered", style = MaterialTheme.typography.bodySmall, color = colors.inkSecondary)
                    }
                    PastelCard(modifier = Modifier.weight(1f), contentPadding = PaddingValues(14.dp)) {
                        Icon(Icons.Rounded.TrendingUp, contentDescription = null, tint = SunsetOrange)
                        Spacer(Modifier.height(4.dp))
                        Text("${state.overallAccuracyPercent}%", style = MaterialTheme.typography.titleLarge, color = colors.inkPrimary)
                        Text("Accuracy", style = MaterialTheme.typography.bodySmall, color = colors.inkSecondary)
                    }
                }
            }

            item {
                PastelCard(modifier = Modifier.fillMaxWidth()) {
                    Text("Strong Topics", style = MaterialTheme.typography.titleMedium, color = CorrectGreen)
                    Spacer(Modifier.height(6.dp))
                    if (strongTopics.isEmpty()) {
                        Text(
                            text = "Complete a few practice questions to reveal strong topics.",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.inkSecondary
                        )
                    } else {
                        strongTopics.forEach { mod ->
                            val p = state.moduleProgress[mod]!!
                            val acc = (p.correctAnswers * 100) / p.questionsAttempted.coerceAtLeast(1)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(mod.title, style = MaterialTheme.typography.bodyMedium, color = colors.inkPrimary)
                                Surface(shape = RoundedCornerShape(50), color = colors.correctBg) {
                                    Text(
                                        "$acc% accuracy",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.correctText,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(14.dp))
                    HorizontalDivider(color = colors.cardBorder)
                    Spacer(Modifier.height(12.dp))

                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Rounded.WarningAmber, contentDescription = null, tint = SunsetOrange, modifier = Modifier.size(20.dp))
                        Text("Topics That Need More Practice", style = MaterialTheme.typography.titleMedium, color = SunsetOrange)
                    }
                    Spacer(Modifier.height(6.dp))
                    if (needsPracticeTopics.isEmpty()) {
                        Text("All topics are looking super strong!", style = MaterialTheme.typography.bodySmall, color = CorrectGreen)
                    } else {
                        needsPracticeTopics.forEach { mod ->
                            val p = state.moduleProgress[mod]
                            val detail = if (p == null || p.questionsAttempted == 0) {
                                "Not started yet"
                            } else {
                                "${(p.correctAnswers * 100) / p.questionsAttempted}% accuracy"
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(mod.title, style = MaterialTheme.typography.bodyMedium, color = colors.inkPrimary)
                                Surface(shape = RoundedCornerShape(50), color = colors.wrongBg) {
                                    Text(
                                        detail,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.wrongText,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item {
                PastelCard(modifier = Modifier.fillMaxWidth()) {
                    Text("Recent Quiz Scores", style = MaterialTheme.typography.titleMedium, color = colors.inkPrimary)
                    Spacer(Modifier.height(8.dp))
                    if (state.quizResults.isEmpty()) {
                        Text(
                            text = "No quizzes completed yet. Try the Daily Maths Quiz!",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.inkSecondary
                        )
                    } else {
                        state.quizResults.take(6).forEachIndexed { idx, quiz ->
                            if (idx > 0) HorizontalDivider(color = colors.cardBorder, modifier = Modifier.padding(vertical = 6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text("Daily Maths Quiz", style = MaterialTheme.typography.titleSmall, color = colors.inkPrimary)
                                    Text("${quiz.correctAnswers}/${quiz.totalQuestions} correct • +${quiz.starsEarned} stars", style = MaterialTheme.typography.bodySmall, color = colors.inkSecondary)
                                }
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = if (quiz.percentageScore >= 70) colors.correctBg else colors.orangeSoft
                                ) {
                                    Text(
                                        text = "${quiz.percentageScore}%",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (quiz.percentageScore >= 70) colors.correctText else SunsetOrange,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Parent Controls: Appearance (Dark Mode), Voice Feedback & Reset Progress
            item {
                PastelCard(modifier = Modifier.fillMaxWidth()) {
                    Text("App Theme (Dark Mode)", style = MaterialTheme.typography.titleMedium, color = colors.inkPrimary)
                    Text(
                        text = if (isDarkTheme) "Starry Night Dark Mode is active" else "Sunny Pastel Light Mode is active",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.inkSecondary
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ThemeMode.entries.forEach { mode ->
                            val selected = state.themeMode == mode
                            val icon = when (mode) {
                                ThemeMode.SYSTEM -> Icons.Rounded.BrightnessAuto
                                ThemeMode.LIGHT -> Icons.Rounded.LightMode
                                ThemeMode.DARK -> Icons.Rounded.DarkMode
                            }
                            FilterChip(
                                selected = selected,
                                onClick = { onSelectThemeMode(mode) },
                                leadingIcon = {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                },
                                label = { Text(mode.label, style = MaterialTheme.typography.labelMedium) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = StarPurple,
                                    selectedLabelColor = Color.White,
                                    selectedLeadingIconColor = Color.White,
                                    containerColor = colors.cardSubtleSurface,
                                    labelColor = colors.inkPrimary,
                                    iconColor = colors.inkSecondary
                                ),
                                border = BorderStroke(1.dp, colors.cardBorder),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("theme_mode_${mode.key}")
                            )
                        }
                    }

                    Spacer(Modifier.height(14.dp))
                    HorizontalDivider(color = colors.cardBorder)
                    Spacer(Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Voice Feedback & Read Aloud", style = MaterialTheme.typography.titleMedium, color = colors.inkPrimary)
                            Text("Allow cheerful voice prompts during lessons", style = MaterialTheme.typography.bodySmall, color = colors.inkSecondary)
                        }
                        Switch(
                            checked = state.profile.soundEnabled,
                            onCheckedChange = { onToggleSound() },
                            modifier = Modifier.testTag("parent_sound_switch")
                        )
                    }
                    Spacer(Modifier.height(14.dp))
                    OutlinedButton(
                        onClick = { showResetConfirm = true },
                        border = BorderStroke(1.5.dp, WrongOrange.copy(alpha = 0.6f)),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("parent_reset_progress_button")
                    ) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = null, tint = WrongOrange)
                        Spacer(Modifier.width(8.dp))
                        Text("Reset Learning Progress", color = WrongOrange)
                    }
                }
            }
        }
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            containerColor = colors.cardSurface,
            title = { Text("Reset Progress?", color = colors.inkPrimary) },
            text = { Text("This clears stars, module progress, quiz scores, and badges while keeping ${state.profile.name}'s profile.", color = colors.inkSecondary) },
            confirmButton = {
                Button(
                    onClick = {
                        showResetConfirm = false
                        onResetProgress()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = WrongOrange, contentColor = Color.White)
                ) {
                    Text("Reset")
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}
