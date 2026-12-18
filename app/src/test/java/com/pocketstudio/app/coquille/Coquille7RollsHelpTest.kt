package com.pocketstudio.app.coquille

import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.model.i18n.tr
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * COQUILLE-7, SONS-68: the « Roulements » tool's help (RhythmScreen, tool 1) names the very choices a touch goes
 * through (×2, ×3, ×4, then one hit again), in every language, and none the tool does not give (×6, ×8).
 */
class Coquille7RollsHelpTest {
    private val help = "Roulements : touche un coup pour le doubler, tripler, quadrupler (×2, ×3, ×4), puis revenir à un seul."

    @After
    fun back() { I18n.lang = Lang.FR }

    @Test
    fun theToolGoesThroughTwoThreeFourThenOne() {
        var d = DrumPattern().toggle(0, 0)
        val seen = (1..4).map { d = d.cycleRepeats(0, 0); d.lanes[0].hits[0]!!.repeats }
        assertEquals(listOf(2, 3, 4, 1), seen)
    }

    @Test
    fun theHelpNamesTheSameChoicesInEveryLanguage() {
        val wrong = Lang.entries.mapNotNull { l ->
            I18n.lang = l
            val shown = tr(help)
            val ok = listOf("2", "3", "4").all { Regex("×\\s?$it").containsMatchIn(shown) } &&
                listOf("6", "8").none { Regex("×\\s?$it").containsMatchIn(shown) }
            if (ok) null else "${l.code}: $shown"
        }
        assertTrue("help not matching the tool:\n" + wrong.joinToString("\n"), wrong.isEmpty())
    }
}
