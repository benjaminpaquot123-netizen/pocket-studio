package com.pocketstudio.app

import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.isDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.github.takahirom.roborazzi.captureRoboImage
import com.pocketstudio.app.nav.AppHarness
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.time.Duration

/**
 * Lot écrans-1214, A1 (RETOURS): « Après « Écris-moi une ligne » (Pro : « Génère-moi un pattern »), l'écran descend tout
 * seul jusqu'à la grille de la 303 : je vois mes notes sans faire défiler. »
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class AcidGenerateBringsGridTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val h = AppHarness(compose)

    @After
    fun done() = h.finish()

    private fun idle(ms: Long) {
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))
        compose.mainClock.advanceTimeBy(ms)
        compose.waitForIdle()
    }

    private fun tap(tag: String) {
        val node = compose.onNodeWithTag(tag)
        if (!node.isDisplayed()) node.performScrollTo()
        node.performClick()
        idle(300)
    }

    private fun gridInSightAfterGenerate(simple: Boolean) {
        h.start(simple = simple)
        tap(if (simple) "tab_simple_Clavier" else "tab_Sons")
        tap("sons_Acide")
        tap("acid_generate")
        idle(1500)
        val px = compose.density.density
        val screen = compose.onRoot().getBoundsInRoot()
        // The editor's own window (what its scroll shows, above the Guide's bar and the bottom tabs).
        val room = compose.onNodeWithTag("acid").getBoundsInRoot()
        val bottom = minOf(room.bottom.value, screen.bottom.value)
        // The grid's first and last cell, where they are drawn (not their part left by the scroll): on the screen, whole.
        for (i in listOf(0, 15)) {
            val n = compose.onNodeWithTag("acid_step_$i").fetchSemanticsNode()
            val top = n.positionInRoot.y / px
            val end = top + n.size.height / px
            assertTrue("(simple=$simple) cell $i at ${top.toInt()}..${end.toInt()} dp, room 0..${bottom.toInt()} dp", top >= room.top.value && end <= bottom)
        }
        compose.onRoot().captureRoboImage("screenshots/acid_generate_grid_${if (simple) "simple" else "pro"}.png")
    }

    @Test
    fun theGridComesIntoViewAfterWriteMeALine() = gridInSightAfterGenerate(simple = true)

    @Test
    fun theGridComesIntoViewAfterGenerateAPattern() = gridInSightAfterGenerate(simple = false)
}
