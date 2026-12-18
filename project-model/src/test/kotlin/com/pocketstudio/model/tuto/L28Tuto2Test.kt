package com.pocketstudio.model.tuto

import com.pocketstudio.model.NoteClip
import com.pocketstudio.model.Project
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Lot L28-TUTO-2 (tutorial, part 2): the model side of its defects. */
class L28Tuto2Test {
    /** Plays a course at [level] up to the step [id], each step before it done as « Montre-moi » does. */
    private fun upTo(style: String, level: TutoLevel, id: String): Pair<TutoStep, Project> {
        val target = TutoTarget.of(style)!!
        var p: Project = target.blank()
        for (s in TutoCourse.of(style)!!.chaptersFor(level).flatMap { it.steps }) {
            var guard = 0
            while (guard++ < 10) p = TutoChecks.need(s, p, target)?.let { TutoChecks.fulfil(it, s, p, target)?.first } ?: break
            if (s.id == id) return s to p
            if (!TutoChecks.done(s, p, target)) p = TutoChecks.show(s, p, target) ?: p
        }
        error("$style has no step $id at $level")
    }

    /** SONS-50: « touche les 2 notes en pointillé de la mesure 1 »: two dotted notes, both in bar 1, none elsewhere. */
    @Test
    fun jumpUpLeadDotsOnlyTheTwoNotesOfBarOne() {
        val target = TutoTarget.of("jump_up")!!
        for (level in TutoLevel.entries) {
            val (step, p) = runCatching { upTo("jump_up", level, "lead_do") }.getOrNull() ?: continue
            if ("les 2 notes en pointillé de la mesure 1" !in step.textFor(level)) continue // Pro names bars 1 and 3
            val (_, notes) = TutoPlay.notes(step, p, target) ?: error("no dotted notes at $level")
            val bar = p.stepsPerBar * NoteClip.TICKS_PER_STEP
            assertEquals("$level: dotted notes ${notes.map { it.start }}", 2, notes.size)
            assertTrue("$level: a dotted note past bar 1", notes.all { it.start < bar })
        }
    }

    /** SONS-61: a swing step ticks at the value it asks for, not one point before or after (7 % was ticked at 4 %). */
    @Test
    fun swingTicksAtItsValueOnly() {
        val bad = ArrayList<String>()
        var seen = 0
        for (style in TutoCourse.STYLES) {
            val c = TutoCourse.of(style) ?: continue
            val step = c.chapters.flatMap { it.steps }.firstOrNull { it.check == "swing" } ?: continue
            val target = TutoTarget.of(style)!!
            val want = TutoChecks.swingShown(target.style.swing)
            fun at(n: Int) = TutoChecks.done(step, target.blank().copy(swing = n / 100.0 * Project.MAX_SWING), target)
            seen++
            if (!at(want)) bad += "$style: not ticked at $want %"
            if (want > 1 && at(want - 1)) bad += "$style: ticked at ${want - 1} % before $want %"
            if (at(want + 1)) bad += "$style: ticked at ${want + 1} % past $want %"
            val shown = TutoChecks.show(step, target.blank(), target)
            if (shown != null && TutoChecks.swingShown(shown.swing) != want) bad += "$style: the demo sets ${TutoChecks.swingShown(shown.swing)} %, not $want %"
        }
        assertTrue("only $seen swing steps", seen >= 10)
        assertTrue(bad.joinToString("\n"), bad.isEmpty())
    }

    /**
     * TUTOA-24: with the techno packs on the phone, the kit the tutorial hands over covers the whole drum line-up
     * (kick and rumble included), not four pads. The model side is whole: the pads left as the studio's in the
     * tester's run come from how the app loads and names them (RhythmViewModel.loadTutoKit, outside this lot).
     */
    @Test
    fun technoKitCoversKickAndEveryPackPad() {
        val t = TutoTarget.of("techno")!!
        val techno = com.pocketstudio.model.PackManifest("techno", "Techno", sounds = listOf("kick", "clap", "hat", "open_hat", "perc").map { com.pocketstudio.model.PackSound("$it.wav", it, it) })
        val tr909 = com.pocketstudio.model.PackManifest("tr909", "TR-909", sounds = listOf("kick", "snare", "clap", "hat", "open_hat", "perc").map { com.pocketstudio.model.PackSound("9$it.wav", it, it) })
        val sel = com.pocketstudio.model.PackManifest("sel_techno", "Sel", sounds = listOf("clap", "snare").map { com.pocketstudio.model.PackSound("s$it.wav", it, it) })
        val sounds = TutoKit.sounds(t, listOf(techno, tr909, sel))
        // Lot KICK-3 (K3-3) replaces « pad 0 takes techno's kick.wav »: Benjamin chose techno's studio kick, so the
        // kick pad stays the kit's and the pack covers every other pad.
        assertFalse(0 in sounds)
        assertTrue("only ${sounds.keys} pads from the kit", sounds.size >= 5)
    }
}
