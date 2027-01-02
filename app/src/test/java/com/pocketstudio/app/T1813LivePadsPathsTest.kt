package com.pocketstudio.app

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import com.pocketstudio.app.human.BenchEngine
import com.pocketstudio.app.nav.AppHarness
import com.pocketstudio.app.nav.Tour6Shell
import com.pocketstudio.app.nav.songWithTracks
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.LiveClip
import org.junit.After
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Lot T18-13, the Live's pads in the whole app: « Sons de l'appli » while the pads are made ready (V2-022), the grid found free of an old pad's panel (V2-047). */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w411dp-h914dp-xhdpi")
class T1813LivePadsPathsTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    private val h = AppHarness(compose)
    private val shell = Tour6Shell(compose)

    @Before
    fun plug() {
        NativeEngine.sink = BenchEngine()
    }

    @After
    fun end() {
        h.finish()
        NativeEngine.sink = null
    }

    private fun tap(tag: String) {
        assertTrue("« $tag » is not on the screen", shell.reached(10_000) { shell.has(tag) })
        runCatching { compose.onNodeWithTag(tag, useUnmergedTree = true).performScrollTo() }
        shell.tap(tag)
        shell.idle(400)
    }

    /** V2-022: « Je touche « Sons de l'appli » pendant la préparation : la liste des sons reste ouverte. » */
    @Test
    fun theAppsSoundsStayOpenWhileThePadsAreMadeReady() {
        h.start()
        shell.tap("tab_Live")
        shell.tap("live_tab_Pads")
        h.awaitTag("live_full_pad_0")
        assertTrue("the pads are being made ready", h.vm.liveStarting.value)
        shell.tap("live_full_pad_0")
        h.awaitTag("live_chooser_app")
        val during = h.vm.liveStarting.value
        shell.tap("live_chooser_app")
        assertTrue("the list opens", shell.reached(10_000) { shell.has("library") })
        assertTrue("touched during the preparation", during)
        assertTrue("the preparation ends", shell.reached(40_000) { shell.idle(100); !h.vm.liveStarting.value })
        repeat(20) { shell.idle(200); assertTrue("the list closed by itself", shell.has("library")) }
    }

    private fun settingsOfPadOne() {
        h.start {
            songWithTracks()
            session.edit { p -> p.copy(live = p.live.withAt(0, LiveClip("un.wav", "Un", 4)).withAt(1, LiveClip("deux.wav", "Deux", 4))) }
        }
        tap("tab_Live")
        tap("live_tab_Pads")
        h.awaitTag("live_full_pad_0")
        compose.onNodeWithTag("live_full_pad_0").performTouchInput { longClick() }
        compose.waitForIdle()
        tap("live_chooser_settings")
        if (shell.has("live_edit")) tap("live_edit")
        assertTrue("pad 1's settings are open", shell.reached(5_000) { shell.has("live_editor") })
    }

    /** V2-047: « Je touche « Aller aux pads » : la grille s'affiche, aucun ancien panneau ne la couvre. » The Live left, then found again. */
    @Test
    fun theLiveFoundAgainShowsNoOldPadsPanel() {
        settingsOfPadOne()
        tap("tab_Structure")
        assertFalse(shell.has("live_editor"))
        tap("tab_Live")
        shell.idle(600)
        assertFalse("an old pad's panel covers the page", shell.has("live_editor") || shell.has("live_edit"))
    }

    /** V2-047, the same by the phone's back gesture. */
    @Test
    fun theLiveLeftByBackShowsNoOldPadsPanelEither() {
        settingsOfPadOne()
        compose.runOnIdle { compose.activity.onBackPressedDispatcher.onBackPressed() }
        shell.idle(600)
        if (shell.has("live_editor")) { compose.runOnIdle { compose.activity.onBackPressedDispatcher.onBackPressed() }; shell.idle(600) }
        tap("tab_Live")
        shell.idle(600)
        assertFalse("an old pad's panel covers the page", shell.has("live_editor") || shell.has("live_edit"))
    }
}
