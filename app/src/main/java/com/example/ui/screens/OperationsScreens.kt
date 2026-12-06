package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.domain.MathCurriculum
import com.example.domain.MathModule
import com.example.domain.MathQuestion
import com.example.domain.QuestionGenerator
import com.example.ui.components.InteractiveQuestionStage
import com.example.ui.components.ModuleTopBar
import com.example.ui.components.PastelSkyContainer
import com.example.ui.theme.MathStarTheme
import com.example.ui.theme.StarPurple

private enum class AdditionMode(val label: String) {
    PICTURES("Picture Add"),
    EQUATIONS("Equations"),
    MISSING("Missing ?")
}

@Composable
fun AdditionModuleScreen(
    questionGenerator: QuestionGenerator,
    unlockedLevel: Int,
    soundEnabled: Boolean,
    onBack: () -> Unit,
    onToggleSound: () -> Unit,
    onSpeak: (String) -> Unit,
    onRecordAnswer: (MathModule, Boolean) -> Unit
) {
    BackHandler { onBack() }

    var level by remember { mutableIntStateOf(1) }
    var mode by remember { mutableStateOf(AdditionMode.PICTURES) }

    fun nextQuestion(): MathQuestion = questionGenerator.generateAdditionQuestion(
        level = level,
        pictureMode = mode == AdditionMode.PICTURES && level == 1,
        missingNumberMode = mode == AdditionMode.MISSING
    )

    var question by remember(level, mode) { mutableStateOf(nextQuestion()) }
    var selected by remember(question.id) { mutableStateOf<String?>(null) }
    var isCorrect by remember(question.id) { mutableStateOf<Boolean?>(null) }
    var feedback by remember(question.id) { mutableStateOf<String?>(null) }
    var recorded by remember(question.id) { mutableStateOf(false) }

    PastelSkyContainer {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            ModuleTopBar(
                title = "Addition",
                soundEnabled = soundEnabled,
                onBack = onBack,
                onToggleSound = onToggleSound
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .widthIn(max = 620.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                LevelSelectorRow(
                    selectedLevel = level,
                    level1Label = "Level 1 (1-Digit)",
                    level2Label = "Level 2 (Up to 20)",
                    level2Unlocked = true,
                    unlockHint = if (unlockedLevel < 2) "Tip: Get 5 right to master Level 1!" else "Level 2 Unlocked!",
                    onSelectLevel = { level = it }
                )

                val colors = MathStarTheme.colors
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AdditionMode.entries.forEach { m ->
                        FilterChip(
                            selected = mode == m,
                            onClick = { mode = m },
                            label = { Text(m.label, style = MaterialTheme.typography.labelMedium) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = StarPurple,
                                selectedLabelColor = Color.White,
                                containerColor = colors.cardSurface,
                                labelColor = colors.inkPrimary
                            ),
                            border = BorderStroke(1.dp, colors.cardBorder),
                            modifier = Modifier.weight(1f).height(44.dp)
                        )
                    }
                }

                InteractiveQuestionStage(
                    question = question,
                    selectedOption = selected,
                    isAnsweredCorrectly = isCorrect,
                    feedbackMessage = feedback,
                    onSelectOption = { chosen ->
                        if (isCorrect == true) return@InteractiveQuestionStage
                        selected = chosen
                        val right = chosen == question.correctAnswer
                        isCorrect = right
                        feedback = if (right) MathCurriculum.correctFeedbackPhrases.random()
                        else MathCurriculum.incorrectFeedbackPhrases.random()
                        onSpeak(feedback!!)
                        if (!recorded) {
                            recorded = true
                            onRecordAnswer(MathModule.ADDITION, right)
                        }
                    },
                    onSpeak = onSpeak,
                    onNext = { question = nextQuestion() }
                )
            }
        }
    }
}

@Composable
fun SubtractionModuleScreen(
    questionGenerator: QuestionGenerator,
    unlockedLevel: Int,
    soundEnabled: Boolean,
    onBack: () -> Unit,
    onToggleSound: () -> Unit,
    onSpeak: (String) -> Unit,
    onRecordAnswer: (MathModule, Boolean) -> Unit
) {
    BackHandler { onBack() }

    var level by remember { mutableIntStateOf(1) }
    var pictureMode by remember { mutableStateOf(true) }

    fun nextQuestion(): MathQuestion = questionGenerator.generateSubtractionQuestion(
        level = level,
        pictureMode = pictureMode && level == 1
    )

    var question by remember(level, pictureMode) { mutableStateOf(nextQuestion()) }
    var selected by remember(question.id) { mutableStateOf<String?>(null) }
    var isCorrect by remember(question.id) { mutableStateOf<Boolean?>(null) }
    var feedback by remember(question.id) { mutableStateOf<String?>(null) }
    var recorded by remember(question.id) { mutableStateOf(false) }

    PastelSkyContainer {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            ModuleTopBar(
                title = "Subtraction",
                soundEnabled = soundEnabled,
                onBack = onBack,
                onToggleSound = onToggleSound
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .widthIn(max = 620.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                LevelSelectorRow(
                    selectedLevel = level,
                    level1Label = "Level 1 (1-Digit)",
                    level2Label = "Level 2 (2-Digit Easy)",
                    level2Unlocked = true,
                    unlockHint = "Easy taking-away • No borrowing needed!",
                    onSelectLevel = { level = it }
                )

                if (level == 1) {
                    val colors = MathStarTheme.colors
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = pictureMode,
                            onClick = { pictureMode = true },
                            label = { Text("Picture Take-Away", style = MaterialTheme.typography.labelMedium) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = StarPurple,
                                selectedLabelColor = Color.White,
                                containerColor = colors.cardSurface,
                                labelColor = colors.inkPrimary
                            ),
                            border = BorderStroke(1.dp, colors.cardBorder),
                            modifier = Modifier.weight(1f).height(44.dp)
                        )
                        FilterChip(
                            selected = !pictureMode,
                            onClick = { pictureMode = false },
                            label = { Text("Equations Quiz", style = MaterialTheme.typography.labelMedium) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = StarPurple,
                                selectedLabelColor = Color.White,
                                containerColor = colors.cardSurface,
                                labelColor = colors.inkPrimary
                            ),
                            border = BorderStroke(1.dp, colors.cardBorder),
                            modifier = Modifier.weight(1f).height(44.dp)
                        )
                    }
                }

                InteractiveQuestionStage(
                    question = question,
                    selectedOption = selected,
                    isAnsweredCorrectly = isCorrect,
                    feedbackMessage = feedback,
                    onSelectOption = { chosen ->
                        if (isCorrect == true) return@InteractiveQuestionStage
                        selected = chosen
                        val right = chosen == question.correctAnswer
                        isCorrect = right
                        feedback = if (right) MathCurriculum.correctFeedbackPhrases.random()
                        else MathCurriculum.incorrectFeedbackPhrases.random()
                        onSpeak(feedback!!)
                        if (!recorded) {
                            recorded = true
                            onRecordAnswer(MathModule.SUBTRACTION, right)
                        }
                    },
                    onSpeak = onSpeak,
                    onNext = { question = nextQuestion() }
                )
            }
        }
    }
}

@Composable
fun MultiplicationModuleScreen(
    questionGenerator: QuestionGenerator,
    unlockedLevel: Int,
    soundEnabled: Boolean,
    onBack: () -> Unit,
    onToggleSound: () -> Unit,
    onSpeak: (String) -> Unit,
    onRecordAnswer: (MathModule, Boolean) -> Unit
) {
    BackHandler { onBack() }

    var level by remember { mutableIntStateOf(1) }
    var pictureMode by remember { mutableStateOf(true) }
    val level2Unlocked = unlockedLevel >= 2

    fun nextQuestion(): MathQuestion = questionGenerator.generateMultiplicationQuestion(
        level = level,
        pictureMode = pictureMode
    )

    var question by remember(level, pictureMode) { mutableStateOf(nextQuestion()) }
    var selected by remember(question.id) { mutableStateOf<String?>(null) }
    var isCorrect by remember(question.id) { mutableStateOf<Boolean?>(null) }
    var feedback by remember(question.id) { mutableStateOf<String?>(null) }
    var recorded by remember(question.id) { mutableStateOf(false) }

    PastelSkyContainer {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            ModuleTopBar(
                title = "Multiplication",
                soundEnabled = soundEnabled,
                onBack = onBack,
                onToggleSound = onToggleSound
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .widthIn(max = 620.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                LevelSelectorRow(
                    selectedLevel = level,
                    level1Label = "Level 1 (Equal Groups)",
                    level2Label = "Level 2 (Advanced)",
                    level2Unlocked = level2Unlocked,
                    unlockHint = if (level2Unlocked) "Level 2 unlocked! Great job!" else "Solve 5 Level 1 questions to unlock Level 2!",
                    onSelectLevel = { if (it == 1 || level2Unlocked) level = it }
                )

                val colors = MathStarTheme.colors
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = pictureMode,
                        onClick = { pictureMode = true },
                        label = { Text("Picture Groups", style = MaterialTheme.typography.labelMedium) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = StarPurple,
                            selectedLabelColor = Color.White,
                            containerColor = colors.cardSurface,
                            labelColor = colors.inkPrimary
                        ),
                        border = BorderStroke(1.dp, colors.cardBorder),
                        modifier = Modifier.weight(1f).height(44.dp)
                    )
                    FilterChip(
                        selected = !pictureMode,
                        onClick = { pictureMode = false },
                        label = { Text("Quick Quiz", style = MaterialTheme.typography.labelMedium) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = StarPurple,
                            selectedLabelColor = Color.White,
                            containerColor = colors.cardSurface,
                            labelColor = colors.inkPrimary
                        ),
                        border = BorderStroke(1.dp, colors.cardBorder),
                        modifier = Modifier.weight(1f).height(44.dp)
                    )
                }

                InteractiveQuestionStage(
                    question = question,
                    selectedOption = selected,
                    isAnsweredCorrectly = isCorrect,
                    feedbackMessage = feedback,
                    onSelectOption = { chosen ->
                        if (isCorrect == true) return@InteractiveQuestionStage
                        selected = chosen
                        val right = chosen == question.correctAnswer
                        isCorrect = right
                        feedback = if (right) MathCurriculum.correctFeedbackPhrases.random()
                        else MathCurriculum.incorrectFeedbackPhrases.random()
                        onSpeak(feedback!!)
                        if (!recorded) {
                            recorded = true
                            onRecordAnswer(MathModule.MULTIPLICATION, right)
                        }
                    },
                    onSpeak = onSpeak,
                    onNext = { question = nextQuestion() }
                )
            }
        }
    }
}

@Composable
private fun LevelSelectorRow(
    selectedLevel: Int,
    level1Label: String,
    level2Label: String,
    level2Unlocked: Boolean,
    unlockHint: String,
    onSelectLevel: (Int) -> Unit
) {
    val colors = MathStarTheme.colors
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                onClick = { onSelectLevel(1) },
                shape = RoundedCornerShape(16.dp),
                color = if (selectedLevel == 1) StarPurple else colors.cardSurface,
                border = BorderStroke(1.5.dp, if (selectedLevel == 1) StarPurple else colors.cardBorder),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("level_1_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = level1Label,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (selectedLevel == 1) Color.White else colors.inkPrimary
                    )
                }
            }
            Surface(
                onClick = { if (level2Unlocked) onSelectLevel(2) },
                shape = RoundedCornerShape(16.dp),
                color = when {
                    selectedLevel == 2 -> StarPurple
                    level2Unlocked -> colors.cardSurface
                    else -> colors.purpleSoft.copy(alpha = 0.7f)
                },
                border = BorderStroke(1.5.dp, if (selectedLevel == 2) StarPurple else colors.cardBorder),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("level_2_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = if (level2Unlocked) Icons.Rounded.LockOpen else Icons.Rounded.Lock,
                        contentDescription = null,
                        tint = if (selectedLevel == 2) Color.White else colors.inkSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = level2Label,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (selectedLevel == 2) Color.White else colors.inkSecondary
                    )
                }
            }
        }
        Text(
            text = unlockHint,
            style = MaterialTheme.typography.bodySmall,
            color = colors.inkSecondary
        )
    }
}
