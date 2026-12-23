package com.pocketstudio.app.ui

import android.view.KeyEvent
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import com.pocketstudio.app.nav.AppHarness
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** C18T-AILLEURS L16: the space bar in Pad Live does what its ▶ does. Red on the base. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w1280dp-h800dp-land-hdpi")  // a tablet lying down, its keyboard plugged in
class C18tAilleursSpaceTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()
    private val h = AppHarness(compose)

    @After
    fun end() = h.finish()

    private fun key(code: Int, action: Int = KeyEvent.ACTION_DOWN, meta: Int = 0, repeat: Int = 0) =
        KeyEvent(0L, 0L, action, code, repeat, meta)

    /** A key down then up as MainActivity passes them: the window first, then the shortcut. */
    private fun press(code: Int, meta: Int = 0): Boolean {
        val window = compose.activity.window
        var taken = false
        compose.runOnUiThread {
            taken = KeyShortcuts.dispatch(key(code, meta = meta)) { window.superDispatchKeyEvent(it) }
            KeyShortcuts.dispatch(key(code, KeyEvent.ACTION_UP, meta)) { window.superDispatchKeyEvent(it) }
        }
        compose.waitForIdle()
        return taken
    }

    /** Pad Live open on its « Live » project, a loop on pad 1; what [start] launched in the engine's place. */
    private fun rowsStartedBy(start: () -> Unit): Int {
        val shell = com.pocketstudio.app.nav.Tour6Shell(compose)
        h.start(launchChoice = true) {
            session.edit { com.pocketstudio.model.PadLive.newProject().let { it.copy(live = it.live.withAt(0, com.pocketstudio.model.LiveClip("a.wav", "Boucle"))) } }
        }
        h.awaitTag("launch_continue")
        shell.tap("launch_continue")
        assertTrue("Pad Live opens", shell.reached(30_000) { shell.has("padlive_more") })
        shell.idle(600)
        var rows = 0
        h.vm.padLive.rowForTest = { _, _, _ -> rows++ }
        start()
        shell.idle(300)
        assertTrue("the music starts", h.vm.transport.value.playing)
        return rows
    }

    @Test
    fun controlThePlayButtonStartsTheLoops() = assertEquals(1, rowsStartedBy { h.vm.padLive.play() })

    @Test
    fun theSpaceBarStartsTheLoopsLikeThePlayButton() = assertEquals(1, rowsStartedBy { press(KeyEvent.KEYCODE_SPACE) })
}
