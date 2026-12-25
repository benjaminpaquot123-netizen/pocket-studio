package com.pocketstudio.app.record

import com.pocketstudio.app.record.RecordChoiceItem.ACID
import com.pocketstudio.app.record.RecordChoiceItem.KEYS
import com.pocketstudio.app.record.RecordChoiceItem.MIC
import com.pocketstudio.app.record.RecordChoiceItem.PADS
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * SONS-73: « Quand je touche REC, les choix (micro, clavier, pads) sont toujours dans le même ordre. »
 * Replaces the round 2 n° 21 rule « the tab's own source on top » (RecordChoice.kt, no test held it).
 */
class Sons73RecordChoiceOrderTest {
    @Test
    fun the_three_choices_keep_one_order_on_every_tab() {
        val fixed = listOf(MIC, KEYS, PADS)
        for (first in listOf(null, TakeSource.KEYS, TakeSource.PADS, TakeSource.CAPTURE, TakeSource.ACID)) {
            assertEquals("REC from $first", fixed, recordChoiceOrder(first, hasAcid = false))
        }
    }

    @Test
    fun the_303_choice_comes_last_and_the_others_keep_their_order() {
        assertEquals(listOf(MIC, KEYS, PADS, ACID), recordChoiceOrder(TakeSource.ACID, hasAcid = true))
    }
}
