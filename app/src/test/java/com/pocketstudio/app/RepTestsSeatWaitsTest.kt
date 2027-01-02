package com.pocketstudio.app

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Two seats looked once, at a fixed time, at something the app brings when it is ready; under load they looked too early.
 * A seat cannot be slowed down from outside, so their sources are read (as [RepTestsEmulatorRuleTest] does).
 */
class RepTestsSeatWaitsTest {
    private fun method(file: String, name: String): String {
        val text = listOf("src/test", "app/src/test").map { File("$it/java/com/pocketstudio/app/human/$file.kt") }.first { it.exists() }.readText()
        assertTrue("$name in $file", "fun $name(" in text)
        return text.substringAfter("fun $name(").substringBefore("\n    }\n")
    }

    /**
     * INST-Tour5BloquantsTest (« Grille des notes : 0 note »): the touch on the melody's chip was left out without a word
     * when the chip was not drawn yet, and the grid read was then the first track's, empty in that part. Replayed with the
     * touch left out: the same « 0 note », the take's 4 notes still on the melody's track.
     */
    @Test
    fun theSeatWaitsForTheMelodysChipAndChecksItIsSelected() {
        val body = method("Tour5BloquantsTest", "takeLeftForPadLive")
        assertFalse("the touch on the melody's chip can be left out without a word", Regex("""if \([^\n]*centerOf\("track_[^\n]*\) tap\(""").containsMatchIn(body))
        val selected = body.indexOf("selectedTrack.value == melody")
        assertTrue("the melody's track is checked selected before its grid is read", selected in 0 until body.indexOf("piano_roll"))
    }

    /**
     * INST-HumanLucasBugsTest: the message about the damaged pack is waited for, then read. The pack's name is counted in
     * the message alone: until the new song is saved the top bar says « Boom bap » too (then « Boom bap Sauvegardé »), so an
     * early look at the whole screen counted two (the red of 2026-12-18 was that count, line 272).
     */
    @Test
    fun theSeatWaitsForTheMessageAboutTheDamagedPack() {
        val body = method("HumanLucasBugsTest", "aPackIsNamedOnceWhenItsSoundsCannotBeRead")
        assertFalse("a fixed wait before the message is read", "act(\"attends" in body)
        val waited = Regex("""waitFor\([^\n]*pas pu être lu""").find(body)?.range?.first ?: -1
        assertTrue("the message is waited for before the screen is read", waited in 0 until body.indexOf("val said"))
        assertFalse("the pack's name is counted over the whole screen, the song's title included", Regex("""val said = screenLines\(\)\.joinToString""").containsMatchIn(body))
    }
}
