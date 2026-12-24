package com.pocketstudio.model.tuto

import com.pocketstudio.model.guide.GuideStatus
import com.pocketstudio.model.Hit
import com.pocketstudio.model.Project
import com.pocketstudio.model.SoundLibrary
import com.pocketstudio.model.instrumentTracks
import com.pocketstudio.model.StarterWizard
import com.pocketstudio.model.SynthPatch
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Lot C18T-29: the share step of an empty song, the pad a step names, the soft cells and the piano of the stabs. */
class C18t29ModeleTest {

    private fun step(style: String, id: String, level: TutoLevel = TutoLevel.Facile): TutoStep =
        TutoCourse.of(style)!!.chaptersFor(level).flatMap { it.steps }.first { it.id == id }

    /** [p] with [hits] alone on [pad], its loop as long as [steps]. */
    private fun on(p: Project, pad: Int, steps: Int, hits: Map<Int, Hit>): Project =
        p.copy(drums = p.drums.copy(steps = steps, lanes = p.drums.lanes.mapIndexed { i, l -> if (i == pad) l.copy(hits = hits) else l }))

    private fun shared(p: Project) = p.copy(guide = p.guide.withStatus(TutoChecks.SHARED_CARD, GuideStatus.DONE, 0L, "keep"))

    // V1-115
    @Test
    fun unMorceauVideNeFinitPasLePartage() {
        for (style in TutoCourse.STYLES) {
            val target = TutoTarget.of(style)!!
            val share = TutoCourse.of(style)!!.chaptersFor(TutoLevel.Facile).flatMap { it.steps }.firstOrNull { it.check == "shared" } ?: continue
            assertFalse("$style: an empty song is not shared work", TutoChecks.done(share, shared(target.blank()), target))
            assertTrue("$style: a real song is", TutoChecks.done(share, shared(on(target.blank(), 0, 16, mapOf(0 to Hit()))), target))
        }
    }

    // V1-117: the pad the words name (the voice of the style's line), on its own.
    private val named = listOf(
        "afro_house" to "perc_do", "afro_house" to "hat_do", "afro_house" to "wood_do", "afrobeats" to "shaker_do",
        "amapiano" to "hat_do", "disco" to "perc_do", "disco" to "tamb_do", "minimal" to "perc2_do", "uk_garage" to "perc_do",
    )

    @Test
    fun lePadNommeParLaConsigneValideLEtape() {
        val refused = ArrayList<String>()
        for ((style, id) in named) for (level in TutoLevel.entries) {
            val target = TutoTarget.of(style)!!
            val s = TutoCourse.of(style)!!.chaptersFor(level).flatMap { it.steps }.firstOrNull { it.id == id } ?: continue
            val line = target.line(TutoChecks.argOf(s.check), TutoChecks.partOf(s))!!
            // As long as « Montre-moi » makes the loop of this step.
            val shown = TutoChecks.show(s, target.blank(), target)!!
            val steps = shown.drums.steps
            val hits = StarterWizard.hits(line, steps)
            if (!TutoChecks.done(s, on(target.blank(), line.voice!!, steps, hits), target)) refused += "$style/$id/$level pad ${line.voice}"
            assertTrue("$style/$id: the role's own pad still counts", TutoChecks.done(s, shown, target))
            assertFalse("$style/$id: another pad does not", TutoChecks.done(s, on(target.blank(), 1, steps, hits), target))
        }
        assertEquals(emptyList<String>(), refused)
    }

    // V1-021: a line that mixes quiet and very quiet cells asks to soften the very quiet ones only.
    @Test
    fun uneLigneTouteDouceNeDemandePasDAdoucirToutesSesCases() {
        val all = ArrayList<String>()
        for (style in TutoCourse.STYLES) for (level in TutoLevel.entries) {
            val target = TutoTarget.of(style)!!
            for (s in TutoCourse.of(style)!!.chaptersFor(level).flatMap { it.steps }) {
                if (!s.check.startsWith("lane:") || !TutoChecks.softChecked(s, target)) continue
                val line = target.line(TutoChecks.argOf(s.check), TutoChecks.partOf(s)) ?: continue
                if ('x' !in line.pattern || 'o' !in line.pattern) continue
                val shown = TutoChecks.show(s, target.blank(), target) ?: continue
                val loud = shown.copy(drums = shown.drums.copy(lanes = shown.drums.lanes.map { l -> l.copy(hits = l.hits.mapValues { (_, h) -> h.copy(velocity = 1f) }) }))
                val left = TutoChecks.softCellsLeft(s, loud, target)
                if (left.size == StarterWizard.hits(line, shown.drums.steps).size) all += "$style/$level/${s.id} ${line.pattern}: ${left.size}"
            }
        }
        assertEquals("every cell to soften, no loud one left", emptyList<String>(), all)
    }

    // V1-024
    @Test
    fun laPisteDesStabsDePianoEstUnPiano() {
        for (id in listOf("house", "pop")) {
            val target = TutoTarget.of(id)!!
            // The assistant sets the level, the width and the oversampling of every sound: the timbre is the rest.
            fun timbre(s: SynthPatch) = s.with(SynthPatch.GAIN, 0f).with(SynthPatch.WIDTH, 0f).with(SynthPatch.OVERSAMPLE, 0f)
            val piano = timbre(SoundLibrary.SYNTH.first { it.name == "Piano électrique" }.sound)
            val (made, track) = TutoChecks.partTrack(target.blank(), "pad", target)!!
            assertEquals("$id: the track the step makes", piano, timbre(made.instrumentTracks.first { it.id == track }.synth))
            assertEquals("$id: the example the step plays", piano, timbre(target.assistantSong.instrumentTracks.first { it.id == target.songTrack(StarterWizard.Part.Pad) }.synth))
        }
    }

    private fun hitsFor(s: TutoStep, target: TutoTarget, steps: Int, loud: Boolean = false): Map<Int, Hit> =
        StarterWizard.hits(target.line(TutoChecks.argOf(s.check), TutoChecks.partOf(s))!!, steps).mapValues { (_, h) -> if (loud) h.copy(velocity = 1f) else h }

    // C18-tuto-03, for the drums: the whole line is there in both levels, but only Pro's words ask for the soft hit.
    @Test
    fun unCoupFortNEstPasLeCoupDouxDemandeEnPro() {
        val kept = ArrayList<String>()
        var asked = 0
        for (style in TutoCourse.STYLES) {
            val target = TutoTarget.of(style)!!
            val facile = TutoCourse.of(style)!!.chaptersFor(TutoLevel.Facile).flatMap { it.steps }.associateBy { it.id }
            for (pro in TutoCourse.of(style)!!.chaptersFor(TutoLevel.Pro).flatMap { it.steps }) {
                val easy = facile[pro.id]?.takeIf { pro.check.startsWith("lane:") } ?: continue
                if (!TutoChecks.softChecked(pro, target) || TutoChecks.softChecked(easy, target)) continue
                val shown = TutoChecks.show(pro, target.blank(), target)!!
                val loud = shown.copy(drums = shown.drums.copy(lanes = shown.drums.lanes.map { l -> l.copy(hits = l.hits.mapValues { (_, h) -> h.copy(velocity = 1f) }) }))
                if (!TutoChecks.done(easy, loud, target) || TutoChecks.done(pro, loud, target)) continue
                asked++
                val ticked = TutoProgress(style, TutoLevel.Facile, done = setOf(pro.id))
                if (pro.id in TutoPlay.atLevel(ticked, TutoLevel.Pro, loud, target).done) kept += "$style/${pro.id}"
                assertTrue("$style/${pro.id}: played soft, it stays ticked", pro.id in TutoPlay.atLevel(ticked, TutoLevel.Pro, shown, target).done)
                assertTrue("$style/${pro.id}: back to Facile, nothing is lost", pro.id in TutoPlay.atLevel(ticked.copy(level = TutoLevel.Pro), TutoLevel.Facile, loud, target).done)
            }
        }
        assertTrue("some steps ask it", asked > 0)
        assertEquals(emptyList<String>(), kept)
    }

    // V1-117, the step after: the congas late on the pad where they were accepted.
    @Test
    fun lesCongasEnRetardValentSurLeurPad() {
        val target = TutoTarget.of("afrobeats")!!
        val laid = step("afrobeats", "conga_do", TutoLevel.Pro)
        val late = step("afrobeats", "conga_late", TutoLevel.Pro)
        val hits = hitsFor(laid, target, 32)
        val p = on(target.blank(), 14, 32, hits)
        assertTrue(TutoChecks.done(laid, p, target))
        assertFalse(TutoChecks.done(late, p, target))
        assertTrue(TutoChecks.done(late, on(p, 14, 32, hits.mapValues { (_, h) -> h.copy(offset = 8f) }), target))
        assertTrue("« Montre-moi » too", TutoChecks.done(late, TutoChecks.show(late, p, target)!!, target))
        // The rim of the snare, late on the pad 10, is not the congas.
        assertFalse(TutoChecks.done(late, on(p, 10, 32, hitsFor(step("afrobeats", "snare_do", TutoLevel.Pro), target, 32).mapValues { (_, h) -> h.copy(offset = 8f) }), target))
    }

    // V1-117, the pads crossed: the shaker on the pad its words name is the wood's own; nothing of it is crossed out or erased.
    @Test
    fun leBoisGardeUnPadQuandLeShakerEtLesCongasOntPrisLesSiens() {
        val target = TutoTarget.of("afro_house")!!
        val congas = step("afro_house", "perc_do"); val shaker = step("afro_house", "hat_do"); val wood = step("afro_house", "wood_do")
        for (congaPad in listOf(14, 10)) {
            val p = on(on(target.blank(), congaPad, 32, hitsFor(congas, target, 32)), 13, 32, hitsFor(shaker, target, 32))
            assertTrue(TutoChecks.done(congas, p, target)); assertTrue(TutoChecks.done(shaker, p, target)); assertFalse(TutoChecks.done(wood, p, target))
            assertTrue("congas on $congaPad: no hit of the shaker crossed out", TutoChecks.toErase(wood, p, target).isNullOrEmpty())
            val (pad, cells) = TutoPlay.hint(wood, p, target, 32, null, false)!!
            assertTrue("congas on $congaPad: dotted on a free pad, not $pad", p.drums.lanes[pad].hits.isEmpty())
            assertEquals(hitsFor(wood, target, 32).keys, cells)
            assertTrue("congas on $congaPad: the wood by hand on pad $pad", TutoChecks.done(wood, on(p, pad, 32, hitsFor(wood, target, 32)), target))
            val shown = TutoChecks.show(wood, p, target)!!
            for (s in listOf(congas, shaker, wood)) assertTrue("congas on $congaPad: « Montre-moi » keeps ${s.id}", TutoChecks.done(s, shown, target))
        }
    }

    // The pad of a line half written stays its own: the dots never jump to another one.
    @Test
    fun control_uneLigneEnCoursGardeSonPad() {
        for (style in TutoCourse.STYLES) {
            val target = TutoTarget.of(style)!!
            for (s in TutoCourse.of(style)!!.chaptersFor(TutoLevel.Facile).flatMap { it.steps }.filter { it.check.startsWith("lane:") }) {
                val lane = TutoChecks.laneOf(TutoChecks.argOf(s.check))
                var hits = emptyMap<Int, Hit>()
                for ((at, h) in hitsFor(s, target, 32)) {
                    hits = hits + (at to h)
                    val p = on(target.blank(), lane, 32, hits)
                    TutoPlay.hint(s, p, target, 32, null, false)?.let { assertEquals("$style/${s.id} ${hits.keys}", lane, it.first) }
                }
            }
        }
    }
}
