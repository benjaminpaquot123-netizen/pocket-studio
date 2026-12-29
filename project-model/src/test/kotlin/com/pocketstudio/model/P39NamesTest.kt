package com.pocketstudio.model

import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.model.i18n.tr
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Lot P-39: the snare's name in Hindi (N-restesa-1), a shout's name with one pair of quotes (S-26-1). */
class P39NamesTest {
    @After
    fun french() {
        I18n.everyday = false
        I18n.lang = Lang.FR
    }

    private val zones = listOf("model.json", "f60b.json", "ultra3z5.json")

    @Test
    fun theSnareIsWrittenSnareInHindi() {
        val left = zones.flatMap { z ->
            javaClass.getResource("/i18n/hi/$z")!!.readText().lines().filter { "स्नेयर" in it }.map { "$z: ${it.trim()}" }
        }
        assertEquals("${left.size} left", emptyList<String>(), left)
        I18n.lang = Lang.HI
        assertEquals("Snare ड्रम", tr("Caisse claire (snare)"))
    }

    /** « le mode Simple garde son mot »: the same texts still say it in Hindi letters there. */
    @Test
    fun theSimpleModeKeepsItsWordForTheSnare() {
        I18n.lang = Lang.HI
        I18n.everyday = true
        for (fr in listOf("Caisse claire (snare)", "Elle répond au kick, souvent sur les temps 2 et 4 : c'est elle qui donne l'élan.")) {
            val said = tr(fr)
            assertTrue(said, "स्नेयर" in said && "Snare" !in said)
        }
    }

    /** Also the names old projects kept: the starter's pads, the party sounds and Pad Live's packs, in every language. */
    @Test
    fun aShoutsNameHasOnePairOfQuotes() {
        val names = (PartySounds.ALL.map { it.name } + LiveStarter.PADS.map { it.name } + PadLive.PACKS.flatMap { p -> p.hits.map { it.name } }).distinct()
        val quotes = Regex("[«»\u201C\u201D\u201E\u300C\u300D]")
        val wrong = ArrayList<String>()
        for (lang in Lang.entries) {
            I18n.lang = lang
            for (n in names) for (said in listOf(DefaultNames.shown(n), DefaultNames.shownSample(n), DefaultNames.shownOnPad(n)))
                if (quotes.findAll(said).count() > (if ('«' in n) 2 else 0)) wrong += "$lang: $n is said $said"
        }
        assertEquals(emptyList<String>(), wrong)
    }
}
