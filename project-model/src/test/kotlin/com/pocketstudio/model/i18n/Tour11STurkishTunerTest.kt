package com.pocketstudio.model.i18n

import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Tour 11, lot S, MISC-24-tr: « En turc, "Tuner" n'apparaît plus dans aucune phrase. » Tour 10 changed the word
 * (« Akort cihazı »); one sentence of the song's area still said « Tuner mikrofonu dinler… ».
 */
class Tour11STurkishTunerTest {
    @Test
    fun noTurkishSentenceSaysTuner() {
        val bad = I18n.AREAS.flatMap { a ->
            I18n.area(Lang.TR, a).filterValues { Regex("""(?i)\btuner""").containsMatchIn(it) }.map { "$a: ${it.value}" }
        }
        assertTrue(bad.joinToString("\n"), bad.isEmpty())
    }
}
