package com.pocketstudio.app.library

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.Density
import com.pocketstudio.app.remix.BoardTestKit.lines
import com.pocketstudio.model.MySound
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Lot REMIX-RETOUCHES, R9 (audit remix 12-15): « Dans Ma bibliothèque, je lis « Touche un son pour l'écouter » une seule
 * fois, et un nom de son de 30 lettres tient sur 2 lignes au plus, à côté du crayon et de « Poser ». »
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp-xxhdpi")
class LibraryHintOnceTest {
    @get:Rule
    val compose = createComposeRule()

    private val name = "Refrain chanté du second temps"

    @Test fun atTheNormalSize() = check(1f)

    @Test fun atTheLargeText() = check(1.3f)

    private fun check(scale: Float) {
        assertEquals(30, name.length)
        val mine = listOf(MySound("a1", name, "vocal", "a1.wav", seconds = 2.4, bpm = 98.0))
        compose.setContent {
            val d = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(d.density, scale)) {
                PocketStudioTheme {
                    LibraryScreen(LibraryUi(PacksUi(), target = "le pad 1 (Kick)", startKind = "vocal", mine = mine), LibraryActions())
                }
            }
        }
        compose.waitForIdle()
        val hints = compose.onAllNodesWithText("Touche un son pour l'écouter", substring = true, useUnmergedTree = true).fetchSemanticsNodes()
        assertEquals("$scale: the hint said once", 1, hints.size)
        val lines = compose.onNodeWithText(name, useUnmergedTree = true).lines()
        assertTrue("$scale: the name takes $lines lines", lines <= 2)
    }
}
