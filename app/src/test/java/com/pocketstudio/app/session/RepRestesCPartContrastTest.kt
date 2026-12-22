package com.pocketstudio.app.session

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import androidx.core.graphics.ColorUtils
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.Project
import com.pocketstudio.model.SongPart
import com.pocketstudio.ui.ColorblindPalette
import com.pocketstudio.ui.Neon
import com.pocketstudio.ui.Palettes
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** REP-RESTES-C, PARTIE-CONTRASTE: « ×2 » and « OK » of a part's sheet read at 4.5:1 or more in every theme, « OK » before a length is typed too. */
@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class RepRestesCPartContrastTest(private val mode: String) {
    companion object {
        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0}")
        fun modes() = listOf(arrayOf("Studio"), arrayOf("Dark"), arrayOf("Colorblind"))
    }

    @get:Rule
    val compose = createComposeRule()

    private fun show() {
        val p = Project(drums = DrumPattern().toggle(0, 0)).sanitized().let { it.copy(song = listOf(SongPart(0, 2))).sanitized() }
        val palette = when (mode) { "Dark" -> Palettes.Dark; "Colorblind" -> ColorblindPalette; else -> Palettes.Studio }
        compose.setContent {
            PocketStudioTheme(palette) { Box(Modifier.fillMaxSize().background(Neon.Surface)) { PartSheetContent(partSheetUi(p, 0)!!, onIntent = {}, close = {}) } }
        }
        compose.waitForIdle()
    }

    /** The button's pixels: its paper is the colour seen most, its ink the one furthest from it. */
    private fun contrast(tag: String): Double {
        compose.onNodeWithTag(tag).performScrollTo()
        compose.waitForIdle()
        val map = compose.onNodeWithTag(tag).captureToImage().toPixelMap()
        val seen = HashMap<Int, Int>()
        for (y in 0 until map.height) for (x in 0 until map.width) seen.merge(map[x, y].toArgb() or 0xFF000000.toInt(), 1, Int::plus)
        val paper = seen.maxByOrNull { it.value }!!.key
        return seen.keys.maxOf { ColorUtils.calculateContrast(it, paper) }
    }

    private fun reads(what: String, tag: String) = contrast(tag).let { assertTrue("$mode, $what: $it", it >= 4.5) }

    @Test
    fun doubleReads() {
        show()
        reads("×2", "part_double")
    }

    @Test
    fun okReadsBeforeAndAfterALengthIsTyped() {
        show()
        reads("OK, nothing typed", "part_bars_ok")
        compose.onNodeWithTag("part_bars_field").performTextReplacement("7")
        compose.waitForIdle()
        reads("OK, 7 typed", "part_bars_ok")
    }
}
