package com.pocketstudio.model.i18n

import com.pocketstudio.model.NoteNames
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Lot F60 (SEA-35): when the app is in Italian, notes are written the Italian way (« Re♭ », « Re m »), never
 * the French « Ré♭ ». Guards both paths a note name takes: [NoteNames] (keys, chords, keyboard) and the Italian
 * catalogue's sentences that quote notes.
 */
class F60ItalianNoteNamesTest {
    @After
    fun back() {
        I18n.lang = Lang.FR
    }

    /** « Ré » as a note (« Ré », « Ré♭ », « Ré m »), not inside a word (« Résonance »). */
    private val frenchRe = Regex("Ré(?![\\p{L}])")

    @Test
    fun noteNamesInItalianSayRe() {
        I18n.lang = Lang.IT
        val all = (0..11).flatMap { pc ->
            listOf(
                NoteNames.key(pc, false), NoteNames.pitchClass(pc, false), NoteNames.pitchClass(pc, false, "♯"),
                NoteNames.withAccidentals(pc, false, true), NoteNames.withAccidentals(pc, false, false),
                NoteNames.withOctave(60 + pc, false),
            ) + (0..6).mapNotNull { NoteNames.spelt(pc, it, false) }
        }
        assertTrue(all.filter { frenchRe.containsMatchIn(it) }.toString(), all.none { frenchRe.containsMatchIn(it) })
        assertEquals("Re♭", NoteNames.spelt(1, 1, false))
        assertEquals("Re", NoteNames.key(2, false))
        assertEquals("Do Re Mi", tr("Do Ré Mi"))
    }

    @Test
    fun theItalianCatalogueNeverWritesRe() {
        val bad = File("src/main/resources/i18n/it").listFiles()!!.filter { it.name.endsWith(".json") }.flatMap { f ->
            Json.parseToJsonElement(f.readText()).jsonObject.values.map { it.jsonPrimitive.content }
                .filter { frenchRe.containsMatchIn(it) }.map { "${f.name}: « $it »" }
        }
        assertTrue("${bad.size}:\n" + bad.joinToString("\n"), bad.isEmpty())
    }
}
