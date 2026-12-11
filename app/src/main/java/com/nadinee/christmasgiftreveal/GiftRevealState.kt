package com.nadinee.christmasgiftreveal

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import kotlin.random.Random

enum class GiftPhase { Closed, Opening, Revealed }

data class BoxPalette(
    val label: String,
    val bodyLight: Color,
    val bodyDark: Color,
    val lidLight: Color,
    val lidDark: Color,
    val ribbonLight: Color,
    val ribbonDark: Color
)

object CardColors {
    val PineDeep = Color(0xFF052017)
    val PineBase = Color(0xFF0E2920)
    val PineSurface = Color(0xFF1B352C)
    val Burgundy = Color(0xFF7B1E26)
    val BurgundyBright = Color(0xFFA23B41)
    val Gold = Color(0xFFE5B94C)
    val GoldSoft = Color(0xFFFFDF99)
    val Cream = Color(0xFFFAF3E4)
    val Ink = Color(0xFF1E1C13)
}

val BoxPalettes = listOf(
    BoxPalette(
        label = "Crimson Velvet",
        bodyLight = Color(0xFFA23B41),
        bodyDark = Color(0xFF5C1319),
        lidLight = Color(0xFFB8474D),
        lidDark = Color(0xFF7B1E26),
        ribbonLight = Color(0xFFFFDF99),
        ribbonDark = Color(0xFFB28B20)
    ),
    BoxPalette(
        label = "Emerald Pine",
        bodyLight = Color(0xFF314C42),
        bodyDark = Color(0xFF0E2920),
        lidLight = Color(0xFF496459),
        lidDark = Color(0xFF1B352C),
        ribbonLight = Color(0xFFFFDF99),
        ribbonDark = Color(0xFFB28B20)
    ),
    BoxPalette(
        label = "Ivory & Gold",
        bodyLight = Color(0xFFFAF3E4),
        bodyDark = Color(0xFFD9D0BE),
        lidLight = Color(0xFFFFF9ED),
        lidDark = Color(0xFFEAE2D0),
        ribbonLight = Color(0xFFC25357),
        ribbonDark = Color(0xFF7B1E26)
    )
)

val WishesList = listOf(
    "May your days be filled with warmth and magic!",
    "A little more happiness is coming your way!",
    "May all your wishes find their way home!",
    "More adventures, more laughter, more magic!",
    "Your best moments are still ahead!",
    "May this winter bring you something wonderful!"
)

@Stable
class GiftRevealStateHolder {
    var phase by mutableStateOf(GiftPhase.Closed)
        private set
    var paletteIndex by mutableIntStateOf(0)
        private set
    var activeWish by mutableStateOf(WishesList.first())
        private set
    var soundOn by mutableStateOf(true)
        private set
    var burstId by mutableIntStateOf(0)
        private set

    private var previousWishIndex = -1

    val currentPalette: BoxPalette
        get() = BoxPalettes[paletteIndex % BoxPalettes.size]

    fun toggleSound() { soundOn = !soundOn }

    fun switchBoxPalette() {
        if (phase == GiftPhase.Closed) {
            paletteIndex = (paletteIndex + 1) % BoxPalettes.size
        }
    }

    fun startOpening() {
        if (phase != GiftPhase.Closed) return
        var nextIndex = Random.nextInt(WishesList.size)
        if (nextIndex == previousWishIndex) {
            nextIndex = (nextIndex + 1) % WishesList.size
        }
        previousWishIndex = nextIndex
        activeWish = WishesList[nextIndex]
        phase = GiftPhase.Opening
    }

    fun emitParticles() { burstId++ }

    fun finishOpening() {
        if (phase == GiftPhase.Opening) phase = GiftPhase.Revealed
    }

    fun prepareNextGift() {
        if (phase != GiftPhase.Revealed) return
        phase = GiftPhase.Closed
        paletteIndex = (paletteIndex + 1) % BoxPalettes.size
    }
}
