package com.pocketstudio.app

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.graphics.toPixelMap
import com.github.takahirom.roborazzi.captureRoboImage
import com.pocketstudio.app.learn.GlossaryActions
import com.pocketstudio.app.learn.GlossaryPage
import com.pocketstudio.app.learn.GlossaryPlay
import com.pocketstudio.ui.Neon
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Lot P-10, V2-169: « Je touche « À la maison » : la variante joue, ou elle ne ressemble pas à un bouton. » */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w411dp-h891dp-xhdpi")
class P10GlossaryTest {
    @get:Rule
    val compose = createComposeRule()

    /** The two takes are words of a line that says which one is heard: no filled pill behind them, as a button has. */
    @Test
    fun theTakesDoNotLookLikeButtons() {
        var lit = 0
        var grey = 0
        compose.setContent { PocketStudioTheme { lit = Neon.Acid.value.shr(32).toInt(); grey = Neon.SurfaceHigh.value.shr(32).toInt(); GlossaryPage("swing", GlossaryPlay("swing", preparing = false, take = 1), GlossaryActions()) } }
        compose.waitForIdle()
        compose.onRoot().captureRoboImage("build/p10/glossary.png")
        val px = compose.onNodeWithTag("glossary_takes").captureToImage().toPixelMap()
        val count = HashMap<Int, Int>()
        for (x in 0 until px.width) for (y in 0 until px.height) count.merge(px[x, y].value.shr(32).toInt(), 1, Int::plus)
        val acid = count.filterKeys { near(it, lit) }.values.sum()
        assertTrue("$acid pixels of ${px.width * px.height} are lit: a filled pill", acid < px.width * px.height * 0.06)
        val high = count.filterKeys { near(it, grey) }.values.sum()
        assertTrue("$high pixels of ${px.width * px.height} of a button's grey", high < px.width * px.height * 0.06)
    }

    private fun near(a: Int, b: Int) = listOf(0, 8, 16).all { kotlin.math.abs((a shr it and 255) - (b shr it and 255)) <= 2 }
}
