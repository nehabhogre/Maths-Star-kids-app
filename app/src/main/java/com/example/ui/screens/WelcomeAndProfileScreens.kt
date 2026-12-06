package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Cake
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.domain.AvatarOption
import com.example.ui.components.ModuleTopBar
import com.example.ui.components.PastelCard
import com.example.ui.components.PastelSkyContainer
import com.example.ui.components.StudentAvatarBadge
import com.example.ui.theme.CoralPink
import com.example.ui.theme.DeepInk
import com.example.ui.theme.MathStarTheme
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.StarPurple
import com.example.ui.theme.StarYellow
import com.example.ui.theme.SunsetOrange

@Composable
fun WelcomeScreen(
    isDarkTheme: Boolean,
    onToggleDarkMode: () -> Unit,
    onGetStarted: () -> Unit
) {
    val colors = MathStarTheme.colors
    val floatAnim = rememberInfiniteTransition(label = "welcome_float")
    val starOffset by floatAnim.animateFloat(
        initialValue = -6f,
        targetValue = 6f,
        animationSpec = infiniteRepeatable(tween(1800), RepeatMode.Reverse),
        label = "star_bob"
    )

    PastelSkyContainer {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier.widthIn(max = 520.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Quick Dark/Light mode toggle in top-right of Welcome screen
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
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
                                .testTag("welcome_dark_mode_toggle")
                        ) {
                            Icon(
                                imageVector = if (isDarkTheme) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                                contentDescription = if (isDarkTheme) "Switch to Light Mode" else "Switch to Dark Mode",
                                tint = if (isDarkTheme) StarYellow else colors.purpleAccent
                            )
                        }
                    }
                }

                Spacer(Modifier.height(4.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Star,
                        contentDescription = null,
                        tint = StarYellow,
                        modifier = Modifier
                            .size(34.dp)
                            .offset(y = starOffset.dp)
                    )
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.displayMedium.copy(fontSize = 38.sp),
                        color = colors.purpleAccent,
                        textAlign = TextAlign.Center
                    )
                    Icon(
                        imageVector = Icons.Rounded.Star,
                        contentDescription = null,
                        tint = StarYellow,
                        modifier = Modifier
                            .size(34.dp)
                            .offset(y = (-starOffset).dp)
                    )
                }

                Spacer(Modifier.height(6.dp))

                Surface(
                    shape = RoundedCornerShape(50),
                    color = colors.cardSurface.copy(alpha = 0.92f),
                    border = BorderStroke(1.5.dp, colors.cardBorder)
                ) {
                    Text(
                        text = stringResource(R.string.app_tagline),
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.inkPrimary,
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 6.dp)
                    )
                }

                Spacer(Modifier.height(18.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    MathSymbolChip("+", SkyBlue)
                    MathSymbolChip("−", SunsetOrange)
                    MathSymbolChip("×", CoralPink)
                    MathSymbolChip("½", StarYellow, textColor = DeepInk)
                }

                Spacer(Modifier.height(22.dp))

                Surface(
                    shape = RoundedCornerShape(32.dp),
                    shadowElevation = 8.dp,
                    border = BorderStroke(3.dp, colors.cardBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(250.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_welcome_kids_1795878438535),
                        contentDescription = "Two happy kindergarten kids ready to learn math",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                Spacer(Modifier.height(20.dp))

                Text(
                    text = "Count apples, solve fun puzzles, colour fractions & collect shiny stars!",
                    style = MaterialTheme.typography.bodyLarge,
                    color = colors.inkSecondary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )
            }

            Spacer(Modifier.height(24.dp))

            Button(
                onClick = onGetStarted,
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(containerColor = StarPurple, contentColor = Color.White),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 6.dp),
                modifier = Modifier
                    .widthIn(max = 420.dp)
                    .fillMaxWidth()
                    .height(60.dp)
                    .testTag("get_started_button")
            ) {
                Text(
                    text = stringResource(R.string.get_started),
                    style = MaterialTheme.typography.headlineSmall,
                    color = Color.White
                )
                Spacer(Modifier.width(10.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = null,
                    tint = Color.White
                )
            }
        }
    }
}

@Composable
private fun MathSymbolChip(
    symbol: String,
    color: Color,
    textColor: Color = Color.White
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = color,
        shadowElevation = 4.dp,
        modifier = Modifier.size(50.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = symbol,
                style = MaterialTheme.typography.headlineMedium,
                color = textColor
            )
        }
    }
}

@Composable
fun ProfileSetupScreen(
    initialName: String,
    initialAge: Int,
    initialAvatarId: String,
    isEditing: Boolean,
    soundEnabled: Boolean,
    onToggleSound: () -> Unit,
    onBack: () -> Unit,
    onSave: (String, Int, String) -> Unit
) {
    BackHandler(enabled = isEditing) { onBack() }

    val colors = MathStarTheme.colors
    var name by remember(initialName) {
        mutableStateOf(if (initialName == "Little Star" && !isEditing) "" else initialName)
    }
    var age by remember(initialAge) { mutableIntStateOf(initialAge.coerceIn(4, 7)) }
    var selectedAvatar by remember(initialAvatarId) { mutableStateOf(AvatarOption.fromId(initialAvatarId)) }

    PastelSkyContainer {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (isEditing) {
                ModuleTopBar(
                    title = stringResource(R.string.edit_your_profile),
                    soundEnabled = soundEnabled,
                    onBack = onBack,
                    onToggleSound = onToggleSound
                )
            } else {
                Spacer(Modifier.windowInsetsPadding(WindowInsets.statusBars).height(18.dp))
                Text(
                    text = stringResource(R.string.create_your_profile),
                    style = MaterialTheme.typography.headlineLarge,
                    color = colors.inkPrimary
                )
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .widthIn(max = 540.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Box(
                        modifier = Modifier
                            .size(126.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(
                                    listOf(colors.purpleSoft, Color.Transparent)
                                )
                            )
                    )
                    StudentAvatarBadge(
                        avatarOption = selectedAvatar,
                        size = 112.dp,
                        selected = true
                    )
                }

                PastelCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = stringResource(R.string.student_name_label),
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.inkPrimary
                    )
                    Spacer(Modifier.height(6.dp))
                    OutlinedTextField(
                        value = name,
                        onValueChange = { if (it.length <= 24) name = it },
                        placeholder = { Text(stringResource(R.string.student_name_placeholder)) },
                        leadingIcon = {
                            Icon(Icons.Rounded.Person, contentDescription = null, tint = colors.purpleAccent)
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(18.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = colors.purpleAccent,
                            unfocusedBorderColor = colors.cardBorder,
                            focusedContainerColor = colors.cardSubtleSurface,
                            unfocusedContainerColor = colors.cardSubtleSurface,
                            focusedTextColor = colors.inkPrimary,
                            unfocusedTextColor = colors.inkPrimary
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("student_name_input")
                    )

                    Spacer(Modifier.height(16.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Rounded.Cake, contentDescription = null, tint = CoralPink, modifier = Modifier.size(20.dp))
                        Text(
                            text = "${stringResource(R.string.age_label)}: $age Years",
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.inkPrimary
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(4, 5, 6, 7).forEach { candidateAge ->
                            FilterChip(
                                selected = age == candidateAge,
                                onClick = { age = candidateAge },
                                label = {
                                    Text(
                                        text = "$candidateAge Yrs",
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = StarPurple,
                                    selectedLabelColor = Color.White,
                                    containerColor = colors.purpleSoft,
                                    labelColor = colors.inkPrimary
                                ),
                                border = null,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("age_chip_$candidateAge")
                            )
                        }
                    }

                    Spacer(Modifier.height(18.dp))

                    Text(
                        text = stringResource(R.string.choose_avatar_label),
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.inkPrimary
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        AvatarOption.entries.forEach { option ->
                            val isSelected = selectedAvatar == option
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(18.dp))
                                    .clickable { selectedAvatar = option }
                                    .padding(6.dp)
                                    .testTag("avatar_option_${option.id}")
                            ) {
                                Box(contentAlignment = Alignment.TopEnd) {
                                    StudentAvatarBadge(
                                        avatarOption = option,
                                        size = 62.dp,
                                        selected = isSelected
                                    )
                                    if (isSelected) {
                                        Icon(
                                            imageVector = Icons.Rounded.CheckCircle,
                                            contentDescription = "Selected",
                                            tint = colors.purpleAccent,
                                            modifier = Modifier
                                                .size(22.dp)
                                                .background(colors.cardSurface, CircleShape)
                                        )
                                    }
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = option.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isSelected) colors.purpleAccent else colors.inkSecondary
                                )
                            }
                        }
                    }
                }

                Button(
                    onClick = { onSave(name.trim().ifEmpty { "Little Star" }, age, selectedAvatar.id) },
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(containerColor = StarPurple, contentColor = Color.White),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 5.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(58.dp)
                        .testTag("profile_continue_button")
                ) {
                    Text(
                        text = if (isEditing) "Save Profile" else stringResource(R.string.continue_label),
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color.White
                    )
                }
            }
        }
    }
}
