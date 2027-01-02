package com.pocketstudio.app.tuto

import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.model.tuto.TutoChecks
import com.pocketstudio.model.tuto.TutoCourse
import com.pocketstudio.model.tuto.TutoLevel
import com.pocketstudio.model.tuto.TutoTarget
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * L29-TUTO-2, TUTOA-65 (tour 9: every dotted cell of the rolls step hit, the step not ticked, not a word of the rolls
 * ×3 and the triplets left). Acceptance: quand il reste des rolls ou un triolet à poser, le tuto me le dit.
 */
class L29Tuto2RollsLeftTest {
    private val was = I18n.lang

    @After
    fun back() {
        I18n.lang = was
    }

    @Test
    fun theDottedCellsHitWithoutRollsOrTripletsTheHintNamesThem() {
        I18n.lang = Lang.FR
        val failed = mutableListOf<String>()
        var checked = 0
        for (style in TutoCourse.STYLES) {
            val target = TutoTarget.of(style)!!
            for (level in TutoLevel.entries) {
                for (s0 in TutoCourse.of(style)!!.chaptersFor(level).flatMap { it.steps }) {
                    if (!s0.check.startsWith("lane:") || !s0.check.endsWith(":rolls")) continue
                    val s = s0.copy(shownAt = level)
                    val shown = TutoChecks.show(s, target.blank(), target) ?: continue
                    if (!TutoChecks.done(s, shown, target)) continue
                    // The same cells hit, plain: no roll, no triplet.
                    val plain = shown.copy(drums = shown.drums.copy(lanes = shown.drums.lanes.map { l ->
                        l.copy(hits = l.hits.mapValues { (_, h) -> h.copy(repeats = 1, span = 1) })
                    }))
                    if (TutoChecks.done(s, plain, target)) continue
                    checked++
                    val hint = TutoController.rollsHintOf(s, plain, target)
                    if (hint == null) { failed += "$style/$level/${s.id}: not a word"; continue }
                    val ui = TutoUiStub.of(style, level).copy(made = hint.first, softCells = hint.second, tripletCells = hint.third, softPerBar = plain.stepsPerBar)
                    val text = TutoController.shownMade(ui)!!
                    if (hint.second.isNotEmpty() && "Roulement" !in text) failed += "$style/$level/${s.id}: « $text » says no roll"
                    if (hint.third.isNotEmpty() && "Triolet" !in text) failed += "$style/$level/${s.id}: « $text » says no triplet"
                    // Every roll and triplet made: the step ticks, the hint is gone.
                    if (TutoController.rollsHintOf(s, shown, target) != null) failed += "$style/$level/${s.id}: still a hint once done"
                }
            }
        }
        assertTrue("only $checked", checked >= 1)
        assertTrue(failed.joinToString("\n"), failed.isEmpty())
    }

    @Test
    fun theHintFollowsTheLanguage() {
        I18n.lang = Lang.FR
        val ui = TutoUiStub.of("trap", TutoLevel.Pro).copy(made = TutoController.ROLLS_LEFT, softCells = listOf(25), tripletCells = listOf(12, 14), softPerBar = 16)
        val fr = TutoController.shownMade(ui)!!
        assertTrue(fr, fr.contains("mesure 2, cases 10") && fr.contains("mesure 1, cases 13, 15") && "Roulement" in fr && "Triolet" in fr)
        I18n.lang = Lang.EN
        val en = TutoController.shownMade(ui)!!
        assertTrue(en, en.contains("10") && !en.contains("à poser"))
    }
}

/** A [TutoUi] on a course's first step, for [TutoController.shownMade]. */
internal object TutoUiStub {
    fun of(style: String, level: TutoLevel): TutoUi {
        val chapters = TutoCourse.of(style)!!.chaptersFor(level)
        return TutoUi(com.pocketstudio.model.tuto.TutoProgress(style, level, current = chapters[0].steps[0].id), chapters, 0, 0)
    }
}
