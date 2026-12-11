package com.nadinee.christmasgiftreveal

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.sin

@Composable
fun GiftBox(
    phase: GiftPhase,
    palette: BoxPalette,
    onTap: () -> Unit,
    onEmitParticles: () -> Unit,
    onRevealComplete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val infinite = rememberInfiniteTransition(label = "idle")
    val floatY by infinite.animateFloat(
        -7f, 7f, infiniteRepeatable(tween(1800, easing = FastOutSlowInEasing), RepeatMode.Reverse), "floatY"
    )
    val tiltDeg by infinite.animateFloat(
        -1.6f, 1.6f, infiniteRepeatable(tween(2200, easing = FastOutSlowInEasing), RepeatMode.Reverse), "tilt"
    )
    val haloScale by infinite.animateFloat(
        0.88f, 1.08f, infiniteRepeatable(tween(2000, easing = FastOutSlowInEasing), RepeatMode.Reverse), "halo"
    )
    val sparkleCycle by infinite.animateFloat(
        0f, 1f, infiniteRepeatable(tween(2400, easing = LinearEasing), RepeatMode.Restart), "sparkle"
    )

    val bounceX = remember { Animatable(1f) }
    val bounceY = remember { Animatable(1f) }
    val bounceOffsetY = remember { Animatable(0f) }

    LaunchedEffect(phase) {
        if (phase == GiftPhase.Opening) {
            bounceX.animateTo(1.08f, tween(110))
            bounceY.animateTo(0.90f, tween(110))
            bounceOffsetY.animateTo(10f, tween(90))
            bounceX.animateTo(0.94f, tween(150))
            bounceY.animateTo(1.08f, tween(150))
            bounceOffsetY.animateTo(-22f, tween(150))
            onEmitParticles()
            bounceX.animateTo(1f, tween(160))
            bounceY.animateTo(1f, tween(160))
            bounceOffsetY.animateTo(0f, tween(160))
            delay(260)
            onRevealComplete()
        } else if (phase == GiftPhase.Closed) {
            bounceX.snapTo(1f); bounceY.snapTo(1f); bounceOffsetY.snapTo(0f)
        }
    }

    val transition = updateTransition(phase, label = "unwrap")
    val bowLift by transition.animateFloat(transitionSpec = { tween(420) }, label = "bow") {
        if (it == GiftPhase.Closed) 0f else 1f
    }
    val lidLift by transition.animateFloat(transitionSpec = { tween(620, delayMillis = 120) }, label = "lid") {
        if (it == GiftPhase.Closed) 0f else 1f
    }
    val glowAlpha by transition.animateFloat(transitionSpec = { tween(550) }, label = "glow") {
        if (it == GiftPhase.Closed) 0f else 1f
    }
    val boxScale by transition.animateFloat(transitionSpec = { tween(550) }, label = "scale") {
        if (it == GiftPhase.Revealed) 0.84f else 1f
    }
    val boxDropY by transition.animateFloat(transitionSpec = { tween(550) }, label = "drop") {
        if (it == GiftPhase.Revealed) 95f else 0f
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(250.dp)
            .clickable(
                enabled = phase == GiftPhase.Closed,
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onTap
            )
    ) {
        Canvas(modifier = Modifier.size(260.dp)) {
            val c = Offset(size.width / 2f, size.height / 2f)
            val r = size.minDimension * 0.48f * haloScale
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(CardColors.Gold.copy(alpha = 0.32f), CardColors.Gold.copy(alpha = 0.08f), Color.Transparent),
                    center = c, radius = r
                ),
                radius = r, center = c
            )
            if (glowAlpha > 0.01f) {
                val beamR = size.minDimension * 0.55f
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(CardColors.GoldSoft.copy(0.75f * glowAlpha), CardColors.Gold.copy(0.32f * glowAlpha), Color.Transparent),
                        center = c, radius = beamR
                    ),
                    radius = beamR, center = c
                )
            }
        }

        Canvas(
            modifier = Modifier
                .size(210.dp)
                .graphicsLayer {
                    val idle = if (phase == GiftPhase.Closed) 1f else 0f
                    translationY = floatY * idle + bounceOffsetY.value + boxDropY
                    rotationZ = tiltDeg * idle
                    scaleX = bounceX.value * boxScale
                    scaleY = bounceY.value * boxScale
                }
        ) {
            val w = size.width; val h = size.height
            drawOval(CardColors.PineDeep.copy(0.6f), Offset(w * 0.16f, h * 0.86f), Size(w * 0.68f, h * 0.10f))

            val bodyL = w * 0.18f; val bodyT = h * 0.42f; val bodyW = w * 0.64f; val bodyH = h * 0.46f
            drawRoundRect(
                Brush.linearGradient(listOf(palette.bodyLight, palette.bodyDark), Offset(bodyL, bodyT), Offset(bodyL + bodyW, bodyT + bodyH)),
                Offset(bodyL, bodyT), Size(bodyW, bodyH), CornerRadius(18f, 18f)
            )
            drawRoundRect(Color.Black.copy(0.18f), Offset(bodyL + bodyW * 0.80f, bodyT), Size(bodyW * 0.20f, bodyH), CornerRadius(18f, 18f))
            drawRect(Color.Black.copy(0.22f), Offset(bodyL, bodyT), Size(bodyW, bodyH * 0.10f))

            val ribW = w * 0.12f; val ribX = (w - ribW) / 2f
            drawRect(Brush.verticalGradient(listOf(palette.ribbonLight, palette.ribbonDark)), Offset(ribX, bodyT), Size(ribW, bodyH))

            val lidA = (1f - lidLift).coerceIn(0f, 1f)
            if (lidA > 0.01f) {
                translate(left = lidLift * 24f, top = -lidLift * 140f) {
                    rotate(lidLift * 14f, Offset(w / 2f, h * 0.36f)) {
                        val lidL = w * 0.13f; val lidT = h * 0.30f; val lidW = w * 0.74f; val lidH = h * 0.14f
                        drawRoundRect(
                            Brush.linearGradient(listOf(palette.lidLight.copy(lidA), palette.lidDark.copy(lidA))),
                            Offset(lidL, lidT), Size(lidW, lidH), CornerRadius(14f, 14f)
                        )
                        drawRect(
                            Brush.verticalGradient(listOf(palette.ribbonLight.copy(lidA), palette.ribbonDark.copy(lidA))),
                            Offset(ribX, lidT), Size(ribW, lidH)
                        )
                    }
                }
            }

            val bowA = (1f - bowLift).coerceIn(0f, 1f)
            if (bowA > 0.01f) {
                translate(top = -bowLift * 55f) {
                    rotate(-bowLift * 15f, Offset(w / 2f, h * 0.28f)) {
                        val bowBrush = Brush.verticalGradient(listOf(palette.ribbonLight.copy(bowA), palette.ribbonDark.copy(bowA)))
                        val leftLoop = Path().apply {
                            moveTo(w * 0.48f, h * 0.30f)
                            cubicTo(w * 0.36f, h * 0.14f, w * 0.22f, h * 0.20f, w * 0.26f, h * 0.28f)
                            cubicTo(w * 0.30f, h * 0.33f, w * 0.42f, h * 0.31f, w * 0.48f, h * 0.30f)
                            close()
                        }
                        val rightLoop = Path().apply {
                            moveTo(w * 0.52f, h * 0.30f)
                            cubicTo(w * 0.64f, h * 0.14f, w * 0.78f, h * 0.20f, w * 0.74f, h * 0.28f)
                            cubicTo(w * 0.70f, h * 0.33f, w * 0.58f, h * 0.31f, w * 0.52f, h * 0.30f)
                            close()
                        }
                        drawPath(leftLoop, bowBrush); drawPath(rightLoop, bowBrush)
                        drawPath(leftLoop, palette.ribbonDark.copy(bowA), style = Stroke(2.5f))
                        drawPath(rightLoop, palette.ribbonDark.copy(bowA), style = Stroke(2.5f))
                        drawRoundRect(bowBrush, Offset(w * 0.445f, h * 0.245f), Size(w * 0.11f, h * 0.075f), CornerRadius(12f, 12f))
                    }
                }
            }

            if (phase == GiftPhase.Closed) {
                val a1 = sin(sparkleCycle * PI).toFloat().coerceIn(0f, 1f)
                val a2 = sin(((sparkleCycle + 0.35f) % 1f) * PI).toFloat().coerceIn(0f, 1f)
                val a3 = sin(((sparkleCycle + 0.7f) % 1f) * PI).toFloat().coerceIn(0f, 1f)
                drawSparkStar(Offset(w * 0.10f, h * 0.24f), 12f, sparkleCycle * 45f, CardColors.GoldSoft.copy(a1))
                drawSparkStar(Offset(w * 0.91f, h * 0.34f), 10f, -sparkleCycle * 45f, CardColors.Gold.copy(a2))
                drawSparkStar(Offset(w * 0.12f, h * 0.76f), 9f, sparkleCycle * 30f, CardColors.Cream.copy(a3))
            }
        }
    }
}
