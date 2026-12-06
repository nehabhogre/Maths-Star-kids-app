package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.FractionShapeType
import com.example.domain.MathCurriculum
import com.example.domain.MathModule
import com.example.domain.QuestionGenerator
import com.example.ui.components.InteractiveFractionDiagram
import com.example.ui.components.InteractiveQuestionStage
import com.example.ui.components.MascotFeedbackBanner
import com.example.ui.components.ModuleTopBar
import com.example.ui.components.PastelCard
import com.example.ui.components.PastelSkyContainer
import com.example.ui.theme.MathStarTheme
import com.example.ui.theme.StarPurple

private enum class FractionTab(val label: String) {
    LEARN("Learn 1/2 & 1/4"),
    COLOUR("Tap to Colour"),
    QUIZ("Fraction Quiz")
}

private data class FractionLessonDemo(
    val title: String,
    val numerator: Int,
    val denominator: Int,
    val shape: FractionShapeType,
    val explanation: String
)

private val fractionDemos = listOf(
    FractionLessonDemo("One Half (1/2)", 1, 2, FractionShapeType.CIRCLE, "The circle is divided into 2 equal parts. 1 part is coloured."),
    FractionLessonDemo("One Quarter (1/4)", 1, 4, FractionShapeType.CIRCLE, "The circle is divided into 4 equal parts. 1 part is coloured."),
    FractionLessonDemo("Half a Pizza (1/2)", 1, 2, FractionShapeType.PIZZA, "The pizza has 2 equal slices. 1 slice makes one half!"),
    FractionLessonDemo("Quarter of a Cake (1/4)", 1, 4, FractionShapeType.CAKE, "The birthday cake is cut into 4 equal pieces. 1 piece is one quarter!"),
    FractionLessonDemo("Half an Orange (1/2)", 1, 2, FractionShapeType.FRUIT, "An orange cut into 2 equal halves shows 1/2.")
)

private data class ColourFractionChallenge(
    val prompt: String,
    val targetShaded: Int,
    val totalParts: Int,
    val shape: FractionShapeType
)

private val colourChallenges = listOf(
    ColourFractionChallenge("Tap the circle to colour 1/2 (One Half)!", 1, 2, FractionShapeType.CIRCLE),
    ColourFractionChallenge("Tap the circle to colour 1/4 (One Quarter)!", 1, 4, FractionShapeType.CIRCLE),
    ColourFractionChallenge("Tap the pizza to colour 1/2 of the pizza!", 1, 2, FractionShapeType.PIZZA),
    ColourFractionChallenge("Tap the cake to colour 1/4 of the cake!", 1, 4, FractionShapeType.CAKE),
    ColourFractionChallenge("Tap the pizza to colour 3/4 of the pizza!", 3, 4, FractionShapeType.PIZZA),
    ColourFractionChallenge("Tap the orange to colour the whole 2/2!", 2, 2, FractionShapeType.FRUIT)
)

@Composable
fun FractionsModuleScreen(
    questionGenerator: QuestionGenerator,
    soundEnabled: Boolean,
    onBack: () -> Unit,
    onToggleSound: () -> Unit,
    onSpeak: (String) -> Unit,
    onRecordAnswer: (MathModule, Boolean) -> Unit
) {
    BackHandler { onBack() }

    val colors = MathStarTheme.colors
    var activeTab by remember { mutableStateOf(FractionTab.LEARN) }

    PastelSkyContainer {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            ModuleTopBar(
                title = "Fractions",
                soundEnabled = soundEnabled,
                onBack = onBack,
                onToggleSound = onToggleSound
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 620.dp)
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FractionTab.entries.forEach { tab ->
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
                            .weight(1f)
                            .height(44.dp)
                            .testTag("fraction_tab_${tab.name.lowercase()}")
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
                    FractionTab.LEARN -> LearnFractionsDemoContent(onSpeak = onSpeak)
                    FractionTab.COLOUR -> FractionColouringChallengeContent(
                        onSpeak = onSpeak,
                        onSolved = { onRecordAnswer(MathModule.FRACTIONS, true) }
                    )
                    FractionTab.QUIZ -> FractionQuizContent(
                        questionGenerator = questionGenerator,
                        onSpeak = onSpeak,
                        onRecordAnswer = onRecordAnswer
                    )
                }
            }
        }
    }
}

@Composable
private fun LearnFractionsDemoContent(
    onSpeak: (String) -> Unit
) {
    val colors = MathStarTheme.colors
    var index by remember { mutableIntStateOf(0) }
    val demo = fractionDemos[index]

    PastelCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                InteractiveFractionDiagram(
                    totalParts = demo.denominator,
                    shadedIndices = (0 until demo.numerator).toSet(),
                    shapeType = demo.shape,
                    interactive = false,
                    modifier = Modifier.size(176.dp)
                )
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = demo.numerator.toString(),
                        style = MaterialTheme.typography.displayMedium.copy(fontSize = 46.sp),
                        color = colors.purpleAccent
                    )
                    HorizontalDivider(
                        thickness = 4.dp,
                        color = colors.inkPrimary,
                        modifier = Modifier.width(42.dp)
                    )
                    Text(
                        text = demo.denominator.toString(),
                        style = MaterialTheme.typography.displayMedium.copy(fontSize = 46.sp),
                        color = colors.inkPrimary
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = demo.title,
                    style = MaterialTheme.typography.headlineSmall,
                    color = colors.inkPrimary
                )
                Surface(
                    onClick = { onSpeak("${demo.title}. ${demo.explanation}") },
                    shape = CircleShape,
                    color = colors.purpleSoft,
                    modifier = Modifier.size(48.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = "Listen", tint = colors.purpleAccent)
                    }
                }
            }

            Text(
                text = demo.explanation,
                style = MaterialTheme.typography.bodyLarge,
                color = colors.inkSecondary,
                textAlign = TextAlign.Center
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                fractionDemos.forEachIndexed { idx, item ->
                    val isSelected = idx == index
                    Surface(
                        onClick = {
                            index = idx
                            onSpeak(item.title)
                        },
                        shape = RoundedCornerShape(16.dp),
                        color = if (isSelected) colors.purpleSoft else colors.cardSubtleSurface,
                        border = BorderStroke(
                            2.dp,
                            if (isSelected) colors.purpleAccent else colors.cardBorder
                        ),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            InteractiveFractionDiagram(
                                totalParts = item.denominator,
                                shadedIndices = (0 until item.numerator).toSet(),
                                shapeType = item.shape,
                                modifier = Modifier.size(38.dp)
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "${item.numerator}/${item.denominator}",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isSelected) colors.purpleAccent else colors.inkPrimary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FractionColouringChallengeContent(
    onSpeak: (String) -> Unit,
    onSolved: () -> Unit
) {
    val colors = MathStarTheme.colors
    var challengeIdx by remember { mutableIntStateOf(0) }
    val challenge = colourChallenges[challengeIdx % colourChallenges.size]
    var shadedSet by remember(challengeIdx) { mutableStateOf(setOf<Int>()) }
    var checkedResult by remember(challengeIdx) { mutableStateOf<Boolean?>(null) }
    var recorded by remember(challengeIdx) { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        PastelCard(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = challenge.prompt,
                        style = MaterialTheme.typography.titleLarge,
                        color = colors.inkPrimary,
                        modifier = Modifier.weight(1f)
                    )
                    Surface(
                        onClick = { onSpeak(challenge.prompt) },
                        shape = CircleShape,
                        color = colors.purpleSoft,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = "Listen", tint = colors.purpleAccent)
                        }
                    }
                }

                Text(
                    text = "Coloured: ${shadedSet.size} / ${challenge.totalParts}",
                    style = MaterialTheme.typography.headlineSmall,
                    color = colors.purpleAccent
                )

                InteractiveFractionDiagram(
                    totalParts = challenge.totalParts,
                    shadedIndices = shadedSet,
                    shapeType = challenge.shape,
                    interactive = true,
                    onTogglePart = { partIndex ->
                        checkedResult = null
                        shadedSet = if (partIndex in shadedSet) shadedSet - partIndex else shadedSet + partIndex
                        onSpeak("${shadedSet.size} out of ${challenge.totalParts}")
                    },
                    modifier = Modifier
                        .size(210.dp)
                        .testTag("interactive_fraction_canvas")
                )

                Button(
                    onClick = {
                        val right = shadedSet.size == challenge.targetShaded
                        checkedResult = right
                        if (right) {
                            onSpeak("Yes! You coloured ${challenge.targetShaded} out of ${challenge.totalParts}! Excellent!")
                            if (!recorded) {
                                recorded = true
                                onSolved()
                            }
                        } else {
                            onSpeak("Oops! Try again! Tap ${challenge.targetShaded} equal part${if (challenge.targetShaded > 1) "s" else ""}.")
                        }
                    },
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(containerColor = StarPurple, contentColor = Color.White),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("check_fraction_colour_button")
                ) {
                    Text("Check My Fraction", style = MaterialTheme.typography.labelLarge)
                }
            }
        }

        if (checkedResult != null) {
            MascotFeedbackBanner(
                isCorrect = checkedResult!!,
                message = if (checkedResult == true) "Yes! You Coloured ${challenge.targetShaded}/${challenge.totalParts}!" else "Oops! Try Again! Tap ${challenge.targetShaded} ${if (challenge.targetShaded == 1) "part" else "parts"}.",
                explanation = "${challenge.targetShaded} out of ${challenge.totalParts} equal parts is ${challenge.targetShaded}/${challenge.totalParts}!",
                onNext = { challengeIdx++ },
                nextLabel = "Next Shape"
            )
        }
    }
}

@Composable
private fun FractionQuizContent(
    questionGenerator: QuestionGenerator,
    onSpeak: (String) -> Unit,
    onRecordAnswer: (MathModule, Boolean) -> Unit
) {
    var question by remember { mutableStateOf(questionGenerator.generateFractionQuestion()) }
    var selected by remember(question.id) { mutableStateOf<String?>(null) }
    var isCorrect by remember(question.id) { mutableStateOf<Boolean?>(null) }
    var feedback by remember(question.id) { mutableStateOf<String?>(null) }
    var recorded by remember(question.id) { mutableStateOf(false) }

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
                onRecordAnswer(MathModule.FRACTIONS, right)
            }
        },
        onSpeak = onSpeak,
        onNext = { question = questionGenerator.generateFractionQuestion() }
    )
}
