package com.pocketstudio.model.tuto

import com.pocketstudio.model.Hit
import com.pocketstudio.model.Note
import com.pocketstudio.model.NoteClip
import com.pocketstudio.model.Project
import com.pocketstudio.model.StarterWizard
import com.pocketstudio.model.addTrack
import com.pocketstudio.model.track
import com.pocketstudio.model.withTrack
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Lot C18T-N11: the bassoon that is no bass, « Tous doux » on the hats, and the lines that share a pad. */
class C18tN11PadsTest {
    private val house = TutoTarget.of("afro_house")!!

    private fun step(style: String, id: String, level: TutoLevel = TutoLevel.Facile): TutoStep =
        TutoCourse.of(style)!!.chaptersFor(level).flatMap { it.steps }.first { it.id == id }

    private fun on(p: Project, pad: Int, steps: Int, hits: Map<Int, Hit>): Project =
        p.copy(drums = p.drums.copy(steps = steps, lanes = p.drums.lanes.mapIndexed { i, l -> if (i == pad) l.copy(hits = hits) else l }))

    private fun hitsFor(s: TutoStep, target: TutoTarget, steps: Int = 32): Map<Int, Hit> =
        StarterWizard.hits(target.line(TutoChecks.argOf(s.check))!!, steps)

    private val congas = step("afro_house", "perc_do")
    private val shaker = step("afro_house", "hat_do")
    private val wood = step("afro_house", "wood_do")

    private fun named(name: String, pitch: Int, chord: Boolean = false): Pair<Project, Int> {
        val p = Project().addTrack(name)!!
        val id = p.tracks.last().id
        val notes = (0 until 4).flatMap { i -> listOf(Note(start = i * 4, length = 4, pitch = pitch)) + if (chord) listOf(Note(start = i * 4, length = 4, pitch = pitch + 4)) else emptyList() }
        return p.withTrack(p.track(id).copy(name = name, notes = NoteClip(notes = notes))) to id
    }

    // Point 4 (AIL-36): « Une piste nommée « Basson » n'est jamais prise pour la basse. »
    @Test
    fun leBassonNEstPasLaBasse() {
        val wrong = ArrayList<String>()
        for (name in listOf("Basson", "Mon basson", "Bassons", "Bassoon", "Contrebasson", "Contrebassoon")) for (pitch in listOf(40, 60)) {
            val (p, id) = named(name, pitch)
            if (TutoChecks.roleOf(p, id) != "lead") wrong += "$name at $pitch: ${TutoChecks.roleOf(p, id)}"
            if (TutoChecks.trackFor(p, "bass") == id) wrong += "$name at $pitch is the bass track"
        }
        assertEquals(emptyList<String>(), wrong)
        named("Basson", 40, chord = true).let { (p, id) -> assertEquals("pad", TutoChecks.roleOf(p, id)) }
        named("Basson lead", 40).let { (p, id) -> assertEquals("lead", TutoChecks.roleOf(p, id)) }
    }

    @Test
    fun control_lesVraiesBassesEtLeContreChantRestent() {
        for ((name, role) in listOf("Basse" to "bass", "Ma basse 2" to "bass", "Bassline" to "bass", "808" to "bass", "Contre-chant" to TutoTarget.COUNTER, "Sub" to "sub", "Nappe" to TutoTarget.PAD2, "Accords" to "pad"))
            named(name, 60).let { (p, id) -> assertEquals(name, role, TutoChecks.roleOf(p, id)) }
        named("Piste 2", 40).let { (p, id) -> assertEquals("bass", TutoChecks.roleOf(p, id)) }
    }

    // Point 7, V1-021: « « Tous doux » valide l'étape du charley, même si un contretemps est déjà doux. »
    @Test
    fun tousDouxValideMemeAvecUnContretempsDejaDoux() {
        val stuck = ArrayList<String>()
        var asked = 0
        for (style in TutoCourse.STYLES) {
            val target = TutoTarget.of(style)!!
            val s = TutoCourse.of(style)!!.chaptersFor(TutoLevel.Pro).flatMap { it.steps }.firstOrNull { it.check == "velocity:hat" } ?: continue
            asked++
            val lane = TutoChecks.laneOf("hat")
            val beat = target.blank().stepsPerBar / 4
            val loud = (0 until 32 step beat / 2).associateWith { Hit(velocity = 1f) }
            fun soft(vararg cells: Int) = loud.mapValues { (c, h) -> if (c in cells) h.copy(velocity = TutoChecks.SOFTENED) else h }
            val beats = (0 until 32 step beat).toList().toIntArray()
            for ((name, hits) in listOf("all loud" to loud, "one between soft" to soft(beat / 2), "beats and one between soft" to soft(*beats, beat / 2), "all soft" to soft(*loud.keys.toIntArray()),
                "one between at 0.3" to loud.mapValues { (c, h) -> if (c == beat / 2) h.copy(velocity = 0.3f) else h })) {
                val p = on(target.blank(), lane, 32, hits)
                if (TutoChecks.loudToSoften(s, p, target).isEmpty()) stuck += "$style, $name: no button"
                val after = TutoChecks.softened(s, p, target)
                if (!TutoChecks.done(s, after, target)) stuck += "$style, $name: not done after the button"
                for ((c, h) in hits) if (c % beat != 0 && h.velocity == 1f && after.drums.lanes[lane].hits[c] != h) stuck += "$style, $name: the loud hit $c was changed"
            }
        }
        assertTrue("styles: $asked", asked >= 3)
        assertEquals(emptyList<String>(), stuck)
    }

    // Point 6, V1-117: « Le bois validé reste validé quand on vide ou déplace le shaker ou les congas. »
    @Test
    fun leBoisSurUnPadDeSecoursResteLeBois() {
        val at = house.at(setOf("perc_do", "hat_do", "wood_do"), step("afro_house", "tom_do"))
        val both = on(on(house.blank(), 10, 32, hitsFor(congas, house)), 13, 32, hitsFor(shaker, house))
        val spare = TutoChecks.padOf(wood, both, house)!!
        assertTrue(spare !in setOf(10, 13))
        val p = on(both, spare, 32, hitsFor(wood, house))
        assertTrue("witness", TutoChecks.done(wood, p, at))
        val moved = on(on(p, 13, 32, emptyMap()), 5, 32, hitsFor(shaker, house))
        val away = on(on(p, 10, 32, emptyMap()), 14, 32, hitsFor(congas, house))
        for ((name, q) in listOf("shaker emptied" to on(p, 13, 32, emptyMap()), "congas emptied" to on(p, 10, 32, emptyMap()), "shaker moved" to moved, "congas moved" to away)) {
            assertTrue("$name: the wood is still there", TutoChecks.done(wood, q, at))
            assertEquals("$name: on its pad", spare, TutoChecks.padOf(wood, q, at))
            assertEquals("$name: nothing written twice", hitsFor(wood, house).keys, (TutoChecks.show(wood, q, at) ?: q).drums.lanes[spare].hits.keys)
            // Shown again to be corrected, one hit too many is crossed out where the wood is.
            val back = house.at(setOf("perc_do", "hat_do", "wood_do"), wood)
            assertEquals("$name, a hit too many", setOf(1), TutoChecks.toErase(wood, on(q, spare, 32, hitsFor(wood, house) + (1 to Hit())), back)?.get(spare))
        }
        // Never done, a wood on a pad its words do not name still counts for nothing.
        assertFalse(TutoChecks.done(wood, on(house.blank(), spare, 32, hitsFor(wood, house)), house.at(emptySet(), wood)))
    }

    // Point 6, V1-117: « Un shaker à moitié effacé n'est pas barré par l'étape d'après. »
    @Test
    fun leShakerAMoitieEffaceNEstPasBarre() {
        val at = house.at(setOf("perc_do", "hat_do"), wood)
        val whole = hitsFor(shaker, house)
        for ((name, left) in listOf("first bar" to whole.filterKeys { it < 16 }, "one in two" to whole.filterKeys { it % 2 == 1 }, "a few" to whole.filterKeys { it in setOf(1, 2, 5, 7) })) {
            val p = on(on(house.blank(), 14, 32, hitsFor(congas, house)), 13, 32, left)
            assertNull("$name: nothing crossed out", TutoChecks.toErase(wood, p, at)?.get(13))
            assertTrue("$name: the wood goes elsewhere", TutoChecks.padOf(wood, p, at) != 13)
            val shown = TutoChecks.show(wood, p, at)!!
            assertEquals("$name: « Montre-moi » keeps it", left, shown.drums.lanes[13].hits)
            assertTrue("$name: and lays the wood", TutoChecks.done(wood, shown, at))
        }
    }

    // Point 6, V1-117: « Une ligne validée à qui il manque des coups n'est pas prise pour le début de la suivante. »
    @Test
    fun uneLigneIncompleteNEstPasLeDebutDeLaSuivante() {
        val at = house.at(setOf("perc_do"), wood)
        val mine = hitsFor(wood, house).keys
        val left = hitsFor(congas, house).filterKeys { it in mine }
        assertTrue("witness: every cell left is the wood's", left.size > 4)
        val p = on(house.blank(), 10, 32, left)
        assertTrue("the wood is dotted elsewhere", TutoChecks.padOf(wood, p, at) != 10)
        val shown = TutoChecks.show(wood, p, at)!!
        assertEquals("« Montre-moi » keeps the congas left", left, shown.drums.lanes[10].hits)
        assertTrue(TutoChecks.done(wood, shown, at))
    }

    /** Read as the tutorial does, step after step and hit after hit: the dots stay on the pad where the line was begun. */
    @Test
    fun control_lesPointillesRestentSurLePadCommence() {
        val wrong = ArrayList<String>()
        for (style in TutoCourse.STYLES) for (level in TutoLevel.entries) {
            val target = TutoTarget.of(style)!!
            val lanes = TutoCourse.of(style)!!.chaptersFor(level).flatMap { it.steps }.filter { it.check.startsWith("lane:") && TutoChecks.partOf(it) == null }.distinctBy { TutoChecks.argOf(it.check) }
            var p = target.blank().let { it.copy(drums = it.drums.copy(steps = 32)) }
            val done = LinkedHashSet<String>()
            for (s in lanes) {
                val at = target.at(done, s)
                if (TutoChecks.done(s, p, at)) wrong += "$style/$level ${s.id}: ticked before a hit"
                val pad = TutoChecks.padOf(s, p, at)!!
                var hits = emptyMap<Int, Hit>()
                for ((c, h) in StarterWizard.hits(target.line(TutoChecks.argOf(s.check))!!, p.drums.steps)) {
                    hits = hits + (c to h)
                    p = on(p, pad, p.drums.steps, hits)
                    if (TutoChecks.padOf(s, p, at) != pad) wrong += "$style/$level ${s.id} ${hits.size} hits: ${TutoChecks.padOf(s, p, at)}, not $pad"
                }
                if (p.drums.steps < target.line(TutoChecks.argOf(s.check))!!.pattern.length) p = TutoChecks.show(s, p, at)!!
                if (!TutoChecks.done(s, p, at)) wrong += "$style/$level ${s.id}: not done"
                done += s.id
                val after = target.at(done, s)
                for (id in done) if (!TutoChecks.done(lanes.first { it.id == id }, p, after)) wrong += "$style/$level $id undone by ${s.id}"
            }
        }
        assertEquals(emptyList<String>(), wrong)
    }
}
