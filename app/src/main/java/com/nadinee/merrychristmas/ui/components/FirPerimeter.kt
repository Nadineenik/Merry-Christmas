package com.nadinee.merrychristmas.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.StartOffset
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.dp
import com.nadinee.merrychristmas.ui.theme.CrimsonAccent
import com.nadinee.merrychristmas.ui.theme.CrimsonBright
import com.nadinee.merrychristmas.ui.theme.CrimsonDeep
import com.nadinee.merrychristmas.ui.theme.FirDeep
import com.nadinee.merrychristmas.ui.theme.FirMid
import com.nadinee.merrychristmas.ui.theme.GoldBright
import com.nadinee.merrychristmas.ui.theme.GoldDarkShadow
import com.nadinee.merrychristmas.ui.theme.GoldWarm
import com.nadinee.merrychristmas.ui.theme.Starlight

@Composable
fun FirPerimeter(
    modifier: Modifier = Modifier
) {
    val configuration = LocalConfiguration.current
    val isWideScreen = configuration.screenWidthDp >= 600

    val topSize = if (isWideScreen) 224.dp else 176.dp
    val bottomWidth = if (isWideScreen) 208.dp else 160.dp
    val bottomHeight = if (isWideScreen) 160.dp else 128.dp

    val infiniteTransition = rememberInfiniteTransition(label = "firPerimeterAnimations")

    // Twinkling fairy bulb animations matching Stitch CSS timings
    val bulb0 by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "fairyBulb0"
    )
    val bulb1 by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
            initialStartOffset = StartOffset(500)
        ),
        label = "fairyBulb1"
    )
    val bulb2 by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2300, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
            initialStartOffset = StartOffset(1100)
        ),
        label = "fairyBulb2"
    )
    val bulb3 by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
            initialStartOffset = StartOffset(1700)
        ),
        label = "fairyBulb3"
    )

    // Gentle ornament sway (-2.2deg to +2.2deg)
    val swayFast by infiniteTransition.animateFloat(
        initialValue = -2.2f,
        targetValue = 2.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2750, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "ornamentSwayFast"
    )
    val swaySlow by infiniteTransition.animateFloat(
        initialValue = -2.2f,
        targetValue = 2.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
            initialStartOffset = StartOffset(1200)
        ),
        label = "ornamentSwaySlow"
    )

    Box(modifier = modifier.fillMaxSize()) {
        // Top-Left Fir Branch & Crimson Ornament
        Canvas(
            modifier = Modifier
                .align(Alignment.TopStart)
                .size(topSize)
        ) {
            val s = size.width / 220f
            scale(scaleX = s, scaleY = s, pivot = Offset.Zero) {
                drawTopLeftFirCorner(
                    bulb0 = bulb0,
                    bulb1 = bulb1,
                    bulb2 = bulb2,
                    swayFast = swayFast,
                    swaySlow = swaySlow
                )
            }
        }

        // Top-Right Fir Branch & Gold Ornament
        Canvas(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .size(topSize)
        ) {
            val s = size.width / 220f
            scale(scaleX = s, scaleY = s, pivot = Offset.Zero) {
                drawTopRightFirCorner(
                    bulb1 = bulb1,
                    bulb2 = bulb2,
                    bulb3 = bulb3,
                    swayFast = swayFast,
                    swaySlow = swaySlow
                )
            }
        }

        // Bottom-Left Fir Corner
        Canvas(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .size(width = bottomWidth, height = bottomHeight)
        ) {
            val sx = size.width / 200f
            val sy = size.height / 160f
            scale(scaleX = sx, scaleY = sy, pivot = Offset.Zero) {
                drawBottomLeftFirCorner(bulb1 = bulb1, bulb3 = bulb3)
            }
        }

        // Bottom-Right Fir Corner
        Canvas(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .size(width = bottomWidth, height = bottomHeight)
        ) {
            val sx = size.width / 200f
            val sy = size.height / 160f
            scale(scaleX = sx, scaleY = sy, pivot = Offset.Zero) {
                drawBottomRightFirCorner(bulb0 = bulb0, bulb2 = bulb2)
            }
        }
    }
}

private fun DrawScope.drawFairyBulb(cx: Float, cy: Float, radius: Float, color: Color, t: Float) {
    val alpha = 0.45f + 0.55f * t
    val rScale = 0.9f + 0.28f * t
    drawCircle(
        color = color.copy(alpha = alpha * 0.28f),
        radius = radius * rScale * 1.9f,
        center = Offset(cx, cy)
    )
    drawCircle(
        color = color.copy(alpha = alpha),
        radius = radius * rScale,
        center = Offset(cx, cy)
    )
}

private fun DrawScope.drawTopLeftFirCorner(
    bulb0: Float,
    bulb1: Float,
    bulb2: Float,
    swayFast: Float,
    swaySlow: Float
) {
    // Pine boughs
    val bough1 = Path().apply {
        moveTo(-10f, -10f)
        cubicTo(40f, 28f, 95f, 42f, 165f, 36f)
    }
    drawPath(bough1, color = FirDeep, style = Stroke(width = 6f, cap = StrokeCap.Round))

    val bough2 = Path().apply {
        moveTo(-5f, 15f)
        cubicTo(32f, 52f, 72f, 82f, 118f, 104f)
    }
    drawPath(bough2, color = FirDeep, style = Stroke(width = 5f, cap = StrokeCap.Round))

    // Layered pine needles
    val needles = listOf(
        18f to 10f to (8f to 32f),
        28f to 16f to (16f to 40f),
        42f to 22f to (28f to 48f),
        56f to 27f to (44f to 54f),
        72f to 32f to (62f to 58f),
        88f to 35f to (78f to 60f),
        106f to 37f to (98f to 60f),
        124f to 38f to (118f to 58f),
        142f to 37f to (138f to 54f),
        22f to 8f to (42f to 2f),
        38f to 18f to (60f to 10f),
        54f to 24f to (78f to 16f),
        72f to 30f to (96f to 22f),
        90f to 34f to (114f to 26f),
        110f to 36f to (132f to 28f),
        130f to 37f to (150f to 30f),
        14f to 28f to (4f to 52f),
        28f to 42f to (16f to 66f),
        44f to 56f to (32f to 80f),
        62f to 70f to (50f to 92f),
        80f to 83f to (70f to 104f),
        98f to 94f to (90f to 112f),
        24f to 36f to (48f to 34f),
        40f to 50f to (64f to 48f),
        58f to 64f to (82f to 62f),
        76f to 78f to (98f to 76f),
        94f to 90f to (114f to 88f)
    )
    needles.forEach { (start, end) ->
        drawLine(
            color = FirMid,
            start = Offset(start.first, start.second),
            end = Offset(end.first, end.second),
            strokeWidth = 2.2f,
            cap = StrokeCap.Round
        )
    }

    // Golden string garland loop
    val garland = Path().apply {
        moveTo(0f, 48f)
        quadraticTo(95f, 92f, 220f, 24f)
    }
    drawPath(garland, color = GoldWarm.copy(alpha = 0.75f), style = Stroke(width = 1.4f))

    // Twinkling fairy bulbs
    drawFairyBulb(38f, 60f, 3.5f, GoldBright, bulb0)
    drawFairyBulb(92f, 67f, 4f, Starlight, bulb1)
    drawFairyBulb(150f, 54f, 3.5f, GoldBright, bulb2)

    // Hanging crimson bauble
    rotate(degrees = swayFast, pivot = Offset(66f, 32f)) {
        drawLine(
            color = GoldWarm,
            start = Offset(66f, 32f),
            end = Offset(66f, 74f),
            strokeWidth = 1.4f
        )
        drawRoundRect(
            color = GoldWarm,
            topLeft = Offset(61f, 72f),
            size = Size(10f, 5f),
            cornerRadius = CornerRadius(1.5f, 1.5f)
        )
        drawCircle(
            color = CrimsonAccent,
            radius = 15f,
            center = Offset(66f, 91f)
        )
        drawCircle(
            brush = Brush.radialGradient(
                colorStops = arrayOf(
                    0.0f to CrimsonBright,
                    0.6f to CrimsonAccent,
                    1.0f to CrimsonDeep
                ),
                center = Offset(61.5f, 85f),
                radius = 21f
            ),
            radius = 15f,
            center = Offset(66f, 91f),
            alpha = 0.85f
        )
        rotate(degrees = -25f, pivot = Offset(61f, 85f)) {
            drawOval(
                color = Starlight.copy(alpha = 0.45f),
                topLeft = Offset(57.5f, 79.5f),
                size = Size(7f, 11f)
            )
        }
    }

    // Hanging small gold bauble
    rotate(degrees = swaySlow, pivot = Offset(126f, 38f)) {
        drawLine(
            color = GoldWarm,
            start = Offset(126f, 38f),
            end = Offset(126f, 62f),
            strokeWidth = 1.2f
        )
        drawRoundRect(
            color = GoldBright,
            topLeft = Offset(122f, 60f),
            size = Size(8f, 4f),
            cornerRadius = CornerRadius(1f, 1f)
        )
        drawCircle(
            color = GoldWarm,
            radius = 10.5f,
            center = Offset(126f, 74f)
        )
        rotate(degrees = -20f, pivot = Offset(122.5f, 70f)) {
            drawOval(
                color = Starlight.copy(alpha = 0.6f),
                topLeft = Offset(120f, 66f),
                size = Size(5f, 8f)
            )
        }
    }
}

private fun DrawScope.drawTopRightFirCorner(
    bulb1: Float,
    bulb2: Float,
    bulb3: Float,
    swayFast: Float,
    swaySlow: Float
) {
    val bough1 = Path().apply {
        moveTo(230f, -10f)
        cubicTo(180f, 28f, 125f, 42f, 55f, 36f)
    }
    drawPath(bough1, color = FirDeep, style = Stroke(width = 6f, cap = StrokeCap.Round))

    val bough2 = Path().apply {
        moveTo(225f, 15f)
        cubicTo(188f, 52f, 148f, 82f, 102f, 104f)
    }
    drawPath(bough2, color = FirDeep, style = Stroke(width = 5f, cap = StrokeCap.Round))

    val needles = listOf(
        202f to 10f to (212f to 32f),
        192f to 16f to (204f to 40f),
        178f to 22f to (192f to 48f),
        164f to 27f to (176f to 54f),
        148f to 32f to (158f to 58f),
        132f to 35f to (142f to 60f),
        114f to 37f to (122f to 60f),
        96f to 38f to (102f to 58f),
        78f to 37f to (82f to 54f),
        198f to 8f to (178f to 2f),
        182f to 18f to (160f to 10f),
        166f to 24f to (142f to 16f),
        148f to 30f to (124f to 22f),
        130f to 34f to (106f to 26f),
        110f to 36f to (88f to 28f),
        90f to 37f to (70f to 30f),
        206f to 28f to (216f to 52f),
        192f to 42f to (204f to 66f),
        176f to 56f to (188f to 80f),
        158f to 70f to (170f to 92f),
        140f to 83f to (150f to 104f),
        122f to 94f to (130f to 112f),
        196f to 36f to (172f to 34f),
        180f to 50f to (156f to 48f),
        162f to 64f to (138f to 62f),
        144f to 78f to (122f to 76f),
        126f to 90f to (106f to 88f)
    )
    needles.forEach { (start, end) ->
        drawLine(
            color = FirMid,
            start = Offset(start.first, start.second),
            end = Offset(end.first, end.second),
            strokeWidth = 2.2f,
            cap = StrokeCap.Round
        )
    }

    // Golden string garland loop
    val garland = Path().apply {
        moveTo(220f, 48f)
        quadraticTo(125f, 92f, 0f, 24f)
    }
    drawPath(garland, color = GoldWarm.copy(alpha = 0.75f), style = Stroke(width = 1.4f))

    // Twinkling fairy bulbs
    drawFairyBulb(182f, 60f, 3.5f, GoldBright, bulb2)
    drawFairyBulb(128f, 67f, 4f, Starlight, bulb3)
    drawFairyBulb(70f, 54f, 3.5f, GoldBright, bulb1)

    // Hanging gold bauble
    rotate(degrees = swaySlow, pivot = Offset(154f, 32f)) {
        drawLine(
            color = GoldWarm,
            start = Offset(154f, 32f),
            end = Offset(154f, 76f),
            strokeWidth = 1.4f
        )
        drawRoundRect(
            color = GoldBright,
            topLeft = Offset(149f, 74f),
            size = Size(10f, 5f),
            cornerRadius = CornerRadius(1.5f, 1.5f)
        )
        drawCircle(
            color = GoldWarm,
            radius = 14.5f,
            center = Offset(154f, 93f)
        )
        drawCircle(
            brush = Brush.radialGradient(
                colorStops = arrayOf(
                    0.0f to Starlight,
                    0.55f to GoldWarm,
                    1.0f to GoldDarkShadow
                ),
                center = Offset(149.6f, 87.2f),
                radius = 20.3f
            ),
            radius = 14.5f,
            center = Offset(154f, 93f),
            alpha = 0.9f
        )
        rotate(degrees = -25f, pivot = Offset(149f, 87f)) {
            drawOval(
                color = Starlight.copy(alpha = 0.65f),
                topLeft = Offset(145.8f, 82f),
                size = Size(6.4f, 10f)
            )
        }
    }

    // Hanging small crimson bauble
    rotate(degrees = swayFast, pivot = Offset(96f, 38f)) {
        drawLine(
            color = GoldWarm,
            start = Offset(96f, 38f),
            end = Offset(96f, 62f),
            strokeWidth = 1.2f
        )
        drawRoundRect(
            color = GoldWarm,
            topLeft = Offset(92f, 60f),
            size = Size(8f, 4f),
            cornerRadius = CornerRadius(1f, 1f)
        )
        drawCircle(
            color = CrimsonAccent,
            radius = 10f,
            center = Offset(96f, 74f)
        )
        rotate(degrees = -20f, pivot = Offset(93f, 70f)) {
            drawOval(
                color = Starlight.copy(alpha = 0.45f),
                topLeft = Offset(90.5f, 66.2f),
                size = Size(5f, 7.6f)
            )
        }
    }
}

private fun DrawScope.drawBottomLeftFirCorner(
    bulb1: Float,
    bulb3: Float
) {
    val bough1 = Path().apply {
        moveTo(-10f, 165f)
        cubicTo(38f, 135f, 92f, 122f, 160f, 132f)
    }
    drawPath(bough1, color = FirDeep, style = Stroke(width = 6f, cap = StrokeCap.Round))

    val bough2 = Path().apply {
        moveTo(-8f, 140f)
        cubicTo(26f, 105f, 60f, 80f, 102f, 64f)
    }
    drawPath(bough2, color = FirDeep, style = Stroke(width = 5f, cap = StrokeCap.Round))

    val needles = listOf(
        16f to 148f to (8f to 124f),
        30f to 142f to (22f to 118f),
        46f to 136f to (38f to 112f),
        64f to 132f to (56f to 108f),
        82f to 129f to (76f to 106f),
        100f to 128f to (96f to 108f),
        118f to 128f to (116f to 110f),
        136f to 130f to (136f to 114f),
        12f to 126f to (2f to 104f),
        24f to 114f to (14f to 92f),
        38f to 102f to (28f to 80f),
        54f to 90f to (44f to 68f),
        72f to 80f to (64f to 60f),
        22f to 120f to (46f to 122f),
        36f to 108f to (60f to 110f),
        52f to 94f to (76f to 96f),
        70f to 82f to (92f to 84f)
    )
    needles.forEach { (start, end) ->
        drawLine(
            color = FirMid,
            start = Offset(start.first, start.second),
            end = Offset(end.first, end.second),
            strokeWidth = 2.2f,
            cap = StrokeCap.Round
        )
    }

    drawFairyBulb(44f, 116f, 3f, GoldBright, bulb1)
    drawFairyBulb(96f, 122f, 3.5f, Starlight, bulb3)
    drawCircle(color = CrimsonAccent, radius = 4.5f, center = Offset(28f, 134f))
    drawCircle(color = GoldWarm, radius = 4f, center = Offset(58f, 126f))
}

private fun DrawScope.drawBottomRightFirCorner(
    bulb0: Float,
    bulb2: Float
) {
    val bough1 = Path().apply {
        moveTo(210f, 165f)
        cubicTo(162f, 135f, 108f, 122f, 40f, 132f)
    }
    drawPath(bough1, color = FirDeep, style = Stroke(width = 6f, cap = StrokeCap.Round))

    val bough2 = Path().apply {
        moveTo(208f, 140f)
        cubicTo(174f, 105f, 140f, 80f, 98f, 64f)
    }
    drawPath(bough2, color = FirDeep, style = Stroke(width = 5f, cap = StrokeCap.Round))

    val needles = listOf(
        184f to 148f to (192f to 124f),
        170f to 142f to (178f to 118f),
        154f to 136f to (162f to 112f),
        136f to 132f to (144f to 108f),
        118f to 129f to (124f to 106f),
        100f to 128f to (104f to 108f),
        82f to 128f to (84f to 110f),
        64f to 130f to (64f to 114f),
        188f to 126f to (198f to 104f),
        176f to 114f to (186f to 92f),
        162f to 102f to (172f to 80f),
        146f to 90f to (156f to 68f),
        128f to 80f to (136f to 60f),
        178f to 120f to (154f to 122f),
        164f to 108f to (140f to 110f),
        148f to 94f to (124f to 96f),
        130f to 82f to (108f to 84f)
    )
    needles.forEach { (start, end) ->
        drawLine(
            color = FirMid,
            start = Offset(start.first, start.second),
            end = Offset(end.first, end.second),
            strokeWidth = 2.2f,
            cap = StrokeCap.Round
        )
    }

    drawFairyBulb(156f, 116f, 3f, GoldBright, bulb2)
    drawFairyBulb(104f, 122f, 3.5f, Starlight, bulb0)
    drawCircle(color = CrimsonAccent, radius = 4.5f, center = Offset(172f, 134f))
    drawCircle(color = GoldWarm, radius = 4f, center = Offset(142f, 126f))
}
