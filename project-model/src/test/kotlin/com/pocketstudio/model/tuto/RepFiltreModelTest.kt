package com.pocketstudio.model.tuto

import com.pocketstudio.model.AutoTarget
import com.pocketstudio.model.AutomationLane
import com.pocketstudio.model.Project
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Lot REP-FILTRE, « Le geste du filtre » (acid techno, acidcore) opened from « Chapitres » on an empty song:
 * « Quand je touche « Créer la partie « Drop » », le Drop est dans le morceau, je peux dessiner tout de suite. » and
 * « la courbe dessinée comme elle le dit valide l'étape ».
 */
class RepFiltreModelTest {
    /** The bars the song's graph shows at least (AutomationCard). */
    private val GRAPH = 8

    private fun step(style: String, id: String) = TutoCourse.of(style)!!.chaptersFor(TutoLevel.Pro).flatMap { it.steps }.first { it.id == id }

    /** The song's bars of the part [label]: (first, how many). */
    private fun bars(p: Project, label: String) = TutoChecks.spansOf(p, label)

    /** A curve on the 303's cutoff, up to the middle of [from]..[from]+[count] bars and down again (or up all along). */
    private fun drawn(p: Project, from: Int, count: Int, wave: Boolean): Project {
        val line = List(from) { null } + List(count) { i ->
            val x = i / (count - 1f)
            if (wave) 0.2f + 0.6f * (1f - kotlin.math.abs(2f * x - 1f)) else 0.2f + 0.6f * x
        }
        return p.copy(automation = listOf(AutomationLane(AutoTarget.acid(0), mode = AutomationLane.SONG, songValues = line)))
    }

    private fun pressed(p: Project, s: TutoStep, t: TutoTarget): Project {
        val need = TutoPlay.button(s, p, t, null, TutoLevel.Pro)
        assertNotNull("${s.id}: a button puts the part in the song", need)
        return TutoPlay.press(need!!, s, p, t, TutoLevel.Pro)!!.first
    }

    @Test
    fun thePartCreatedIsInTheEmptySongAndTheCurveTicks() {
        for ((style, id) in listOf("acid_techno" to "filter", "acid_techno" to "filter_intro", "acidcore" to "filter", "acidcore" to "filter_intro")) {
            val t = TutoTarget.of(style)!!
            val s = step(style, id)
            val p = t.blank()
            assertTrue("$style: an empty song", p.song.isEmpty())
            assertEquals("$style $id", TutoNeed.Part(s.part), TutoPlay.button(s, p, t, null, TutoLevel.Pro))
            val made = pressed(p, s, t)
            val at = bars(made, s.part)
            assertEquals("$style $id: « ${s.part} » once in the song: $at", 1, at.size)
            // As « + Drop » adds it: counted in passes (« × 1 », its « + » reads « Une fois de plus »), not in bars.
            assertEquals("$style $id: passes of its scene", listOf(1 to null), made.song.map { it.repeats to it.bars })
            // The graph shows 8 bars at least: the curve drawn over all of it ticks, at once and once the part is longer.
            val curve = drawn(made, 0, GRAPH, wave = id == "filter")
            assertTrue("$style $id: the curve drawn over the graph ticks", TutoChecks.done(s, curve, t, null))
            assertNull("$style $id: nothing left to say where to draw", TutoChecks.curveAway(s, curve, t))
            assertTrue("$style $id: still ticked « × 4 »", TutoChecks.done(s, curve.copy(song = curve.song.map { it.copy(repeats = 4) }), t, null))
        }
    }

    /** The part made before, never put in the song (« Structure » empty, or without it). */
    @Test
    fun aPartOutOfTheSongIsPutInItByTheButton() {
        val t = TutoTarget.of("acid_techno")!!
        val s = step("acid_techno", "filter")
        val made = pressed(t.blank(), s, t)
        val intro = TutoPlay.press(TutoNeed.Part("Intro"), step("acid_techno", "filter_intro"), made.copy(song = emptyList()), t, TutoLevel.Pro)!!.first
        val introOnly = intro.copy(song = listOf(com.pocketstudio.model.SongPart(TutoChecks.sceneLabelled(intro, "Intro"), 1, bars = 16)))
        for ((what, p) in listOf("an empty song" to made.copy(song = emptyList()), "a song without it" to introOnly)) {
            val q = pressed(p, s, t)
            assertEquals("$what: the Drop is in the song", 1, bars(q, "Drop").size)
            val (from, count) = bars(q, "Drop").single()
            assertTrue("$what: the curve ticks", TutoChecks.done(s, drawn(q, from, if (q.song.size == 1) GRAPH else count, wave = true), t, null))
        }
    }

    /** Only the song's last part goes to the graph's end, and only in a song shorter than the graph. */
    @Test
    fun aLongerSongStillWantsTheCurveOverThePart() {
        val t = TutoTarget.of("acid_techno")!!
        val s = step("acid_techno", "filter")
        val drop = TutoChecks.sceneLabelled(pressed(t.blank(), s, t), "Drop")
        assertTrue("the Groove is another part", drop != 0)
        val made = pressed(t.blank(), s, t).let { p -> p.copy(song = listOf(com.pocketstudio.model.SongPart(drop, 1), com.pocketstudio.model.SongPart(0, 1, bars = 8))) }
        assertFalse("over the song, the Drop two bars long at its start", TutoChecks.done(s, drawn(made, 0, 10, wave = true), t, null))
        assertEquals("the Drop's bars said", 1..2, TutoChecks.curveAway(s, drawn(made, 0, 10, wave = true), t))
        val flat = pressed(t.blank(), s, t)
        assertFalse("rising over the whole graph is no wave", TutoChecks.done(s, drawn(flat, 0, GRAPH, wave = false), t, null))
    }

    /** CMA-47: the Drop added again after the one the button put in: one long Drop, the curve over all of it ticks. */
    @Test
    fun theSamePartTwiceInARowIsOne() {
        val t = TutoTarget.of("acid_techno")!!
        val s = step("acid_techno", "filter")
        val made = pressed(t.blank(), s, t)
        val drop = TutoChecks.sceneLabelled(made, "Drop")
        val twice = made.copy(song = listOf(com.pocketstudio.model.SongPart(drop, 1, bars = 32), com.pocketstudio.model.SongPart(drop, 4)))
        assertTrue("over the two", TutoChecks.done(s, drawn(twice, 0, bars(twice, "Drop").sumOf { it.second }, wave = true), t, null))
        assertTrue("over the first alone", TutoChecks.done(s, drawn(twice, 0, 32, wave = true), t, null))
        assertFalse("rising all along", TutoChecks.done(s, drawn(twice, 0, 64, wave = false), t, null))
    }

    /** Seat rep-filtre-tuto-2/a: techno's step wants the Drop's own loop; « Par partie » is said only while that loop is empty. */
    @Test
    fun aLoopCurveOverTheSongIsSentToPerPart() {
        val t = TutoTarget.of("techno")!!
        val s = step("techno", "filter")
        var p = t.blank()
        assertFalse("nothing drawn", TutoChecks.curveOverSong(s, p, t))
        for (b in TutoCourse.of("techno")!!.chaptersFor(TutoLevel.Pro).flatMap { it.steps }.takeWhile { it.id != "filter" })
            if (!TutoChecks.done(b, p, t)) p = TutoChecks.show(b, p, t) ?: p
        val shown = TutoChecks.show(s, p, t)!!
        val drop = TutoChecks.sceneLabelled(shown, "Drop")
        val lane = shown.automation.first { l -> l.mode == AutomationLane.PER_SCENE && l.sceneValues[drop].orEmpty().any { it != null } }
        val song = AutomationLane(lane.target, mode = AutomationLane.SONG, songValues = List(8) { 0.5f })
        assertTrue("over the song", TutoChecks.curveOverSong(s, shown.copy(automation = listOf(song)), t))
        assertFalse("ticked: nothing left to say", TutoChecks.curveOverSong(s, shown.copy(automation = listOf(song, lane)), t))
        val flat = lane.copy(sceneValues = mapOf(drop to List(AutomationLane.STEPS) { 0.5f }))
        assertFalse("in the Drop, its shape is what is wrong", TutoChecks.curveOverSong(s, shown.copy(automation = listOf(song, flat)), t))
        assertFalse("not in another part either", TutoChecks.curveInOtherPart(s, shown.copy(automation = listOf(song, flat)), t))
    }
}
