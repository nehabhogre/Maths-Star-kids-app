package com.example.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.domain.AvatarOption
import com.example.domain.FractionShapeType
import com.example.domain.VisualObjectType
import com.example.ui.theme.CardBorderLavender
import com.example.ui.theme.CoralPink
import com.example.ui.theme.DeepInk
import com.example.ui.theme.MathStarTheme
import com.example.ui.theme.MintGreen
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.StarPurple
import com.example.ui.theme.StarYellow
import com.example.ui.theme.SunsetOrange
import com.example.ui.theme.WrongOrange
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

/**
 * Custom cartoon vector illustrations for kindergarten math counting objects.
 */
@Composable
fun MathVisualObject(
    type: VisualObjectType,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    crossedOut: Boolean = false,
    highlighted: Boolean = false
) {
    val scale by animateFloatAsState(
        targetValue = when {
            crossedOut -> 0.86f
            highlighted -> 1.14f
            else -> 1f
        },
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "object_scale"
    )
    val alpha by animateFloatAsState(
        targetValue = if (crossedOut) 0.35f else 1f,
        label = "object_alpha"
    )

    Box(
        modifier = modifier
            .size(size)
            .scale(scale)
            .semantics { contentDescription = type.singular },
        contentAlignment = Alignment.Center
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .alpha(alpha)
        ) {
            when (type) {
                VisualObjectType.APPLE -> drawApple()
                VisualObjectType.BANANA -> drawBanana()
                VisualObjectType.STAR -> drawSmilingStar()
                VisualObjectType.FLOWER -> drawDaisyFlower()
                VisualObjectType.BALL -> drawBeachBall()
                VisualObjectType.TOY -> drawTeddyToy()
                VisualObjectType.ANIMAL -> drawCuteBunny()
            }
        }
        if (crossedOut) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val pad = this.size.minDimension * 0.16f
                drawLine(
                    color = WrongOrange,
                    start = Offset(pad, pad),
                    end = Offset(this.size.width - pad, this.size.height - pad),
                    strokeWidth = this.size.minDimension * 0.14f,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = WrongOrange,
                    start = Offset(this.size.width - pad, pad),
                    end = Offset(pad, this.size.height - pad),
                    strokeWidth = this.size.minDimension * 0.14f,
                    cap = StrokeCap.Round
                )
            }
        }
    }
}

private fun DrawScope.drawApple() {
    val w = size.width
    val h = size.height
    // Stem
    drawLine(
        color = Color(0xFF795548),
        start = Offset(w * 0.50f, h * 0.28f),
        end = Offset(w * 0.56f, h * 0.10f),
        strokeWidth = w * 0.08f,
        cap = StrokeCap.Round
    )
    // Leaf
    val leafPath = Path().apply {
        moveTo(w * 0.54f, h * 0.22f)
        quadraticTo(w * 0.74f, h * 0.08f, w * 0.80f, h * 0.24f)
        quadraticTo(w * 0.68f, h * 0.30f, w * 0.54f, h * 0.22f)
        close()
    }
    drawPath(leafPath, color = Color(0xFF4CAF50))

    // Glossy red apple body
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFFFF6B5B), Color(0xFFE53935), Color(0xFFB71C1C)),
            center = Offset(w * 0.36f, h * 0.45f),
            radius = w * 0.55f
        ),
        radius = w * 0.34f,
        center = Offset(w * 0.39f, h * 0.58f)
    )
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFFFF6B5B), Color(0xFFE53935), Color(0xFFB71C1C)),
            center = Offset(w * 0.62f, h * 0.48f),
            radius = w * 0.52f
        ),
        radius = w * 0.34f,
        center = Offset(w * 0.61f, h * 0.58f)
    )
    // Highlight shine
    drawOval(
        color = Color.White.copy(alpha = 0.42f),
        topLeft = Offset(w * 0.23f, h * 0.39f),
        size = Size(w * 0.14f, h * 0.22f)
    )
}

private fun DrawScope.drawBanana() {
    val w = size.width
    val h = size.height
    val body = Path().apply {
        moveTo(w * 0.18f, h * 0.72f)
        quadraticTo(w * 0.56f, h * 0.92f, w * 0.84f, h * 0.26f)
        quadraticTo(w * 0.78f, h * 0.14f, w * 0.68f, h * 0.24f)
        quadraticTo(w * 0.52f, h * 0.62f, w * 0.20f, h * 0.60f)
        close()
    }
    drawPath(
        path = body,
        brush = Brush.linearGradient(listOf(Color(0xFFFFEB3B), Color(0xFFFFC107)))
    )
    drawPath(
        path = body,
        color = Color(0xFFE6A100),
        style = Stroke(width = w * 0.04f)
    )
    // Brown tips
    drawCircle(color = Color(0xFF6D4C41), radius = w * 0.055f, center = Offset(w * 0.78f, h * 0.22f))
    drawCircle(color = Color(0xFF6D4C41), radius = w * 0.045f, center = Offset(w * 0.18f, h * 0.67f))
}

private fun DrawScope.drawSmilingStar() {
    val cx = size.width / 2f
    val cy = size.height / 2f
    val outer = size.minDimension * 0.45f
    val inner = outer * 0.48f
    val path = Path()
    for (i in 0 until 10) {
        val angle = (-90.0 + i * 36.0) * PI / 180.0
        val r = if (i % 2 == 0) outer else inner
        val x = cx + (r * cos(angle)).toFloat()
        val y = cy + (r * sin(angle)).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    drawPath(
        path = path,
        brush = Brush.verticalGradient(listOf(Color(0xFFFFEB3B), Color(0xFFFFB300)))
    )
    drawPath(path = path, color = Color(0xFFE69500), style = Stroke(width = size.minDimension * 0.045f))
    // Cute eyes
    drawCircle(color = DeepInk, radius = size.minDimension * 0.045f, center = Offset(cx - outer * 0.22f, cy - outer * 0.05f))
    drawCircle(color = DeepInk, radius = size.minDimension * 0.045f, center = Offset(cx + outer * 0.22f, cy - outer * 0.05f))
    // Smile
    drawArc(
        color = DeepInk,
        startAngle = 20f,
        sweepAngle = 140f,
        useCenter = false,
        topLeft = Offset(cx - outer * 0.20f, cy - outer * 0.02f),
        size = Size(outer * 0.40f, outer * 0.26f),
        style = Stroke(width = size.minDimension * 0.045f, cap = StrokeCap.Round)
    )
}

private fun DrawScope.drawDaisyFlower() {
    val cx = size.width / 2f
    val cy = size.height / 2f
    val petalDist = size.minDimension * 0.25f
    val petalRadius = size.minDimension * 0.19f
    for (i in 0 until 6) {
        val angle = (i * 60.0) * PI / 180.0
        val px = cx + (petalDist * cos(angle)).toFloat()
        val py = cy + (petalDist * sin(angle)).toFloat()
        drawCircle(color = SkyBlue, radius = petalRadius, center = Offset(px, py))
        drawCircle(
            color = Color(0xFF1976D2),
            radius = petalRadius,
            center = Offset(px, py),
            style = Stroke(width = size.minDimension * 0.025f)
        )
    }
    drawCircle(color = StarYellow, radius = size.minDimension * 0.18f, center = Offset(cx, cy))
    drawCircle(color = SunsetOrange, radius = size.minDimension * 0.18f, center = Offset(cx, cy), style = Stroke(width = size.minDimension * 0.03f))
}

private fun DrawScope.drawBeachBall() {
    val cx = size.width / 2f
    val cy = size.height / 2f
    val r = size.minDimension * 0.42f
    drawCircle(color = Color.White, radius = r, center = Offset(cx, cy))
    val colors = listOf(CoralPink, StarYellow, SkyBlue, MintGreen)
    colors.forEachIndexed { idx, col ->
        drawArc(
            color = col,
            startAngle = idx * 90f - 45f,
            sweepAngle = 45f,
            useCenter = true,
            topLeft = Offset(cx - r, cy - r),
            size = Size(r * 2, r * 2)
        )
    }
    drawCircle(color = Color.White, radius = r * 0.24f, center = Offset(cx, cy))
    drawCircle(color = DeepInk.copy(alpha = 0.25f), radius = r, center = Offset(cx, cy), style = Stroke(width = size.minDimension * 0.045f))
}

private fun DrawScope.drawTeddyToy() {
    val cx = size.width / 2f
    val cy = size.height / 2f
    val r = size.minDimension * 0.34f
    val brown = Color(0xFFC68642)
    val darkBrown = Color(0xFF8D5524)
    val tan = Color(0xFFF3CFA2)
    // Ears
    drawCircle(color = brown, radius = r * 0.42f, center = Offset(cx - r * 0.76f, cy - r * 0.68f))
    drawCircle(color = tan, radius = r * 0.22f, center = Offset(cx - r * 0.76f, cy - r * 0.68f))
    drawCircle(color = brown, radius = r * 0.42f, center = Offset(cx + r * 0.76f, cy - r * 0.68f))
    drawCircle(color = tan, radius = r * 0.22f, center = Offset(cx + r * 0.76f, cy - r * 0.68f))
    // Head
    drawCircle(color = brown, radius = r, center = Offset(cx, cy + r * 0.08f))
    // Muzzle
    drawOval(color = tan, topLeft = Offset(cx - r * 0.46f, cy + r * 0.05f), size = Size(r * 0.92f, r * 0.66f))
    // Eyes & Nose
    drawCircle(color = DeepInk, radius = r * 0.12f, center = Offset(cx - r * 0.35f, cy - r * 0.12f))
    drawCircle(color = DeepInk, radius = r * 0.12f, center = Offset(cx + r * 0.35f, cy - r * 0.12f))
    drawOval(color = darkBrown, topLeft = Offset(cx - r * 0.18f, cy + r * 0.12f), size = Size(r * 0.36f, r * 0.24f))
}

private fun DrawScope.drawCuteBunny() {
    val cx = size.width / 2f
    val cy = size.height * 0.62f
    val r = size.minDimension * 0.30f
    // Ears
    drawOval(color = Color.White, topLeft = Offset(cx - r * 0.82f, size.height * 0.06f), size = Size(r * 0.58f, r * 1.35f))
    drawOval(color = CoralPink.copy(alpha = 0.45f), topLeft = Offset(cx - r * 0.68f, size.height * 0.14f), size = Size(r * 0.30f, r * 0.95f))
    drawOval(color = Color.White, topLeft = Offset(cx + r * 0.24f, size.height * 0.06f), size = Size(r * 0.58f, r * 1.35f))
    drawOval(color = CoralPink.copy(alpha = 0.45f), topLeft = Offset(cx + r * 0.38f, size.height * 0.14f), size = Size(r * 0.30f, r * 0.95f))
    // Head
    drawCircle(color = Color.White, radius = r, center = Offset(cx, cy))
    drawCircle(color = CardBorderLavender, radius = r, center = Offset(cx, cy), style = Stroke(width = size.minDimension * 0.035f))
    // Cheeks
    drawCircle(color = CoralPink.copy(alpha = 0.35f), radius = r * 0.22f, center = Offset(cx - r * 0.52f, cy + r * 0.16f))
    drawCircle(color = CoralPink.copy(alpha = 0.35f), radius = r * 0.22f, center = Offset(cx + r * 0.52f, cy + r * 0.16f))
    // Eyes & Nose
    drawCircle(color = DeepInk, radius = r * 0.12f, center = Offset(cx - r * 0.34f, cy - r * 0.10f))
    drawCircle(color = DeepInk, radius = r * 0.12f, center = Offset(cx + r * 0.34f, cy - r * 0.10f))
    drawCircle(color = CoralPink, radius = r * 0.11f, center = Offset(cx, cy + r * 0.08f))
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CountingObjectsGrid(
    count: Int,
    objectType: VisualObjectType,
    modifier: Modifier = Modifier,
    objectSize: Dp = 44.dp,
    crossedOutCount: Int = 0,
    highlightedIndices: Set<Int> = emptySet(),
    onObjectClick: ((Int) -> Unit)? = null
) {
    val activeCount = (count - crossedOutCount).coerceAtLeast(0)
    FlowRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        for (i in 0 until count) {
            val isCrossed = i >= activeCount
            MathVisualObject(
                type = objectType,
                size = objectSize,
                crossedOut = isCrossed,
                highlighted = i in highlightedIndices,
                modifier = if (onObjectClick != null) {
                    Modifier
                        .clip(CircleShape)
                        .clickable { onObjectClick(i) }
                } else {
                    Modifier
                }
            )
        }
    }
}

/**
 * Mathematically accurate equal-part visual fraction diagram (Circle, Pizza, Cake, Orange).
 * Supports both static display mode and interactive tap-to-colour mode!
 */
@Composable
fun InteractiveFractionDiagram(
    totalParts: Int,
    shadedIndices: Set<Int>,
    shapeType: FractionShapeType = FractionShapeType.CIRCLE,
    interactive: Boolean = false,
    onTogglePart: ((Int) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val safeParts = if (totalParts == 4) 4 else 2
    val sweep = 360f / safeParts
    val themeColors = MathStarTheme.colors

    Canvas(
        modifier = modifier
            .aspectRatio(1f)
            .semantics {
                contentDescription = "${shadedIndices.size} out of $safeParts equal parts coloured on ${shapeType.displayName}"
            }
            .pointerInput(interactive, safeParts, onTogglePart) {
                if (interactive && onTogglePart != null) {
                    detectTapGestures { offset ->
                        val cx = size.width / 2f
                        val cy = size.height / 2f
                        val dx = offset.x - cx
                        val dy = offset.y - cy
                        val radius = minOf(size.width, size.height) / 2f
                        if (hypot(dx, dy) <= radius) {
                            // Angle from -90 deg (12 o'clock) clockwise in [0, 360)
                            val rawDeg = Math.toDegrees(atan2(dy.toDouble(), dx.toDouble())).toFloat()
                            val fromTop = ((rawDeg + 90f) % 360f + 360f) % 360f
                            val partIndex = (fromTop / sweep).toInt().coerceIn(0, safeParts - 1)
                            onTogglePart(partIndex)
                        }
                    }
                }
            }
    ) {
        val diameter = size.minDimension * 0.90f
        val radius = diameter / 2f
        val topLeft = Offset((size.width - diameter) / 2f, (size.height - diameter) / 2f)
        val arcSize = Size(diameter, diameter)
        val cx = size.width / 2f
        val cy = size.height / 2f

        // Outer crust/ring for Pizza/Cake/Orange
        if (shapeType == FractionShapeType.PIZZA) {
            drawCircle(color = Color(0xFFE09F3E), radius = radius + 8f, center = Offset(cx, cy))
        } else if (shapeType == FractionShapeType.FRUIT) {
            drawCircle(color = Color(0xFFFF8C00), radius = radius + 8f, center = Offset(cx, cy))
        } else if (shapeType == FractionShapeType.CAKE) {
            drawCircle(color = Color(0xFFFFB5C8), radius = radius + 7f, center = Offset(cx, cy))
        }

        val shadedColor = when (shapeType) {
            FractionShapeType.CIRCLE -> themeColors.purpleAccent
            FractionShapeType.PIZZA -> Color(0xFFFFCA3A)
            FractionShapeType.CAKE -> CoralPink
            FractionShapeType.FRUIT -> SunsetOrange
        }
        val unshadedColor = if (themeColors.isDark) {
            when (shapeType) {
                FractionShapeType.CIRCLE -> Color(0xFF2B264E)
                FractionShapeType.PIZZA -> Color(0xFF3A3122)
                FractionShapeType.CAKE -> Color(0xFF3A2432)
                FractionShapeType.FRUIT -> Color(0xFF3D2B1F)
            }
        } else {
            when (shapeType) {
                FractionShapeType.CIRCLE -> Color(0xFFFDFBFF)
                FractionShapeType.PIZZA -> Color(0xFFFFF8E8)
                FractionShapeType.CAKE -> Color(0xFFFFF5F8)
                FractionShapeType.FRUIT -> Color(0xFFFFF6EA)
            }
        }

        // Draw strictly equal geometric sectors
        for (i in 0 until safeParts) {
            val startAngle = -90f + i * sweep
            val isShaded = i in shadedIndices
            drawArc(
                color = if (isShaded) shadedColor else unshadedColor,
                startAngle = startAngle,
                sweepAngle = sweep,
                useCenter = true,
                topLeft = topLeft,
                size = arcSize
            )

            // Decorative toppings on shaded pizza/cake slices
            if (isShaded) {
                val midAngleRad = ((startAngle + sweep / 2f) * PI / 180.0)
                val dotDist = radius * 0.52f
                val dx = cx + (dotDist * cos(midAngleRad)).toFloat()
                val dy = cy + (dotDist * sin(midAngleRad)).toFloat()
                when (shapeType) {
                    FractionShapeType.PIZZA -> {
                        drawCircle(color = Color(0xFFD62828), radius = radius * 0.11f, center = Offset(dx, dy))
                        drawCircle(
                            color = Color(0xFFD62828),
                            radius = radius * 0.08f,
                            center = Offset(
                                cx + (radius * 0.30f * cos(midAngleRad - 0.3)).toFloat(),
                                cy + (radius * 0.30f * sin(midAngleRad - 0.3)).toFloat()
                            )
                        )
                    }
                    FractionShapeType.CAKE -> {
                        drawCircle(color = StarYellow, radius = radius * 0.06f, center = Offset(dx, dy))
                        drawCircle(
                            color = SkyBlue,
                            radius = radius * 0.05f,
                            center = Offset(
                                cx + (radius * 0.35f * cos(midAngleRad + 0.25)).toFloat(),
                                cy + (radius * 0.35f * sin(midAngleRad + 0.25)).toFloat()
                            )
                        )
                    }
                    FractionShapeType.FRUIT -> {
                        drawCircle(color = Color.White.copy(alpha = 0.65f), radius = radius * 0.05f, center = Offset(dx, dy))
                    }
                    FractionShapeType.CIRCLE -> Unit
                }
            }
        }

        // Crisp equal division borders
        val borderColor = if (themeColors.isDark) Color(0xFFD5CCFA) else DeepInk.copy(alpha = 0.78f)
        drawCircle(
            color = borderColor,
            radius = radius,
            center = Offset(cx, cy),
            style = Stroke(width = 5f)
        )
        for (i in 0 until safeParts) {
            val angleRad = ((-90f + i * sweep) * PI / 180.0)
            val ex = cx + (radius * cos(angleRad)).toFloat()
            val ey = cy + (radius * sin(angleRad)).toFloat()
            drawLine(
                color = borderColor,
                start = Offset(cx, cy),
                end = Offset(ex, ey),
                strokeWidth = 5f,
                cap = StrokeCap.Round
            )
        }
    }
}

/**
 * Custom cartoon character avatar badge matching the storyboard's 4 avatar options.
 */
@Composable
fun StudentAvatarBadge(
    avatarOption: AvatarOption,
    size: Dp = 56.dp,
    selected: Boolean = false,
    modifier: Modifier = Modifier
) {
    val bgColor = when (avatarOption) {
        AvatarOption.BOY -> Color(0xFFDDF0FF)
        AvatarOption.GIRL -> Color(0xFFFFE4F1)
        AvatarOption.BEAR -> Color(0xFFFFF0D9)
        AvatarOption.BUNNY -> Color(0xFFF1E8FF)
    }
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(bgColor)
            .border(
                width = if (selected) 3.dp else 1.5.dp,
                color = if (selected) StarPurple else CardBorderLavender,
                shape = CircleShape
            )
            .semantics { contentDescription = "${avatarOption.label} avatar" },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(6.dp)) {
            when (avatarOption) {
                AvatarOption.BEAR -> drawTeddyToy()
                AvatarOption.BUNNY -> drawCuteBunny()
                AvatarOption.BOY -> drawKidFace(isGirl = false)
                AvatarOption.GIRL -> drawKidFace(isGirl = true)
            }
        }
    }
}

private fun DrawScope.drawKidFace(isGirl: Boolean) {
    val cx = size.width / 2f
    val cy = size.height * 0.56f
    val r = size.minDimension * 0.34f
    val hairColor = Color(0xFF5D3A24)
    val skinColor = Color(0xFFFFD6B3)

    // Back hair
    if (isGirl) {
        drawCircle(color = hairColor, radius = r * 1.15f, center = Offset(cx, cy - r * 0.05f))
        drawOval(color = hairColor, topLeft = Offset(cx - r * 1.18f, cy - r * 0.1f), size = Size(r * 0.6f, r * 1.1f))
        drawOval(color = hairColor, topLeft = Offset(cx + r * 0.58f, cy - r * 0.1f), size = Size(r * 0.6f, r * 1.1f))
    } else {
        drawCircle(color = hairColor, radius = r * 1.08f, center = Offset(cx, cy - r * 0.22f))
    }
    // Face
    drawCircle(color = skinColor, radius = r, center = Offset(cx, cy))
    // Bangs
    drawArc(
        color = hairColor,
        startAngle = 195f,
        sweepAngle = 150f,
        useCenter = true,
        topLeft = Offset(cx - r, cy - r * 1.05f),
        size = Size(r * 2f, r * 1.2f)
    )
    // Pink bow for girl
    if (isGirl) {
        drawCircle(color = CoralPink, radius = r * 0.24f, center = Offset(cx + r * 0.58f, cy - r * 0.84f))
        drawCircle(color = CoralPink, radius = r * 0.24f, center = Offset(cx + r * 0.88f, cy - r * 0.68f))
        drawCircle(color = StarYellow, radius = r * 0.13f, center = Offset(cx + r * 0.72f, cy - r * 0.76f))
    }
    // Cheeks
    drawCircle(color = CoralPink.copy(alpha = 0.35f), radius = r * 0.18f, center = Offset(cx - r * 0.48f, cy + r * 0.16f))
    drawCircle(color = CoralPink.copy(alpha = 0.35f), radius = r * 0.18f, center = Offset(cx + r * 0.48f, cy + r * 0.16f))
    // Eyes
    drawCircle(color = DeepInk, radius = r * 0.11f, center = Offset(cx - r * 0.32f, cy - r * 0.04f))
    drawCircle(color = DeepInk, radius = r * 0.11f, center = Offset(cx + r * 0.32f, cy - r * 0.04f))
    // Smile
    drawArc(
        color = DeepInk,
        startAngle = 20f,
        sweepAngle = 140f,
        useCenter = false,
        topLeft = Offset(cx - r * 0.28f, cy + r * 0.12f),
        size = Size(r * 0.56f, r * 0.34f),
        style = Stroke(width = size.minDimension * 0.05f, cap = StrokeCap.Round)
    )
}

/**
 * Circular Overall Progress Ring matching the storyboard Progress screen.
 */
@Composable
fun OverallProgressRing(
    percent: Int,
    modifier: Modifier = Modifier,
    size: Dp = 152.dp
) {
    val themeColors = MathStarTheme.colors
    val animatedSweep by animateFloatAsState(
        targetValue = (percent.coerceIn(0, 100) / 100f) * 360f,
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "ring_sweep"
    )
    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeWidth = 18.dp.toPx()
            val inset = strokeWidth / 2f
            val arcSize = Size(this.size.width - strokeWidth, this.size.height - strokeWidth)
            drawArc(
                color = themeColors.ringTrack,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )
            drawArc(
                brush = Brush.sweepGradient(
                    colors = listOf(themeColors.purpleAccent, SkyBlue, MintGreen, themeColors.purpleAccent)
                ),
                startAngle = -90f,
                sweepAngle = animatedSweep.coerceAtLeast(if (percent > 0) 8f else 0f),
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "$percent%",
                style = MaterialTheme.typography.headlineLarge,
                color = themeColors.inkPrimary
            )
            Text(
                text = "Overall Progress",
                style = MaterialTheme.typography.labelSmall,
                color = themeColors.inkSecondary
            )
        }
    }
}
