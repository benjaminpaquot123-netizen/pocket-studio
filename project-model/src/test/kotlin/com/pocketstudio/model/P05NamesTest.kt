package com.pocketstudio.model

import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.ByteArrayOutputStream
import java.io.File

/** Lot P-05: the names the app gives to copies, imported songs, tracks made from a song, and kept sounds. */
class P05NamesTest {
    @get:Rule val tmp = TemporaryFolder()
    private val catalog by lazy { ProjectCatalog(File(tmp.root, "projects"), File(tmp.root, "trash"), File(tmp.root, "stems")) }

    @After fun french() { I18n.lang = Lang.FR }

    private val long = "Une chanson (version longue de l'été) remixée"

    /** No word of [name] cut, no parenthesis left open; [ours] are the words the app adds. */
    private fun assertWhole(source: String, name: String, vararg ours: String) {
        assertTrue("$name: ${name.length}", name.length <= ProjectCatalog.MAX_NAME)
        assertEquals("parentheses of « $name »", name.count { it == '(' }, name.count { it == ')' })
        val words = Regex("""[\p{L}\p{M}'’]+""")
        val known = words.findAll(source).map { it.value }.toSet() + ours.flatMap { o -> words.findAll(o).map { it.value } }
        val cut = words.findAll(name).map { it.value }.filter { it !in known }.toList()
        assertTrue("cut words $cut in « $name »", cut.isEmpty())
    }

    /** V1-127: a copy, a copy of that copy, and the next one; the lengths around each cut. */
    @Test
    fun aCopyOfACopyKeepsWholeWordsAndClosedParentheses() {
        for (length in 20..long.length) {
            val source = long.take(length).trimEnd().takeIf { s -> s.count { it == '(' } == s.count { it == ')' } } ?: continue
            var name = source
            repeat(3) {
                name = catalog.copyName(name)
                catalog.create(Project(name = name))
                assertWhole(source, name, "copie")
                assertTrue(name, name.contains("(copie"))
            }
        }
    }

    /** V1-127: the copy of a « version from before the session » still says both. */
    @Test
    fun aCopyOfTheVersionBeforeTheSessionSaysBoth() {
        val before = ProjectCatalog.beforeSessionName(long)
        assertWhole(long, before, "avant la séance")
        val copy = catalog.copyName(before)
        assertWhole(long, copy, "avant la séance copie")
        assertTrue(copy, copy.endsWith("(avant la séance) (copie)"))
        assertTrue(ProjectCatalog.isBeforeSession(before))
    }

    /** V1-127: « … 2 », when the name is taken; and the version before the session of a copy. */
    @Test
    fun aNumberedNameKeepsWholeWordsAndClosedParentheses() {
        for (name in listOf("Une chanson (version longue de l'été)", "Une très longue chanson d'été (copie)", "Ma chanson préférée du tout début d'été")) {
            catalog.create(Project(name = name))
            val free = catalog.freeName(name)
            assertNotEquals(name, free)
            assertTrue(free, free.endsWith(" 2"))
            assertWhole(name, free)
            assertWhole(name, ProjectCatalog.beforeSessionName(name), "avant la séance")
        }
        assertTrue(catalog.freeName("Une très longue chanson d'été (copie)").contains("(copie)"))
    }

    /** V1-127: a sign at the end of the last word stays (Hindi's vowels, an emoji); a short name does not change. */
    @Test
    fun theCutSparesTheLastWordsSigns() {
        val hindi = "मेरी पहली धुन की कहानी बहुत लंबी है और भी"
        assertWhole(hindi, catalog.copyName(hindi), "copie")
        val emoji = "Ma belle soirée d'été avec \uD83C\uDFB5 toute la bande"
        assertEquals("Ma belle soirée d'été avec \uD83C\uDFB5… (copie)", catalog.copyName(emoji))
        assertEquals("Nuit (copie)", catalog.copyName("Nuit"))
        assertWhole("(La toute première version de la chanson d'été)", catalog.copyName("(La toute première version de la chanson d'été)"), "copie")
        assertTrue(catalog.copyName("(".repeat(60)).length <= ProjectCatalog.MAX_NAME)
    }

    /** V1-127: signs before the parenthesis, wherever the cut falls: never one closed that was not open, none left open. */
    @Test
    fun aParenthesisAfterSignsIsNeverLeftOpenNorInvented() {
        for (signs in 0..60) for ((open, close) in listOf("(" to ")", " (" to ")", "（" to "）")) {
            val copy = catalog.copyName("-".repeat(signs) + open + "la version longue de l'été" + close)
            assertTrue("$signs: $copy", copy.length <= ProjectCatalog.MAX_NAME)
            assertEquals("$signs: $copy", copy.count { it == '(' }, copy.count { it == ')' })
            assertEquals("$signs: $copy", copy.count { it == '（' }, copy.count { it == '）' })
        }
    }

    /** V1-127: a name all in parentheses, another one inside: every one the cut leaves open is closed. */
    @Test
    fun parenthesesInsideOneAnotherAreAllClosed() {
        assertEquals("(Live version longue (remix…)) (copie)", catalog.copyName("(Live version longue (remix été) 2019)"))
        for (depth in 1..60) {
            val copy = catalog.copyName("(".repeat(depth) + "la version longue de l'été dernier" + ")".repeat(depth))
            assertTrue("$depth: $copy", copy.length <= ProjectCatalog.MAX_NAME)
            assertEquals("$depth: $copy", copy.count { it == '(' }, copy.count { it == ')' })
        }
    }

    /** V1-153: the second copy reads in the app's language, in each of them; the saved name stays French. */
    @Test
    fun theSecondCopyIsSaidInTheAppsLanguage() {
        catalog.create(Project(name = "Nuit"))
        catalog.create(Project(name = catalog.copyName("Nuit")))
        val second = catalog.copyName("Nuit")
        assertEquals("Nuit (copie 2)", second)
        assertEquals(second, DefaultNames.shown(second))
        Lang.entries.filter { it != Lang.FR }.forEach { lang ->
            I18n.lang = lang
            val first = DefaultNames.shown("Nuit (copie)")
            assertEquals("$lang", first.dropLast(1) + " 2" + first.last(), DefaultNames.shown(second))
            assertFalse("$lang", DefaultNames.shown(second).contains("copie"))
        }
        I18n.lang = Lang.PL
        assertEquals("Nuit (kopia 2)", DefaultNames.shown(second))
        assertEquals("a default name is translated too", "${DefaultNames.shown("Nouveau projet")} (kopia 3)", DefaultNames.shown("Nouveau projet (copie 3)"))
    }

    /** A copy's name is free as the list shows it: « Nuit (copy) » typed by the user counts in English. */
    @Test
    fun aCopysNameIsFreeAsShown() {
        I18n.lang = Lang.EN
        catalog.create(Project(name = "Nuit (copy)"))
        assertEquals("Nuit (copie 2)", catalog.copyName("Nuit"))
    }

    private fun zipOf(name: String): ByteArray {
        val there = ProjectCatalog(tmp.newFolder(), tmp.newFolder())
        val id = there.create(Project(name = name))
        return ByteArrayOutputStream().also { there.exportZip(id, it) }.toByteArray()
    }

    /** C18-parcours-08: the same .zip twice, each song has a name of its own. */
    @Test
    fun anImportedSongHasANameOfItsOwn() {
        val zip = zipOf("Nuit")
        val ids = List(3) { catalog.importZip(zip.inputStream()).id }
        assertEquals(listOf("Nuit", "Nuit 2", "Nuit 3"), ids.map { catalog.store.load(it)!!.name })
    }

    /** C18-parcours-08, seen in another language: a default name counts as the list shows it. */
    @Test
    fun anImportedDefaultNameIsFreeAsShown() {
        I18n.lang = Lang.EN
        val zip = zipOf("Mon projet 1")
        repeat(2) { catalog.importZip(zip.inputStream()) }
        val shown = catalog.list().map { DefaultNames.shown(it.name) }
        assertEquals("$shown", shown.size, shown.toSet().size)
    }

    private fun broken(text: String) = text.indices.any { i ->
        (text[i].isHighSurrogate() && text.getOrNull(i + 1)?.isLowSurrogate() != true) || (text[i].isLowSurrogate() && text.getOrNull(i - 1)?.isHighSurrogate() != true)
    }

    /** C18-fichiers-31: a kept sound's name cut on an emoji. */
    @Test
    fun aKeptSoundsShortenedNameNeverShowsABrokenSign() {
        for (n in 30..41) {
            val name = "a".repeat(n) + "\uD83C\uDFB5".repeat(6)
            val clean = MySound("a1", name, "vocal", "a1.wav", origin = "b".repeat(79) + "\uD83C\uDFB5").sanitized()
            assertFalse("$n: ${clean.name}", broken(clean.name))
            assertFalse("$n: origin", broken(clean.origin))
            val first = MySounds.freeName(name, emptyList())
            assertFalse("$n: $first", broken(first))
            val second = MySounds.freeName(name, listOf(first))
            assertFalse("$n: $second", broken(second))
            assertTrue(second, second.length <= MySounds.MAX_NAME && second.endsWith(" 2"))
        }
    }
}
