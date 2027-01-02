package com.pocketstudio.app

import com.pocketstudio.app.recette.LocalizedAssets
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assume
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

/** Lot AIDE-RESTES-1, LP-71: in Hindi, the checklist and « Quoi de neuf » are in Hindi; else the French files. */
@RunWith(RobolectricTestRunner::class)
@com.pocketstudio.app.GardeTransverse
class AideRestes1RecetteHindiTest {
    private val assets = File("src/main/assets")
    private fun read(name: String): String? = File(assets, name).takeIf { it.isFile }?.readText()
    private val devanagari = Regex("[\\u0900-\\u097F]")

    @Test
    fun hindiShowsTheHindiChecklistAndChangelog() {
        // A new milestone may drop the Hindi files (French is then shown); kept ones must follow the French files.
        Assume.assumeTrue(File(assets, "recette.hi.json").isFile || File(assets, "changelog.hi.txt").isFile)
        val fr = LocalizedAssets.checklist("fr", ::read)
        val hi = LocalizedAssets.checklist("hi", ::read)
        assertEquals("same checklist, so answers carry over", fr.id, hi.id)
        assertEquals(fr.items.map { it.id }, hi.items.map { it.id })
        for (t in listOf(hi.milestone) + hi.items.flatMap { listOf(it.title, it.hint) }) assertTrue(t, devanagari.containsMatchIn(t))
        val news = LocalizedAssets.changelog("hi", ::read)
        assertTrue(news, devanagari.containsMatchIn(news))
        assertTrue("changelog must be 1..5 lines", news.lines().count { it.isNotBlank() } in 1..5)
    }

    @Test
    fun otherLanguagesAndStaleFilesFallBackToFrench() {
        val fr = LocalizedAssets.checklist("fr", ::read)
        assertEquals(fr, LocalizedAssets.checklist("ja", ::read))
        assertEquals(LocalizedAssets.changelog("fr", ::read), LocalizedAssets.changelog("ja", ::read))
        // A Hindi file left from an older milestone is never shown instead of the new French one.
        val stale: (String) -> String? = { n ->
            when (n) {
                "recette.hi.json" -> """{"id":"old","milestone":"पुराना","items":[]}"""
                "changelog.hi.txt" -> "BenStudio Test v1 : पुराना"
                else -> read(n)
            }
        }
        assertEquals(fr, LocalizedAssets.checklist("hi", stale))
        assertEquals(LocalizedAssets.changelog("fr", ::read), LocalizedAssets.changelog("hi", stale))
    }
}
