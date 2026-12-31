package com.pocketstudio.model

import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.model.tuto.TutoChecks
import com.pocketstudio.model.tuto.TutoCourse
import com.pocketstudio.model.tuto.TutoLevel
import com.pocketstudio.model.tuto.TutoTarget
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Lot T18-14, V2-104: « Je vois les pointillés sur la note que la consigne nomme ». The Pro's words named the bass notes
 * an octave over the piano roll's (the course's « D2 » written « Ré2 », when the roll's row says « Ré1 »).
 */
class T1814OctaveTest {
    @After
    fun back() { I18n.lang = Lang.FR }

    private val french = Regex("""\b(Do|Ré|Mi|Fa|Sol|La|Si)([♯♭]?)(-?\d)\b""")
    private val steps = mapOf("Do" to 0, "Ré" to 2, "Mi" to 4, "Fa" to 5, "Sol" to 7, "La" to 9, "Si" to 11)

    /** The MIDI note a French name with its octave says (Do3 = 60, as the roll's rows). */
    private fun midi(m: MatchResult): Int {
        val (name, sharp, octave) = m.destructured
        return (octave.toInt() + 2) * 12 + steps.getValue(name) + (when (sharp) { "♯" -> 1; "♭" -> -1; else -> 0 })
    }

    private data class Said(val style: String, val step: String, val words: String)

    private val said: List<Said> = TutoCourse.STYLES.flatMap { style ->
        TutoLevel.entries.flatMap { level ->
            TutoCourse.of(style)!!.chaptersFor(level).flatMap { it.steps }.map { Said(style, it.id, it.textFor(it.shownAt ?: level)) }
        }
    }.distinct().filter { french.containsMatchIn(it.words) }

    @Test
    fun everyNoteNamedWithItsOctaveIsOneOfTheLine() {
        assertTrue("the words are read", said.size >= 9)
        val wrong = said.flatMap { s ->
            // The line the course has written, as « Montre-moi » writes it (the 808 too, a pad in the example song).
            val target = TutoTarget.of(s.style)!!
            val played = TutoCourse.of(s.style)!!.chapters.flatMap { it.steps }.filter { it.check == "notes:bass" }
                .flatMap { TutoChecks.lineOf(it, target).orEmpty() }.map { it.pitch }.toSet()
            // Grime: the sub an octave under the line, said as such.
            french.findAll(s.words).map(::midi).filter { it !in played && !("sub" in s.words && it + 12 in played) }.map { "${s.style}/${s.step}: $it" }.toList()
        }
        assertEquals(emptyList<String>(), wrong)
    }

    /**
     * The notes with their octave a translation names: solfège (Do3 = 60) or letters (C4 = 60; German's H and B). Arabic
     * writes its flats in solfège with the letters' octave (« مي♭1 » beside « G1 », Tour9TutoL5aNotesTest).
     */
    private fun named(said: String, german: Boolean): Set<Int> {
        val words = said.replace("مي♭", "E♭").replace("سي♭", "B♭")
        val solfege = mapOf("Dó" to "Do", "Re" to "Ré", "Fá" to "Fa", "Lá" to "La")
        val letters = "CDEFGAB".map { it.toString() }.zip(steps.keys).toMap() + ("H" to "Si")
        return Regex("""(?<![A-Za-zÀ-ž])(Do|Dó|Ré|Re|Mi|Fa|Fá|Sol|La|Lá|Si|[A-H])([♯♭]?)(-?\d)(?!\d)""").findAll(words).map { m ->
            val (name, sharp, octave) = m.destructured
            val letter = letters[name]
            val at = steps.getValue(letter ?: solfege[name] ?: name) - (if (german && name == "B") 1 else 0)
            (octave.toInt() + (if (letter != null) 1 else 2)) * 12 + at + (when (sharp) { "♯" -> 1; "♭" -> -1; else -> 0 })
        }.toSet()
    }

    @Test
    fun everyLanguageNamesTheSameNotes() {
        val wrong = Lang.entries.filter { it != Lang.FR }.flatMap { lang ->
            I18n.lang = lang
            said.mapNotNull { s ->
                val want = french.findAll(s.words).map(::midi).toSet()
                val got = named(tr(s.words), lang == Lang.DE)
                if (got == want) null else "$lang ${s.style}/${s.step}: $got for $want"
            }
        }
        assertEquals(emptyList<String>(), wrong)
    }
}
