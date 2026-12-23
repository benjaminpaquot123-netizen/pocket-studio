package com.pocketstudio.model

import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Tour 5, lot « langues » (promise t5-Bc-3, seat B c, a German producer: « Grundton … B♭ … B »): German musicians
 * write the note between A and C « H », and its flat « B ». With the letters (C D E) in German, every note name says so;
 * English keeps B and B♭.
 */
class GermanNoteNamesTest {
    @After
    fun back() {
        I18n.lang = Lang.FR
    }

    @Test
    fun germanSaysHAndB() {
        I18n.lang = Lang.DE
        assertEquals("H", NoteNames.key(11, english = true))
        assertEquals("B", NoteNames.key(10, english = true))
        assertEquals("H", NoteNames.pitchClass(71, english = true))
        assertEquals("H4", NoteNames.withOctave(71, english = true))
        assertEquals("B", NoteNames.withAccidentals(10, english = true, sharps = false))
        assertEquals("A♯", NoteNames.withAccidentals(10, english = true, sharps = true))
        assertEquals("H", NoteNames.spelt(11, 6, english = true))
        assertEquals("C", NoteNames.key(0, english = true))
    }

    @Test
    fun englishKeepsBAndBFlat() {
        I18n.lang = Lang.EN
        assertEquals("B", NoteNames.key(11, english = true))
        assertEquals("B♭", NoteNames.key(10, english = true))
        assertEquals("B4", NoteNames.withOctave(71, english = true))
    }

    /** TUTOA-62: « En allemand, le tuto écrit H pour le Si et B pour le Si♭, comme les menus. » */
    @Test
    fun theGermanTextsWriteHAndBToo() {
        val dir = File(checkNotNull(javaClass.classLoader?.getResource("i18n/de/tuto.json")).toURI()).parentFile!!
        val texts = dir.listFiles()!!.filter { it.extension == "json" }.sorted()
            .flatMap { f -> Json.parseToJsonElement(f.readText()).jsonObject.map { (fr, de) -> Triple(f.name, fr, de.jsonPrimitive.content) } }
        assertTrue("texts read: ${texts.size}", texts.size > 3000)
        val si = Regex("(?<![\\p{L}…])Si(?=[ ,.)0-9]|$)(?! *\\p{Ll})")
        val bad = texts.filter { (_, fr, de) ->
            "B♭" in de || ("♭" !in fr && si.containsMatchIn(fr) && Regex("(?<!\\p{L})B(?![\\p{L}♭])").containsMatchIn(de) && !Regex("(?<!\\p{L})H(?!\\p{L})").containsMatchIn(de))
        }
        assertTrue("${bad.size} German texts name the note the English way:\n" + bad.joinToString("\n"), bad.isEmpty())
    }
}
