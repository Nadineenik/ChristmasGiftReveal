package com.nadinee.christmasgiftreveal

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun WishCard(visible: Boolean, wishText: String, modifier: Modifier = Modifier) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(450)) + slideInVertically(tween(500)) { it / 3 } + scaleIn(tween(500), 0.88f),
        exit = fadeOut(tween(260)),
        modifier = modifier
    ) {
        Surface(
            color = CardColors.Cream,
            contentColor = CardColors.Ink,
            shape = RoundedCornerShape(22.dp),
            border = BorderStroke(2.dp, CardColors.Gold),
            shadowElevation = 18.dp,
            modifier = Modifier.widthIn(max = 320.dp).fillMaxWidth()
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 22.dp)
            ) {
                Canvas(modifier = Modifier.size(22.dp)) {
                    drawSparkStar(Offset(size.width / 2f, size.height / 2f), size.minDimension * 0.45f, 0f, CardColors.Burgundy)
                }
                Text(
                    text = "YOUR CHRISTMAS WISH",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.6.sp,
                    color = CardColors.Burgundy
                )
                Text(
                    text = wishText,
                    fontFamily = FontFamily.Serif,
                    fontSize = 22.sp,
                    lineHeight = 29.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = CardColors.Ink,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}
