package com.pocketstudio.app

import android.app.Application
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.human.BenchEngine
import com.pocketstudio.app.library.MySoundLibrary
import com.pocketstudio.app.nav.AppHarness
import com.pocketstudio.app.nav.Tour6Shell
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.LiveClip
import com.pocketstudio.model.PadLive
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/** Lot T18-13, Pad Live played in the whole app: the challenge's tempo (V2-093), « Changer le son » (V1-049, V2-091). */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w411dp-h914dp-xhdpi")
class T1813PadLivePathsTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    private val h = AppHarness(compose)
    private val shell = Tour6Shell(compose)
    private val pad = 1

    @After
    fun end() {
        h.finish()
        NativeEngine.sink = null
    }

    private fun tone(at: Float) = Pcm(FloatArray(48_000) { i -> if (i < 4_800) at else 0f }, 2, 48_000)

    /** Pad Live open, two sounds of the user's own in the library, pads 1 to 4 holding hits ([tempo]: the project's). */
    private fun padLive(tempo: Double = 113.2) {
        val app = ApplicationProvider.getApplicationContext<Application>()
        File(app.filesDir, "mysounds").deleteRecursively()
        NativeEngine.sink = BenchEngine()
        runBlocking {
            MySoundLibrary.keep(app, tone(0.5f), "Mon kick", "kick")
            MySoundLibrary.keep(app, tone(-0.4f), "Mon coup", "kick")
        }
        h.start(launchChoice = true) { session.edit { PadLive.newProject() } }
        h.awaitTag("launch_continue")
        shell.tap("launch_continue")
        assertTrue("Pad Live opens", shell.reached(30_000) { shell.has("padlive_more") })
        shell.idle(600)
        assertTrue("the pads are ready", shell.reached(30_000) { !h.vm.liveStarting.value })
        compose.runOnIdle {
            h.vm.session.edit { p ->
                p.copy(tempoBpm = tempo, live = (0..3).fold(p.live) { l, i -> l.withAt(i, LiveClip("h$i.wav", "Coup $i", 1, oneShot = true)) })
            }
        }
        shell.idle(600)
    }

    private fun changeSound() {
        shell.tap("padlive_mode_$pad")
        assertTrue("the pad's settings", shell.reached(5_000) { shell.has("padlive_settings") })
        shell.tap("padlive_change_sound")
        assertTrue("the chooser opens", shell.reached(5_000) { shell.has("padlive_pick") })
        shell.idle(300)
    }

    private fun mySounds() {
        shell.tap("padlive_pick_kind_kick")
        shell.tap("padlive_pick_back")
        shell.tap("padlive_pick_shelf_mine")
        assertTrue("my two sounds", shell.reached(10_000) { shell.has("padlive_pick_sound_use_1") })
    }

    /** V2-093: « Je ralentis un défi puis je le ferme : mon morceau a gardé son tempo. » */
    @Test
    fun aChallengeSlowedThenClosedLeavesTheSongItsTempo() {
        padLive()
        shell.tap("padlive_challenge_open")
        assertTrue("the challenge", shell.reached(5_000) { shell.has("padlive_challenge_slower") })
        shell.tap("padlive_challenge_slower")
        shell.tap("padlive_challenge_slower")
        shell.idle(300)
        assertTrue("the challenge is slower: « ${shell.textOf("padlive_challenge_bpm")} »", "103" in shell.textOf("padlive_challenge_bpm"))
        compose.runOnIdle { h.vm.padLive.challenge.yourTurn() }
        shell.idle(300)
        assertEquals("the try is played at the number shown", 103.0, (h.vm.padLive.challenge.ui.value as com.pocketstudio.app.padlive.ChallengeUi.YourTurn).c.bpm, 1e-6)
        shell.tap("padlive_challenge_close")
        shell.idle(300)
        assertFalse(shell.has("padlive_challenge"))
        assertEquals("the song's tempo", 113.2, h.vm.project.value.tempoBpm, 1e-6)
        // The next challenge starts from the song's tempo again.
        shell.tap("padlive_challenge_open")
        shell.idle(300)
        assertTrue("« ${shell.textOf("padlive_challenge_bpm")} »", "113" in shell.textOf("padlive_challenge_bpm"))
    }

    /** V1-049: « Le morceau joue, j'ouvre « Changer le son » d'un pad de Pad Live puis je reviens : le morceau joue toujours. » */
    @Test
    fun theSongPlaysOnThroughChangerLeSon() {
        padLive()
        compose.runOnIdle { h.vm.toggleHit(0, 0); h.vm.togglePlay() }
        assertTrue("the song plays", shell.reached(5_000) { h.vm.transport.value.playing })
        changeSound()
        assertTrue("still playing under the list", h.vm.transport.value.playing)
        mySounds()
        shell.tap("padlive_pick_sound_listen_0")
        shell.idle(1_500)
        assertTrue("still playing while a sound is heard", h.vm.transport.value.playing)
        shell.tap("padlive_pick_close")
        assertTrue(shell.reached(5_000) { !shell.has("padlive_pick") })
        shell.idle(1_500)
        assertTrue("still playing once back", h.vm.transport.value.playing)
    }

    /** V2-091: « Je reviens de « Changer le son » : je retrouve les réglages du même pad. » By « Fermer ». */
    @Test
    fun backFromChangerLeSonTheSamePadsSettingsAreOpen() {
        padLive()
        changeSound()
        shell.tap("padlive_pick_close")
        assertTrue(shell.reached(5_000) { !shell.has("padlive_pick") })
        assertTrue("the settings are back", shell.reached(5_000) { shell.has("padlive_settings") })
        assertTrue("of the same pad: ${shell.textOf("padlive_settings")}", "Coup $pad" in shell.textOf("padlive_settings"))
        shell.idle(600)
        assertTrue("they stay", shell.has("padlive_settings"))
    }

    /** V2-091, once another sound is placed; the pad keeps « Coup » (V2-144). */
    @Test
    fun aSoundPlacedByChangerLeSonShowsTheSamePadsSettings() {
        padLive()
        changeSound()
        mySounds()
        shell.tap("padlive_pick_sound_use_1")
        assertTrue("placed", shell.reached(20_000) { h.vm.project.value.live.at(pad)?.name != "Coup $pad" && !shell.has("padlive_pick") })
        assertTrue("the settings are back", shell.reached(5_000) { shell.has("padlive_settings") })
        assertTrue("still a hit", h.vm.project.value.live.at(pad)!!.oneShot)
    }

    /** V2-091: an empty pad filled by its « + » opens no settings. */
    @Test
    fun anEmptyPadFilledOpensNoSettings() {
        padLive()
        compose.runOnIdle { h.vm.clearLive(pad) }
        shell.idle(300)
        shell.tap("padlive_pad_$pad")
        assertTrue("the chooser opens", shell.reached(10_000) { shell.has("padlive_pick") })
        mySounds()
        shell.tap("padlive_pick_sound_use_0")
        assertTrue("placed", shell.reached(20_000) { h.vm.project.value.live.at(pad) != null && !shell.has("padlive_pick") })
        shell.idle(1_000)
        assertFalse(shell.has("padlive_settings"))
    }
}
