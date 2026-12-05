package com.pocketstudio.app.human

import com.pocketstudio.model.i18n.Lang
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * LOT-ULTRA-P0-A-1: on the bench, Android's permission questions are in the seat's language, as the phone of a person
 * who reads Japanese or Arabic shows them; English was shown to every seat but French and English ones.
 */
class HumanTesterPermissionLanguageTest {
    @Test
    fun everyLanguageGetsItsOwnQuestion() {
        val english = listOf(true, false).map { mic -> HumanTester.PermissionQuestion.of(Lang.EN, "Pocket", mic) }
        for (lang in Lang.entries.filter { it != Lang.EN }) for ((i, mic) in listOf(true, false).withIndex()) {
            val (title, choices) = HumanTester.PermissionQuestion.of(lang, "Pocket", mic)
            assertTrue("$lang mic=$mic: the question names the app: $title", "Pocket" in title)
            assertTrue("$lang mic=$mic: the question is in English: $title", title != english[i].first)
            assertEquals("$lang mic=$mic: as many answers as Android gives", english[i].second.size, choices.size)
            assertTrue("$lang mic=$mic: answers in English: ${choices.toList()}", choices.none { it in english[i].second })
        }
    }
}
