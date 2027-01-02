package com.pocketstudio.app.guide

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.model.EffectType
import com.pocketstudio.model.InstrumentTrack
import com.pocketstudio.model.PadSample
import com.pocketstudio.model.Project
import com.pocketstudio.model.StarterWizard
import com.pocketstudio.model.guide.GuideStatus
import com.pocketstudio.model.instrumentTracks
import com.pocketstudio.model.guide.guideTracks
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration

/** The Guide's plumbing (docs/PLAN-GUIDE.md G1): the analysis follows the project, each button is one undo step through the session. */
@RunWith(RobolectricTestRunner::class)
class GuideViewModelTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    private fun jumpUp(): Project {
        val style = StarterWizard.style("jump_up")!!
        return StarterWizard.build(style, style.lines.associate { it.role to null as PadSample? }, style.melody.mood,
            StarterWizard.defaultParts(style).associateWith { StarterWizard.soundsFor(it, style).first() })
    }

    /** Audit final: the style's sound cards (stage 1, shown first now) already decided: the song goes on to its effects. */
    private fun soundsKept(p: Project): Project {
        val ids = com.pocketstudio.model.guide.GuideLibrary.forProject(p).cards.filter { it.stage == 1 }.map { it.id }
        return p.copy(guide = ids.fold(p.guide) { g, id -> g.withStatus(id, GuideStatus.DONE, System.currentTimeMillis(), "keep") })
    }

    private fun vmWith(p: Project): RhythmViewModel {
        File(app.filesDir, "projects").deleteRecursively()
        return RhythmViewModel(app).also { vm -> vm.session.edit { p } }
    }

    /** Runs the main looper (its clock too: the analysis waits for the edits to settle) until [ok]. */
    private fun await(what: String, ok: () -> Boolean) {
        val end = System.currentTimeMillis() + 60_000
        while (!ok()) {
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(100))
            check(System.currentTimeMillis() < end) { "$what: not in time" }
            Thread.sleep(5)
        }
    }

    private fun Project.subStrip() = mixer.channels[InstrumentTrack.mixerChannel(instrumentTracks.first { it.name == "Sub" }.id)]

    /** The Sub's strip with the Guide's saturation (after « Basse audible », the assistant's own effect there). */
    private fun com.pocketstudio.model.Channel.saturated() = inserts.any { it.effect == EffectType.SATURATION }

    @Test
    fun theAnalysisFollowsTheProjectAndTheCardsAreOneUndoStepEach() {
        val vm = vmWith(soundsKept(jumpUp()))
        val guide = vm.guide
        await("first analysis") { !guide.ui.value.loading && guide.ui.value.next != null }
        val ui = guide.ui.value
        assertEquals("fx.review", ui.next!!.id)
        assertEquals(3, ui.summary.size)
        assertTrue(ui.header, ui.header.contains("Jump up DnB"))
        assertTrue("${ui.percent}", ui.percent in 30..70)
        assertTrue(ui.plan.isNotEmpty() && ui.plan.first().settled)
        assertTrue(ui.sheets.any { it.track.name == "Basse" })
        // The chains as the Guide first saw them, kept quietly (no undo step for it).
        assertTrue(vm.project.value.guide.seen.isNotEmpty())

        // « Écouter piste par piste »: the card is done, the next one comes; only the Guide's state changed: no engine update.
        val syncs = vm.guideSyncs
        guide.apply("fx.review", "keep")
        await("after apply") { guide.ui.value.next?.id == "fx.drums" }
        assertEquals(GuideStatus.DONE, vm.project.value.guide.statusOf("fx.review"))
        assertEquals(syncs, vm.guideSyncs)

        // An option that changes the song: the sub gets its saturation (the engine follows); one undo takes it back with the card.
        val before = vm.project.value.subStrip()
        guide.apply("fx.sub", "light")
        await("sub saturated") { vm.project.value.subStrip().saturated() }
        assertEquals(syncs + 1, vm.guideSyncs)
        await("sub undoable") { guide.ui.value.cards["fx.sub"]?.undoable == true }
        vm.undo()
        assertEquals(before, vm.project.value.subStrip())
        assertEquals(GuideStatus.TODO, vm.project.value.guide.statusOf("fx.sub"))
        vm.redo()
        assertTrue(vm.project.value.subStrip().saturated())
        // « Annuler mon choix » is a step of its own.
        guide.undoChoice("fx.sub")
        await("undone") { vm.project.value.subStrip() == before }
        vm.undo()
        assertTrue(vm.project.value.subStrip().saturated())

        // « Plus tard » and « Sauter »: one step each.
        guide.later("fx.drums")
        await("later") { guide.ui.value.next?.id == "fx.bass" }
        guide.skip("fx.bass")
        await("skipped") { vm.project.value.guide.statusOf("fx.bass") == GuideStatus.SKIPPED }
        vm.undo()
        assertEquals(GuideStatus.TODO, vm.project.value.guide.statusOf("fx.bass"))
        assertEquals(GuideStatus.LATER, vm.project.value.guide.statusOf("fx.drums"))
    }

    /** Revue neuve (MOYEN 1): « Garder ce son » touched twice before the panel moves on is one change, one undo step. */
    @Test
    fun keepTouchedTwiceIsOneUndoStep() {
        val vm = vmWith(jumpUp())
        val guide = vm.guide
        await("first analysis") { !guide.ui.value.loading && guide.ui.value.next?.id == "sound.kick" }
        val edits = guide.edits
        guide.apply("sound.kick", "keep")
        await("kept") { vm.project.value.guide.statusOf("sound.kick") == GuideStatus.DONE }
        guide.apply("sound.kick", "keep")
        await("next card") { !guide.ui.value.loading && guide.ui.value.next?.id != "sound.kick" }
        assertEquals(edits + 1, guide.edits)
        vm.undo()
        assertEquals(GuideStatus.TODO, vm.project.value.guide.statusOf("sound.kick"))
    }

    /**
     * Audit final (23 #1, #3, #13): the style's lesson first (its kick), the step and the % count the same cards,
     * and the melody rules the analysis checks are said on the lead's card.
     */
    @Test
    fun theStylesSoundsComeFirstAndTheStepAgreesWithThePercent() {
        val vm = vmWith(jumpUp())
        val guide = vm.guide
        await("first analysis") { !guide.ui.value.loading && guide.ui.value.next != null }
        val ui = guide.ui.value
        assertEquals("sound.kick", ui.next!!.id)
        val settled = ui.plan.sumOf { s -> s.items.count { it.status.settled } }
        assertEquals(settled + 1, ui.step)
        assertEquals(ui.total - ui.toDecide, settled)
        assertEquals(Math.round(100f * settled / ui.total), ui.percent)
        // Remix testers: the bar says the card to do, no « Étape n/N » that moved when a card got done elsewhere.
        assertEquals(ui.next!!.title, com.pocketstudio.app.guide.guideStepLine(ui))
        val lead = ui.cards.getValue("sound.lead")
        // C18T-01: the melody's verdict lost its « règles de mélodie » for plain words: nothing to change, or the one thing to do.
        assertTrue(lead.heard.toString(), lead.heard.any { it.startsWith("Lead : ") && ("rien à changer" in it || "À faire : " in it) })
    }

    /** Audit final (23 #6, #7): a song made by hand hears its own tempo; « Qu'est-ce qui rend ce Drop à toi ? » can be done. */
    @Test
    fun aSongMadeByHandSaysItsTempoAndYourTouchCanBeDone() {
        val vm = vmWith(Project(name = "À la main", tempoBpm = 95.0).let { it.copy(drums = it.drums.toggle(0, 0).toggle(0, 8)) })
        val guide = vm.guide
        await("first analysis") { !guide.ui.value.loading }
        val frame = guide.ui.value.cards.getValue("frame.style")
        assertTrue(frame.why, frame.why.contains("95 BPM"))
        assertTrue(frame.options.toString(), frame.options.any { it.label == "Garder 95 BPM" })
        assertTrue(guide.ui.value.cards.values.none { c -> "{bpm}" in c.why || "120" in c.why || c.options.any { "{bpm}" in it.label } })
        // An effects card only for a track that has effects.
        assertTrue(guide.ui.value.cards["fx.bass"] == null)
        guide.apply("arr.yours", "done")
        await("your touch") { vm.project.value.guide.statusOf("arr.yours") == GuideStatus.DONE }
    }

    /** Review G2: a choice that cannot come back without erasing a later edit is refused, and said. */
    @Test
    fun aRefusedUndoIsSaid() {
        val vm = vmWith(jumpUp())
        val guide = vm.guide
        await("first analysis") { !guide.ui.value.loading }
        val notices = ArrayList<String>()
        val job = kotlinx.coroutines.MainScope().launch(kotlinx.coroutines.Dispatchers.Main.immediate) { guide.notices.collect { notices += it } }
        guide.apply("fx.sub", "light")
        await("applied") { vm.project.value.guide.history.isNotEmpty() }
        // Audit ultra round 1, n° 25: the choice itself is said apart (« Fait : … » with « Annuler »), not as a notice.
        assertTrue(notices.toString(), notices.isEmpty())
        assertTrue(vm.done.value.orEmpty(), vm.done.value?.startsWith("C'est fait") == true)
        // The same effect changed by hand since.
        val ch = InstrumentTrack.mixerChannel(vm.project.value.instrumentTracks.first { it.name == "Sub" }.id)
        vm.session.edit { p -> p.copy(mixer = p.mixer.copy(channels = p.mixer.channels.mapIndexed { i, c ->
            if (i == ch) c.copy(inserts = c.inserts.toMutableList().also { l ->
                val k = l.indexOfFirst { it.effect == EffectType.SATURATION }
                l[k] = l[k].copy(params = listOf(0.9f) + l[k].params.drop(1))
            }) else c
        })) }
        val edited = vm.project.value.subStrip()
        guide.undoChoice("fx.sub")
        await("said") { notices.isNotEmpty() }
        assertEquals(edited, vm.project.value.subStrip())
        assertEquals(GuideStatus.DONE, vm.project.value.guide.statusOf("fx.sub"))
        job.cancel()
    }

    @Test
    fun anOptionThatOpensAScreenAsksForItAndChangesNothing() {
        val vm = vmWith(jumpUp())
        val guide = vm.guide
        await("first analysis") { !guide.ui.value.loading }
        val opened = ArrayList<GuideOpen>()
        val job = kotlinx.coroutines.MainScope().launchCollect(guide, opened)
        val before = vm.project.value
        guide.apply("fx.review", "all")
        await("opened") { opened.isNotEmpty() }
        assertEquals("mixer.whatplays", opened.single().spot)
        assertEquals(before, vm.project.value)
        job.cancel()
    }

    @Test
    fun theModeSimpleAndTheEditorAreFollowed() {
        val vm = vmWith(jumpUp())
        val guide = vm.guide
        await("first analysis") { !guide.ui.value.loading }
        guide.setSimple(true)
        await("simple") { guide.ui.value.simple }
        assertTrue(guide.ui.value.plan.all { it.stage in setOf(1, 4, 6, 7) })
        // A pan moved in the mixer: the analysis sees it, the pans card is ticked without the Guide.
        val lead = InstrumentTrack.mixerChannel(vm.project.value.instrumentTracks.first { it.name == "Lead" }.id)
        vm.session.edit { p -> p.copy(mixer = p.mixer.copy(channels = p.mixer.channels.mapIndexed { i, c -> if (i == lead) c.copy(pan = 0.3f) else c })) }
        await("pans ticked") { guide.ui.value.cards["mix.pans"]?.status == GuideStatus.DONE_ELSEWHERE }
        assertFalse(guide.ui.value.facts.any { it.id == "mix.no_pans" })
        // A burst of edits is analysed once it settles, not at each one.
        val count = guide.analyses
        repeat(20) { k -> vm.session.edit("burst") { p -> p.copy(tempoBpm = 170.0 + k * 0.1) } }
        await("burst") { guide.analyses > count }
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(1000))
        assertTrue("${guide.analyses - count} analyses", guide.analyses - count <= 2)
    }

    /**
     * G4: « Voilà ce que j'ai mis » lists every effect with its why, one is retired without deciding
     * the card; « Placer chaque piste pour moi » measures the song first (the app's renders), then
     * moves the faders; a measure taken on another sound is left aside.
     */
    @Test
    fun theEffectsAreListedAndTheBalanceIsMeasuredFirst() {
        val vm = vmWith(jumpUp())
        await("first analysis") { !vm.guide.ui.value.loading }
        val padFader = vm.project.value.let { p -> p.mixer.channels[InstrumentTrack.mixerChannel(p.instrumentTracks.first { it.name == "Nappe" }.id)].volume }
        val measured = ArrayList<Project>()
        val scope = kotlinx.coroutines.MainScope()
        val guide = GuideViewModel(vm.session, scope, measurer = { p ->
            measured += p
            val kick = p.guideTracks().first { it.role == com.pocketstudio.model.guide.GuideRoles.KICK }.key
            val padTrack = p.instrumentTracks.first { it.name == "Nappe" }.id
            val pad = "inst:$padTrack"
            // V2-386 « L’étape des volumes est dite faite : aucune piste n’est « pas à sa place » dessous. »: a level heard follows its fader.
            val heard = -12f + com.pocketstudio.model.guide.GuideLevels.run { faderDb(p.mixer.channels[InstrumentTrack.mixerChannel(padTrack)].volume) - faderDb(padFader) }
            com.pocketstudio.model.guide.GuideMeasures(at = 1L, tracks = mapOf(kick to -10f, pad to heard), monoLossDb = 1f, phoneDb = -9f,
                signature = com.pocketstudio.model.guide.GuideSignatures.sound(p))
        })
        await("analysis") { !guide.ui.value.loading && guide.ui.value.cards.isNotEmpty() }
        val review = guide.ui.value.cards.getValue("fx.review")
        assertTrue(review.effects.size >= 10)
        val bass = review.effects.first { it.trackName == "Basse" }
        assertTrue(bass.why, bass.why.isNotBlank())
        assertFalse(bass.off)
        // The bass's own card lists the bass's effects only.
        assertTrue(guide.ui.value.cards.getValue("fx.bass").effects.all { it.track == bass.track })
        guide.apply("fx.review", bass.option)
        await("retired") { guide.ui.value.cards.getValue("fx.review").effects.first { it.option.endsWith(bass.option.substringAfter("off")) }.off }
        assertEquals(GuideStatus.TODO, vm.project.value.guide.statusOf("fx.review"))
        // The balance: measured, then the pad brought back 6 dB.
        val pad = InstrumentTrack.mixerChannel(vm.project.value.instrumentTracks.first { it.name == "Nappe" }.id)
        val fader = vm.project.value.mixer.channels[pad].volume
        assertFalse(guide.ui.value.measured)
        guide.apply("mix.balance", "balance")
        await("balanced") { vm.project.value.mixer.channels[pad].volume < fader }
        // G4 review: the faders moved, the song's loudness is measured again (never read stale).
        await("measured after the balance") { measured.size == 2 && guide.measureCount == 2 }
        await("measured") { guide.ui.value.measured && guide.ui.value.cards["mix.balance"]?.status == GuideStatus.DONE }
        // The checks: what the Guide hears, said on their cards.
        assertTrue(guide.ui.value.cards.getValue("mix.mono").heard.single().contains("1"))
        assertEquals(GuideStatus.DONE_ELSEWHERE, guide.ui.value.cards.getValue("mix.phone").status)
        // Measured again only once the sound changed.
        guide.measure()
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(500))
        assertEquals(2, measured.size)
        vm.session.edit { p -> p.copy(tempoBpm = p.tempoBpm + 1) }
        assertFalse(com.pocketstudio.model.guide.GuideFacts.of(vm.project.value).holds("measured", "song"))
        guide.measure()
        await("measured again") { measured.size == 3 }
        scope.cancel()
    }

    /**
     * G4 review: « Placer chaque piste pour moi » touched while a measure runs waits for it (it did
     * nothing before); a measure stopped (the music starts, the panel closes) leaves the song as it was.
     */
    @Test
    fun aBalanceAskedDuringAMeasureWaitsForItAndAMeasureCanBeStopped() {
        val vm = vmWith(jumpUp())
        await("first analysis") { !vm.guide.ui.value.loading }
        val scope = kotlinx.coroutines.MainScope()
        var gate = kotlinx.coroutines.CompletableDeferred<Unit>()
        var calls = 0
        val guide = GuideViewModel(vm.session, scope, measurer = { p ->
            calls++
            gate.await()
            val kick = p.guideTracks().first { it.role == com.pocketstudio.model.guide.GuideRoles.KICK }.key
            val pad = "inst:" + p.instrumentTracks.first { it.name == "Nappe" }.id
            com.pocketstudio.model.guide.GuideMeasures(at = 1L, tracks = mapOf(kick to -10f, pad to -12f), signature = com.pocketstudio.model.guide.GuideSignatures.sound(p))
        })
        await("analysis") { !guide.ui.value.loading && guide.ui.value.cards.isNotEmpty() }
        // Stopped halfway: nothing written.
        guide.measure()
        await("measuring") { calls == 1 && guide.ui.value.measuring }
        guide.cancelMeasure()
        await("stopped") { !guide.ui.value.measuring }
        assertEquals(null, vm.project.value.guide.measures)
        // A measure runs, the balance is asked for meanwhile: it waits, then moves the pad's fader.
        val ch = InstrumentTrack.mixerChannel(vm.project.value.instrumentTracks.first { it.name == "Nappe" }.id)
        val fader = vm.project.value.mixer.channels[ch].volume
        guide.measure()
        await("measuring again") { calls == 2 && guide.ui.value.measuring }
        guide.apply("mix.balance", "balance")
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(300))
        assertEquals(fader, vm.project.value.mixer.channels[ch].volume)
        gate.complete(Unit)
        await("balanced after the measure") { vm.project.value.mixer.channels[ch].volume < fader }
        assertTrue(guide.measureCount >= 1)
        scope.cancel()
    }
}

/** Collects [guide]'s screens to open into [into]. */
private fun kotlinx.coroutines.CoroutineScope.launchCollect(guide: GuideViewModel, into: MutableList<GuideOpen>) =
    launch(kotlinx.coroutines.Dispatchers.Main.immediate) { guide.opens.collect { into += it } }
