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
}
