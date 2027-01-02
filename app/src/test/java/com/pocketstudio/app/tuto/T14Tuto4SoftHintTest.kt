package com.pocketstudio.app.tuto

import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.model.track
import com.pocketstudio.model.tuto.TutoChecks
import com.pocketstudio.model.tuto.TutoCourse
import com.pocketstudio.model.tuto.TutoLevel
import com.pocketstudio.model.tuto.TutoTarget
import com.pocketstudio.model.withTrack
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * T14-TUTO-4. T14 N3: « Il reste à adoucir des coups » did not say which ones. Acceptance: à cette étape du tuto, le
 * message attendu s'affiche (the cells to soften, and softening them ticks). REV-275: a chord mixing a soft and a loud
 * note on one start: the « Force » lane sets both unless the soft one is selected first. Acceptance: le tuto me dit
 * quoi faire pour un accord aux forces mêlées.
 */
class T14Tuto4SoftHintTest {
    private val was = I18n.lang

    @After
    fun back() {
        I18n.lang = was
    }

    @Test
    fun theSoftHintNamesTheCellsLeftAndSofteningThemTicks() {
        val failed = mutableListOf<String>()
        var checked = 0
        for (style in TutoCourse.STYLES) {
            val target = TutoTarget.of(style)!!
            for (level in TutoLevel.entries) {
                for (s0 in TutoCourse.of(style)!!.chaptersFor(level).flatMap { it.steps }) {
                    if (!s0.check.startsWith("lane:")) continue
                    val s = s0.copy(shownAt = level)
                    val shown = TutoChecks.show(s, target.blank(), target) ?: continue
                    if (!TutoChecks.done(s, shown, target)) continue
                    val lane = TutoChecks.laneOf(TutoChecks.argOf(s.check))
                    val soft = shown.drums.lanes.getOrNull(lane)?.hits?.filterValues { it.velocity < 0.5f }?.keys ?: continue
                    if (soft.isEmpty()) continue
                    val loud = shown.copy(drums = shown.drums.copy(lanes = shown.drums.lanes.mapIndexed { i, l ->
                        if (i != lane) l else l.copy(hits = l.hits.mapValues { (k, h) -> if (k in soft) h.copy(velocity = 1f) else h })
                    }))
                    if (TutoChecks.done(s, loud, target) || !TutoChecks.onlySoftnessMissing(s, loud, target)) continue
                    checked++
                    val (hint, cells) = TutoController.softLeftOf(s, loud, target)
                    if (hint != TutoController.SOFT_CELLS_LEFT) { failed += "$style/$level/${s.id}: « $hint » names no cell"; continue }
                    if (cells.toSet() != soft.filter { it < loud.drums.steps }.toSet()) failed += "$style/$level/${s.id}: names $cells, soft $soft"
                    // One cell softened: the hint names the others only.
                    val first = cells.first()
                    val one = loud.copy(drums = loud.drums.copy(lanes = loud.drums.lanes.mapIndexed { i, l ->
                        if (i != lane) l else l.copy(hits = l.hits.mapValues { (k, h) -> if (k == first) h.copy(velocity = 0.4f) else h })
                    }))
                    if (cells.size > 1 && TutoController.softLeftOf(s, one, target).second != cells - first) failed += "$style/$level/${s.id}: still names $first"
                }
            }
        }
        assertTrue("only $checked", checked > 20)
        assertTrue(failed.joinToString("\n"), failed.isEmpty())
    }

    @Test
    fun theCellsAreNumberedAsTheGridShowsThemInTheLanguageOfTheMoment() {
        I18n.lang = Lang.FR
        assertEquals("4, 12", TutoController.cellsText(listOf(11, 3), 16))
        assertEquals("mesure 1 : 4; mesure 2 : 5, 13", TutoController.cellsText(listOf(3, 20, 28), 16))
        val chapters = TutoCourse.of("techno")!!.chaptersFor(TutoLevel.Facile)
        val ui = TutoUi(com.pocketstudio.model.tuto.TutoProgress("techno", TutoLevel.Facile, current = chapters[0].steps[0].id), chapters, 0, 0)
            .copy(made = TutoController.SOFT_CELLS_LEFT, softCells = listOf(3, 11), softPerBar = 16)
        assertTrue(TutoController.shownMade(ui)!!.contains("4, 12"))
        I18n.lang = Lang.EN
        val en = TutoController.shownMade(ui)!!
        assertTrue(en, en.contains("4") && en.contains("12") && !en.contains("adoucir"))
    }

    @Test
    fun aMixedChordSaysToSelectTheSoftNoteFirst() {
        val failed = mutableListOf<String>()
        var checked = 0
        for (style in TutoCourse.STYLES) {
            val target = TutoTarget.of(style)!!
            for (level in TutoLevel.entries) {
                for (s0 in TutoCourse.of(style)!!.chaptersFor(level).flatMap { it.steps }) {
                    if (!s0.check.startsWith("notes:") || s0.check == "notes:acid") continue
                    val s = s0.copy(shownAt = level)
                    val shown = TutoChecks.show(s, target.blank(), target) ?: continue
                    if (!TutoChecks.done(s, shown, target)) continue
                    val id = TutoChecks.trackFor(shown, TutoChecks.argOf(s.check)) ?: continue
                    val notes = shown.track(id).notes
                    val top = notes.notes.maxOf { it.velocity }
                    val soft = notes.notes.filter { it.velocity <= top - 0.15f }
                    val mixed = soft.filter { n -> notes.notes.any { it.start == n.start && it.velocity > top - 0.15f } }
                    // The lane used without a selection: the whole start at one strength, the loud one's.
                    val flat = shown.withTrack(shown.track(id).copy(notes = notes.copy(notes = notes.notes.map { it.copy(velocity = top) })))
                    if (TutoChecks.done(s, flat, target) || !TutoChecks.onlySoftnessMissing(s, flat, target)) continue
                    checked++
                    val hint = TutoController.softLeftOf(s, flat, target).first
                    val want = if (mixed.isEmpty()) TutoController.SOFT_NOTES_LEFT else TutoController.SOFT_CHORD_LEFT
                    if (hint != want) failed += "$style/$level/${s.id}: « $hint », mixed ${mixed.size}"
                }
            }
        }
        assertTrue("only $checked", checked >= 6)
        assertTrue(failed.joinToString("\n"), failed.isEmpty())
    }
}
