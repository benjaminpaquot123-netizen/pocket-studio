package com.pocketstudio.app.guide

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.rhythm.RhythmViewModel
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

/** C18T-56, C18-tuto-05: a setting asked of the Guide is made, or said not made. */
@RunWith(RobolectricTestRunner::class)
class C18t56GuideTest {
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

    /** « Placer chaque piste pour moi », then the panel folded before the measure ends: done, or said not done. */
    @Test
    fun placerChaquePisteAbandonneLeDit() {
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
        guide.cancelMeasure()  // the panel folds, or the song plays (AppRoot)
        gate.complete(Unit)
        idle(1_500)
        assertTrue("placed, or a word on it: notices=$notices said=$said",
            fader(vm.project.value) < before || notices.isNotEmpty() || said.isNotEmpty())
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

    /** What the Guide listens to by itself, stopped: nobody asked for anything, nothing is said. */
    @Test
    fun uneEcouteDuGuideSeulArreteeResteMuette() {
        val vm = vm()
        val gate = CompletableDeferred<Unit>()
        val guide = GuideViewModel(vm.session, scope, measurer = { p -> gate.await(); measuresOf(p) })
        val notices = ArrayList<String>()
        scope.launch { guide.notices.collect { notices += it } }
        await("analysis") { !guide.ui.value.loading && guide.ui.value.cards.isNotEmpty() }
        guide.measure()
        await("measuring") { guide.ui.value.measuring }
        guide.cancelMeasure()
        gate.complete(Unit)
        idle(500)
        assertEquals(emptyList<String>(), notices)
    }
}
