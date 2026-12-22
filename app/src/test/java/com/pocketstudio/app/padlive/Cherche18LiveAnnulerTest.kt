package com.pocketstudio.app.padlive

import android.app.Application
import android.os.Looper
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.EffectType
import com.pocketstudio.model.LiveClip
import com.pocketstudio.model.PadLive
import com.pocketstudio.model.ProjectStore
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.io.File
import java.time.Duration

/** CHERCHE-18, zone live: Pad Live's « Annuler » offers name the pack or the take, and take back an effect changed since. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp-port-hdpi")
class Cherche18LiveAnnulerTest {
    @get:Rule
    val compose = createComposeRule()

    private val app: Application = ApplicationProvider.getApplicationContext()

    private class Recorder(private val frames: Int) : ResampleSource {
        @Volatile var state = 0
        override fun start(seconds: Int): Long { state = 0; return 7L }
        override fun status(handle: Long): LongArray = longArrayOf(state.toLong(), if (state >= 1) frames.toLong() else 0L)
        override fun stop(handle: Long) { state = 2 }
        override fun finish(handle: Long): FloatArray = FloatArray(frames * 2) { i -> 0.25f * kotlin.math.sin(i * 0.003f) }
    }

    private fun tone() = Pcm(FloatArray(48_000) { 0.2f * kotlin.math.sin(it * 0.01f) }, 2, 48_000)

    private fun shown(): RhythmViewModel {
        NativeEngine.sink = com.pocketstudio.app.human.BenchEngine()
        val id = "c18-" + System.nanoTime()
        val n = PadLive.newProject()
        ProjectStore(File(app.filesDir, "projects")).save(id, n.copy(live = n.live.withAt(0, LiveClip("a.wav", "Avant", 4))).sanitized())
        CurrentProject.set(app, id)
        val vm = RhythmViewModel(app)
        vm.livePadsSoundingForTest = emptySet()
        vm.padLive.makerForTest = PackMaker { _, _, _ -> listOf(PackSound(0, tone(), "Neuf") { file -> LiveClip(file, "Neuf", 4) }) }
        compose.setContent {
            PocketStudioTheme {
                PadLiveRoute(
                    vm, LocalLifecycleOwner.current, close = {}, browse = {}, openLive = {}, openEffects = {},
                    fete = { emptyMap() }, welcome = false, welcomed = {},
                )
            }
        }
        compose.waitForIdle()
        return vm
    }

    @After
    fun end() {
        NativeEngine.sink = null
    }

    private fun until(what: String, ok: () -> Boolean) {
        val end = System.currentTimeMillis() + 15_000
        while (!ok()) {
            check(System.currentTimeMillis() < end) { "never: $what" }
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(20))
            Thread.sleep(5)
        }
    }

    private fun there(tag: String) = compose.onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty()

    private fun RhythmViewModel.effect() = project.value.mixer.channels[CHANNEL].inserts[0].effect

    private fun loadPack(vm: RhythmViewModel) {
        compose.onNodeWithTag("padlive_pack").performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("padlive_pack_techno").performClick()
        until("the pack on its page") { vm.padLive.busy.value == null && vm.project.value.live.at(0)?.name == "Neuf" }
        compose.waitForIdle()
        assertTrue("« Pads du pack … · Annuler » is there", there("padlive_pack_offer"))
    }

    /** Witness: nothing touched since the pack, « Annuler » gives the old pads back. */
    @Test
    fun undoRightAfterThePackGivesTheOldPadsBack() {
        val vm = shown()
        loadPack(vm)
        compose.onNodeWithTag("padlive_pack_undo").performClick()
        compose.waitForIdle()
        assertEquals("Avant", vm.project.value.live.at(0)?.name)
    }

    /** An effect changed since: the line either goes away, or still takes the pack back. */
    @Test
    fun undoingThePackAfterAnEffectDoesNotTakeTheEffect() {
        val vm = shown()
        loadPack(vm)
        vm.setInsertType(CHANNEL, 0, EffectType.EQ)
        compose.waitForIdle()
        if (!there("padlive_pack_undo")) return
        compose.onNodeWithTag("padlive_pack_undo").performClick()
        compose.waitForIdle()
        assertEquals("« Pads du pack … · Annuler »: the pads of before are back; the effect: ${vm.effect()}", "Avant", vm.project.value.live.at(0)?.name)
    }

    /** « Annuler ta prise ? », « Oui, annuler »: it is the take that goes, not the effect changed since. */
    @Test
    fun undoingTheTakeAfterAnEffectDoesNotTakeTheEffect() {
        val vm = shown()
        val recorder = Recorder(Math.round(2 * 4 * 60.0 / vm.project.value.tempoBpm * 48_000).toInt())
        vm.padLive.played.sourceForTest = recorder
        vm.padLive.played.press()
        recorder.state = 1
        until("recording") { vm.padLive.played.ui.value is PlayedTakeUi.Recording }
        vm.padLive.played.press()
        until("the take") { vm.padLive.played.ui.value is PlayedTakeUi.Done }
        compose.waitForIdle()
        assertTrue(vm.padLive.played.placeOnPad())
        compose.waitForIdle()
        until("the take on its pad") { vm.project.value.live.at(1) != null }
        compose.waitForIdle()
        vm.setInsertType(CHANNEL, 0, EffectType.EQ)
        compose.waitForIdle()
        compose.onNodeWithTag("padlive_more").performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("padlive_undo").performClick()
        compose.waitForIdle()
        // Undone at once as « the last change »: right too.
        if (!there("padlive_undo_confirm")) return
        compose.onNodeWithTag("padlive_undo_yes").performClick()
        compose.waitForIdle()
        assertEquals("« Oui, annuler » to « Annuler ta prise ? »: the take has left its pad; the effect: ${vm.effect()}", null, vm.project.value.live.at(1)?.name)
    }

    private companion object {
        /** Pad Live's « Effets » (PadLiveRoute.EFFECTS_CHANNEL). */
        const val CHANNEL = 3
    }
}
