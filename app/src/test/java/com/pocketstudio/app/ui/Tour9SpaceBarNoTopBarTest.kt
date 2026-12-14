package com.pocketstudio.app.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import com.pocketstudio.ui.Neon
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import kotlin.math.abs

/**
 * Tour 9, T33: a short accent bar sat on the bottom bar's top edge, read as a line under « Plus » (the strip just above),
 * not as the chosen space's mark (the chosen entry has its own pill). No accent bar on that edge any more, whichever
 * entry is chosen, on a phone and on a tablet.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class Tour9SpaceBarNoTopBarTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    @Config(qualifiers = "w392dp-h852dp")
    fun noAccentBarOnThePhonesBottomBar() = check()

    @Test
    @Config(qualifiers = "w800dp-h1280dp")
    fun noAccentBarOnATabletsBottomBar() = check()

    private fun check() {
        var accent = Color.Unspecified
        var chosen by mutableIntStateOf(0)
        compose.setContent {
            PocketStudioTheme {
                accent = Neon.Cyan
                SpaceBar(listOf("Mon morceau", "Rythme", "Clavier", "Mix", "Partager").mapIndexed { i, l ->
                    NavEntry("t$i", l, l, Icons.Filled.Star, i == chosen) {}
                })
            }
        }
        val hits = ArrayList<String>()
        for (c in 0 until 5) {
            chosen = c
            compose.mainClock.advanceTimeBy(1000)
            compose.waitForIdle()
            val img = compose.onNodeWithTag("space_bar").captureToImage().toPixelMap()
            val a = Color(accent.toArgb())
            val rows = (4 * compose.density.density).toInt()
            var n = 0
            for (y in 0 until rows) for (x in 0 until img.width) {
                val p = img[x, y]
                if (abs(p.red - a.red) < 0.12f && abs(p.green - a.green) < 0.12f && abs(p.blue - a.blue) < 0.12f) n++
            }
            if (n > 0) hits += "entry $c chosen: $n accent pixels on the top edge"
        }
        assertTrue(hits.joinToString("\n"), hits.isEmpty())
    }
}
