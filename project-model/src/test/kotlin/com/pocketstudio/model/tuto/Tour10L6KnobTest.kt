package com.pocketstudio.model.tuto

import com.pocketstudio.model.Project
import com.pocketstudio.model.track
import com.pocketstudio.model.withTrack
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Tour 10, L6, D07: « Quand je règle detune ou glide comme demandé, l'étape se valide ; « Montre-moi » ne remet pas la
 * valeur à zéro. » Every "changed:synth:<role>:<KNOB>…" step of every course, at both levels, walked as the app plays
 * them: each knob it names is on the track's sound, turning each up 15 (as the panel asks) ticks it, and the last
 * frame of « Montre-moi » lowers none of the knobs the user had set.
 */
class Tour10L6KnobTest {
    @Test
    fun knobStepsTickWhenTurnedAsAskedAndShowMeKeepsTheValue() {
        val bad = ArrayList<String>()
        var seen = 0
        for (style in TutoCourse.STYLES) for (level in TutoLevel.entries) {
            val target = TutoTarget.of(style) ?: continue
            var p = target.blank()
            for (s in TutoCourse.of(style)!!.chaptersFor(level).flatMap { it.steps }) {
                if (s.manual || s.listening || s.check == "shared") continue
                val o = TutoPlay.play(s, p, target, level)
                val (role, knobs) = TutoChecks.knobsOf(s.check)
                if (s.check.startsWith("changed:synth:") && knobs.isNotEmpty()) {
                    seen++
                    val where = "$style $level ${s.id}"
                    if (o.end != TutoPlay.End.Done) bad += "$where: ${o.end} ${o.why}"
                    val start = o.before
                    val id = start?.let { TutoChecks.trackFor(it, role) }
                    if (start != null && id != null) {
                        val t = start.track(id)
                        val missing = knobs.filter { TutoChecks.knobValue(t, it) == null }
                        if (missing.isNotEmpty()) bad += "$where: bouton(s) $missing absent(s) du son de la piste"
                        // The user turns each knob up 15 from where it was.
                        val turned = knobs.fold(t) { u, k -> TutoChecks.knobValue(u, k)?.let { TutoChecks.withKnob(u, k, (it + 0.155f).coerceAtMost(1f)) } ?: u }
                        val q: Project = start.withTrack(turned)
                        if (!TutoPlay.done(s, q, target, TutoPlay.base(s, o.base, q))) bad += "$where: chaque bouton monté de 15, l'étape reste ouverte"
                        // A value the user set high first: « Montre-moi » must not bring it down.
                        val high = knobs.fold(t) { u, k -> TutoChecks.withKnob(u, k, 0.9f) }
                        val h = start.withTrack(high)
                        val shown = TutoPlay.showMe(s, h, target, level)?.frames?.lastOrNull()
                        val after = shown?.let { f -> TutoChecks.trackFor(f, role)?.let { f.track(it) } }
                        for (k in knobs) {
                            val was = TutoChecks.knobValue(high, k) ?: continue
                            val now = after?.let { TutoChecks.knobValue(it, k) }
                            if (now == null || now < was - 0.001f) bad += "$where: « Montre-moi » ramène le bouton $k de $was à $now"
                        }
                    }
                }
                p = o.project
            }
        }
        assertTrue(bad.joinToString("\n"), bad.isEmpty())
        assertTrue("seen=$seen", seen >= 8)
    }
}
