package com.org.debrebirhan.eventpulse.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.org.debrebirhan.eventpulse.R
import kotlinx.coroutines.launch

/**
 * Animated Logo component matching the exact app icon (ic_app_logo.png).
 * It first animates the stroke outline of the event tent canopy, dining table, chairs, balloons,
 * and base crescent swoosh drawing themselves, then fills into the exact app icon logo.
 */
@Composable
fun AnimatedLogo(
    modifier: Modifier = Modifier,
    size: Dp = 200.dp,
    strokeColor: Color = MaterialTheme.colorScheme.primary,
    accentColor: Color = MaterialTheme.colorScheme.secondary,
    onAnimationEnd: () -> Unit = {}
) {
    // Animation progress states
    val strokeAnimatable = remember { Animatable(0f) }
    val fillAnimatable = remember { Animatable(0f) }
    val scaleAnimatable = remember { Animatable(0.85f) }

    LaunchedEffect(Unit) {
        // 1. Stroke Draw Phase (Sequential path outline tracing)
        strokeAnimatable.animateTo(
            targetValue = 1f,
            animationSpec = tween(
                durationMillis = 1500,
                easing = FastOutSlowInEasing
            )
        )

        // 2. Fill Phase + Elastic Spring Pulse
        launch {
            scaleAnimatable.animateTo(
                targetValue = 1.08f,
                animationSpec = tween(durationMillis = 350, easing = FastOutSlowInEasing)
            )
            scaleAnimatable.animateTo(
                targetValue = 1.0f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessLow
                )
            )
        }

        fillAnimatable.animateTo(
            targetValue = 1f,
            animationSpec = tween(
                durationMillis = 600,
                easing = LinearEasing
            )
        )

        onAnimationEnd()
    }

    val strokeProgress = strokeAnimatable.value
    val fillProgress = fillAnimatable.value
    val scaleFactor = scaleAnimatable.value

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        // 1. Vector Stroke Drawing Canvas (Event Tent, Table, Chairs, Balloons & Base Swoosh)
        Canvas(
            modifier = Modifier.fillMaxSize()
        ) {
            val pathMeasure = PathMeasure()
            val logoPaths = createLogoPaths()

            // Measure total length of all paths for smooth sequential stroke animation
            val pathLengths = logoPaths.map { path ->
                pathMeasure.setPath(path, false)
                pathMeasure.length
            }
            val totalLength = pathLengths.sum()
            val currentDist = totalLength * strokeProgress.coerceIn(0f, 1f)

            val canvasWidth = this.size.width
            val canvasHeight = this.size.height

            scale(
                scaleX = (canvasWidth / 200f) * scaleFactor,
                scaleY = (canvasHeight / 200f) * scaleFactor,
                pivot = Offset(canvasWidth / 2f, canvasHeight / 2f)
            ) {
                var accumulatedLength = 0f

                logoPaths.forEachIndexed { index, path ->
                    val pathLen = pathLengths[index]
                    val startDist = accumulatedLength
                    val endDist = accumulatedLength + pathLen

                    if (currentDist > startDist) {
                        val pathDist = (currentDist - startDist).coerceAtMost(pathLen)
                        val pProgress = (pathDist / pathLen).coerceIn(0f, 1f)

                        pathMeasure.setPath(path, false)
                        val segmentPath = Path()
                        pathMeasure.getSegment(0f, pathLen * pProgress, segmentPath, true)

                        val isBalloonOrSparkle = index >= 7
                        val drawColor = if (isBalloonOrSparkle) accentColor else strokeColor
                        val widthPx = if (index == 0 || index == 1) 4.5f else 3.5f

                        drawPath(
                            path = segmentPath,
                            color = drawColor,
                            style = Stroke(
                                width = widthPx,
                                cap = StrokeCap.Round,
                                join = StrokeJoin.Round
                            )
                        )
                    }
                    accumulatedLength = endDist
                }
            }
        }

        // 2. Exact App Icon Logo (ic_app_logo.png) Fade-In Fill Overlay
        if (fillProgress > 0f) {
            Image(
                painter = painterResource(id = R.drawable.ic_app_logo),
                contentDescription = "HahuEvents Logo",
                colorFilter = ColorFilter.tint(strokeColor),
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        alpha = fillProgress
                        scaleX = scaleFactor
                        scaleY = scaleFactor
                    }
            )
        }
    }
}

/**
 * Creates precise vector paths corresponding to the actual HahuEvents logo (ic_app_logo.png):
 * 0: Base Crescent Swoosh
 * 1: Main Event Tent Canopy & Drapes
 * 2: Inner Arch Line
 * 3: Dining Table & Scalloped Tablecloth
 * 4: Flower Vase & Blossoms
 * 5: Left Event Chair
 * 6: Right Event Chair
 * 7: Overhead Balloons & Strings
 * 8: Sparkles & Dots
 */
private fun createLogoPaths(): List<Path> {
    // 0. Bottom Crescent Base Swoosh
    val swooshPath = Path().apply {
        moveTo(35f, 160f)
        cubicTo(60f, 188f, 140f, 188f, 165f, 160f)
        cubicTo(145f, 196f, 55f, 196f, 35f, 160f)
        close()
    }

    // 1. Main Event Tent Canopy & Drapes
    val tentPath = Path().apply {
        // Left Drape
        moveTo(100f, 55f)
        cubicTo(70f, 75f, 40f, 85f, 25f, 90f)
        cubicTo(22f, 115f, 35f, 145f, 50f, 155f)
        cubicTo(35f, 130f, 45f, 105f, 65f, 98f)
        cubicTo(85f, 92f, 95f, 75f, 100f, 55f)
        close()

        // Right Drape
        moveTo(100f, 55f)
        cubicTo(130f, 75f, 160f, 85f, 175f, 90f)
        cubicTo(178f, 115f, 165f, 145f, 150f, 155f)
        cubicTo(165f, 130f, 155f, 105f, 135f, 98f)
        cubicTo(115f, 92f, 105f, 75f, 100f, 55f)
        close()
    }

    // 2. Inner Arch under Canopy
    val archPath = Path().apply {
        moveTo(40f, 130f)
        cubicTo(60f, 95f, 140f, 95f, 160f, 130f)
    }

    // 3. Dining Table & Scalloped Tablecloth
    val tablePath = Path().apply {
        // Table Top Ellipse
        moveTo(65f, 130f)
        cubicTo(65f, 122f, 135f, 122f, 135f, 130f)
        cubicTo(135f, 136f, 65f, 136f, 65f, 130f)
        close()

        // Table Body & Scalloped Hem
        moveTo(67f, 132f)
        lineTo(68f, 152f)
        cubicTo(73f, 160f, 78f, 160f, 83f, 152f)
        cubicTo(88f, 160f, 93f, 160f, 98f, 152f)
        cubicTo(103f, 160f, 108f, 160f, 113f, 152f)
        cubicTo(118f, 160f, 123f, 160f, 128f, 152f)
        cubicTo(131f, 158f, 133f, 155f, 133f, 132f)
    }

    // 4. Flower Vase & Flowers
    val flowerPath = Path().apply {
        // Vase
        moveTo(96f, 126f)
        quadraticTo(93f, 116f, 96f, 112f)
        quadraticTo(100f, 109f, 104f, 112f)
        quadraticTo(107f, 116f, 104f, 126f)
        close()

        // Flower Blossoms
        addOval(Rect(96f, 97f, 104f, 105f))
        addOval(Rect(88f, 102f, 95f, 109f))
        addOval(Rect(105f, 102f, 112f, 109f))
    }

    // 5. Left Event Chair
    val leftChairPath = Path().apply {
        moveTo(53f, 115f)
        lineTo(48f, 155f)
        moveTo(60f, 115f)
        lineTo(58f, 155f)
        moveTo(51f, 115f)
        lineTo(61f, 115f)
        moveTo(50f, 128f)
        lineTo(60f, 128f)
    }

    // 6. Right Event Chair
    val rightChairPath = Path().apply {
        moveTo(147f, 115f)
        lineTo(152f, 155f)
        moveTo(140f, 115f)
        lineTo(142f, 155f)
        moveTo(139f, 115f)
        lineTo(149f, 115f)
        moveTo(140f, 128f)
        lineTo(150f, 128f)
    }

    // 7. Overhead Balloons & Strings
    val balloonsPath = Path().apply {
        // Center Balloon
        addOval(Rect(91f, 12f, 109f, 34f))
        moveTo(100f, 34f)
        quadraticTo(97f, 40f, 100f, 48f)

        // Left Balloon
        addOval(Rect(50f, 35f, 66f, 55f))
        moveTo(58f, 55f)
        quadraticTo(55f, 62f, 58f, 70f)

        // Right Balloon
        addOval(Rect(134f, 35f, 150f, 55f))
        moveTo(142f, 55f)
        quadraticTo(145f, 62f, 142f, 70f)
    }

    // 8. Sparkles & Confetti Dots
    val sparklesPath = Path().apply {
        // Left Sparkle
        moveTo(83f, 38f)
        quadraticTo(83f, 42f, 87f, 42f)
        quadraticTo(83f, 42f, 83f, 46f)
        quadraticTo(83f, 42f, 79f, 42f)
        quadraticTo(83f, 42f, 83f, 38f)

        // Right Sparkle
        moveTo(117f, 38f)
        quadraticTo(117f, 42f, 121f, 42f)
        quadraticTo(117f, 42f, 117f, 46f)
        quadraticTo(117f, 42f, 113f, 42f)
        quadraticTo(117f, 42f, 117f, 38f)

        // Confetti Dots
        addOval(Rect(37f, 52f, 41f, 56f))
        addOval(Rect(29f, 72f, 33f, 76f))
        addOval(Rect(159f, 52f, 163f, 56f))
        addOval(Rect(167f, 72f, 171f, 76f))
    }

    return listOf(
        swooshPath,
        tentPath,
        archPath,
        tablePath,
        flowerPath,
        leftChairPath,
        rightChairPath,
        balloonsPath,
        sparklesPath
    )
}
