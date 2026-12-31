package com.pocketstudio.model.i18n

import org.junit.Assert.assertEquals
import org.junit.Test

/** S-63-4: « En arabe, la boucle porte le même mot partout. » The loop (a noun) is « الحلقة »; « تكرار » is the button « Boucler » and what is « en boucle ». */
class P68BoucleArabeTest {
    private val loop = Regex("(?i)(?<!en )boucles?(?!r)")
    private val otherWord = Regex("تكرار|(?<!\\p{L})(ال)?لوب")

    /** « Boucle » alone is the action's button (SONS-23), « Partie en boucle » is « en boucle », « restes » is another lot's. */
    private val action = setOf("Boucle")

    @Test
    fun theLoopIsNeverTheRepetition() = P68Zones.none("another word for a loop", P68Zones.refused(Lang.AR, setOf("restes")) { _, fr, said ->
        fr !in action && loop.containsMatchIn(fr) && otherWord.containsMatchIn(said)
    })

    @Test
    fun aNumberedLoopIsALoop() {
        assertEquals("حلقة %d", I18n.table(Lang.AR)["Boucle %d"])
        assertEquals("حلقات", I18n.table(Lang.AR)["Boucles"])
    }
}
