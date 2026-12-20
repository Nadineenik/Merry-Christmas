package com.nadinee.merrychristmas.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nadinee.merrychristmas.R
import com.nadinee.merrychristmas.ui.components.FirPerimeter
import com.nadinee.merrychristmas.ui.components.FireworksCanvas
import com.nadinee.merrychristmas.ui.components.rememberFireworksController
import com.nadinee.merrychristmas.ui.theme.DarkOnSurfaceVariant
import com.nadinee.merrychristmas.ui.theme.DarkOutlineVariant
import com.nadinee.merrychristmas.ui.theme.DarkPrimary
import com.nadinee.merrychristmas.ui.theme.GoldBright
import com.nadinee.merrychristmas.ui.theme.GoldWarm
import com.nadinee.merrychristmas.ui.theme.MerryChristmasTheme
import com.nadinee.merrychristmas.ui.theme.MidnightSky
import com.nadinee.merrychristmas.ui.theme.Starlight
import com.nadinee.merrychristmas.ui.theme.SurfaceContainerLow
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val GreetingEnterEasing = CubicBezierEasing(0.2f, 0f, 0f, 1f)
private val GlowPulseEasing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)

@Composable
fun MerryChristmasScreen(
    modifier: Modifier = Modifier
) {
    val fireworksController = rememberFireworksController()
    val haptic = LocalHapticFeedback.current
    val configuration = LocalConfiguration.current
    val isWideScreen = configuration.screenWidthDp >= 600
    val accessibilityLabel = stringResource(R.string.card_accessibility_label)

    var glowBoostTrigger by remember { mutableIntStateOf(0) }
    var isGlowBoosted by remember { mutableStateOf(false) }

    LaunchedEffect(glowBoostTrigger) {
        if (glowBoostTrigger > 0) {
            isGlowBoosted = true
            delay(650L)
            isGlowBoosted = false
        }
    }

    // Staggered entrance animations matching Stitch HTML
    val titleEnterProgress = remember { Animatable(0f) }
    val subEnterProgress = remember { Animatable(0f) }
    val chromeEnterProgress = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        launch {
            delay(50L)
            titleEnterProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 550, easing = GreetingEnterEasing)
            )
        }
        launch {
            delay(150L)
            subEnterProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 550, easing = GreetingEnterEasing)
            )
        }
        launch {
            delay(240L)
            chromeEnterProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 500, easing = GreetingEnterEasing)
            )
        }
    }

    val glowScale by animateFloatAsState(
        targetValue = if (isGlowBoosted) 1.025f else 1f,
        animationSpec = tween(durationMillis = 650, easing = GlowPulseEasing),
        label = "greetingGlowScale"
    )
    val glowIntensity by animateFloatAsState(
        targetValue = if (isGlowBoosted) 1f else 0f,
        animationSpec = tween(durationMillis = 650, easing = GlowPulseEasing),
        label = "greetingGlowIntensity"
    )

    val density = LocalDensity.current
    val slideDistancePx = with(density) { 18.dp.toPx() }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MidnightSky)
            .semantics { contentDescription = accessibilityLabel }
            .pointerInput(fireworksController) {
                detectTapGestures { offset ->
                    fireworksController.launchBurst(offset, isUserTap = true)
                    glowBoostTrigger++
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                }
            }
    ) {
        // Full-bleed Canvas for Night Sky, Stars, Magic Dust & Fireworks
        FireworksCanvas(controller = fireworksController)

        // Decorative Perimeter: Four-Corner Fir Branches, Fairy Lights & Hanging Ornaments
        FirPerimeter()

        // Foreground Card Content
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 24.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Center Subtle Day 25 Pill
            Box(
                modifier = Modifier
                    .padding(top = 8.dp)
                    .graphicsLayer {
                        val p = chromeEnterProgress.value
                        alpha = p
                        translationY = (1f - p) * slideDistancePx
                        val s = 0.96f + 0.04f * p
                        scaleX = s
                        scaleY = s
                    }
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = SurfaceContainerLow.copy(alpha = 0.8f),
                    border = BorderStroke(1.dp, DarkOutlineVariant.copy(alpha = 0.6f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = null,
                            tint = GoldBright,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = stringResource(R.string.badge_day_25).uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = GoldBright
                        )
                    }
                }
            }

            // Central Greeting Focal Zone (Protected by soft radial scrim)
            Column(
                modifier = Modifier
                    .widthIn(max = 448.dp)
                    .fillMaxWidth()
                    .drawBehind {
                        val radius = maxOf(size.width, size.height) * 0.65f
                        drawCircle(
                            brush = Brush.radialGradient(
                                colorStops = arrayOf(
                                    0.0f to MidnightSky.copy(alpha = 0.82f),
                                    0.52f to MidnightSky.copy(alpha = 0.45f),
                                    0.78f to Color.Transparent,
                                    1.0f to Color.Transparent
                                ),
                                center = Offset(size.width / 2f, size.height / 2f),
                                radius = radius
                            ),
                            radius = radius,
                            center = Offset(size.width / 2f, size.height / 2f)
                        )
                    }
                    .padding(horizontal = 16.dp, vertical = 48.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Subtle top ornamental divider
                Row(
                    modifier = Modifier
                        .padding(bottom = 16.dp)
                        .graphicsLayer {
                            val p = titleEnterProgress.value
                            alpha = p
                            translationY = (1f - p) * slideDistancePx
                        },
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .width(32.dp)
                            .height(1.dp)
                            .background(GoldWarm.copy(alpha = 0.7f))
                    )
                    SparkOrnament(
                        color = GoldBright,
                        modifier = Modifier.size(18.dp)
                    )
                    Box(
                        modifier = Modifier
                            .width(32.dp)
                            .height(1.dp)
                            .background(GoldWarm.copy(alpha = 0.7f))
                    )
                }

                // Primary Headline: MERRY CHRISTMAS
                val titleStyle = if (isWideScreen) {
                    MaterialTheme.typography.displayLarge
                } else {
                    MaterialTheme.typography.displayLarge.copy(
                        fontSize = 32.sp,
                        lineHeight = 38.sp,
                        letterSpacing = 1.5.sp
                    )
                }

                val shadowBlur = with(density) { (18f + 28f * glowIntensity).dp.toPx() }
                val glowColor = lerpColor(
                    DarkPrimary.copy(alpha = 0.48f),
                    GoldBright.copy(alpha = 0.92f),
                    glowIntensity
                )

                Text(
                    text = stringResource(R.string.greeting_title),
                    style = titleStyle.copy(
                        fontWeight = FontWeight.Bold,
                        shadow = Shadow(
                            color = glowColor,
                            offset = Offset(0f, 0f),
                            blurRadius = shadowBlur
                        )
                    ),
                    color = Starlight,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.graphicsLayer {
                        val p = titleEnterProgress.value
                        alpha = p
                        translationY = (1f - p) * slideDistancePx
                        val s = (0.96f + 0.04f * p) * glowScale
                        scaleX = s
                        scaleY = s
                    }
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Secondary Subtitle
                val subtitleStyle = if (isWideScreen) {
                    MaterialTheme.typography.bodyLarge
                } else {
                    MaterialTheme.typography.bodyMedium
                }

                Text(
                    text = stringResource(R.string.greeting_subtitle),
                    style = subtitleStyle,
                    color = DarkOnSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .widthIn(max = if (isWideScreen) 384.dp else 300.dp)
                        .graphicsLayer {
                            val p = subEnterProgress.value
                            alpha = p
                            translationY = (1f - p) * slideDistancePx
                            val s = 0.96f + 0.04f * p
                            scaleX = s
                            scaleY = s
                        }
                )
            }

            // Bottom Interactive Hint Pill
            Box(
                modifier = Modifier
                    .padding(bottom = 8.dp)
                    .graphicsLayer {
                        val p = chromeEnterProgress.value
                        alpha = p
                        translationY = (1f - p) * slideDistancePx
                        val s = 0.96f + 0.04f * p
                        scaleX = s
                        scaleY = s
                    }
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = SurfaceContainerLow.copy(alpha = 0.8f),
                    border = BorderStroke(1.dp, DarkOutlineVariant.copy(alpha = 0.6f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = GoldBright,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = stringResource(R.string.hint_tap_fireworks),
                            style = MaterialTheme.typography.labelSmall,
                            color = Starlight
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SparkOrnament(
    color: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val outer = size.minDimension * 0.46f
        val inner = size.minDimension * 0.13f

        val path = Path().apply {
            moveTo(cx, cy - outer)
            lineTo(cx + inner, cy - inner)
            lineTo(cx + outer, cy)
            lineTo(cx + inner, cy + inner)
            lineTo(cx, cy + outer)
            lineTo(cx - inner, cy + inner)
            lineTo(cx - outer, cy)
            lineTo(cx - inner, cy - inner)
            close()
        }
        drawPath(path = path, color = color)
    }
}

private fun lerpColor(start: Color, stop: Color, fraction: Float): Color {
    val t = fraction.coerceIn(0f, 1f)
    return Color(
        red = start.red + (stop.red - start.red) * t,
        green = start.green + (stop.green - start.green) * t,
        blue = start.blue + (stop.blue - start.blue) * t,
        alpha = start.alpha + (stop.alpha - start.alpha) * t
    )
}

@Preview(showBackground = true, widthDp = 412, heightDp = 915, name = "Phone Portrait")
@Composable
private fun MerryChristmasPhonePreview() {
    MerryChristmasTheme {
        MerryChristmasScreen()
    }
}

@Preview(showBackground = true, widthDp = 1280, heightDp = 800, name = "Tablet Landscape")
@Composable
private fun MerryChristmasTabletPreview() {
    MerryChristmasTheme {
        MerryChristmasScreen()
    }
}
