package com.pocketstudio.app.rhythm

import com.pocketstudio.model.*
import org.junit.Assert.assertEquals
import org.junit.Test

/** Lot P-10, R-72-222: « Piste par piste », a file is named after its track, nothing lost, no stray dash. */
class P10FileNamesTest {
    @Test
    fun aTouchEmojiLeavesNoSign() = assertEquals("1-voix", trackFileWord("1️⃣ Voix"))

    @Test
    fun anIndianNameKeepsItsJoiner() {
        assertEquals("क्\u200Dष", trackFileWord("क्\u200Dष"))
        assertEquals("രാഗം-പാട്ട്", trackFileWord("രാഗം പാട്ട്"))
        assertEquals("അവന്\u200D", trackFileWord("അവന്\u200D"))
    }

    @Test
    fun control_anEmojiOfSeveralLeavesNothing() = assertEquals("famille", trackFileWord("👨\u200D👩\u200D👧 Famille"))
}
