package com.pocketstudio.app.rhythm

import com.pocketstudio.app.mixer.automationValueText
import com.pocketstudio.model.AutoTarget
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.LayoutDirection
import com.pocketstudio.ui.PocketStudioTheme
import com.pocketstudio.ui.PanSlider
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.text.Bidi

/** Lot REP-MIX, T12-28: in Arabic the pan's side is read before its figure (« L 30 », never « 30 L »). */
@RunWith(RobolectricTestRunner::class)
class RepMixPanArabicTest {
    @get:Rule
    val compose = createComposeRule()

    @After
    fun tearDown() { I18n.lang = Lang.FR }

    /** [s] as drawn from left to right in a right-to-left line, without the invisible marks. */
    private fun drawn(s: String): String {
        val bidi = Bidi(s, Bidi.DIRECTION_RIGHT_TO_LEFT)
        val runs = (0 until bidi.runCount).map { i ->
            val run = s.substring(bidi.getRunStart(i), bidi.getRunLimit(i))
            // Figures keep their own order, even alone in the line.
            if (bidi.getRunLevel(i) % 2 == 1) run.reversed() else run
        }
        val levels = ByteArray(runs.size) { bidi.getRunLevel(it).toByte() }
        val order: Array<Any> = Array(runs.size) { runs[it] }
        Bidi.reorderVisually(levels, 0, order, 0, runs.size)
        return order.joinToString("").filterNot { it in '\u2066'..'\u2069' || it == '\u200E' || it == '\u200F' }.trim()
    }

    private fun target(v: Float) = automationValueText(AutoTarget(AutoTarget.PAN, 0), v, emptyList(), emptyList())

    @Test
    fun theSideIsReadBeforeTheFigure() {
        I18n.lang = Lang.entries.first { it.code == "ar" }
        fun figure(n: Int) = String.format(I18n.lang.locale, "%d", n)
        assertEquals("L ${figure(30)}", drawn(panLabel(-0.3f)))
        assertEquals("R ${figure(45)}", drawn(panLabel(0.45f)))
        assertEquals("L ${figure(100)}", drawn(target(0f)))
        assertEquals("R ${figure(100)}", drawn(target(1f)))
        // Inside an Arabic sentence too.
        assertEquals("L ${figure(30)}", drawn("بان " + panLabel(-0.3f)).substringBefore(" ناب").trim())
    }

    /** The slider keeps the ears' sides in a right-to-left screen: its left end is « L », like the word says. */
    @Test
    fun theSliderKeepsItsSides() {
        I18n.lang = Lang.entries.first { it.code == "ar" }
        var pan by androidx.compose.runtime.mutableFloatStateOf(0f)
        compose.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                PocketStudioTheme { PanSlider(pan, { pan = it }, Modifier.testTag("pan")) }
            }
        }
        // The right first: at a test's time zero, a touch near the left end reads as the second of two (back to the centre).
        compose.onNodeWithTag("pan").performTouchInput { click(androidx.compose.ui.geometry.Offset(width * 0.8f, height / 2f)) }
        compose.waitForIdle()
        assertTrue("the right of the slider: $pan", pan > 0.3f && "R" in panLabel(pan))
        compose.onNodeWithTag("pan").performTouchInput { click(androidx.compose.ui.geometry.Offset(width * 0.2f, height / 2f)) }
        compose.waitForIdle()
        assertTrue("the left of the slider: $pan", pan < -0.3f && "L" in panLabel(pan))
    }
}
