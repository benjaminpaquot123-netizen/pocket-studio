package com.pocketstudio.app.remix

import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import org.junit.After
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Lot remix-1214, B1 and B2: the Remix's memory warning says which memory (the RAM, not the
 * storage: the user went looking for free space on the phone), and never shows two equal numbers
 * (« 2,0 Go, il en faut 2,0 ») because both were rounded the same way.
 */
class RemixMemoryWordingTest {
    private val gb = 1_000_000_000L

    @After fun french() { I18n.lang = Lang.FR }

    /** Every warning the Remix can show about memory, in the interface's language. */
    private fun warnings(): List<String> = listOf(
        RemixMemory.problem(totalBytes = 3_700_000_000L, availableBytes = 1 * gb)!!,
        RemixMemory.problem(totalBytes = 8 * gb, availableBytes = 1_600_000_000L)!!,
        RemixMemory.notEnough(availableBytes = 2 * gb, neededBytes = 3 * gb),
        RemixMemory.outOfMemory(),
    )

    @Test
    fun theWarningSaysRam() {
        I18n.lang = Lang.FR
        for (w in warnings()) {
            assertTrue(w, w.contains("mémoire vive (RAM)"))
            assertFalse(w, w.contains("stockage", ignoreCase = true))
            assertFalse(w, w.contains("espace", ignoreCase = true))
        }
        for (lang in Lang.entries.filter { it != Lang.FR }) {
            I18n.lang = lang
            for (w in warnings()) {
                assertTrue("${lang.code}: $w", w.contains("RAM"))
                // Translated, not the French key shown as is.
                assertFalse("${lang.code}: $w", w.contains("mémoire"))
            }
        }
    }

    private fun numbers(text: String): List<String> = Regex("""\d+[.,]\d""").findAll(text).map { it.value }.toList()

    @Test
    fun neverTheSameTwoNumbers() {
        I18n.lang = Lang.FR
        var checked = 0
        // The service's check, once the song's length is known.
        for (seconds in 0..600 step 7) {
            val needed = RemixMemory.needed(seconds.toDouble())
            var available = needed - 300_000_000L
            while (available < needed) {
                val n = numbers(RemixMemory.notEnough(available, needed))
                assertTrue(n.toString(), n.size == 2)
                assertNotEquals("free $available, needed $needed", n[0], n[1])
                available += 3_000_000L
                checked++
            }
        }
        // The screen's check, before any song is chosen.
        val least = RemixMemory.needed(RemixMemory.SHORTEST_SECONDS)
        var available = least - 300_000_000L
        while (available < least) {
            val message = RemixMemory.problem(totalBytes = 8 * gb, availableBytes = available)
            assertNotNull(message)
            val n = numbers(message!!)
            assertTrue(n.toString(), n.size == 2)
            assertNotEquals("free $available, needed $least", n[0], n[1])
            available += 1_000_000L
            checked++
        }
        assertTrue(checked > 1000)
    }
}
