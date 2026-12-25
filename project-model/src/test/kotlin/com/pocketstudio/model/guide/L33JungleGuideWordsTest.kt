package com.pocketstudio.model.guide

import org.junit.Assert.assertTrue
import org.junit.Test

/** L33, LOT-SON-STYLES-3-1: the jungle's bass is the « Basse ronde » (a pack's 808 only replaces it), so its guide never says « 808 ». */
class L33JungleGuideWordsTest {
    @Test
    fun theJungleGuideDoesNotSpeakOfAn808() {
        val jungle = GuideLibrary.forStyle("jungle")!!
        val said = jungle.cards.filter { c ->
            listOfNotNull(c.title, c.why, c.simpleTitle, c.simpleWhy, c.lexicon).any { "808" in it }
        }.map { it.id }
        assertTrue("cards speaking of an 808: $said", said.isEmpty())
    }
}
