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

/** S-50-8: « Une prise est armée et je touche « Écouter » : l'appli me dit que la prise est annulée. » (● REC) */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp-port-hdpi")
class P57ArmeeEcouterTest {
    @get:Rule
    val compose = createComposeRule()

    private val app: Application = ApplicationProvider.getApplicationContext()

    private fun tone() = Pcm(FloatArray(48_000) { 0.2f * kotlin.math.sin(it * 0.01f) }, 2, 48_000)

    private fun shown(): RhythmViewModel {
        NativeEngine.sink = com.pocketstudio.app.human.BenchEngine()
        val id = "p57-" + System.nanoTime()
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

    private class Ears : com.pocketstudio.app.guide.GuideListenPlayer {
        override fun play(pcm: Pcm, ended: () -> Unit): Boolean = true
        override fun stop() = Unit
        override fun heard(): Long = 0L
    }

    /** A challenge open, its « Écouter » touched. */
    private fun listen(vm: RhythmViewModel) {
        val ctl = vm.padLive.challenge
        ctl.player = Ears()
        ctl.exampleForTest = { ch -> Pcm(FloatArray(com.pocketstudio.model.PadChallenge.exampleFrames(ch, 48_000) * 2), 2, 48_000) }
        ctl.open(1)
        compose.waitForIdle()
        compose.onNodeWithTag("padlive_challenge_listen").performClick()
        compose.waitForIdle()
    }

    private fun withHits(): RhythmViewModel = shown().also { vm ->
        vm.session.edit { p ->
            p.copy(live = p.live.withAt(8, LiveClip("c.wav", "Clap", 1, oneShot = true)).withAt(9, LiveClip("s.wav", "Snap", 1, oneShot = true)))
        }
        compose.waitForIdle()
    }

    @Test
    fun theTakeArmedWithRecIsSaidToBeOff() {
        val vm = withHits()
        vm.togglePlay()
        vm.togglePerformance()
        compose.waitForIdle()
        assertTrue("control: armed: ${vm.take.value}", vm.take.value is com.pocketstudio.app.live.TakeUi.Armed)
        listen(vm)
        assertTrue("control: no longer armed: ${vm.take.value}", vm.take.value is com.pocketstudio.app.live.TakeUi.Ready)
        val said = vm.padLive.played.message.value.orEmpty()
        assertTrue("not a word of the take: « $said »", "● REC" in said && "annulée" in said)
        vm.padLive.challenge.close()
    }

    @Test
    fun control_nothingArmedNothingSaid() {
        val vm = withHits()
        listen(vm)
        assertEquals(null, vm.padLive.played.message.value)
        vm.padLive.challenge.close()
    }

    /** The other « Écouter »: the last perf, from « Partager ma perf ». */
    @Test
    fun aPerfHeardAgainSaysTheTakeArmedIsOff() {
        val vm = withHits()
        vm.session.edit { p -> p.copy(song = List(2) { com.pocketstudio.model.SongPart(0) }) }
        vm.togglePlay()
        vm.togglePerformance()
        compose.waitForIdle()
        assertTrue("control: armed: ${vm.take.value}", vm.take.value is com.pocketstudio.app.live.TakeUi.Armed)
        if (!there("padlive_share")) compose.onNodeWithTag("padlive_more").performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("padlive_share").performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("perf_share_listen").performClick()
        compose.waitForIdle()
        val now = vm.take.value
        val said = vm.padLive.played.message.value.orEmpty()
        vm.stop()
        compose.waitForIdle()
        assertTrue("control: no longer armed: $now", now !is com.pocketstudio.app.live.TakeUi.Armed)
        assertTrue("not a word of the take: « $said »", "● REC" in said && "annulée" in said)
    }
}
