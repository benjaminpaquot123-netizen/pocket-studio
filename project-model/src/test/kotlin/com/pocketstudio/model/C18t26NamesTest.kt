package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Test

/** Lot C18T-26, V1-181: a pack's sound is named without quotes of its own (the sentences around it bring theirs). */
class C18t26NamesTest {
    @Test
    fun aPacksSoundIsSavedWithoutQuotes() {
        val quoted = PadLive.PACKS.flatMap { it.hits }.map { PadLive.hitClip(it, "a.wav").name }.filter { n -> n.any { it in "«»“”„\"" } }
        assertEquals(emptyList<String>(), quoted)
    }
}
