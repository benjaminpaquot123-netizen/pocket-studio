package com.pocketstudio.app.padlive

import android.app.Application
import android.os.Looper
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.LiveClip
import com.pocketstudio.model.PadLive
import com.pocketstudio.model.ProjectStore
import com.pocketstudio.model.addAudioTrack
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

/** S-50-3: « Le message « Perf gardée » est parti : je peux encore l'écouter depuis Pad Live. » */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp-port-hdpi")
class P57ReecouterPerfTest {
    @get:Rule
    val compose = createComposeRule()

    private val app: Application = ApplicationProvider.getApplicationContext()

    private var last: RhythmViewModel? = null

    private fun tone() = Pcm(FloatArray(48_000) { 0.2f * kotlin.math.sin(it * 0.01f) }, 2, 48_000)

    private fun shown(): RhythmViewModel {
        NativeEngine.sink = com.pocketstudio.app.human.BenchEngine()
        val id = "p57-" + System.nanoTime()
        val n = PadLive.newProject()
        ProjectStore(File(app.filesDir, "projects")).save(id, n.copy(live = n.live.withAt(0, LiveClip("a.wav", "Avant", 4))).sanitized())
        CurrentProject.set(app, id)
        val vm = RhythmViewModel(app).also { last = it }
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
        // Silent before its engine goes: what still played would reach the real one, absent here.
        last?.stop()
        repeat(20) { shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50)); Thread.sleep(5) }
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

    private fun openShare() {
        if (!there("padlive_share")) compose.onNodeWithTag("padlive_more").performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("padlive_share").performClick()
        compose.waitForIdle()
    }

    /** A perf of one part kept after two others, its message closed with ✕. */
    private fun messageGone(): RhythmViewModel {
        val vm = shown()
        vm.session.edit { p -> p.copy(song = List(3) { com.pocketstudio.model.SongPart(0) }) }
        vm._take.value = com.pocketstudio.app.live.TakeUi.Done(1, 0, 2)
        compose.waitForIdle()
        KeptPerf.forget(vm.projectId)
        vm.dismissPerformance()
        compose.waitForIdle()
        assertEquals("control: the message is gone", null, KeptPerf.follow(vm.projectId, vm.take.value, vm.project.value.song))
        return vm
    }

    @Test
    fun itIsHeardFromThePerfsSheet() {
        val vm = messageGone()
        openShare()
        assertTrue("no « Écouter » left anywhere in Pad Live", there("perf_share_listen"))
        compose.onNodeWithTag("perf_share_listen").performClick()
        until("the song plays") { vm.transport.value.playing }
        compose.waitForIdle()
        assertTrue("the sheet stays over the pads", !there("perf_share"))
    }

    /** The track the pads of a take are on. */
    private fun com.pocketstudio.model.Project.withAudioTrackAdded(): com.pocketstudio.model.Project {
        val name = com.pocketstudio.model.DefaultNames.PADS_LIVE
        val p = addAudioTrack(name)!!
        val clip = com.pocketstudio.model.AudioClip("pads.wav", name, 2.0, song = true)
        return p.copy(audioTracks = p.audioTracks.dropLast(1) + p.audioTracks.last().copy(clip = clip))
    }

    /** One pad whose sound changed during the take: two files, one pad (S-20-1). */
    @Test
    fun aPadReloadedCountsOnce() {
        val vm = messageGone()
        val spans = listOf(0, 64).map { com.pocketstudio.model.LivePadTake.Span(it, 0.0, 16.0) }
        val sounds = List<LiveClip?>(65) { LiveClip("a.wav", "Avant", 4) }
        val record = PerfExport.record(-1, spans, sounds, 0, 16, 120.0)
        vm.session.edit { p0 ->
            val p = p0.withAudioTrackAdded()
            p.copy(padLive = p.padLive.copy(take = record.copy(track = p.audioTracks.last().id)))
        }
        compose.waitForIdle()
        assertEquals("control: two sounds", 2, PerfExport.takeOf(vm.project.value)?.pads?.size)
        openShare()
        compose.onNodeWithTag("perf_share").assertExists()
        assertEquals("pads joués : 1", 1, compose.onAllNodesWithText("pads joués : 1", substring = true).fetchSemanticsNodes().size)
    }

    @Test
    fun control_noPerfNoListen() {
        shown()
        openShare()
        assertTrue(there("perf_share_none") && !there("perf_share_listen"))
    }

    /** Kept « à la suite » of two parts: it is the perf that is heard, not what comes before it. */
    @Test
    fun itIsHeardFromWhereItStarts() {
        val vm = messageGone()
        openShare()
        compose.onNodeWithTag("perf_share_listen").performClick()
        until("the song plays") { vm.transport.value.playing }
        assertEquals("the part heard", 2, vm.sessionUi.value.songIndex)
    }

    /** Control: the song changed since: it is heard from its start. */
    @Test
    fun control_theSongChangedItIsHeardFromItsStart() {
        val vm = messageGone()
        vm.session.edit { p -> p.copy(song = p.song + com.pocketstudio.model.SongPart(0)) }
        compose.waitForIdle()
        openShare()
        compose.onNodeWithTag("perf_share_listen").performClick()
        until("the song plays") { vm.transport.value.playing }
        assertEquals("the part heard", 0, vm.sessionUi.value.songIndex)
    }
}
