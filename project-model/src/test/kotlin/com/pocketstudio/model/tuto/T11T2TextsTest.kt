package com.pocketstudio.model.tuto

import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import org.junit.Assert.assertTrue
import org.junit.Test

/** Tour 11, lot T2: the tutorial's words, checked in every language. */
class T11T2TextsTest {
    private val areas = I18n.AREAS.filter { it.startsWith("tuto") }

    /** Every text of every course, French source (Facile and Pro). */
    private val frenchTexts: List<Pair<String, String>> = TutoCourse.STYLES.flatMap { s ->
        TutoCourse.of(s)!!.chapters.flatMap { c ->
            c.steps.flatMap { st -> listOfNotNull(st.text, st.textPro).map { "$s/${c.id}/${st.id}" to it } }
        }
    }

    /** The tutorial's texts of [lang], French key to shown text. */
    private fun tuto(lang: Lang): Map<String, String> = areas.flatMap { I18n.area(lang, it).entries }.associate { it.key to it.value }

    /** D16: the app exports no separate tracks, so the end of a course does not promise them (24 courses, 14 languages). */
    @Test
    fun noCoursePromisesSeparateTracks() {
        val bad = mutableListOf<String>()
        for ((where, fr) in frenchTexts) {
            if (fr.contains("pistes séparées")) bad += "fr $where: $fr"
            for (lang in Lang.entries - Lang.FR) {
                val t = tuto(lang)[fr] ?: continue
                if (STEMS.any { t.contains(it, ignoreCase = true) }) bad += "${lang.code} $where: $t"
            }
        }
        assertTrue("${bad.size} texts promise separate tracks:\n" + bad.take(30).joinToString("\n"), bad.isEmpty())
    }

    companion object {
        /** « separate tracks » as each translation of the formats step wrote it. */
        val STEMS = listOf(
            "separate tracks", "getrennte Spuren", "pistas separadas", "tracce separate", "faixas separadas", "aparte sporen",
            "osobne ścieżki", "trek terpisah", "ayrı kanallar", "مسارات منفصلة", "अलग-अलग ट्रैक्स", "分割トラック", "트랙별 파일", "分轨",
        )
    }
}
