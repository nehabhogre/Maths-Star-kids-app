package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.domain.BadgeDefinition
import com.example.domain.MathQuestion
import com.example.domain.QuestionVisualKind
import com.example.ui.theme.CorrectGreen
import com.example.ui.theme.MathStarTheme
import com.example.ui.theme.StarPurple
import com.example.ui.theme.StarYellow
import com.example.ui.theme.WrongOrange
import kotlinx.coroutines.delay

/**
 * Dreamy pastel lavender sky in Light Mode & magical cosmic starry night sky in Dark Mode.
 */
@Composable
fun PastelSkyContainer(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val colors = MathStarTheme.colors
    Box(
        modifier = modifier
            .fillMaxSize()
            .drawBehind {
                drawRect(
                    brush = Brush.verticalGradient(
                        colorStops = arrayOf(
                            0.0f to colors.skyTop,
                            0.26f to colors.skyMid,
                            0.58f to colors.skyBottom,
                            1.0f to colors.skyEnd
                        )
                    )
                )
                // Soft pastel / twilight clouds near top header
                val cloudColor = colors.cloudColor
                drawCircle(color = cloudColor, radius = size.width * 0.22f, center = Offset(size.width * 0.12f, size.height * 0.04f))
                drawCircle(color = cloudColor, radius = size.width * 0.16f, center = Offset(size.width * 0.28f, size.height * 0.05f))
                drawCircle(color = cloudColor, radius = size.width * 0.24f, center = Offset(size.width * 0.88f, size.height * 0.05f))
                drawCircle(color = cloudColor, radius = size.width * 0.15f, center = Offset(size.width * 0.72f, size.height * 0.04f))

                // Twinkling stars (brighter & richer in Starry Night Dark Mode)
                val starAlpha = if (colors.isDark) 0.82f else 0.55f
                val starDot = StarYellow.copy(alpha = starAlpha)
                drawCircle(color = starDot, radius = 6f, center = Offset(size.width * 0.18f, size.height * 0.10f))
                drawCircle(color = starDot, radius = 4.5f, center = Offset(size.width * 0.82f, size.height * 0.12f))
                drawCircle(color = Color.White.copy(alpha = if (colors.isDark) 0.7f else 0.8f), radius = 5f, center = Offset(size.width * 0.52f, size.height * 0.06f))
                if (colors.isDark) {
                    drawCircle(color = Color(0xFFB39DFF).copy(alpha = 0.6f), radius = 3.5f, center = Offset(size.width * 0.34f, size.height * 0.16f))
                    drawCircle(color = StarYellow.copy(alpha = 0.65f), radius = 3.5f, center = Offset(size.width * 0.68f, size.height * 0.18f))
                    drawCircle(color = Color.White.copy(alpha = 0.45f), radius = 2.5f, center = Offset(size.width * 0.10f, size.height * 0.26f))
                    drawCircle(color = Color.White.copy(alpha = 0.45f), radius = 2.5f, center = Offset(size.width * 0.90f, size.height * 0.28f))
                }
            }
    ) {
        content()
    }
}

@Composable
fun ModuleTopBar(
    title: String,
    soundEnabled: Boolean,
    onBack: () -> Unit,
    onToggleSound: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MathStarTheme.colors
    Row(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.statusBars)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            shape = CircleShape,
            color = colors.cardSurface,
            shadowElevation = 3.dp,
            border = BorderStroke(1.dp, colors.cardBorder)
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("top_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Go back",
                    tint = colors.inkPrimary
                )
            }
        }
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            color = colors.inkPrimary,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 12.dp)
        )
        Surface(
            shape = CircleShape,
            color = colors.cardSurface,
            shadowElevation = 3.dp,
            border = BorderStroke(1.dp, colors.cardBorder)
        ) {
            IconButton(
                onClick = onToggleSound,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("sound_toggle_button")
            ) {
                Icon(
                    imageVector = if (soundEnabled) Icons.AutoMirrored.Rounded.VolumeUp else Icons.AutoMirrored.Rounded.VolumeOff,
                    contentDescription = if (soundEnabled) "Mute voice feedback" else "Enable voice feedback",
                    tint = if (soundEnabled) colors.purpleAccent else colors.inkSecondary
                )
            }
        }
    }
}

@Composable
fun PastelCard(
    modifier: Modifier = Modifier,
    containerColor: Color = MathStarTheme.colors.cardSurface,
    borderColor: Color = MathStarTheme.colors.cardBorder,
    contentPadding: PaddingValues = PaddingValues(18.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        elevation = CardDefaults.cardElevation(defaultElevation = if (MathStarTheme.colors.isDark) 6.dp else 4.dp),
        border = BorderStroke(1.5.dp, borderColor)
    ) {
        Column(modifier = Modifier.padding(contentPadding), content = content)
    }
}

@Composable
fun SpeakerPillButton(
    onClick: () -> Unit,
    label: String = "Listen",
    modifier: Modifier = Modifier
) {
    val colors = MathStarTheme.colors
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = colors.purpleSoft,
        border = BorderStroke(1.5.dp, colors.purpleAccent.copy(alpha = 0.4f)),
        modifier = modifier
            .height(48.dp)
            .testTag("speaker_button")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                contentDescription = "Read aloud",
                tint = colors.purpleAccent,
                modifier = Modifier.size(22.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = colors.purpleAccent
            )
        }
    }
}

@Composable
fun MascotFeedbackBanner(
    isCorrect: Boolean,
    message: String,
    explanation: String,
    onNext: (() -> Unit)? = null,
    nextLabel: String = "Next",
    modifier: Modifier = Modifier
) {
    val bgColor = if (isCorrect) CorrectGreen else WrongOrange
    AnimatedVisibility(
        visible = true,
        enter = fadeIn() + scaleIn(initialScale = 0.92f)
    ) {
        Row(
            modifier = modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_mascot_star_pup_1795878437478),
                contentDescription = "Cheering math star puppy mascot",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .border(2.5.dp, bgColor, CircleShape)
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = bgColor,
                    shadowElevation = 3.dp
                ) {
                    Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                        Text(
                            text = message,
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White
                        )
                        if (isCorrect && explanation.isNotBlank()) {
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = explanation,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.94f)
                            )
                        }
                    }
                }
                if (onNext != null && isCorrect) {
                    Button(
                        onClick = onNext,
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(containerColor = StarPurple, contentColor = Color.White),
                        modifier = Modifier
                            .align(Alignment.End)
                            .height(48.dp)
                            .testTag("next_question_button")
                    ) {
                        Text(nextLabel, style = MaterialTheme.typography.labelLarge)
                        Spacer(Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

/**
 * Full interactive question view used across Numbers Practice, Counting, Addition,
 * Subtraction, Multiplication, Fractions, and Daily Maths Quiz.
 */
@Composable
fun InteractiveQuestionStage(
    question: MathQuestion,
    selectedOption: String?,
    isAnsweredCorrectly: Boolean?,
    feedbackMessage: String?,
    onSelectOption: (String) -> Unit,
    onSpeak: (String) -> Unit,
    onNext: () -> Unit,
    nextLabel: String = "Next",
    modifier: Modifier = Modifier
) {
    val colors = MathStarTheme.colors
    var animateTakeAway by remember(question.id) { mutableStateOf(false) }
    LaunchedEffect(question.id) {
        if (question.visualKind == QuestionVisualKind.SUBTRACTION_PICTURES) {
            animateTakeAway = false
            delay(450)
            animateTakeAway = true
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .widthIn(max = 600.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        PastelCard(modifier = Modifier.fillMaxWidth()) {
            // Question Header + Speaker
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = question.promptText,
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.inkPrimary,
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(10.dp))
                Surface(
                    onClick = { onSpeak(question.spokenPrompt) },
                    shape = CircleShape,
                    color = colors.purpleSoft,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("question_speaker_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                            contentDescription = "Listen to question",
                            tint = colors.purpleAccent
                        )
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            // Visual Demonstration Area
            when (question.visualKind) {
                QuestionVisualKind.BIG_DIGIT -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(22.dp))
                            .background(colors.yellowSoft)
                            .padding(vertical = 22.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = question.primaryNumber.toString(),
                            style = MaterialTheme.typography.displayLarge.copy(fontSize = 68.sp),
                            color = colors.purpleAccent
                        )
                    }
                }

                QuestionVisualKind.BIG_SPELLING -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(22.dp))
                            .background(colors.purpleSoft)
                            .padding(vertical = 24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = question.displayText,
                            style = MaterialTheme.typography.displayMedium,
                            color = colors.purpleAccent
                        )
                    }
                }

                QuestionVisualKind.COUNTING_OBJECTS -> {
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
                            objectSize = if (question.primaryNumber > 8) 42.dp else 52.dp
                        )
                    }
                }

                QuestionVisualKind.MISSING_SEQUENCE -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        question.sequence.forEach { num ->
                            val isBlank = num == null
                            val showSolved = isBlank && isAnsweredCorrectly == true
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = when {
                                    showSolved -> colors.correctBg
                                    isBlank -> colors.yellowSoft
                                    else -> colors.purpleSoft
                                },
                                border = BorderStroke(
                                    2.dp,
                                    when {
                                        showSolved -> CorrectGreen
                                        isBlank -> StarYellow
                                        else -> colors.cardBorder
                                    }
                                ),
                                modifier = Modifier.size(56.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = when {
                                            showSolved -> question.correctAnswer
                                            isBlank -> "?"
                                            else -> num.toString()
                                        },
                                        style = MaterialTheme.typography.headlineMedium,
                                        color = if (showSolved) colors.correctText else colors.inkPrimary
                                    )
                                }
                            }
                        }
                    }
                }

                QuestionVisualKind.ADDITION_PICTURES -> {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        EquationPill(question.displayText)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(colors.pinkSoft)
                                    .border(1.5.dp, colors.cardBorder, RoundedCornerShape(18.dp))
                                    .padding(12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CountingObjectsGrid(
                                    count = question.primaryNumber,
                                    objectType = question.objectType,
                                    objectSize = 36.dp
                                )
                            }
                            Text(
                                text = "+",
                                style = MaterialTheme.typography.displayMedium,
                                color = colors.purpleAccent
                            )
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(colors.blueSoft)
                                    .border(1.5.dp, colors.cardBorder, RoundedCornerShape(18.dp))
                                    .padding(12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CountingObjectsGrid(
                                    count = question.secondaryNumber,
                                    objectType = question.objectType,
                                    objectSize = 36.dp
                                )
                            }
                        }
                    }
                }

                QuestionVisualKind.SUBTRACTION_PICTURES -> {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        EquationPill(question.displayText)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                                .background(colors.orangeSoft)
                                .border(1.5.dp, colors.cardBorder, RoundedCornerShape(18.dp))
                                .padding(14.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CountingObjectsGrid(
                                count = question.primaryNumber,
                                objectType = question.objectType,
                                crossedOutCount = if (animateTakeAway) question.secondaryNumber else 0,
                                objectSize = 44.dp
                            )
                        }
                        Surface(
                            onClick = { animateTakeAway = !animateTakeAway },
                            shape = RoundedCornerShape(50),
                            color = colors.purpleSoft,
                            modifier = Modifier.height(40.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Replay,
                                    contentDescription = "Replay take away animation",
                                    tint = colors.purpleAccent,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = if (animateTakeAway) "Show All Again" else "Take Away ${question.secondaryNumber}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = colors.purpleAccent
                                )
                            }
                        }
                    }
                }

                QuestionVisualKind.MULTIPLICATION_GROUPS -> {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        EquationPill(question.displayText)
                        val repeatedText = List(question.primaryNumber) { question.secondaryNumber.toString() }.joinToString(" + ")
                        Text(
                            text = "${question.primaryNumber} equal groups of ${question.secondaryNumber} ($repeatedText)",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.inkSecondary,
                            textAlign = TextAlign.Center
                        )
                        Column(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            for (g in 1..question.primaryNumber) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(colors.royalSoft)
                                        .border(1.5.dp, colors.cardBorder, RoundedCornerShape(16.dp))
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text(
                                        text = "Group $g",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = colors.purpleAccent
                                    )
                                    CountingObjectsGrid(
                                        count = question.secondaryNumber,
                                        objectType = question.objectType,
                                        objectSize = 32.dp,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                }

                QuestionVisualKind.FRACTION_DIAGRAM -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        InteractiveFractionDiagram(
                            totalParts = question.fractionTotalParts,
                            shadedIndices = (0 until question.fractionShadedParts).toSet(),
                            shapeType = question.fractionShape,
                            interactive = false,
                            modifier = Modifier.size(176.dp)
                        )
                    }
                }

                QuestionVisualKind.NONE -> {
                    if (question.displayText.isNotBlank()) {
                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            EquationPill(question.displayText, large = true)
                        }
                    }
                }
            }

            Spacer(Modifier.height(18.dp))

            // 2x2 Big Tactile Answer Buttons
            val rows = question.options.chunked(2)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                rows.forEach { rowOptions ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        rowOptions.forEach { option ->
                            val isSelected = selectedOption == option
                            val isCorrectChoice = option == question.correctAnswer
                            val showGreen = isSelected && isAnsweredCorrectly == true
                            val showWrong = isSelected && isAnsweredCorrectly == false

                            val btnBg = when {
                                showGreen -> colors.correctBg
                                showWrong -> colors.wrongBg
                                else -> colors.optionDefaultBg
                            }
                            val btnBorder = when {
                                showGreen -> CorrectGreen
                                showWrong -> WrongOrange
                                else -> colors.cardBorder
                            }
                            val scale by animateFloatAsState(
                                targetValue = if (isSelected) 1.03f else 1f,
                                animationSpec = spring(stiffness = Spring.StiffnessMedium),
                                label = "opt_scale"
                            )

                            Surface(
                                onClick = { onSelectOption(option) },
                                shape = RoundedCornerShape(20.dp),
                                color = btnBg,
                                border = BorderStroke(2.dp, btnBorder),
                                shadowElevation = if (isSelected) 4.dp else 1.dp,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(60.dp)
                                    .scale(scale)
                                    .testTag("option_$option")
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Text(
                                        text = option,
                                        style = MaterialTheme.typography.headlineSmall,
                                        color = when {
                                            showGreen -> colors.correctText
                                            showWrong -> colors.wrongText
                                            else -> colors.inkPrimary
                                        },
                                        maxLines = 1
                                    )
                                    if (showGreen && isCorrectChoice) {
                                        Spacer(Modifier.width(6.dp))
                                        Icon(
                                            imageVector = Icons.Rounded.CheckCircle,
                                            contentDescription = "Correct",
                                            tint = CorrectGreen,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        if (feedbackMessage != null && isAnsweredCorrectly != null) {
            MascotFeedbackBanner(
                isCorrect = isAnsweredCorrectly,
                message = feedbackMessage,
                explanation = question.explanation,
                onNext = onNext,
                nextLabel = nextLabel
            )
        }
    }
}

@Composable
fun EquationPill(text: String, large: Boolean = false) {
    val colors = MathStarTheme.colors
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = colors.purpleSoft,
        border = BorderStroke(1.5.dp, colors.purpleAccent.copy(alpha = 0.3f))
    ) {
        Text(
            text = text,
            style = if (large) MaterialTheme.typography.displayMedium else MaterialTheme.typography.headlineLarge,
            color = colors.inkPrimary,
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 10.dp)
        )
    }
}

@Composable
fun BadgeUnlockedCelebrationDialog(
    badge: BadgeDefinition,
    onDismiss: () -> Unit
) {
    val colors = MathStarTheme.colors
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.cardSurface,
        shape = RoundedCornerShape(28.dp),
        icon = {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(colors.yellowSoft)
                    .border(3.dp, StarYellow, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.EmojiEvents,
                    contentDescription = null,
                    tint = Color(0xFFF59E0B),
                    modifier = Modifier.size(42.dp)
                )
            }
        },
        title = {
            Text(
                text = "New Badge Unlocked!",
                style = MaterialTheme.typography.headlineSmall,
                color = colors.purpleAccent,
                textAlign = TextAlign.Center
            )
        },
        text = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = badge.title,
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.inkPrimary,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = badge.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.inkSecondary,
                    textAlign = TextAlign.Center
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.padding(top = 6.dp)
                ) {
                    repeat(3) {
                        Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = null,
                            tint = StarYellow,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(containerColor = StarPurple, contentColor = Color.White),
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Text("Awesome!", style = MaterialTheme.typography.labelLarge)
            }
        }
    )
}
