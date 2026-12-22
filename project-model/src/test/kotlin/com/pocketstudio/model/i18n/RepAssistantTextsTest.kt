package com.pocketstudio.model.i18n

import com.pocketstudio.model.MultiInstruments
import com.pocketstudio.model.NoteNames
import com.pocketstudio.model.StarterWizard
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Lot REP-ASSISTANT: what the assistant says of a rap verse, the Korean note names, the sounds' names. */
class RepAssistantTextsTest {
    @After
    fun back() {
        I18n.lang = Lang.FR
    }

    private val noChords = "la place de la voix : kick, basse et mélodie, sans accords"

    /** DIALOG-117: « sans accords » is never said of a verse whose chords play. */
    @Test
    fun aRapVerseNeverSaysNoChordsWhenItsChordsPlay() {
        val wrong = ArrayList<String>()
        var rap = 0
        for (style in StarterWizard.STYLES) for (acid in listOf(false, true)) {
            val all = StarterWizard.Part.entries.toSet()
            for (parts in listOf(StarterWizard.defaultParts(style).toSet(), all, all - StarterWizard.Part.Pad)) {
                val plan = StarterWizard.planFor(style, style.lines.map { it.role }.toSet(), parts, acid)
                if (plan.form != StarterWizard.SongForm.Rap) continue
                rap++
                val chords = 1 in plan.parts[StarterWizard.Part.Pad].orEmpty()
                val role = plan.roleKey(1)
                if (chords == ("sans accords" in role)) wrong += "${style.id} (${parts.size} parts): chords $chords, « $role »"
            }
        }
        assertTrue("some rap styles", rap > 0)
        assertTrue("${wrong.size} of $rap:\n" + wrong.take(10).joinToString("\n"), wrong.isEmpty())
    }

    /** DIALOG-117: the new sentence is in every language, and is not the one without the chords. */
    @Test
    fun theVerseWithChordsIsInEveryLanguage() {
        val missing = Lang.entries.filter { it != Lang.FR }.filter { l ->
            val with = I18n.table(l)["la place de la voix : kick, basse et mélodie, avec les accords"]
            with.isNullOrBlank() || with == I18n.table(l)[noChords]
        }
        assertTrue("$missing", missing.isEmpty())
    }

    /** LP-74: in Korean, the notes are written 도 레 미, never Do Ré Mi. */
    @Test
    fun noteNamesInKoreanAreKorean() {
        I18n.lang = Lang.KO
        val all = (0..11).flatMap { pc ->
            listOf(
                NoteNames.key(pc, false), NoteNames.pitchClass(pc, false), NoteNames.pitchClass(pc, false, "♯"),
                NoteNames.withAccidentals(pc, false, true), NoteNames.withAccidentals(pc, false, false),
                NoteNames.withOctave(60 + pc, false),
            ) + (0..6).mapNotNull { NoteNames.spelt(pc, it, false) }
        }
        val latin = all.filter { Regex("\\p{IsLatin}").containsMatchIn(it) }
        assertTrue("$latin", latin.isEmpty())
        assertEquals(listOf("도", "레", "미", "파", "솔", "라", "시"), listOf(0, 2, 4, 5, 7, 9, 11).map { NoteNames.key(it, false) })
        // The letters stay for whoever chose them.
        assertEquals("C", NoteNames.key(0, true))
    }

    /** DIALOG-115: every sound the assistant offers for a part, and every instrument of the packs, has its name in the language. */
    @Test
    fun theSoundsOfThePartsAreInTheUsersLanguage() {
        val names = (StarterWizard.STYLES.flatMap { s -> StarterWizard.Part.entries.flatMap { p -> StarterWizard.soundsFor(p, s) } }.map { it.name } +
            MultiInstruments.KNOWN.map { it.name }).toSortedSet()
        assertTrue("${names.size} sounds", names.size > 20)
        val wrong = Lang.entries.filter { it != Lang.FR }.flatMap { l -> names.filter { I18n.table(l)[it].isNullOrBlank() }.map { "${l.name} « $it »" } }
        assertTrue("${wrong.size}:\n" + wrong.take(20).joinToString("\n"), wrong.isEmpty())
    }
}
