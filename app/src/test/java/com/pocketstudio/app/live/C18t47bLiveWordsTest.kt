package com.pocketstudio.app.live

import android.app.Application
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTouchInput
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.human.BenchEngine
import com.pocketstudio.app.rhythm.ClosingSaves
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.app.ui.liveActionsOf
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.AutoTarget
import com.pocketstudio.model.LiveSlots
import com.pocketstudio.model.LiveState
import com.pocketstudio.model.Macros
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

/** Lot C18T-47B: what the Live page says when it puts things back (V1-113, V1-057), and no padlock on a silent effect (C18-live-27). */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class C18t47bLiveWordsTest {
    @get:Rule
    val compose = createComposeRule()

    private val app: Application = ApplicationProvider.getApplicationContext()
    private var made: RhythmViewModel? = null

    /** Where the song plays, in sixteenths: it moves only when the test says so. */
    @Volatile private var at = 5

    private inner class Still : CommandSink by BenchEngine() {
        override fun transportStep(): Int = at
        override fun transportPosition(): Double = at.toDouble()
    }

    @Before
    fun engine() {
        I18n.lang = Lang.FR
        File(app.filesDir, "projects").deleteRecursively()
        NativeEngine.sink = Still()
    }

    @After
    fun quiet() {
        compose.waitForIdle()
        made?.stop()
        ClosingSaves.awaitIdleBlocking(15_000)
        NativeEngine.sink = null
    }

    private fun vm() = RhythmViewModel(app).also { it.toggleHit(0, 0); made = it }

    /** « Tout remettre » once [set] was moved on the drums' track; what is said. */
    private fun saidAfterResetAll(set: RhythmViewModel.() -> Unit): String? {
        val vm = vm()
        vm.set()
        vm.livePerformance(AutoTarget.LIVE_CHOP, 1f)
        vm.liveResetAll()
        assertFalse("the effect is off", vm.liveFx.value.on(AutoTarget.LIVE_CHOP))
        return vm.notice.value
    }

    /** V1-113: a track made brighter or sent to the reverb stays so: said, with where to find it. */
    @Test
    fun resetAllSaysTheTracksSettingsStay() {
        val bright = saidAfterResetAll { setMacro(0, Macros.COLOR, 0.9f) }.orEmpty()
        assertTrue("said: $bright", "Brillant" in bright && "Mix" in bright)
    }

    @Test
    fun resetAllSaysTheReverbSendStays() {
        val space = saidAfterResetAll { setSend(0, 0, 0.6f) }.orEmpty()
        assertTrue("said: $space", "Espace" in space && "Mix" in space)
    }

    /** Control: nothing set on the tracks, nothing to say. */
    @Test
    fun controlResetAllAloneSaysNothing() {
        assertNull(saidAfterResetAll {
            session.edit { p -> p.copy(mixer = p.mixer.copy(channels = p.mixer.channels.map { com.pocketstudio.model.Channel(volume = it.volume) })) }
        })
    }

    /** V1-057: the page left with an effect locked: it goes off, and that is said. */
    @Test
    fun leavingWithALockSaysTheEffectsStop() {
        val vm = vm()
        vm.livePerformance(AutoTarget.LIVE_CHOP, 1f)
        vm.setLiveLock(AutoTarget.LIVE_CHOP, true)
        vm.leaveLive()
        assertFalse("off", vm.liveFx.value.on(AutoTarget.LIVE_CHOP))
        assertTrue("said: ${vm.notice.value}", "Live" in vm.notice.value.orEmpty())
    }

    /** The same with a track's « Hachoir de voie » left on, which has its padlock in the page alone. */
    @Test
    fun leavingWithATracksEffectOnSaysIt() {
        val vm = vm()
        vm.liveTrackChop(0, true)
        vm.leaveLive()
        assertTrue("said: ${vm.notice.value}", "Live" in vm.notice.value.orEmpty())
    }

    /** A track cut with M plays again once the page is left: said too. */
    @Test
    fun leavingWithATrackCutSaysItPlaysAgain() {
        val vm = vm()
        vm.toggleLiveMute(LiveSlots.key(LiveSlots.DRUMS))
        assertEquals("cut", 1, vm.liveMuted.value.size)
        vm.leaveLive()
        assertEquals("plays again", emptySet<String>(), vm.liveMuted.value)
        assertTrue("said: ${vm.notice.value}", "pistes coupées" in vm.notice.value.orEmpty())
    }

    /** The 303's sliders moved in the page go back to the saved sound: said too. */
    @Test
    fun leavingWithThe303MovedSaysIt() {
        val vm = vm()
        val saved = vm.project.value.acid.sound.values()[AutoTarget.ACID_PARAMS[0]]
        vm.setLiveAcid(AutoTarget.ACID_PARAMS[0], if (saved > 0.5f) 0.1f else 0.9f)
        vm.leaveLive()
        assertTrue("said: ${vm.notice.value}", "303" in vm.notice.value.orEmpty())
    }

    /** Control: nothing on, nothing said; a word already there is not written over. */
    @Test
    fun controlLeavingWithNothingOnSaysNothing() {
        val vm = vm()
        vm.leaveLive()
        assertNull(vm.notice.value)
    }

    /** C18-live-27: an effect that is off never shows a padlock, whoever asks. */
    @Test
    fun aSilentEffectIsNeverLocked() {
        val vm = vm()
        vm.setLiveLock(AutoTarget.LIVE_CHOP, true)
        assertEquals(emptySet<Int>(), vm.liveFx.value.locks)
    }

    /** A Drop waits for its bar (step 16); an effect asked in its last half beat is refused: no padlock for it. */
    private fun lockedAcrossTheDrop(act: () -> Unit): Set<Int> {
        val vm = vm()
        vm.togglePlay()
        compose.setContent {
            val p by vm.project.collectAsState()
            val fx by vm.liveFx.collectAsState()
            PocketStudioTheme {
                LiveScreen(LiveScreenUi(p, LiveState.on(0), clock = 5, playing = true, fx = fx), liveActionsOf(vm), initialTab = LivePanelTab.Effets)
            }
        }
        for (tag in listOf("live_lock", "live_page_HOLDS")) compose.onNodeWithTag(tag).performSemanticsAction(SemanticsActions.OnClick)
        compose.runOnIdle { vm.liveDrop() }
        act()
        compose.waitForIdle()
        assertFalse("silent", vm.liveFx.value.on(AutoTarget.LIVE_CHOP))
        return vm.liveFx.value.locks
    }

    @Test
    fun anEffectTheDropRefusedIsNotLockedWhenLetGo() = assertEquals(emptySet<Int>(), lockedAcrossTheDrop {
        compose.runOnIdle { at = 15 }
        compose.onNodeWithTag("live_hold_chop").performTouchInput { down(center) }
        compose.runOnIdle { at = 17 }
        compose.onNodeWithTag("live_hold_chop").performTouchInput { up() }
    })

    /** The same without a finger (TalkBack's « Activer »). */
    @Test
    fun anEffectTheDropRefusedIsNotLockedByTalkBack() = assertEquals(emptySet<Int>(), lockedAcrossTheDrop {
        compose.runOnIdle { at = 15 }
        compose.onNodeWithTag("live_hold_chop").performSemanticsAction(SemanticsActions.OnClick)
    })

    /** Control: an effect that sounds is locked, the filter's resonance alone too, and unlocked it stops. */
    @Test
    fun controlAnEffectThatSoundsIsLocked() {
        val vm = vm()
        vm.livePerformance(AutoTarget.LIVE_CHOP, 1f)
        vm.setLiveLock(AutoTarget.LIVE_CHOP, true)
        assertEquals(setOf(AutoTarget.LIVE_CHOP), vm.liveFx.value.locks)
        vm.setLiveLock(AutoTarget.LIVE_CHOP, false)
        assertFalse(vm.liveFx.value.on(AutoTarget.LIVE_CHOP))
        vm.livePerformance(AutoTarget.LIVE_RESONANCE, 0.8f)
        vm.setLiveLock(AutoTarget.LIVE_FILTER, true)
        assertEquals(setOf(AutoTarget.LIVE_FILTER), vm.liveFx.value.locks)
    }
}
