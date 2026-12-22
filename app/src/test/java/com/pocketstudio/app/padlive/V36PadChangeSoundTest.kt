package com.pocketstudio.app.padlive

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import com.pocketstudio.app.nav.AppHarness
import com.pocketstudio.app.nav.Tour6Shell
import org.junit.After
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * BenStudio Test v36, LP-02: « Je change le son d'un pad (réglages du pad, « Changer le son », « Poser ») : le pad
 * prend ce son et le projet change. » The bench's own path, with the user's own sound (no engine here for the built-in ones).
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp-xhdpi")
class V36PadChangeSoundTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()
    private val h = AppHarness(compose)
    private val shell = Tour6Shell(compose)

    @After
    fun back() {
        h.finish()
        com.pocketstudio.engine.NativeEngine.sink = null
    }

    @Test
    fun changingAPadsSoundChangesThePadAndTheProject() {
        val app = androidx.test.core.app.ApplicationProvider.getApplicationContext<android.app.Application>()
        java.io.File(app.filesDir, "mysounds").deleteRecursively()
        com.pocketstudio.engine.NativeEngine.sink = com.pocketstudio.app.human.BenchEngine()
        val kick = com.pocketstudio.app.audio.Pcm(FloatArray(48_000) { i -> if (i < 4_800) 0.5f else 0f }, 2, 48_000)
        val snare = com.pocketstudio.app.audio.Pcm(FloatArray(48_000) { i -> if (i < 2_400) -0.4f else 0f }, 2, 48_000)
        kotlinx.coroutines.runBlocking {
            com.pocketstudio.app.library.MySoundLibrary.keep(app, kick, "Mon kick", "kick")
            com.pocketstudio.app.library.MySoundLibrary.keep(app, snare, "Mon coup", "kick")
        }
        h.start(launchChoice = true) { session.edit { com.pocketstudio.model.PadLive.newProject() } }
        h.awaitTag("launch_continue")
        shell.tap("launch_continue")
        assertTrue("Pad Live opens", shell.reached(30_000) { shell.has("padlive_more") })
        shell.idle(600)
        val pad = 1
        // T17-29: during « Préparation… », the pad waits for the ready-to-play sounds.
        assertTrue("the pads are ready", shell.reached(30_000) { !h.vm.liveStarting.value })
        // The test's machine makes no built-in sound: pad 1 first gets one of the user's own, by its « + ».
        compose.runOnIdle { h.vm.clearLive(pad) }
        assertTrue("the pad is empty", shell.reached(5_000) { h.vm.project.value.live.at(pad) == null })
        shell.tap("padlive_pad_$pad")
        assertTrue("the chooser opens", shell.reached(10_000) { shell.has("padlive_pick") })
        shell.tap("padlive_pick_kind_kick")
        shell.tap("padlive_pick_back")
        shell.tap("padlive_pick_shelf_mine")
        assertTrue("two sounds of mine", shell.reached(10_000) { shell.has("padlive_pick_sound_use_1") })
        shell.tap("padlive_pick_sound_use_0")
        assertTrue("a first sound on the pad", shell.reached(20_000) { h.vm.project.value.live.at(pad) != null && !shell.has("padlive_pick") })
        shell.idle(600)
        val before = h.vm.project.value
        val nameBefore = shell.textOf("padlive_name_$pad")
        shell.tap("padlive_mode_$pad")
        assertTrue("the pad's settings", shell.reached(5_000) { shell.has("padlive_settings") })
        shell.tap("padlive_change_sound")
        assertTrue("the chooser opens", shell.reached(5_000) { shell.has("padlive_pick") })
        shell.tap("padlive_pick_kind_kick")
        shell.tap("padlive_pick_back")
        shell.tap("padlive_pick_shelf_mine")
        assertTrue("the other sound's « Poser »", shell.reached(10_000) { shell.has("padlive_pick_sound_use_1") })
        shell.tap("padlive_pick_sound_use_1")
        assertTrue("the chooser closes\n" + shell.textOf("padlive_pick"), shell.reached(20_000) { !shell.has("padlive_pick") })
        assertTrue("the project changed", shell.reached(10_000) { h.vm.project.value != before })
        assertNotEquals("the pad's sound", before.live.at(pad), h.vm.project.value.live.at(pad))
        shell.idle(600)
        assertNotEquals("the pad's name", nameBefore, shell.textOf("padlive_name_$pad"))
    }
}
