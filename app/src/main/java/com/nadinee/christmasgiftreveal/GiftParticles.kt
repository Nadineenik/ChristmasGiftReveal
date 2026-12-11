package com.nadinee.christmasgiftreveal

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.IntSize
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private data class SnowDot(var x: Float, var y: Float, val r: Float, val vy: Float, val vx: Float, val a: Float)
private data class BurstSpark(
    var x: Float, var y: Float, var vx: Float, var vy: Float,
    val size: Float, val color: Color, var alpha: Float,
    val decay: Float, var rot: Float, val spin: Float, val star: Boolean
)

private val SparkPalette = listOf(
    CardColors.GoldSoft, CardColors.Gold, CardColors.Cream, CardColors.BurgundyBright, Color.White
)

@Composable
fun GiftParticles(burstId: Int, modifier: Modifier = Modifier) {
    var area by remember { mutableStateOf(IntSize.Zero) }
    val snow = remember { mutableStateListOf<SnowDot>() }
    val sparks = remember { mutableStateListOf<BurstSpark>() }
    var tick by remember { mutableLongStateOf(0L) }

    LaunchedEffect(area) {
        if (area.width > 0 && area.height > 0 && snow.isEmpty()) {
            repeat(34) {
                snow += SnowDot(
                    x = Random.nextFloat() * area.width,
                    y = Random.nextFloat() * area.height,
                    r = 2f + Random.nextFloat() * 4f,
                    vy = 0.7f + Random.nextFloat() * 1.3f,
                    vx = (Random.nextFloat() - 0.5f) * 0.6f,
                    a = 0.25f + Random.nextFloat() * 0.55f
                )
            }
        }
    }

    LaunchedEffect(burstId) {
        if (burstId > 0 && area.width > 0 && area.height > 0) {
            val cx = area.width / 2f
            val cy = area.height * 0.48f
            repeat(46) {
                val angle = -PI / 2.0 + (Random.nextDouble() - 0.5) * PI * 1.35
                val speed = 6f + Random.nextFloat() * 13f
                sparks += BurstSpark(
                    x = cx + (Random.nextFloat() - 0.5f) * 40f,
                    y = cy + (Random.nextFloat() - 0.5f) * 28f,
                    vx = (cos(angle) * speed).toFloat(),
                    vy = (sin(angle) * speed).toFloat() - 3f,
                    size = 7f + Random.nextFloat() * 9f,
                    color = SparkPalette.random(),
                    alpha = 1f,
                    decay = 0.013f + Random.nextFloat() * 0.01f,
                    rot = Random.nextFloat() * 360f,
                    spin = (Random.nextFloat() - 0.5f) * 9f,
                    star = Random.nextBoolean()
                )
            }
        }
    }

    LaunchedEffect(area) {
        if (area.width == 0 || area.height == 0) return@LaunchedEffect
        while (true) {
            withFrameNanos { nanos ->
                val w = area.width.toFloat()
                val h = area.height.toFloat()
                for (d in snow) {
                    d.y += d.vy
                    d.x += d.vx + sin(d.y * 0.015f) * 0.3f
                    if (d.y > h + 8f) { d.y = -8f; d.x = Random.nextFloat() * w }
                    if (d.x > w + 8f) d.x = -8f
                    if (d.x < -8f) d.x = w + 8f
                }
                for (i in sparks.indices.reversed()) {
                    val s = sparks[i]
                    s.x += s.vx; s.y += s.vy; s.vy += 0.27f
                    s.rot += s.spin; s.alpha -= s.decay
                    if (s.alpha <= 0f) sparks.removeAt(i)
                }
                tick = nanos
            }
        }
    }

    Canvas(modifier = modifier.fillMaxSize().onSizeChanged { area = it }) {
        @Suppress("UNUSED_VARIABLE") val frame = tick
        snow.forEach { drawCircle(CardColors.Cream.copy(alpha = it.a), it.r, Offset(it.x, it.y)) }
        sparks.forEach { s ->
            val c = s.color.copy(alpha = s.alpha.coerceIn(0f, 1f))
            if (s.star) drawSparkStar(Offset(s.x, s.y), s.size, s.rot, c)
            else rotate(s.rot, Offset(s.x, s.y)) {
                drawRect(c, Offset(s.x - s.size / 2f, s.y - s.size * 0.28f), Size(s.size, s.size * 0.56f))
            }
        }
    }
}

fun DrawScope.drawSparkStar(center: Offset, radius: Float, rotationDeg: Float, color: Color) {
    val path = Path().apply {
        val inner = radius * 0.36f
        for (i in 0 until 4) {
            val a = i * (PI / 2.0)
            val b = a + PI / 4.0
            val ox = center.x + cos(a).toFloat() * radius
            val oy = center.y + sin(a).toFloat() * radius
            val ix = center.x + cos(b).toFloat() * inner
            val iy = center.y + sin(b).toFloat() * inner
            if (i == 0) moveTo(ox, oy) else lineTo(ox, oy)
            lineTo(ix, iy)
        }
        close()
    }
    rotate(rotationDeg, pivot = center) { drawPath(path, color) }
}
