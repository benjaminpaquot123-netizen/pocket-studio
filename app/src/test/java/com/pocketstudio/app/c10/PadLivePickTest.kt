package com.pocketstudio.app.c10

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
 * Lot C10, LP-29: « Quand je touche « + » pour ajouter un son au live, je choisis un son sans quitter le live (pas
 * la Bibliothèque entière). » An empty pad's « + » opens a small chooser of sounds to hear over Pad Live, not the
 * whole library; a sound placed lands on that pad and Pad Live is still there.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp-xhdpi")
class PadLivePickTest {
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
    fun anEmptyPadsPlusChoosesASoundInsidePadLive() {
        // One kick of the user's own (« Ma bibliothèque »): the test's machine has no engine to make the built-in ones.
        val app = androidx.test.core.app.ApplicationProvider.getApplicationContext<android.app.Application>()
        java.io.File(app.filesDir, "mysounds").deleteRecursively()
        com.pocketstudio.engine.NativeEngine.sink = com.pocketstudio.app.human.BenchEngine()
        val kick = com.pocketstudio.app.audio.Pcm(FloatArray(48_000) { i -> if (i < 4_800) 0.5f else 0f }, 2, 48_000)
        kotlinx.coroutines.runBlocking { com.pocketstudio.app.library.MySoundLibrary.keep(app, kick, "Mon kick", "kick") }
        h.start(launchChoice = true) { session.edit { com.pocketstudio.model.PadLive.newProject() } }
        h.awaitTag("launch_continue")
        shell.tap("launch_continue")
        assertTrue("Pad Live opens", shell.reached(30_000) { shell.has("padlive_more") })
        shell.idle(600)
        // One pad of page A made empty: its « + ».
        val pad = 15
        compose.runOnIdle { h.vm.clearLive(pad) }
        assertTrue("the pad is empty", shell.reached(5_000) { h.vm.project.value.live.at(pad) == null })
        shell.tap("padlive_pad_$pad")
        assertTrue("the chooser opens", shell.reached(10_000) { shell.has("padlive_pick") })
        assertFalse("not the whole library", shell.has("library_sounds"))
        assertTrue("Pad Live is still under it", shell.has("padlive"))
        // Sounds to hear, as tiles: « Poser » puts one on the pad (the user's own kick: the test's machine makes no built-in one).
        shell.tap("padlive_pick_kind_kick")
        shell.tap("padlive_pick_back")
        shell.tap("padlive_pick_shelf_mine")
        assertTrue("a sound's « Poser »", shell.reached(10_000) { shell.has("padlive_pick_sound_use_0") })
        shell.tap("padlive_pick_sound_use_0")
        assertTrue("the sound on the pad\nchooser=${shell.has("padlive_pick")} task=${h.vm.sampleTask.value}\n" +
            shell.textOf("padlive_pick"),
            shell.reached(20_000) { h.vm.project.value.live.at(pad) != null })
        assertTrue("the chooser closes", shell.reached(5_000) { !shell.has("padlive_pick") })
        assertTrue("still in Pad Live", shell.has("padlive"))
    }
}
