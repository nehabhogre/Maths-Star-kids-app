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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.unit.sp
import com.example.domain.MathCurriculum
import com.example.domain.MathModule
import com.example.domain.QuestionGenerator
import com.example.ui.components.CountingObjectsGrid
import com.example.ui.components.InteractiveQuestionStage
import com.example.ui.components.MascotFeedbackBanner
import com.example.ui.components.ModuleTopBar
import com.example.ui.components.PastelCard
import com.example.ui.components.PastelSkyContainer
import com.example.ui.theme.CorrectGreen
import com.example.ui.theme.MathStarTheme
import com.example.ui.theme.StarPurple
import com.example.ui.theme.WrongOrange

private enum class NumbersActivityTab(val label: String) {
    LEARN("Learn 1–20"),
    SPELLING("Match Spelling"),
    COUNTING("Count Pictures"),
    RECOGNITION("Find Number"),
    MISSING("Missing Number"),
    MATCH_GAME("Match Pairs")
}

@Composable
fun NumbersModuleScreen(
    questionGenerator: QuestionGenerator,
    soundEnabled: Boolean,
    onBack: () -> Unit,
    onToggleSound: () -> Unit,
    onSpeak: (String) -> Unit,
    onNumberLearned: (Int) -> Unit,
    onRecordAnswer: (MathModule, Boolean) -> Unit
) {
    BackHandler { onBack() }

    val colors = MathStarTheme.colors
    var activeTab by remember { mutableStateOf(NumbersActivityTab.LEARN) }

    PastelSkyContainer {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            ModuleTopBar(
                title = "Numbers 1–20",
                soundEnabled = soundEnabled,
                onBack = onBack,
                onToggleSound = onToggleSound
            )

            // Activity Switcher Chips covering ALL 6 Activities A..F
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 640.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(NumbersActivityTab.entries) { tab ->
                    FilterChip(
                        selected = activeTab == tab,
                        onClick = { activeTab = tab },
                        label = { Text(tab.label, style = MaterialTheme.typography.labelMedium) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = StarPurple,
                            selectedLabelColor = Color.White,
                            containerColor = colors.cardSurface,
                            labelColor = colors.inkPrimary
                        ),
                        border = BorderStroke(1.dp, colors.cardBorder),
                        modifier = Modifier
                            .height(44.dp)
                            .testTag("numbers_tab_${tab.name.lowercase()}")
                    )
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .widthIn(max = 620.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                when (activeTab) {
                    NumbersActivityTab.LEARN -> LearnNumbers1To20Content(
                        onSpeak = onSpeak,
                        onNumberLearned = onNumberLearned
                    )
                    NumbersActivityTab.SPELLING -> NumbersPracticeQuestionContent(
                        modeKey = "spelling",
                        createQuestion = { questionGenerator.createSpellingMatchQuestion() },
                        module = MathModule.NUMBERS,
                        onSpeak = onSpeak,
                        onRecordAnswer = onRecordAnswer
                    )
                    NumbersActivityTab.COUNTING -> NumbersPracticeQuestionContent(
                        modeKey = "counting",
                        createQuestion = { questionGenerator.createCountingQuestion() },
                        module = MathModule.COUNTING,
                        onSpeak = onSpeak,
                        onRecordAnswer = onRecordAnswer
                    )
                    NumbersActivityTab.RECOGNITION -> NumbersPracticeQuestionContent(
                        modeKey = "recognition",
                        createQuestion = { questionGenerator.createNumberRecognitionQuestion() },
                        module = MathModule.NUMBERS,
                        onSpeak = onSpeak,
                        onRecordAnswer = onRecordAnswer
                    )
                    NumbersActivityTab.MISSING -> NumbersPracticeQuestionContent(
                        modeKey = "missing",
                        createQuestion = { questionGenerator.createMissingNumberQuestion() },
                        module = MathModule.NUMBERS,
                        onSpeak = onSpeak,
                        onRecordAnswer = onRecordAnswer
                    )
                    NumbersActivityTab.MATCH_GAME -> NumberMatchingPairsGame(
                        onSpeak = onSpeak,
                        onMatchCompleted = { onRecordAnswer(MathModule.NUMBERS, true) }
                    )
                }
            }
        }
    }
}

@Composable
private fun LearnNumbers1To20Content(
    onSpeak: (String) -> Unit,
    onNumberLearned: (Int) -> Unit
) {
    val colors = MathStarTheme.colors
    var currentIndex by remember { mutableIntStateOf(0) }
    val item = MathCurriculum.numbers1To20[currentIndex]

    LaunchedEffect(item.number) {
        onNumberLearned(item.number)
    }

    PastelCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Large numerical digit
            Text(
                text = item.number.toString(),
                style = MaterialTheme.typography.displayLarge.copy(fontSize = 84.sp),
                color = colors.purpleAccent,
                modifier = Modifier.testTag("learn_number_digit")
            )

            // Spelling + Audio Speaker Button
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = item.spelling,
                    style = MaterialTheme.typography.headlineLarge,
                    color = colors.inkPrimary,
                    modifier = Modifier.testTag("learn_number_spelling")
                )
                Surface(
                    onClick = { onSpeak("${item.number}. ${item.spelling}. ${item.number} ${if (item.number == 1) item.objectType.singular else item.objectType.plural}.") },
                    shape = CircleShape,
                    color = colors.purpleSoft,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("number_pronounce_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                            contentDescription = "Pronounce number ${item.number}",
                            tint = colors.purpleAccent
                        )
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            // Visual Counting Objects Box
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(colors.yellowSoft.copy(alpha = if (colors.isDark) 0.75f else 0.65f))
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                CountingObjectsGrid(
                    count = item.number,
                    objectType = item.objectType,
                    objectSize = when {
                        item.number <= 6 -> 52.dp
                        item.number <= 12 -> 42.dp
                        else -> 34.dp
                    }
                )
            }

            Spacer(Modifier.height(16.dp))

            Text(
                text = "${item.number} is written as ${item.spelling}.",
                style = MaterialTheme.typography.titleMedium,
                color = colors.inkSecondary,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(18.dp))

            // Previous / Next Navigation Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = if (currentIndex > 0) StarPurple else colors.cardBorder,
                    modifier = Modifier.size(54.dp)
                ) {
                    IconButton(
                        enabled = currentIndex > 0,
                        onClick = {
                            currentIndex = (currentIndex - 1).coerceAtLeast(0)
                            val prev = MathCurriculum.numbers1To20[currentIndex]
                            onSpeak("${prev.number}. ${prev.spelling}")
                        },
                        modifier = Modifier.testTag("prev_number_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Previous number",
                            tint = Color.White
                        )
                    }
                }

                Text(
                    text = "${item.number} / 20",
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.inkPrimary
                )

                Surface(
                    shape = CircleShape,
                    color = if (currentIndex < 19) StarPurple else colors.cardBorder,
                    modifier = Modifier.size(54.dp)
                ) {
                    IconButton(
                        enabled = currentIndex < 19,
                        onClick = {
                            currentIndex = (currentIndex + 1).coerceAtMost(19)
                            val next = MathCurriculum.numbers1To20[currentIndex]
                            onSpeak("${next.number}. ${next.spelling}")
                        },
                        modifier = Modifier.testTag("next_number_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = "Next number",
                            tint = Color.White
                        )
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            LinearProgressIndicator(
                progress = { item.number / 20f },
                color = colors.purpleAccent,
                trackColor = colors.purpleSoft,
                strokeCap = StrokeCap.Round,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(RoundedCornerShape(50))
            )
        }
    }
}

@Composable
private fun NumbersPracticeQuestionContent(
    modeKey: String,
    createQuestion: () -> com.example.domain.MathQuestion,
    module: MathModule,
    onSpeak: (String) -> Unit,
    onRecordAnswer: (MathModule, Boolean) -> Unit
) {
    var question by remember(modeKey) { mutableStateOf(createQuestion()) }
    var selectedOption by remember(question.id) { mutableStateOf<String?>(null) }
    var isCorrect by remember(question.id) { mutableStateOf<Boolean?>(null) }
    var feedback by remember(question.id) { mutableStateOf<String?>(null) }
    var hasRecordedCurrent by remember(question.id) { mutableStateOf(false) }

    InteractiveQuestionStage(
        question = question,
        selectedOption = selectedOption,
        isAnsweredCorrectly = isCorrect,
        feedbackMessage = feedback,
        onSelectOption = { chosen ->
            if (isCorrect == true) return@InteractiveQuestionStage
            selectedOption = chosen
            val right = chosen == question.correctAnswer
            isCorrect = right
            if (right) {
                feedback = MathCurriculum.correctFeedbackPhrases.random()
                onSpeak(feedback!!)
                if (!hasRecordedCurrent) {
                    hasRecordedCurrent = true
                    onRecordAnswer(module, true)
                }
            } else {
                feedback = MathCurriculum.incorrectFeedbackPhrases.random()
                onSpeak(feedback!!)
                if (!hasRecordedCurrent) {
                    hasRecordedCurrent = true
                    onRecordAnswer(module, false)
                }
            }
        },
        onSpeak = onSpeak,
        onNext = { question = createQuestion() }
    )
}

/**
 * Interactive 2-Column Number Matching Game (Digits on left, Spellings on right).
 */
@Composable
fun NumberMatchingPairsGame(
    onSpeak: (String) -> Unit,
    onMatchCompleted: () -> Unit
) {
    val colors = MathStarTheme.colors
    var roundSeed by remember { mutableIntStateOf(0) }
    val pairs = remember(roundSeed) {
        MathCurriculum.numbers1To20.shuffled().take(4).sortedBy { it.number }
    }
    val shuffledSpellings = remember(roundSeed) {
        pairs.map { it.spelling }.shuffled()
    }
    var selectedDigit by remember(roundSeed) { mutableStateOf<Int?>(null) }
    var matchedDigits by remember(roundSeed) { mutableStateOf(setOf<Int>()) }
    var wrongFlash by remember(roundSeed) { mutableStateOf<String?>(null) }

    val allMatched = matchedDigits.size == pairs.size

    PastelCard(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "Match Each Number to Its Spelling!",
            style = MaterialTheme.typography.titleLarge,
            color = colors.inkPrimary
        )
        Text(
            text = "Tap a number on the left, then tap its matching word on the right.",
            style = MaterialTheme.typography.bodySmall,
            color = colors.inkSecondary
        )
        Spacer(Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                pairs.forEach { item ->
                    val matched = item.number in matchedDigits
                    val selected = selectedDigit == item.number
                    Surface(
                        onClick = {
                            if (!matched) {
                                selectedDigit = item.number
                                wrongFlash = null
                                onSpeak(item.number.toString())
                            }
                        },
                        shape = RoundedCornerShape(18.dp),
                        color = when {
                            matched -> colors.correctBg
                            selected -> StarPurple
                            else -> colors.purpleSoft
                        },
                        border = BorderStroke(
                            2.dp,
                            when {
                                matched -> CorrectGreen
                                selected -> StarPurple
                                else -> colors.cardBorder
                            }
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .testTag("match_digit_${item.number}")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = item.number.toString(),
                                style = MaterialTheme.typography.headlineSmall,
                                color = if (selected && !matched) Color.White else if (matched) colors.correctText else colors.inkPrimary
                            )
                        }
                    }
                }
            }

            Column(
                modifier = Modifier.weight(1.3f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                shuffledSpellings.forEach { word ->
                    val matchingItem = pairs.first { it.spelling == word }
                    val matched = matchingItem.number in matchedDigits
                    val isWrong = wrongFlash == word
                    Surface(
                        onClick = {
                            if (matched || selectedDigit == null) return@Surface
                            if (selectedDigit == matchingItem.number) {
                                matchedDigits = matchedDigits + matchingItem.number
                                selectedDigit = null
                                wrongFlash = null
                                onSpeak("Yes! ${matchingItem.number} is ${matchingItem.spelling}!")
                                onMatchCompleted()
                            } else {
                                wrongFlash = word
                                onSpeak("Oops! Try again!")
                            }
                        },
                        shape = RoundedCornerShape(18.dp),
                        color = when {
                            matched -> colors.correctBg
                            isWrong -> colors.wrongBg
                            else -> colors.optionDefaultBg
                        },
                        border = BorderStroke(
                            2.dp,
                            when {
                                matched -> CorrectGreen
                                isWrong -> WrongOrange
                                else -> colors.cardBorder
                            }
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .testTag("match_word_$word")
                    ) {
                        Row(
                            modifier = Modifier.fillMaxSize().padding(horizontal = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = word,
                                style = MaterialTheme.typography.titleMedium,
                                color = if (matched) colors.correctText else colors.inkPrimary
                            )
                            if (matched) {
                                Spacer(Modifier.width(6.dp))
                                Icon(Icons.Rounded.CheckCircle, contentDescription = "Matched", tint = CorrectGreen, modifier = Modifier.size(20.dp))
                            }
                        }
                    }
                }
            }
        }

        if (allMatched) {
            Spacer(Modifier.height(14.dp))
            MascotFeedbackBanner(
                isCorrect = true,
                message = "Amazing! You Matched All Pairs!",
                explanation = "You earned shiny stars for matching numbers and spellings!",
                onNext = { roundSeed++ },
                nextLabel = "Play New Round"
            )
        } else if (wrongFlash != null) {
            Spacer(Modifier.height(10.dp))
            Text(
                text = "Oops! Try Again! Pick the matching spelling.",
                style = MaterialTheme.typography.bodyMedium,
                color = WrongOrange
            )
        }
    }
}

@Composable
fun CountingModuleScreen(
    questionGenerator: QuestionGenerator,
    soundEnabled: Boolean,
    onBack: () -> Unit,
    onToggleSound: () -> Unit,
    onSpeak: (String) -> Unit,
    onRecordAnswer: (MathModule, Boolean) -> Unit
) {
    BackHandler { onBack() }

    val colors = MathStarTheme.colors
    var question by remember { mutableStateOf(questionGenerator.createCountingQuestion()) }
    var tappedIndices by remember(question.id) { mutableStateOf(setOf<Int>()) }
    var selectedOption by remember(question.id) { mutableStateOf<String?>(null) }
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
                title = "Picture Counting",
                soundEnabled = soundEnabled,
                onBack = onBack,
                onToggleSound = onToggleSound
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .widthIn(max = 600.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                PastelCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = question.promptText,
                                style = MaterialTheme.typography.titleLarge,
                                color = colors.inkPrimary
                            )
                            Text(
                                text = "Tap each ${question.objectType.singular} to count aloud! (${tappedIndices.size} counted)",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.inkSecondary
                            )
                        }
                        Surface(
                            onClick = { onSpeak(question.spokenPrompt) },
                            shape = CircleShape,
                            color = colors.purpleSoft,
                            modifier = Modifier.size(48.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = "Listen", tint = colors.purpleAccent)
                            }
                        }
                    }

                    Spacer(Modifier.height(14.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(22.dp))
                            .background(colors.cardSubtleSurface)
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CountingObjectsGrid(
                            count = question.primaryNumber,
                            objectType = question.objectType,
                            objectSize = 54.dp,
                            highlightedIndices = tappedIndices,
                            onObjectClick = { idx ->
                                val nextSet = if (idx in tappedIndices) tappedIndices else tappedIndices + idx
                                tappedIndices = nextSet
                                onSpeak(nextSet.size.toString())
                            }
                        )
                    }

                    Spacer(Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        question.options.forEach { opt ->
                            val isSel = selectedOption == opt
                            val showGreen = isSel && isCorrect == true
                            val showWrong = isSel && isCorrect == false
                            Surface(
                                onClick = {
                                    if (isCorrect == true) return@Surface
                                    selectedOption = opt
                                    val right = opt == question.correctAnswer
                                    isCorrect = right
                                    feedback = if (right) MathCurriculum.correctFeedbackPhrases.random()
                                    else MathCurriculum.incorrectFeedbackPhrases.random()
                                    onSpeak(feedback!!)
                                    if (!recorded) {
                                        recorded = true
                                        onRecordAnswer(MathModule.COUNTING, right)
                                    }
                                },
                                shape = RoundedCornerShape(18.dp),
                                color = when {
                                    showGreen -> colors.correctBg
                                    showWrong -> colors.wrongBg
                                    else -> colors.optionDefaultBg
                                },
                                border = BorderStroke(
                                    2.dp,
                                    when {
                                        showGreen -> CorrectGreen
                                        showWrong -> WrongOrange
                                        else -> colors.cardBorder
                                    }
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(60.dp)
                                    .testTag("counting_option_$opt")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = opt,
                                        style = MaterialTheme.typography.headlineMedium,
                                        color = when {
                                            showGreen -> colors.correctText
                                            showWrong -> colors.wrongText
                                            else -> colors.inkPrimary
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                if (feedback != null && isCorrect != null) {
                    MascotFeedbackBanner(
                        isCorrect = isCorrect!!,
                        message = feedback!!,
                        explanation = question.explanation,
                        onNext = { question = questionGenerator.createCountingQuestion() }
                    )
                }

                Button(
                    onClick = { question = questionGenerator.createCountingQuestion() },
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(containerColor = colors.purpleSoft, contentColor = colors.purpleAccent),
                    modifier = Modifier.height(48.dp)
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("New Pictures", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}
