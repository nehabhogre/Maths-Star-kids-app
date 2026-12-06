package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddCircle
import androidx.compose.material.icons.rounded.CompareArrows
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.HelpOutline
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.RemoveCircle
import androidx.compose.material.icons.rounded.Sort
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.domain.MathCurriculum
import com.example.domain.MathModule
import com.example.domain.MathQuestion
import com.example.domain.QuestionGenerator
import com.example.ui.components.InteractiveQuestionStage
import com.example.ui.components.MascotFeedbackBanner
import com.example.ui.components.ModuleTopBar
import com.example.ui.components.PastelCard
import com.example.ui.components.PastelSkyContainer
import com.example.ui.theme.CoralPink
import com.example.ui.theme.CorrectGreen
import com.example.ui.theme.MathStarTheme
import com.example.ui.theme.MintGreen
import com.example.ui.theme.PlumMagenta
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.StarPurple
import com.example.ui.theme.SunsetOrange
import com.example.ui.theme.TealAccent
import com.example.ui.theme.WrongOrange

private enum class MiniGameType(
    val title: String,
    val instruction: String,
    val icon: ImageVector,
    val accent: Color,
    val module: MathModule
) {
    NUMBER_MATCHING(
        "Number Matching Game",
        "Match digits to their spellings!",
        Icons.Rounded.CompareArrows,
        SkyBlue,
        MathModule.NUMBERS
    ),
    COUNT_OBJECTS(
        "Count the Objects",
        "Count cute fruits, stars & toys!",
        Icons.Rounded.TouchApp,
        CoralPink,
        MathModule.COUNTING
    ),
    FIND_MISSING(
        "Find the Missing Number",
        "Fill the gap in the number train!",
        Icons.Rounded.HelpOutline,
        StarPurple,
        MathModule.NUMBERS
    ),
    ADDITION_PUZZLE(
        "Addition Puzzle",
        "Combine pictures & solve the puzzle!",
        Icons.Rounded.AddCircle,
        Color(0xFFEC407A),
        MathModule.ADDITION
    ),
    SUBTRACTION_CHALLENGE(
        "Subtraction Challenge",
        "Watch objects disappear & find what's left!",
        Icons.Rounded.RemoveCircle,
        SunsetOrange,
        MathModule.SUBTRACTION
    ),
    MULTIPLICATION_GROUPS(
        "Multiplication Groups",
        "Count equal groups like a math hero!",
        Icons.Rounded.GridView,
        RoyalBlue,
        MathModule.MULTIPLICATION
    ),
    FRACTION_COLOURING(
        "Fraction Colouring",
        "Tap equal slices to colour 1/2 & 1/4!",
        Icons.Rounded.Palette,
        MintGreen,
        MathModule.FRACTIONS
    ),
    NUMBER_SEQUENCE(
        "Number Sequence Game",
        "Tap the numbers in order from smallest to biggest!",
        Icons.Rounded.Sort,
        PlumMagenta,
        MathModule.NUMBERS
    )
}

@Composable
fun FunGamesScreen(
    questionGenerator: QuestionGenerator,
    soundEnabled: Boolean,
    onBack: () -> Unit,
    onToggleSound: () -> Unit,
    onSpeak: (String) -> Unit,
    onRecordAnswer: (MathModule, Boolean) -> Unit
) {
    var activeGame by remember { mutableStateOf<MiniGameType?>(null) }

    BackHandler {
        if (activeGame != null) activeGame = null else onBack()
    }

    PastelSkyContainer {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            ModuleTopBar(
                title = activeGame?.title ?: "Fun Maths Games",
                soundEnabled = soundEnabled,
                onBack = { if (activeGame != null) activeGame = null else onBack() },
                onToggleSound = onToggleSound
            )

            val colors = MathStarTheme.colors
            val selected = activeGame
            if (selected == null) {
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .widthIn(max = 640.dp),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Text(
                            text = "Pick a Fun Game to Play!",
                            style = MaterialTheme.typography.titleLarge,
                            color = colors.inkPrimary
                        )
                        Text(
                            text = "Every game awards real stars and unlocks badges.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.inkSecondary
                        )
                    }
                    val rows = MiniGameType.entries.chunked(2)
                    items(rows.size) { rowIdx ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            rows[rowIdx].forEach { game ->
                                Card(
                                    onClick = {
                                        activeGame = game
                                        onSpeak(game.title)
                                    },
                                    shape = RoundedCornerShape(24.dp),
                                    colors = CardDefaults.cardColors(containerColor = colors.cardSurface),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                                    border = BorderStroke(1.5.dp, game.accent.copy(alpha = if (colors.isDark) 0.48f else 0.32f)),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(148.dp)
                                        .testTag("game_card_${game.name.lowercase()}")
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(14.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(48.dp)
                                                .clip(RoundedCornerShape(16.dp))
                                                .background(game.accent),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(game.icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(28.dp))
                                        }
                                        Spacer(Modifier.height(10.dp))
                                        Text(
                                            text = game.title,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = colors.inkPrimary,
                                            textAlign = TextAlign.Center,
                                            maxLines = 2
                                        )
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            text = game.instruction,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = colors.inkSecondary,
                                            textAlign = TextAlign.Center,
                                            maxLines = 2
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .widthIn(max = 620.dp)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    when (selected) {
                        MiniGameType.NUMBER_MATCHING -> NumberMatchingPairsGame(
                            onSpeak = onSpeak,
                            onMatchCompleted = { onRecordAnswer(MathModule.NUMBERS, true) }
                        )
                        MiniGameType.FRACTION_COLOURING -> FractionColouringChallengeContent(
                            onSpeak = onSpeak,
                            onSolved = { onRecordAnswer(MathModule.FRACTIONS, true) }
                        )
                        MiniGameType.NUMBER_SEQUENCE -> NumberSequenceMiniGame(
                            onSpeak = onSpeak,
                            onRoundWon = { onRecordAnswer(MathModule.NUMBERS, true) }
                        )
                        else -> GenericQuizMiniGame(
                            game = selected,
                            questionGenerator = questionGenerator,
                            onSpeak = onSpeak,
                            onRecordAnswer = onRecordAnswer
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun GenericQuizMiniGame(
    game: MiniGameType,
    questionGenerator: QuestionGenerator,
    onSpeak: (String) -> Unit,
    onRecordAnswer: (MathModule, Boolean) -> Unit
) {
    fun buildQuestion(): MathQuestion = when (game) {
        MiniGameType.COUNT_OBJECTS -> questionGenerator.createCountingQuestion()
        MiniGameType.FIND_MISSING -> questionGenerator.createMissingNumberQuestion()
        MiniGameType.ADDITION_PUZZLE -> questionGenerator.generateAdditionQuestion(level = 1, pictureMode = true)
        MiniGameType.SUBTRACTION_CHALLENGE -> questionGenerator.generateSubtractionQuestion(level = 1, pictureMode = true)
        MiniGameType.MULTIPLICATION_GROUPS -> questionGenerator.generateMultiplicationQuestion(level = 1, pictureMode = true)
        else -> questionGenerator.createCountingQuestion()
    }

    var streak by remember(game) { mutableIntStateOf(0) }
    var question by remember(game) { mutableStateOf(buildQuestion()) }
    var selected by remember(question.id) { mutableStateOf<String?>(null) }
    var isCorrect by remember(question.id) { mutableStateOf<Boolean?>(null) }
    var feedback by remember(question.id) { mutableStateOf<String?>(null) }
    var recorded by remember(question.id) { mutableStateOf(false) }

    val colors = MathStarTheme.colors
    Surface(
        shape = RoundedCornerShape(50),
        color = colors.purpleSoft,
        modifier = Modifier.padding(bottom = 12.dp)
    ) {
        Text(
            text = "Game Streak: $streak in a row!",
            style = MaterialTheme.typography.labelLarge,
            color = colors.purpleAccent,
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp)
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
            if (right) {
                streak++
                feedback = MathCurriculum.correctFeedbackPhrases.random()
            } else {
                streak = 0
                feedback = MathCurriculum.incorrectFeedbackPhrases.random()
            }
            onSpeak(feedback!!)
            if (!recorded) {
                recorded = true
                onRecordAnswer(game.module, right)
            }
        },
        onSpeak = onSpeak,
        onNext = { question = buildQuestion() }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun NumberSequenceMiniGame(
    onSpeak: (String) -> Unit,
    onRoundWon: () -> Unit
) {
    val colors = MathStarTheme.colors
    var round by remember { mutableIntStateOf(0) }
    val startNum = remember(round) { listOf(1, 5, 10, 15)[round % 4] }
    val targetOrder = remember(round) { (startNum until startNum + 6).toList() }
    val shuffledTiles = remember(round) { targetOrder.shuffled() }
    var nextExpectedIndex by remember(round) { mutableIntStateOf(0) }
    var wrongTapNumber by remember(round) { mutableStateOf<Int?>(null) }

    val completed = nextExpectedIndex >= targetOrder.size

    PastelCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "Tap the Numbers in Order!",
                style = MaterialTheme.typography.titleLarge,
                color = colors.inkPrimary
            )
            Text(
                text = "Start from $startNum and tap up to ${startNum + 5}.",
                style = MaterialTheme.typography.bodyMedium,
                color = colors.inkSecondary
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally)
            ) {
                targetOrder.forEachIndexed { idx, num ->
                    val filled = idx < nextExpectedIndex
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (filled) colors.correctBg else colors.optionDefaultBg,
                        border = BorderStroke(2.dp, if (filled) CorrectGreen else colors.cardBorder),
                        modifier = Modifier.size(48.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = if (filled) num.toString() else "?",
                                style = MaterialTheme.typography.titleLarge,
                                color = if (filled) colors.correctText else colors.inkSecondary
                            )
                        }
                    }
                }
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                shuffledTiles.forEach { num ->
                    val alreadyTapped = targetOrder.indexOf(num) < nextExpectedIndex
                    val isWrong = wrongTapNumber == num
                    Surface(
                        onClick = {
                            if (alreadyTapped || completed) return@Surface
                            if (num == targetOrder[nextExpectedIndex]) {
                                wrongTapNumber = null
                                nextExpectedIndex++
                                onSpeak(num.toString())
                                if (nextExpectedIndex == targetOrder.size) {
                                    onSpeak("Awesome! You put all the numbers in order!")
                                    onRoundWon()
                                }
                            } else {
                                wrongTapNumber = num
                                onSpeak("Oops! Find ${targetOrder[nextExpectedIndex]} next!")
                            }
                        },
                        shape = RoundedCornerShape(20.dp),
                        color = when {
                            alreadyTapped -> colors.lockedCardBg
                            isWrong -> colors.wrongBg
                            else -> TealAccent
                        },
                        border = BorderStroke(
                            2.dp,
                            when {
                                alreadyTapped -> colors.cardBorder
                                isWrong -> WrongOrange
                                else -> TealAccent
                            }
                        ),
                        modifier = Modifier
                            .size(72.dp)
                            .testTag("seq_tile_$num")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = num.toString(),
                                style = MaterialTheme.typography.headlineMedium,
                                color = when {
                                    alreadyTapped -> colors.inkSecondary.copy(alpha = 0.45f)
                                    isWrong -> colors.wrongText
                                    else -> Color.White
                                }
                            )
                        }
                    }
                }
            }

            if (wrongTapNumber != null && !completed) {
                Text(
                    text = "Oops! Try finding ${targetOrder[nextExpectedIndex]} next!",
                    style = MaterialTheme.typography.bodyMedium,
                    color = WrongOrange
                )
            }

            if (completed) {
                MascotFeedbackBanner(
                    isCorrect = true,
                    message = "Hooray! Perfect Number Order!",
                    explanation = "${targetOrder.joinToString(", ")}!",
                    onNext = { round++ },
                    nextLabel = "Next Sequence"
                )
            }
        }
    }
}
