package com.pocketstudio.app.guide

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.engine.OfflineExport
import com.pocketstudio.model.InstrumentTrack
import com.pocketstudio.model.PadSample
import com.pocketstudio.model.Project
import com.pocketstudio.model.StarterWizard
import com.pocketstudio.model.guide.GuideLevels
import com.pocketstudio.model.guide.GuideMeasures
import com.pocketstudio.model.guide.GuideRoles
import com.pocketstudio.model.guide.GuideSignatures
import com.pocketstudio.model.guide.guideTracks
import com.pocketstudio.model.instrumentTracks
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration

/** C18T-08 (C18-tuto-04, 06, 07): the Guide's buttons touched while it measures the song. */
@RunWith(RobolectricTestRunner::class)
class C18t08GuideMeasureTest {
    private val app: Application = ApplicationProvider.getApplicationContext()
    private val scope: CoroutineScope = MainScope()

    @After fun close() = scope.cancel()

    private fun jumpUp(): Project {
        val style = StarterWizard.style("jump_up")!!
        return StarterWizard.build(style, style.lines.associate { it.role to null as PadSample? }, style.melody.mood,
            StarterWizard.defaultParts(style).associateWith { StarterWizard.soundsFor(it, style).first() })
    }

    private fun idle(ms: Long) {
        repeat((ms / 50).toInt()) { shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50)); Thread.sleep(5) }
    }

    private fun await(what: String, ok: () -> Boolean) {
        val end = System.currentTimeMillis() + 60_000
        while (!ok()) {
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(100))
            check(System.currentTimeMillis() < end) { "$what: not in time" }
            Thread.sleep(5)
        }
    }

    /** As a real measure: the pad's level follows its fader ([from]: the fader's level when it sounds at -12). */
    private fun measuresOf(p: Project, from: Float = fader(p)): GuideMeasures {
        val kick = p.guideTracks().first { it.role == GuideRoles.KICK }.key
        val level = -12f + GuideLevels.faderDb(fader(p)) - GuideLevels.faderDb(from)
        return GuideMeasures(at = 1L, tracks = mapOf(kick to -10f, "inst:" + pad(p).id to level), signature = GuideSignatures.sound(p))
    }

    private fun pad(p: Project) = p.instrumentTracks.first { it.name == "Nappe" }
    private fun fader(p: Project) = p.mixer.channels[InstrumentTrack.mixerChannel(pad(p).id)].volume

    private fun vm(): RhythmViewModel {
        File(app.filesDir, "projects").deleteRecursively()
        return RhythmViewModel(app).also { it.session.edit { jumpUp() } }
    }

    private class Player : GuideListenPlayer {
        var played = 0
        override fun play(pcm: Pcm, ended: () -> Unit): Boolean { played++; return true }
        override fun stop() {}
    }

    /** « Stéréo / Mono » asked on a card of the levels while the Guide's own measure (started by that card) ends. */
    @Test
    fun uneEcouteDemandeePendantLaMesureSEntend() {
        val vm = vm()
        val measured = CompletableDeferred<Unit>()
        val rendered = CompletableDeferred<Unit>()
        val guide = GuideViewModel(vm.session, scope, measurer = { p -> measured.await(); measuresOf(p) })
        val player = Player()
        val take = FloatArray(OfflineExport.SAMPLE_RATE * 2) { 0.1f }
        val listen = GuideListen(scope, project = { vm.project.value }, render = { _, _ -> null }, player = player,
            check = { _, _ -> rendered.await(); GuideCheckTakes(take, take, matched = false) })
        await("analysis") { !guide.ui.value.loading && guide.ui.value.cards.isNotEmpty() }
        val card = guide.ui.value.cards.getValue("mix.mono")
        val option = card.options.first { it.listen == "mono" }.id
        guide.measure()  // what the card does by itself as it shows (GuidePanel)
        await("measuring") { guide.ui.value.measuring }
        listen.toggle("mix.mono", option)
        idle(300)
        assertEquals(true, listen.state.value?.preparing)
        measured.complete(Unit)
        await("measured") { guide.measureCount == 1 }
        rendered.complete(Unit)
        idle(500)
        assertEquals("the check asked for is heard (its state: ${listen.state.value})", 1, player.played)
    }

    /** « Placer chaque piste pour moi » touched twice (nothing moves for the seconds the measure takes). */
    @Test
    fun placerChaquePisteToucheDeuxFoisNeDitPasDeMesurer() {
        val vm = vm()
        val gate = CompletableDeferred<Unit>()
        val said = ArrayList<String>()
        val before = fader(vm.project.value)
        val guide = GuideViewModel(vm.session, scope, measurer = { p -> gate.await(); measuresOf(p, before) }, said = { said += it })
        val notices = ArrayList<String>()
        scope.launch { guide.notices.collect { notices += it } }
        await("analysis") { !guide.ui.value.loading && guide.ui.value.cards.isNotEmpty() }
        guide.apply("mix.balance", "balance")
        idle(200)
        guide.apply("mix.balance", "balance")
        idle(200)
        gate.complete(Unit)
        await("balanced") { fader(vm.project.value) < before }
        idle(1_500)
        println("C18 double: edits=${guide.edits} notices=$notices said=$said")
        assertEquals("one thing done, said once: $said", 1, said.size)
        assertEquals("done once, no refusal said", emptyList<String>(), notices)
    }

    /** The song's sound changed while the measure « Placer chaque piste » waits for runs (a fader moved, a tempo). */
    @Test
    fun placerChaquePistePendantUnReglageLeDit() {
        val vm = vm()
        val gate = CompletableDeferred<Unit>()
        val said = ArrayList<String>()
        val guide = GuideViewModel(vm.session, scope, measurer = { p -> gate.await(); measuresOf(p) }, said = { said += it })
        val notices = ArrayList<String>()
        scope.launch { guide.notices.collect { notices += it } }
        await("analysis") { !guide.ui.value.loading && guide.ui.value.cards.isNotEmpty() }
        val before = fader(vm.project.value)
        guide.apply("mix.balance", "balance")
        await("measuring") { guide.ui.value.measuring }
        vm.session.edit { it.copy(tempoBpm = it.tempoBpm + 1) }
        idle(200)
        gate.complete(Unit)
        await("measure over") { !guide.ui.value.measuring }
        idle(1_500)
        assertTrue("placed, or a word on it: notices=$notices said=$said",
            fader(vm.project.value) < before || notices.isNotEmpty() || said.isNotEmpty())
    }

    /** A setting asked for, then the measure it waits for is stopped (the panel folded, the song played): said, not dropped. */
    @Test
    fun unReglageDontLaMesureEstArreteeLeDit() {
        val vm = vm()
        val gate = CompletableDeferred<Unit>()
        val guide = GuideViewModel(vm.session, scope, measurer = { p -> gate.await(); measuresOf(p) })
        val notices = ArrayList<String>()
        scope.launch { guide.notices.collect { notices += it } }
        await("analysis") { !guide.ui.value.loading && guide.ui.value.cards.isNotEmpty() }
        guide.apply("mix.balance", "balance")
        await("measuring") { guide.ui.value.measuring }
        guide.cancelMeasure()
        idle(500)
        assertEquals("one word on it: $notices", 1, notices.size)
        // The Guide's own measure, asked for by nobody, stops without a word; the setting can be asked for again.
        guide.measure()
        await("measuring again") { guide.ui.value.measuring }
        guide.cancelMeasure()
        idle(500)
        assertEquals(1, notices.size)
        val before = fader(vm.project.value)
        gate.complete(Unit)
        guide.apply("mix.balance", "balance")
        await("placed the second time") { fader(vm.project.value) < before }
    }
}
