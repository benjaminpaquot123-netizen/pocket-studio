package com.pocketstudio.model.tuto

import com.pocketstudio.model.AutoTarget
import com.pocketstudio.model.AutomationLane
import com.pocketstudio.model.Project
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Lot REP-FILTRE, « Le geste du filtre » (acid techno, acidcore) opened from « Chapitres » on an empty song:
 * « Quand je touche « Créer la partie « Drop » », le Drop est dans le morceau, je peux dessiner tout de suite. » and
 * « la courbe dessinée comme elle le dit valide l'étape ».
 */
class RepFiltreModelTest {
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
            assertTrue("$style $id: a phrase at least", at.single().second >= 8)
            val curve = drawn(made, at.single().first, at.single().second, wave = id == "filter")
            assertTrue("$style $id: the curve drawn over it ticks", TutoChecks.done(s, curve, t, null))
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
            assertTrue("$what: the curve ticks", TutoChecks.done(s, drawn(q, from, count, wave = true), t, null))
        }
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
}
