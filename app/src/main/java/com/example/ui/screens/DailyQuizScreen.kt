package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.QuizResultEntity
import com.example.domain.MathCurriculum
import com.example.domain.MathModule
import com.example.domain.MathQuestion
import com.example.domain.QuestionGenerator
import com.example.ui.components.InteractiveQuestionStage
import com.example.ui.components.ModuleTopBar
import com.example.ui.components.PastelCard
import com.example.ui.components.PastelSkyContainer
import com.example.ui.theme.CorrectGreen
import com.example.ui.theme.MathStarTheme
import com.example.ui.theme.StarPurple
import com.example.ui.theme.StarYellow
import com.example.ui.theme.WrongOrange

private enum class QuizPhase { INTRO, PLAYING, RESULT }

@Composable
fun DailyQuizScreen(
    studentName: String,
    questionGenerator: QuestionGenerator,
    soundEnabled: Boolean,
    onBack: () -> Unit,
    onGoHome: () -> Unit,
    onToggleSound: () -> Unit,
    onSpeak: (String) -> Unit,
    onRecordQuestionAnswer: (MathModule, Boolean) -> Unit,
    onQuizCompleted: (total: Int, correct: Int, onSaved: (QuizResultEntity) -> Unit) -> Unit
) {
    BackHandler { onBack() }

    var phase by remember { mutableStateOf(QuizPhase.INTRO) }
    var questions by remember { mutableStateOf<List<MathQuestion>>(emptyList()) }
    var currentIndex by remember { mutableIntStateOf(0) }
    var correctCount by remember { mutableIntStateOf(0) }
    var selectedOption by remember { mutableStateOf<String?>(null) }
    var isCurrentCorrect by remember { mutableStateOf<Boolean?>(null) }
    var feedbackMessage by remember { mutableStateOf<String?>(null) }
    var finalResult by remember { mutableStateOf<QuizResultEntity?>(null) }

    fun startFreshQuiz() {
        questions = questionGenerator.generateDailyQuiz()
        currentIndex = 0
        correctCount = 0
        selectedOption = null
        isCurrentCorrect = null
        feedbackMessage = null
        finalResult = null
        phase = QuizPhase.PLAYING
        onSpeak("Let's start your Daily Maths Quiz, $studentName!")
    }

    PastelSkyContainer {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            ModuleTopBar(
                title = when (phase) {
                    QuizPhase.INTRO -> "Daily Maths Quiz"
                    QuizPhase.PLAYING -> "Question ${currentIndex + 1} / ${questions.size}"
                    QuizPhase.RESULT -> "Quiz Result"
                },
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
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                when (phase) {
                    QuizPhase.INTRO -> DailyQuizIntroCard(onStart = { startFreshQuiz() })

                    QuizPhase.PLAYING -> {
                        val colors = MathStarTheme.colors
                        val question = questions[currentIndex]
                        LinearProgressIndicator(
                            progress = { (currentIndex + 1).toFloat() / questions.size.coerceAtLeast(1) },
                            color = colors.purpleAccent,
                            trackColor = colors.purpleSoft,
                            strokeCap = StrokeCap.Round,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp)
                                .clip(RoundedCornerShape(50))
                        )
                        Spacer(Modifier.height(12.dp))

                        InteractiveQuestionStage(
                            question = question,
                            selectedOption = selectedOption,
                            isAnsweredCorrectly = isCurrentCorrect,
                            feedbackMessage = feedbackMessage,
                            onSelectOption = { chosen ->
                                if (selectedOption != null) return@InteractiveQuestionStage
                                selectedOption = chosen
                                val right = chosen == question.correctAnswer
                                isCurrentCorrect = right
                                if (right) {
                                    correctCount++
                                    feedbackMessage = MathCurriculum.correctFeedbackPhrases.random()
                                } else {
                                    feedbackMessage = "Good try! The answer is ${question.correctAnswer}."
                                }
                                onSpeak(feedbackMessage!!)
                                onRecordQuestionAnswer(question.module, right)
                            },
                            onSpeak = onSpeak,
                            onNext = {
                                if (currentIndex + 1 < questions.size) {
                                    currentIndex++
                                    selectedOption = null
                                    isCurrentCorrect = null
                                    feedbackMessage = null
                                } else {
                                    onQuizCompleted(questions.size, correctCount) { saved ->
                                        finalResult = saved
                                        phase = QuizPhase.RESULT
                                        onSpeak("Congratulations, Math Star! You scored ${saved.percentageScore} percent and earned ${saved.starsEarned} stars!")
                                    }
                                }
                            },
                            nextLabel = if (currentIndex + 1 < questions.size) "Next Question" else "See My Score"
                        )

                        // Allow advancing even after a wrong answer in quiz mode
                        if (isCurrentCorrect == false) {
                            Spacer(Modifier.height(12.dp))
                            Button(
                                onClick = {
                                    if (currentIndex + 1 < questions.size) {
                                        currentIndex++
                                        selectedOption = null
                                        isCurrentCorrect = null
                                        feedbackMessage = null
                                    } else {
                                        onQuizCompleted(questions.size, correctCount) { saved ->
                                            finalResult = saved
                                            phase = QuizPhase.RESULT
                                            onSpeak("Congratulations, Math Star! You scored ${saved.percentageScore} percent!")
                                        }
                                    }
                                },
                                shape = RoundedCornerShape(50),
                                colors = ButtonDefaults.buttonColors(containerColor = StarPurple),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .testTag("quiz_continue_button")
                            ) {
                                Text(
                                    text = if (currentIndex + 1 < questions.size) "Next Question" else "See My Score",
                                    style = MaterialTheme.typography.labelLarge
                                )
                                Spacer(Modifier.width(8.dp))
                                Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null)
                            }
                        }
                    }

                    QuizPhase.RESULT -> {
                        val res = finalResult ?: QuizResultEntity(
                            moduleId = "DAILY_QUIZ",
                            totalQuestions = questions.size,
                            correctAnswers = correctCount,
                            incorrectAnswers = (questions.size - correctCount).coerceAtLeast(0),
                            percentageScore = if (questions.isEmpty()) 0 else (correctCount * 100) / questions.size,
                            starsEarned = correctCount * 3
                        )
                        DailyQuizResultCard(
                            result = res,
                            onPlayAgain = { startFreshQuiz() },
                            onHome = onGoHome
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DailyQuizIntroCard(
    onStart: () -> Unit
) {
    val colors = MathStarTheme.colors
    val topics = listOf(
        "Numbers & Spelling",
        "Picture Counting",
        "Addition",
        "Subtraction (No Borrowing)",
        "Multiplication Groups",
        "Fractions (1/2 & 1/4)"
    )

    PastelCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(92.dp)
                    .clip(CircleShape)
                    .background(colors.yellowSoft),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.EmojiEvents,
                    contentDescription = "Daily Quiz Trophy",
                    tint = Color(0xFFF59E0B),
                    modifier = Modifier.size(56.dp)
                )
            }

            Surface(
                shape = RoundedCornerShape(50),
                color = StarPurple
            ) {
                Text(
                    text = "10 Fun Questions",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp)
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                topics.forEach { topic ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = CorrectGreen,
                            modifier = Modifier.size(22.dp)
                        )
                        Text(
                            text = topic,
                            style = MaterialTheme.typography.bodyLarge,
                            color = colors.inkPrimary
                        )
                    }
                }
            }

            Spacer(Modifier.height(6.dp))

            Button(
                onClick = onStart,
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(containerColor = StarPurple, contentColor = Color.White),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(58.dp)
                    .testTag("start_daily_quiz_button")
            ) {
                Text("Start Quiz", style = MaterialTheme.typography.headlineSmall)
                Spacer(Modifier.width(8.dp))
                Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null)
            }
        }
    }
}

@Composable
private fun DailyQuizResultCard(
    result: QuizResultEntity,
    onPlayAgain: () -> Unit,
    onHome: () -> Unit
) {
    val colors = MathStarTheme.colors
    PastelCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(96.dp)
                    .clip(CircleShape)
                    .background(colors.yellowSoft),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.EmojiEvents,
                    contentDescription = "Winner Trophy",
                    tint = Color(0xFFF59E0B),
                    modifier = Modifier.size(60.dp)
                )
            }

            Text(
                text = "Congratulations, Math Star!",
                style = MaterialTheme.typography.headlineMedium,
                color = colors.inkPrimary,
                textAlign = TextAlign.Center
            )

            Surface(
                shape = RoundedCornerShape(20.dp),
                color = colors.cardSubtleSurface,
                border = BorderStroke(1.dp, colors.cardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ResultRow("Total Questions", result.totalQuestions.toString(), colors.inkPrimary)
                    HorizontalDivider(color = colors.cardBorder)
                    ResultRow("Correct Answers", result.correctAnswers.toString(), CorrectGreen)
                    HorizontalDivider(color = colors.cardBorder)
                    ResultRow("Incorrect Answers", result.incorrectAnswers.toString(), WrongOrange)
                    HorizontalDivider(color = colors.cardBorder)
                    ResultRow("Your Score", "${result.percentageScore}%", colors.purpleAccent)
                }
            }

            Surface(
                shape = RoundedCornerShape(20.dp),
                color = colors.yellowSoft,
                border = BorderStroke(1.5.dp, StarYellow),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(Icons.Rounded.Star, contentDescription = null, tint = Color(0xFFF59E0B), modifier = Modifier.size(32.dp))
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text("Stars Earned", style = MaterialTheme.typography.labelMedium, color = colors.inkSecondary)
                        Text("+ ${result.starsEarned} Stars", style = MaterialTheme.typography.headlineSmall, color = colors.inkPrimary)
                    }
                }
            }

            Button(
                onClick = onPlayAgain,
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(containerColor = StarPurple, contentColor = Color.White),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("play_again_quiz_button")
            ) {
                Icon(Icons.Rounded.Replay, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Play Again", style = MaterialTheme.typography.titleMedium)
            }

            OutlinedButton(
                onClick = onHome,
                shape = RoundedCornerShape(50),
                border = BorderStroke(1.5.dp, colors.cardBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("quiz_result_home_button")
            ) {
                Icon(Icons.Rounded.Home, contentDescription = null, tint = colors.inkPrimary)
                Spacer(Modifier.width(8.dp))
                Text("Home", style = MaterialTheme.typography.titleMedium, color = colors.inkPrimary)
            }
        }
    }
}

@Composable
private fun ResultRow(label: String, value: String, valueColor: Color) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyLarge, color = MathStarTheme.colors.inkSecondary)
        Text(text = value, style = MaterialTheme.typography.titleLarge, color = valueColor)
    }
}
