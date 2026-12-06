package com.example.ui.screens

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Filter1
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.PieChart
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Tag
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.AvatarOption
import com.example.domain.MathModule
import com.example.ui.AppRoute
import com.example.ui.MathStarUiState
import com.example.ui.components.PastelCard
import com.example.ui.components.StudentAvatarBadge
import com.example.ui.theme.CoralPink
import com.example.ui.theme.MathStarTheme
import com.example.ui.theme.MintGreen
import com.example.ui.theme.PlumMagenta
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.StarYellow
import com.example.ui.theme.SunsetOrange
import com.example.ui.theme.TealAccent

private data class DashboardCardSpec(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val accent: Color,
    val bgTint: Color,
    val route: AppRoute,
    val testTag: String
)

@Composable
fun HomeDashboardScreen(
    state: MathStarUiState,
    isDarkTheme: Boolean,
    onNavigate: (AppRoute) -> Unit,
    onToggleSound: () -> Unit,
    onToggleDarkMode: () -> Unit,
    onSpeakGreeting: (String) -> Unit
) {
    val colors = MathStarTheme.colors
    val profile = state.profile
    val displayName = profile.name.ifBlank { "Little Star" }
    val greetingTitle = "Hi, $displayName!"
    val avatar = AvatarOption.fromId(profile.avatarId)

    val mascotBounce = rememberInfiniteTransition(label = "mascot_bounce")
    val bounceY by mascotBounce.animateFloat(
        initialValue = -3f,
        targetValue = 3f,
        animationSpec = infiniteRepeatable(tween(1400), RepeatMode.Reverse),
        label = "mascot_y"
    )

    val dashboardCards = listOf(
        DashboardCardSpec("Numbers 1–20", "Learn & Spell", Icons.Rounded.Filter1, SkyBlue, colors.blueSoft, AppRoute.Numbers, "card_numbers"),
        DashboardCardSpec("Counting", "Count Objects", Icons.Rounded.Tag, CoralPink, colors.pinkSoft, AppRoute.Counting, "card_counting"),
        DashboardCardSpec("Addition", "Add Together", Icons.Rounded.Add, Color(0xFFEC407A), colors.pinkSoft, AppRoute.Addition, "card_addition"),
        DashboardCardSpec("Subtraction", "Take Away", Icons.Rounded.Remove, SunsetOrange, colors.orangeSoft, AppRoute.Subtraction, "card_subtraction"),
        DashboardCardSpec("Multiplication", "Equal Groups", Icons.Rounded.Close, RoyalBlue, colors.royalSoft, AppRoute.Multiplication, "card_multiplication"),
        DashboardCardSpec("Fractions", "Halves & Quarters", Icons.Rounded.PieChart, MintGreen, colors.greenSoft, AppRoute.Fractions, "card_fractions"),
        DashboardCardSpec("Daily Maths Quiz", "10 Questions", Icons.Rounded.EmojiEvents, Color(0xFFF59E0B), colors.yellowSoft, AppRoute.DailyQuiz, "card_daily_quiz"),
        DashboardCardSpec("Fun Maths Games", "8 Mini Games", Icons.Rounded.SportsEsports, PlumMagenta, colors.plumSoft, AppRoute.FunGames, "card_fun_games"),
        DashboardCardSpec("My Rewards", "${state.earnedBadgeIds.size}/6 Badges", Icons.Rounded.CardGiftcard, CoralPink, colors.pinkSoft, AppRoute.Rewards, "card_rewards"),
        DashboardCardSpec("My Progress", "${state.overallProgressPercent}% Done", Icons.Rounded.BarChart, TealAccent, colors.tealSoft, AppRoute.Progress, "card_progress")
    )

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
                .windowInsetsPadding(WindowInsets.statusBars),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Greeting Header with Avatar, Mascot, Dark Mode Toggle & Audio Toggle
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StudentAvatarBadge(
                        avatarOption = avatar,
                        size = 52.dp,
                        selected = true,
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable { onNavigate(AppRoute.Profile(isEditing = true)) }
                            .testTag("home_avatar_button")
                    )
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { onSpeakGreeting("Hi $displayName! Ready for today's Maths Adventure?") }
                    ) {
                        Text(
                            text = greetingTitle,
                            style = MaterialTheme.typography.headlineSmall,
                            color = colors.inkPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Ready for today's Maths Adventure?",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.inkSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Image(
                        painter = painterResource(id = R.drawable.img_mascot_star_pup_1795878437478),
                        contentDescription = "Math Star mascot character",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(44.dp)
                            .offset(y = bounceY.dp)
                            .clip(CircleShape)
                            .clickable { onSpeakGreeting("Let's learn, play, count and shine!") }
                    )
                    Surface(
                        shape = CircleShape,
                        color = colors.cardSurface,
                        shadowElevation = 3.dp,
                        border = BorderStroke(1.dp, colors.cardBorder)
                    ) {
                        IconButton(
                            onClick = onToggleDarkMode,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("home_dark_mode_toggle")
                        ) {
                            Icon(
                                imageVector = if (isDarkTheme) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                                contentDescription = if (isDarkTheme) "Switch to Light Mode" else "Switch to Dark Mode",
                                tint = if (isDarkTheme) StarYellow else colors.purpleAccent
                            )
                        }
                    }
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
                                .testTag("home_sound_toggle")
                        ) {
                            Icon(
                                imageVector = if (profile.soundEnabled) Icons.AutoMirrored.Rounded.VolumeUp else Icons.AutoMirrored.Rounded.VolumeOff,
                                contentDescription = if (profile.soundEnabled) "Mute voice feedback" else "Unmute voice feedback",
                                tint = if (profile.soundEnabled) colors.purpleAccent else colors.inkSecondary
                            )
                        }
                    }
                }
            }

            // Stars & Streak Stat Pills
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    StatSummaryPill(
                        icon = Icons.Rounded.Star,
                        iconColor = StarYellow,
                        iconBg = colors.yellowSoft,
                        valueText = "${profile.totalStars}",
                        labelText = "Stars Earned",
                        modifier = Modifier
                            .weight(1f)
                            .clickable { onNavigate(AppRoute.Rewards) }
                            .testTag("stars_stat_card")
                    )
                    StatSummaryPill(
                        icon = Icons.Rounded.LocalFireDepartment,
                        iconColor = SunsetOrange,
                        iconBg = colors.orangeSoft,
                        valueText = "${profile.streakDays} ${if (profile.streakDays == 1) "Day" else "Days"}",
                        labelText = "Learning Streak",
                        modifier = Modifier
                            .weight(1f)
                            .clickable { onNavigate(AppRoute.Progress) }
                            .testTag("streak_stat_card")
                    )
                }
            }

            // Daily Goal + Overall Progress Card
            item {
                PastelCard(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(16.dp)
                ) {
                    val dailyDone = profile.dailyLessonsCompleted.coerceAtMost(profile.dailyGoalTarget)
                    val dailyFraction = (dailyDone.toFloat() / profile.dailyGoalTarget.coerceAtLeast(1)).coerceIn(0f, 1f)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Daily Goal",
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.inkPrimary
                        )
                        Text(
                            text = "$dailyDone / ${profile.dailyGoalTarget} Lessons",
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.purpleAccent
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { dailyFraction },
                        color = colors.purpleAccent,
                        trackColor = colors.purpleSoft,
                        strokeCap = StrokeCap.Round,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(50))
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Overall Learning Progress • Level ${state.currentLevel}",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.inkSecondary
                        )
                        Text(
                            text = "${state.overallProgressPercent}%",
                            style = MaterialTheme.typography.labelMedium,
                            color = MintGreen
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    LinearProgressIndicator(
                        progress = { state.overallProgressPercent / 100f },
                        color = MintGreen,
                        trackColor = colors.greenSoft,
                        strokeCap = StrokeCap.Round,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(50))
                    )
                }
            }

            item {
                Text(
                    text = "Pick an Adventure!",
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.inkPrimary,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }

            val rows = dashboardCards.chunked(2)
            items(rows.size) { rowIndex ->
                val pair = rows[rowIndex]
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    pair.forEach { card ->
                        DashboardModuleCard(
                            spec = card,
                            onClick = { onNavigate(card.route) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (pair.size == 1) {
                        Spacer(Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun StatSummaryPill(
    icon: ImageVector,
    iconColor: Color,
    iconBg: Color,
    valueText: String,
    labelText: String,
    modifier: Modifier = Modifier
) {
    val colors = MathStarTheme.colors
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(22.dp),
        color = colors.cardSurface,
        shadowElevation = 3.dp,
        border = BorderStroke(1.5.dp, colors.cardBorder)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(iconBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = iconColor, modifier = Modifier.size(26.dp))
            }
            Column {
                Text(
                    text = valueText,
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.inkPrimary
                )
                Text(
                    text = labelText,
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.inkSecondary
                )
            }
        }
    }
}

@Composable
private fun DashboardModuleCard(
    spec: DashboardCardSpec,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MathStarTheme.colors
    Card(
        onClick = onClick,
        modifier = modifier
            .height(132.dp)
            .testTag(spec.testTag),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = colors.cardSurface),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        border = BorderStroke(1.5.dp, spec.accent.copy(alpha = if (colors.isDark) 0.42f else 0.25f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(spec.bgTint.copy(alpha = if (colors.isDark) 0.65f else 0.7f), colors.cardSurface)
                    )
                )
                .padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(spec.accent),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = spec.icon,
                    contentDescription = spec.title,
                    tint = Color.White,
                    modifier = Modifier.size(28.dp)
                )
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = spec.title,
                style = MaterialTheme.typography.titleMedium,
                color = colors.inkPrimary,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = spec.subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = colors.inkSecondary,
                textAlign = TextAlign.Center,
                maxLines = 1
            )
        }
    }
}

@Composable
fun LearnHubScreen(
    state: MathStarUiState,
    onNavigate: (AppRoute) -> Unit
) {
    val colors = MathStarTheme.colors
    val modules = listOf(
        Triple(MathModule.NUMBERS, SkyBlue, AppRoute.Numbers),
        Triple(MathModule.COUNTING, CoralPink, AppRoute.Counting),
        Triple(MathModule.ADDITION, Color(0xFFEC407A), AppRoute.Addition),
        Triple(MathModule.SUBTRACTION, SunsetOrange, AppRoute.Subtraction),
        Triple(MathModule.MULTIPLICATION, RoyalBlue, AppRoute.Multiplication),
        Triple(MathModule.FRACTIONS, MintGreen, AppRoute.Fractions)
    )

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
                .windowInsetsPadding(WindowInsets.statusBars),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    text = "Maths Learning Path",
                    style = MaterialTheme.typography.headlineMedium,
                    color = colors.inkPrimary
                )
                Text(
                    text = "Step-by-step interactive lessons & quizzes",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.inkSecondary
                )
            }

            items(modules.size) { index ->
                val (module, accent, route) = modules[index]
                val progress = state.moduleProgress[module]
                val pct = state.modulePercent(module)
                val unlockedLvl = progress?.highestUnlockedLevel ?: 1

                Card(
                    onClick = { onNavigate(route) },
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = colors.cardSurface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                    border = BorderStroke(1.5.dp, accent.copy(alpha = if (colors.isDark) 0.45f else 0.3f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("learn_path_${module.id.lowercase()}")
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${index + 1}. ${module.title}",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = colors.inkPrimary
                                )
                                Text(
                                    text = module.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.inkSecondary
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = accent.copy(alpha = 0.18f)
                            ) {
                                Text(
                                    text = "Lvl $unlockedLvl",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = accent,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            LinearProgressIndicator(
                                progress = { pct / 100f },
                                color = accent,
                                trackColor = accent.copy(alpha = 0.2f),
                                strokeCap = StrokeCap.Round,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(10.dp)
                                    .clip(RoundedCornerShape(50))
                            )
                            Text(
                                text = "$pct%",
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.inkPrimary
                            )
                        }
                    }
                }
            }
        }
    }
}
