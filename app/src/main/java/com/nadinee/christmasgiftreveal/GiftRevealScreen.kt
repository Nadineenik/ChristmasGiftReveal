package com.nadinee.christmasgiftreveal

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

@Composable
fun GiftRevealScreen(
    controller: GiftRevealStateHolder = remember { GiftRevealStateHolder() }
) {
    val scope = rememberCoroutineScope()
    val triggerOpen: () -> Unit = {
        if (controller.phase == GiftPhase.Closed) {
            controller.startOpening()
            if (controller.soundOn) {
                scope.launch { playHolidayChime() }
            }
        }
    }

    val twinkleTransition = rememberInfiniteTransition(label = "stars")
    val starPulse by twinkleTransition.animateFloat(
        0.35f, 1f, infiniteRepeatable(tween(1500, easing = FastOutSlowInEasing), RepeatMode.Reverse), "starPulse"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CardColors.PineBase)
    ) {
        // Снег и праздничные частицы
        GiftParticles(burstId = controller.burstId)

        // Внутренняя золотая рамка открытки
        Box(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .padding(12.dp)
                .border(1.dp, CardColors.Gold.copy(alpha = 0.30f), RoundedCornerShape(24.dp))
        )

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .padding(horizontal = 24.dp, vertical = 24.dp)
        ) {
            // Верхняя панель: вариант упаковки и кнопка звука
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Surface(
                    onClick = { controller.switchBoxPalette() },
                    enabled = controller.phase == GiftPhase.Closed,
                    color = CardColors.PineSurface,
                    shape = CircleShape,
                    border = BorderStroke(1.dp, CardColors.Gold)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Canvas(modifier = Modifier.size(14.dp)) {
                            drawSparkStar(Offset(size.width / 2f, size.height / 2f), size.minDimension * 0.48f, 0f, CardColors.GoldSoft)
                        }
                        Text(
                            text = controller.currentPalette.label,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = CardColors.GoldSoft
                        )
                    }
                }

                Surface(
                    onClick = { controller.toggleSound() },
                    color = CardColors.PineSurface,
                    shape = CircleShape,
                    border = BorderStroke(1.dp, CardColors.Gold),
                    modifier = Modifier.size(42.dp)
                ) {
                    SoundIconCanvas(enabled = controller.soundOn)
                }
            }

            // Заголовок и звёздочки
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(bottom = 6.dp)
                ) {
                    StarBadge(alpha = starPulse, sizeDp = 14)
                    StarBadge(alpha = 1.25f - starPulse * 0.6f, sizeDp = 10)
                    StarBadge(alpha = starPulse, sizeDp = 14)
                }

                Text(
                    text = "CHRISTMAS GIFT REVEAL",
                    fontFamily = FontFamily.Serif,
                    fontSize = 27.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.5.sp,
                    color = CardColors.GoldSoft,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "A little surprise is waiting for you",
                    fontSize = 14.sp,
                    color = CardColors.Cream.copy(alpha = 0.88f),
                    textAlign = TextAlign.Center
                )
            }

            // Центральная сцена: коробка + карточка пожелания
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                GiftBox(
                    phase = controller.phase,
                    palette = controller.currentPalette,
                    onTap = triggerOpen,
                    onEmitParticles = { controller.emitParticles() },
                    onRevealComplete = { controller.finishOpening() },
                    modifier = Modifier.align(Alignment.Center)
                )

                WishCard(
                    visible = controller.phase == GiftPhase.Revealed,
                    wishText = controller.activeWish,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(bottom = 86.dp)
                )
            }

            // Нижняя зона с подсказкой и кнопкой
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.padding(bottom = 6.dp)
            ) {
                AnimatedContent(
                    targetState = controller.phase == GiftPhase.Revealed,
                    label = "hint"
                ) { revealed ->
                    Text(
                        text = if (revealed) "A warm wish just for you" else "Tap the gift to reveal your surprise",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = CardColors.GoldSoft,
                        textAlign = TextAlign.Center
                    )
                }

                Button(
                    onClick = {
                        if (controller.phase == GiftPhase.Revealed) controller.prepareNextGift()
                        else triggerOpen()
                    },
                    enabled = controller.phase != GiftPhase.Opening,
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CardColors.BurgundyBright,
                        contentColor = Color.White,
                        disabledContainerColor = CardColors.BurgundyBright.copy(alpha = 0.7f),
                        disabledContentColor = Color.White
                    ),
                    border = BorderStroke(1.dp, CardColors.Gold),
                    contentPadding = PaddingValues(horizontal = 32.dp, vertical = 14.dp)
                ) {
                    Text(
                        text = if (controller.phase == GiftPhase.Revealed) "Open another gift" else "Open Gift",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun StarBadge(alpha: Float, sizeDp: Int) {
    Canvas(modifier = Modifier.size(sizeDp.dp)) {
        drawSparkStar(
            center = Offset(size.width / 2f, size.height / 2f),
            radius = size.minDimension / 2f,
            rotationDeg = 0f,
            color = CardColors.GoldSoft.copy(alpha = alpha.coerceIn(0.25f, 1f))
        )
    }
}

@Composable
private fun SoundIconCanvas(enabled: Boolean) {
    Canvas(modifier = Modifier.fillMaxSize().padding(11.dp)) {
        val w = size.width; val h = size.height
        val speaker = Path().apply {
            moveTo(w * 0.15f, h * 0.38f)
            lineTo(w * 0.35f, h * 0.38f)
            lineTo(w * 0.56f, h * 0.18f)
            lineTo(w * 0.56f, h * 0.82f)
            lineTo(w * 0.35f, h * 0.62f)
            lineTo(w * 0.15f, h * 0.62f)
            close()
        }
        drawPath(speaker, CardColors.GoldSoft)
        if (enabled) {
            drawArc(
                color = CardColors.GoldSoft, startAngle = -45f, sweepAngle = 90f, useCenter = false,
                topLeft = Offset(w * 0.50f, h * 0.25f), size = androidx.compose.ui.geometry.Size(w * 0.36f, h * 0.50f),
                style = Stroke(width = 3.2f, cap = StrokeCap.Round)
            )
        } else {
            drawLine(CardColors.GoldSoft, Offset(w * 0.68f, h * 0.34f), Offset(w * 0.90f, h * 0.66f), 3.2f, StrokeCap.Round)
            drawLine(CardColors.GoldSoft, Offset(w * 0.90f, h * 0.34f), Offset(w * 0.68f, h * 0.66f), 3.2f, StrokeCap.Round)
        }
    }
}
