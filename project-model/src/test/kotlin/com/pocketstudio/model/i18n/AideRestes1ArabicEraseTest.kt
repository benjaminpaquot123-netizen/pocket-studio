package com.pocketstudio.model.i18n

import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Test

/** Lot AIDE-RESTES-1, TUTOB-34 (Arabic): the « hits to erase » step reads as one same instruction for 1 and for 100 hits. */
class AideRestes1ArabicEraseTest {
    @After fun back() { I18n.lang = Lang.FR }

    private fun stray(n: Int): String {
        I18n.lang = Lang.AR
        return trCount(n, "Efface %d coup ici (croix rouge)", "Efface %d coups ici (croix rouges)", n)
    }

    @Test
    fun oneAndHundredHitsReadTheSameWay() {
        val one = stray(1)
        val hundred = stray(100)
        for ((n, t) in listOf(1 to one, 100 to hundred)) {
            assertTrue("$n: $t", t.startsWith("امسح $n ضربة هنا"))
            assertTrue("$n: $t", !t.contains("Efface") && !t.contains(":"))
        }
        assertTrue(hundred, hundred.contains("علامات × حمراء"))
    }
}
