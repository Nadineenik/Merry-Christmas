package com.nadinee.merrychristmas.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.IntSize
import com.nadinee.merrychristmas.ui.theme.CrimsonAccent
import com.nadinee.merrychristmas.ui.theme.CrimsonBright
import com.nadinee.merrychristmas.ui.theme.DarkPrimary
import com.nadinee.merrychristmas.ui.theme.FirMint
import com.nadinee.merrychristmas.ui.theme.FirSage
import com.nadinee.merrychristmas.ui.theme.GoldBright
import com.nadinee.merrychristmas.ui.theme.GoldWarm
import com.nadinee.merrychristmas.ui.theme.MidnightSky
import com.nadinee.merrychristmas.ui.theme.MidnightSkyCenter
import com.nadinee.merrychristmas.ui.theme.MidnightSkyLowest
import com.nadinee.merrychristmas.ui.theme.Starlight
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.pow
import kotlin.math.sin
import kotlin.random.Random

private const val MAX_PARTICLES = 240
private const val STAR_COUNT = 70
private const val DUST_COUNT = 22

private val GoldPalette = listOf(GoldBright, DarkPrimary, GoldWarm, Starlight)
private val CrimsonGoldPalette = listOf(GoldBright, DarkPrimary, CrimsonBright, CrimsonAccent)
private val FirGoldPalette = listOf(GoldBright, DarkPrimary, FirMint, FirSage)

internal data class Star(
    val x: Float,
    val y: Float,
    val radius: Float,
    val baseAlpha: Float,
    var phase: Float,
    val speed: Float,
    val isGold: Boolean
)

internal data class DustMote(
    var x: Float,
    var y: Float,
    val vx: Float,
    val vy: Float,
    val radius: Float,
    val alpha: Float
)

internal data class Rocket(
    var x: Float,
    var y: Float,
    val vx: Float,
    val vy: Float,
    val targetY: Float,
    val trail: ArrayDeque<Offset> = ArrayDeque(6)
)

internal data class FireworkParticle(
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    var alpha: Float,
    val decay: Float,
    val radius: Float,
    val color: Color,
    val gravity: Float = 0.042f,
    val drag: Float = 0.968f
)

internal data class FlashRipple(
    val x: Float,
    val y: Float,
    var radius: Float,
    val maxRadius: Float,
    var alpha: Float,
    val color: Color
)

@Stable
class FireworksController internal constructor() {
    internal var width: Float = 0f
    internal var height: Float = 0f
    internal var densityScale: Float = 1f

    internal val stars = ArrayList<Star>(STAR_COUNT)
    internal val dust = ArrayList<DustMote>(DUST_COUNT)
    internal val rockets = ArrayList<Rocket>()
    internal val particles = ArrayList<FireworkParticle>(MAX_PARTICLES)
    internal val ripples = ArrayList<FlashRipple>()

    private fun pickPalette(): List<Color> {
        val r = Random.nextFloat()
        return when {
            r < 0.62f -> GoldPalette
            r < 0.82f -> CrimsonGoldPalette
            else -> FirGoldPalette
        }
    }

    internal fun resizeAndInit(newSize: IntSize, density: Float) {
        val w = newSize.width.toFloat()
        val h = newSize.height.toFloat()
        if (w <= 0f || h <= 0f) return
        if (w == width && h == height && stars.isNotEmpty()) return

        width = w
        height = h
        densityScale = density

        stars.clear()
        repeat(STAR_COUNT) {
            stars.add(
                Star(
                    x = Random.nextFloat() * w,
                    y = Random.nextFloat() * h * 0.88f,
                    radius = (0.6f + Random.nextFloat() * 1.4f) * densityScale,
                    baseAlpha = 0.25f + Random.nextFloat() * 0.55f,
                    phase = Random.nextFloat() * (PI.toFloat() * 2f),
                    speed = 0.015f + Random.nextFloat() * 0.025f,
                    isGold = Random.nextFloat() > 0.45f
                )
            )
        }

        dust.clear()
        repeat(DUST_COUNT) {
            dust.add(
                DustMote(
                    x = Random.nextFloat() * w,
                    y = Random.nextFloat() * h,
                    vx = (Random.nextFloat() - 0.5f) * 0.18f * densityScale,
                    vy = (-0.15f - Random.nextFloat() * 0.28f) * densityScale,
                    radius = (1.0f + Random.nextFloat() * 1.6f) * densityScale,
                    alpha = 0.18f + Random.nextFloat() * 0.35f
                )
            )
        }
    }

    fun launchBurst(position: Offset, isUserTap: Boolean = true) {
        launchBurst(position.x, position.y, isUserTap)
    }

    internal fun launchBurst(x: Float, y: Float, isUserTap: Boolean) {
        if (width <= 0f || height <= 0f) return
        val palette = pickPalette()
        val desiredCount = if (isUserTap) 38 else 28
        val available = MAX_PARTICLES - particles.size
        val spawnCount = max(0, minOf(desiredCount, available))

        ripples.add(
            FlashRipple(
                x = x,
                y = y,
                radius = 4f * densityScale,
                maxRadius = (if (isUserTap) 48f else 34f) * densityScale,
                alpha = if (isUserTap) 0.85f else 0.65f,
                color = palette.first()
            )
        )

        for (i in 0 until spawnCount) {
            val angle = (PI * 2.0 * i) / spawnCount + (Random.nextFloat() - 0.5f) * 0.22
            val baseSpeed = if (isUserTap) 1.8f else 1.4f
            val speedSpread = if (isUserTap) 3.4f else 2.7f
            val speed = (baseSpeed + Random.nextFloat() * speedSpread) * densityScale
            val color = palette[Random.nextInt(palette.size)]
            particles.add(
                FireworkParticle(
                    x = x,
                    y = y,
                    vx = (cos(angle) * speed).toFloat(),
                    vy = (sin(angle) * speed).toFloat(),
                    alpha = 1f,
                    decay = 0.013f + Random.nextFloat() * 0.012f,
                    radius = (1.4f + Random.nextFloat() * 1.8f) * densityScale,
                    color = color,
                    gravity = 0.042f * densityScale,
                    drag = 0.968f
                )
            )
        }
    }

    internal fun launchRocket(targetX: Float, targetY: Float) {
        if (width <= 0f || height <= 0f) return
        val startX = targetX + (Random.nextFloat() - 0.5f) * 36f * densityScale
        val startY = height - 10f * densityScale
        val dx = targetX - startX
        val dy = targetY - startY
        val steps = 26f
        rockets.add(
            Rocket(
                x = startX,
                y = startY,
                vx = dx / steps,
                vy = dy / steps,
                targetY = targetY
            )
        )
    }

    internal fun scheduleAutoFirework() {
        if (width <= 0f || height <= 0f) return
        val zoneIndex = Random.nextInt(4)
        val (xMin, xMax, yMin, yMax) = when (zoneIndex) {
            0 -> floatArrayOf(0.14f, 0.86f, 0.12f, 0.30f)
            1 -> floatArrayOf(0.12f, 0.30f, 0.34f, 0.62f)
            2 -> floatArrayOf(0.70f, 0.88f, 0.34f, 0.62f)
            else -> floatArrayOf(0.18f, 0.82f, 0.68f, 0.80f)
        }
        val tx = width * (xMin + Random.nextFloat() * (xMax - xMin))
        val ty = height * (yMin + Random.nextFloat() * (yMax - yMin))
        launchRocket(tx, ty)
    }

    internal fun step(dtScale: Float) {
        val w = width
        val h = height
        if (w <= 0f || h <= 0f) return

        // 1. Twinkling stars
        for (i in 0 until stars.size) {
            stars[i].phase += stars[i].speed * dtScale
        }

        // 2. Floating magic dust
        val margin = 10f * densityScale
        for (i in 0 until dust.size) {
            val d = dust[i]
            d.x += d.vx * dtScale
            d.y += d.vy * dtScale
            if (d.y < -margin) {
                d.y = h + margin
                d.x = Random.nextFloat() * w
            }
            if (d.x < -margin) d.x = w + margin
            if (d.x > w + margin) d.x = -margin
        }

        // 3. Rising rockets
        for (i in rockets.size - 1 downTo 0) {
            val r = rockets[i]
            if (r.trail.size >= 6) {
                r.trail.removeFirst()
            }
            r.trail.addLast(Offset(r.x, r.y))
            r.x += r.vx * dtScale
            r.y += r.vy * dtScale

            if (r.y <= r.targetY) {
                launchBurst(r.x, r.y, isUserTap = false)
                rockets.removeAt(i)
            }
        }

        // 4. Burst flash ripples
        val rippleAlphaStep = 0.045f * dtScale
        for (i in ripples.size - 1 downTo 0) {
            val rp = ripples[i]
            rp.radius += (rp.maxRadius - rp.radius) * (0.18f * dtScale).coerceAtMost(0.6f)
            rp.alpha -= rippleAlphaStep
            if (rp.alpha <= 0f) {
                ripples.removeAt(i)
            }
        }

        // 5. Firework particles
        for (i in particles.size - 1 downTo 0) {
            val p = particles[i]
            val dragFactor = p.drag.pow(dtScale)
            p.vx *= dragFactor
            p.vy = p.vy * dragFactor + p.gravity * dtScale
            p.x += p.vx * dtScale
            p.y += p.vy * dtScale
            p.alpha -= p.decay * dtScale

            if (p.alpha <= 0.02f) {
                particles.removeAt(i)
            }
        }
    }
}

@Composable
fun rememberFireworksController(): FireworksController {
    return remember { FireworksController() }
}

@Composable
fun FireworksCanvas(
    controller: FireworksController,
    modifier: Modifier = Modifier
) {
    var frameTick by remember { mutableLongStateOf(0L) }
    val density = androidx.compose.ui.platform.LocalDensity.current.density

    // Opening celebratory bursts matching Stitch HTML (350ms & 850ms)
    LaunchedEffect(controller) {
        delay(350L)
        if (controller.width > 0f && controller.height > 0f) {
            controller.launchBurst(
                controller.width * 0.24f,
                controller.height * 0.22f,
                isUserTap = false
            )
        }
        delay(500L)
        if (controller.width > 0f && controller.height > 0f) {
            controller.launchBurst(
                controller.width * 0.76f,
                controller.height * 0.24f,
                isUserTap = false
            )
        }
    }

    // Main 60fps-normalized animation loop
    LaunchedEffect(controller) {
        var lastFrameNanos = 0L
        var elapsedSinceAutoMs = 0f
        var nextIntervalMs = 1350f

        while (true) {
            withFrameNanos { frameNanos ->
                if (lastFrameNanos == 0L) {
                    lastFrameNanos = frameNanos
                }
                val dtNanos = frameNanos - lastFrameNanos
                lastFrameNanos = frameNanos

                val dtMs = (dtNanos / 1_000_000f).coerceIn(0f, 50f)
                val dtScale = (dtMs / 16.6667f).coerceIn(0.2f, 2.5f)

                elapsedSinceAutoMs += dtMs
                if (elapsedSinceAutoMs >= nextIntervalMs) {
                    elapsedSinceAutoMs = 0f
                    nextIntervalMs = 1300f + Random.nextFloat() * 1100f
                    controller.scheduleAutoFirework()
                }

                controller.step(dtScale)
                frameTick = frameNanos
            }
        }
    }

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .onSizeChanged { newSize ->
                controller.resizeAndInit(newSize, density)
            }
    ) {
        // Trigger redraw each animation frame
        @Suppress("UNUSED_EXPRESSION")
        frameTick

        // 0. Night-sky radial gradient backdrop
        val skyRadius = max(size.width, size.height) * 0.78f
        drawRect(
            brush = Brush.radialGradient(
                colorStops = arrayOf(
                    0.0f to MidnightSkyCenter,
                    0.58f to MidnightSky,
                    1.0f to MidnightSkyLowest
                ),
                center = Offset(size.width * 0.5f, size.height * 0.42f),
                radius = skyRadius
            ),
            size = Size(size.width, size.height)
        )

        // 1. Twinkling stars
        for (i in 0 until controller.stars.size) {
            val s = controller.stars[i]
            val alpha = (s.baseAlpha * (0.55f + 0.45f * sin(s.phase))).coerceIn(0f, 1f)
            val color = if (s.isGold) GoldBright else Starlight
            drawCircle(
                color = color.copy(alpha = alpha),
                radius = s.radius,
                center = Offset(s.x, s.y)
            )
        }

        // 2. Floating golden magic dust
        for (i in 0 until controller.dust.size) {
            val d = controller.dust[i]
            drawCircle(
                color = DarkPrimary.copy(alpha = d.alpha),
                radius = d.radius,
                center = Offset(d.x, d.y)
            )
        }

        // 3. Rising rockets & trails
        for (i in 0 until controller.rockets.size) {
            val r = controller.rockets[i]
            val trailSize = r.trail.size
            var tIndex = 0
            for (pt in r.trail) {
                val trailAlpha = ((tIndex + 1).toFloat() / max(1, trailSize)) * 0.55f
                drawCircle(
                    color = GoldBright.copy(alpha = trailAlpha),
                    radius = 1.5f * density,
                    center = pt
                )
                tIndex++
            }
            drawCircle(
                color = Starlight,
                radius = 2.2f * density,
                center = Offset(r.x, r.y)
            )
        }

        // 4. Burst flash ripples
        for (i in 0 until controller.ripples.size) {
            val rp = controller.ripples[i]
            drawCircle(
                color = rp.color.copy(alpha = (rp.alpha * 0.5f).coerceIn(0f, 1f)),
                radius = rp.radius,
                center = Offset(rp.x, rp.y),
                style = Stroke(width = 1.5f * density)
            )
        }

        // 5. Firework particles with additive glow
        for (i in 0 until controller.particles.size) {
            val p = controller.particles[i]
            val clampedAlpha = p.alpha.coerceIn(0f, 1f)
            drawCircle(
                color = p.color.copy(alpha = clampedAlpha * 0.22f),
                radius = p.radius * 2.4f,
                center = Offset(p.x, p.y),
                blendMode = BlendMode.Plus
            )
            drawCircle(
                color = p.color.copy(alpha = clampedAlpha),
                radius = p.radius,
                center = Offset(p.x, p.y),
                blendMode = BlendMode.Plus
            )
        }
    }
}
