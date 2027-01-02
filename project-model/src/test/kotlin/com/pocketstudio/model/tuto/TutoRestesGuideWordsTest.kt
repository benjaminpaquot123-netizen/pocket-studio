package com.pocketstudio.model.tuto

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Lot TUTO-RESTES. Phonk: the pad card and the tuto say the same thing (the pad sits under the robot voice, the bell
 * stays the counter-melody). Grime: the lead card « Petite pièce » says something of grime, not the generic echo line.
 * English: « glacé et carré » is « icy and tight » in the tuto and the Guide alike.
 */
class TutoRestesGuideWordsTest {
    private fun res(path: String) = javaClass.classLoader!!.getResource(path)!!.readText()

    @Test
    fun phonkPadCardMatchesTheTuto() {
        val guide = res("guides/phonk.json")
        assertFalse("the Guide's pad card still puts the pad under the bell", "sous la cloche" in guide)
        assertTrue("the Guide's pad card puts the pad under the robot voice", "sous la voix robot" in guide)
        assertTrue("the tuto puts the pad under the robot voice", "sous la voix robot" in res("tutos/phonk.json"))
    }

    @Test
    fun grimeLeadCardSpeaksOfGrime() {
        val guide = res("guides/grime.json")
        val lead = guide.substring(guide.indexOf("\"fx.lead\""))
        val howMuch = Regex("\"howMuch\": \"([^\"]*)\"").find(lead)!!.groupValues[1]
        assertFalse("grime's lead card keeps the generic echo line", howMuch.startsWith("L'écho s'entend entre les notes"))
        assertTrue("grime's lead card names the MC's room", "MC" in howMuch)
    }

    @Test
    fun icyWordingIsTheSameEverywhere() {
        for (f in listOf("i18n/en/guide.json", "i18n/en/tuto_hiphop.json")) {
            assertFalse("$f: « icy and square »", "icy and square" in res(f))
        }
    }
}
