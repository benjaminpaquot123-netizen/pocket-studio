package com.pocketstudio.model.tuto

import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * L29-TUTO-3, TUTOB-27 (tours 3, 6 and 9 seats, « sans-aide » / « incompris » on the step's words: « Fa♯ phrygien »,
 * « sur chaque contretemps », « des croches », « le hoover », « les stabs », « le riff », « le LFO » said to a beginner
 * with nothing to tell what they are): « Quand la consigne utilise un mot de musicien, je vois sa petite explication. »
 * In Facile, every step whose words hold one of these trade words gets its plain note under them, in the 14 languages.
 */
class L29TutoMusicianWordsTest {
    /** The trade word as the course writes it, and a word its plain note must hold. */
    private val words = listOf(
        Regex("""[Pp]hrygien""") to "hrygien",
        Regex("""contretemps""") to "ontretemps",
        Regex("""\bcroches?\b""") to "roche",
        Regex("""\bhoover\b""") to "oover",
        Regex("""\bstabs?\b""") to "tab",
        Regex("""\briff\b""") to "iff",
        Regex("""\bLFO\b""") to "LFO",
        // Lot TUTO-3, TUTOB-27: the trade words still met bare (drill, trap, reggaeton, drum & bass, dubstep, amapiano).
        Regex("""(?i)\btriolets?\b""") to "riolet",
        Regex("""\bdembow\b""") to "embow",
        Regex("""\breese\b""") to "eese",
        Regex("""\bwobble\b""") to "obble",
        Regex("""\blog drum\b""") to "og drum",
    )

    @Test
    fun everyFacileStepWithAMusicianWordExplainsIt() {
        val bad = ArrayList<String>()
        var met = 0
        for (style in TutoCourse.STYLES) for (step in TutoCourse.of(style)!!.chapters.flatMap { it.steps }) {
            val text = step.textFor(TutoLevel.Facile)
            val notes = TutoKit.plainNotes(text, TutoLevel.Facile)
            for ((word, held) in words) if (word.containsMatchIn(text)) {
                met++
                if (notes.none { held in it }) bad += "$style/${step.id}: « ${word.find(text)!!.value} » not explained: ${text.take(90)}"
            }
            for (n in notes) for (l in Lang.entries - Lang.FR) if (I18n.table(l)[n] == null) bad += "${l.code}: no translation of « $n »"
        }
        assertTrue("only $met words met", met > 60)
        assertTrue("${bad.size}:\n" + bad.distinct().take(40).joinToString("\n"), bad.isEmpty())
    }

    @Test
    fun proSaysNothingMore() {
        assertTrue(TutoKit.plainNotes("Fa♯ phrygien, contretemps, croches, hoover, stab, riff, LFO, triolet, dembow, reese, wobble, log drum", TutoLevel.Pro).isEmpty())
    }
}
