package com.pocketstudio.app.ui

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import com.pocketstudio.app.nav.AppHarness
import com.pocketstudio.app.nav.Tour6Shell
import org.junit.After
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Rapport v34, fiche MODE-1215: « Mode de ce morceau » open over the studio, Retour left the studio for the home screen
 * and the window stayed on top of it, every button of the home screen under it dead.
 * D1: Retour closes the window, the studio stays. D2: the window never shows anywhere but over the studio.
 * The Retour here is the studio's own (its back dispatcher), as the robot and the system's predictive back send it.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp-xhdpi")
class ModeSwitchBackClosesTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()
    private val h = AppHarness(compose)
    private val shell = Tour6Shell(compose)

    @After
    fun back() = h.finish()

    private fun pressBack() {
        compose.runOnUiThread { compose.activity.onBackPressedDispatcher.onBackPressed() }
        shell.idle(300)
    }

    @Test
    fun backClosesTheModeSheet() {
        h.start(simple = false)
        shell.tap("top_mode")
        shell.idle(200)
        assertTrue("the mode chip opens « Mode de ce morceau »", shell.has("mode_switch"))
        pressBack()
        assertFalse("Retour left « Mode de ce morceau » on screen", shell.has("mode_switch"))
        assertFalse("Retour left the studio (home screen shown)", shell.has("launch_continue"))
        assertTrue("still in the studio", shell.has("top_mode"))
    }

    @Test
    fun theSheetNeverOutlivesTheStudio() {
        h.start(simple = false)
        shell.tap("tab_Plus")
        shell.tap("plus_mode")
        shell.idle(200)
        assertTrue("« Mode de ce morceau » asks", shell.has("mode_switch"))
        // The studio is left while the window is open (the robot, a link): the window does not follow.
        shell.tap("plus_home")
        assertTrue("the home screen shows", shell.reached(3_000) { shell.has("launch_continue") })
        assertFalse("« Mode de ce morceau » stayed over the home screen", shell.has("mode_switch"))
        // Back in the studio: the window does not come back by itself.
        shell.tap("launch_continue")
        assertTrue(shell.reached(3_000) { shell.has("top_mode") })
        assertFalse("« Mode de ce morceau » came back with the studio", shell.has("mode_switch"))
    }
}
