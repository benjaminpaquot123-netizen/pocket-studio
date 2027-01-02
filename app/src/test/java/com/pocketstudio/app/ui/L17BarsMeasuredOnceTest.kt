package com.pocketstudio.app.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.dp
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Lot L17 (FIX-TE2 left): « Changer de mesure dans la barre de lecture ne refait pas ~100 mesures de texte quand rien ne tient. » */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp")
class L17BarsMeasuredOnceTest {
    @get:Rule val compose = createComposeRule()

    @Test
    fun aBarChangeDoesNotMeasureTheWordsAgain() {
        var bar by mutableIntStateOf(1)
        // A strip too short for any line: every choice is tried, at every size.
        barsMeasured = 0 // shared by every test of this sandbox: count this one's only
        compose.setContent { PocketStudioTheme { Box(Modifier.size(width = 40.dp, height = 4.dp)) { BarsFitting(bar, 84, Color.White) } } }
        compose.waitForIdle()
        val first = barsMeasured
        assertTrue("nothing fits: many measures the first time ($first)", first > 10)
        repeat(3) { bar++; compose.waitForIdle() }
        assertEquals("three bar changes measured the words again", first, barsMeasured)
    }
}
