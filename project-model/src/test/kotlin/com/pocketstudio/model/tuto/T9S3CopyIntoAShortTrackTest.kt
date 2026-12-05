package com.pocketstudio.model.tuto

import com.pocketstudio.model.Project
import com.pocketstudio.model.track
import com.pocketstudio.model.withTrack
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Tour 9, series 3, T21 (ch. 5 Pro, seat e, tablet, 130 %): the bass track made from « + Spur → Bass » (the app's sheet, a
 * one-bar clip, « Takt 1/1 »), its bar 1 written, « Auf die nächsten Takte kopieren » then « Kopieren » three times: nothing
 * changed, the counter stayed 1/1 (seat d, whose track came from the step's own button, long enough, was not stopped).
 * Acceptance: « Copier remplit les mesures suivantes, même sur une piste que j'ai créée moi-même. » Every style and level:
 * the first « Copier » step on a track, that track only as long as its bars written (bar 1 for most): « Copier » fills the next bars,
 * and the clip is as long as the course's line, so its last bar can be written.
 */
class T9S3CopyIntoAShortTrackTest {
    private fun upTo(style: String, level: TutoLevel, id: String): Project {
        val target = TutoTarget.of(style)!!
        var p = target.blank()
        for (s in TutoCourse.of(style)!!.chaptersFor(level).flatMap { it.steps }) {
            if (s.id == id) return p
            if (s.listening) continue
            var tries = 0
            while (!TutoChecks.done(s, p, target, null) && tries++ < 8) {
                val need = TutoChecks.need(s, p, target, null)
                val q = need?.let { TutoChecks.fulfil(it, s, p, target)?.first } ?: TutoChecks.show(s, p, target) ?: break
                if (q == p) break
                p = q
            }
        }
        error("no step $id")
    }

    @Test
    fun copyFillsTheNextBarsOfATrackMadeOneBarLong() {
        val bad = ArrayList<String>()
        var checked = 0
        for (style in TutoCourse.STYLES) for (level in listOf(TutoLevel.Facile, TutoLevel.Pro)) {
            val target = TutoTarget.of(style)!!
            val steps = TutoCourse.of(style)!!.chaptersFor(level).flatMap { it.steps }
            var found: Pair<TutoStep, Project>? = null
            for (s in steps) {
                if (!s.check.startsWith("notes:")) continue
                val p = upTo(style, level, s.id)
                val need = TutoChecks.need(s, p, target, null) as? TutoNeed.Copy ?: continue
                if (need.role == "hat" || need.role == TutoTarget.ACID) continue
                found = s to p
                break
            }
            val (step, full) = found ?: continue
            val role = (TutoChecks.need(step, full, target, null) as TutoNeed.Copy).role
            val id = TutoChecks.trackFor(full, role) ?: continue
            val clip = full.track(id).notes
            // As « + Piste » makes it (one bar), lengthened by hand only as far as the bars written (bar 1 alone for most).
            val written = clip.notes.maxOfOrNull { it.start }?.let { it / TutoChecks.BAR_TICKS + 1 } ?: continue
            val short = clip.copy(steps = 16 * written)
            if (short.steps >= clip.steps) continue
            var p = full.withTrack(full.track(id).copy(notes = short))
            checked++
            val r = TutoChecks.fulfil(TutoNeed.Copy(role), step, p, target)?.first
            if (r == null) { bad += "$style/$level/${step.id}: « Copier » did nothing"; continue }
            p = r
            val c = p.track(id).notes
            if (c.notes.none { it.start >= short.ticks && it.start < c.ticks }) bad += "$style/$level/${step.id}: nothing past bar $written (clip ${c.steps} steps)"
            if (c.steps < clip.steps) bad += "$style/$level/${step.id}: the clip ${c.steps} steps, the course's ${clip.steps}"
        }
        assertTrue("checked $checked", checked >= 5)
        assertEquals("${bad.size} copies:\n" + bad.take(30).joinToString("\n"), 0, bad.size)
    }
}
