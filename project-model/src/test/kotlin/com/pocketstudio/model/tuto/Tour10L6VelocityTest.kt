package com.pocketstudio.model.tuto

import com.pocketstudio.model.Hit
import com.pocketstudio.model.Note
import com.pocketstudio.model.Project
import com.pocketstudio.model.allScenes
import com.pocketstudio.model.switchScene
import com.pocketstudio.model.tuto.TutoPlay.End
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Tour 10, lot L6, V3 (tester's G3 and G3 bis, « vélocité non vérifiée »: house P2 kick, afro_house P2 kick, amapiano
 * F2 kick, gabber F3 clap, jersey_club P3 clap; tech_house P3, amapiano P5, liquid_dnb P5, pop P6 bass; disco P4,
 * lofi P2 pad; disco P5, jersey_club P6 lead). Acceptance: « Une étape qui parle de coups doux ou forts n'est cochée
 * qu'avec la nuance, et « Montre-moi » la pose. » Every step whose words speak of it, with no later velocity step:
 * « Montre-moi » changes some strength, and with every strength put back to plain the step is not done.
 */
class Tour10L6VelocityTest {
    /** Words about the sound, not the strength: liquid_dnb « pompe douce » (the side-chain), afro_house « doux et sans clic » (the kick's tone). */
    private val timbre = setOf("liquid_dnb/bass_do", "afro_house/kick_do")
    private val velocityRe = Regex("""vélocité|\bdoux\b|\bdouces?\b|plus forts?\b|accent|nuance""", RegexOption.IGNORE_CASE)

    private fun strengths(p: Project): Map<String, Float> {
        val m = HashMap<String, Float>()
        p.allScenes.forEachIndexed { i, s ->
            s.drums.lanes.forEachIndexed { l, lane -> lane.hits.forEach { (st, h) -> m["$i d $l $st"] = h.velocity } }
            s.synthNotes.notes.forEach { n -> m["$i n 0 ${n.start} ${n.pitch}"] = n.velocity }
            s.trackNotes.forEach { (id, c) -> c.notes.forEach { n -> m["$i n $id ${n.start} ${n.pitch}"] = n.velocity } }
        }
        return m
    }

    /** [p] with every hit and note at its plain strength (1 for a hit, 0.85 for a note) where [moved] says so. */
    private fun plain(p: Project, moved: Set<String>): Project {
        fun hits(i: Int, l: Int, h: Map<Int, Hit>) = h.mapValues { (st, x) -> if ("$i d $l $st" in moved) x.copy(velocity = 1f) else x }
        fun notes(i: Int, id: Int, ns: List<Note>) = ns.map { n -> if ("$i n $id ${n.start} ${n.pitch}" in moved) n.copy(velocity = 0.85f) else n }
        var q = p
        for (i in p.allScenes.indices) {
            q = edit(q, i) { r ->
                r.copy(
                    drums = r.drums.copy(lanes = r.drums.lanes.mapIndexed { l, lane -> lane.copy(hits = hits(i, l, lane.hits)) }),
                    synthNotes = r.synthNotes.copy(notes = notes(i, 0, r.synthNotes.notes)),
                    tracks = r.tracks.map { t -> t.copy(notes = t.notes.copy(notes = notes(i, t.id, t.notes.notes))) },
                )
            }
        }
        return q
    }

    private fun edit(p: Project, i: Int, f: (Project) -> Project): Project =
        if (p.scenes.isEmpty()) f(p) else f(p.switchScene(i)).switchScene(p.scene)

    @Test
    fun aStepSpeakingOfStrengthTicksOnlyWithIt() {
        val bad = ArrayList<String>()
        var seen = 0
        for (style in TutoCourse.STYLES) for (level in TutoLevel.entries) {
            val target = TutoTarget.of(style)!!
            var p = target.blank()
            val flat = TutoCourse.of(style)!!.chaptersFor(level).flatMap { it.steps }
            for (s in flat.filterNot { it.manual || it.listening || it.check == "shared" }) {
                val from = p
                val o = TutoPlay.play(s, p, target, level)
                p = o.project
                if (o.end != End.Done || o.before == null || "$style/${s.id}" in timbre || !velocityRe.containsMatchIn(s.textFor(level))) continue
                if (flat.drop(flat.indexOf(s) + 1).any { it.check.startsWith("velocity") }) continue
                val start = o.before ?: from
                val was = strengths(start)
                val now = strengths(o.project)
                val changed = now.filter { (k, v) -> was[k] != v }
                if (changed.isEmpty()) continue
                seen++
                val moved = changed.filter { (k, v) -> v != (was[k] ?: if (k.contains(" d ")) 1f else 0.85f) }.keys
                val base = TutoPlay.base(s, o.base, start)
                if (moved.isEmpty()) bad += "$style $level ${s.id} [${s.check}]: « Montre-moi » ne pose aucune nuance"
                else if (TutoPlay.done(s, plain(o.project, moved), target, base)) bad += "$style $level ${s.id} [${s.check}]: cochée sans la nuance"
            }
        }
        assertTrue("nothing seen", seen > 20)
        assertTrue("${bad.size}\n" + bad.joinToString("\n"), bad.isEmpty())
    }
}
