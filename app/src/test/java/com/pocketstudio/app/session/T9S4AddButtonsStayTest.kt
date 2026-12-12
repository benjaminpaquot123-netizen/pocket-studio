package com.pocketstudio.app.session

import com.pocketstudio.app.human.HumanTester
import com.pocketstudio.app.human.SeatOptions
import com.pocketstudio.model.i18n.Lang
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Tour 9, series 4, T3 (bloquant, seat f: pro house, en, phone360, 100 %, chapter 12 « Arrange your parts »; seats c, a):
 * after each add the « Add » buttons jumped (204 px down at f), the next touches fell in the void. Acceptance: « Je touche
 * Ajouter, le bouton est toujours sous mon doigt. » Touched where it is, again and again, the button stays in place.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = HumanTester.PHONE)
class T9S4AddButtonsStayTest : HumanTester("t9s4-add-stay") {
    @Before
    fun notOnTheBench() = assumeTrue("not while the bench runs seats", System.getProperty("ps.human.dir").isNullOrBlank())

    private fun waitFor(what: String, done: () -> Boolean) {
        val until = System.currentTimeMillis() + 60_000
        while (!done()) {
            assertTrue("$what never came\n" + screenLines().joinToString("\n"), System.currentTimeMillis() < until)
            act("attends 0.5")
        }
    }

    private fun tap(tag: String) {
        val at = reachTag(tag)
        assertNotNull("nothing to touch: $tag\n" + screenLines().joinToString("\n"), at)
        act("touche ${at!!.first.toInt()} ${at.second.toInt()}")
    }

    private fun addsStay(style: String, chapter: Int, lang: Lang, device: String, font: Int, simple: Boolean) {
        begin(SeatOptions(lang = lang, device = device, font = font, simple = simple))
        amenee("tuto:$style:$chapter", java.io.File(java.nio.file.Files.createTempDirectory("t9s4-add").toFile(), "journal.txt"))
        act("attends 1")
        if (centerOf("tuto_kit_later") != null) tap("tuto_kit_later")
        if (centerOf("tuto_do") != null) tap("tuto_do")
        waitFor("the parts' list") { centerOf("song_add") != null || centerOf("tab_simple_Morceau") != null || centerOf("tab_Morceau") != null }
        if (centerOf("song_add") == null) tap(if (centerOf("tab_simple_Morceau") != null) "tab_simple_Morceau" else "tab_Morceau")
        val jumps = ArrayList<String>()
        for (n in 1..6) { // the first add on an empty song (seat f, #194: the clock, the row and the help came above)
            val at = reachTag("add_part_0") ?: break
            act("touche ${at.first.toInt()} ${at.second.toInt()}")
            act("attends 1")
            val now = centerOf("add_part_0")
            if (now == null || kotlin.math.abs(now.second - at.second) > 24f) jumps += "add $n: ${at.second.toInt()} → ${now?.second?.toInt()}"
        }
        // The tuto's own button (« + B · Intro ») adds the part too: the « Add » buttons in view stay where they are.
        var byPanel = 0
        for (n in 1..4) {
            val at = centerOf("add_part_0") ?: reachTag("add_part_0") ?: break
            val go = centerOf("tuto_do") ?: break
            act("touche ${go.first.toInt()} ${go.second.toInt()}")
            act("attends 1")
            byPanel++
            val now = centerOf("add_part_0")
            if (now == null || kotlin.math.abs(now.second - at.second) > 24f) jumps += "panel add $n: ${at.second.toInt()} → ${now?.second?.toInt()}\n" + screenLines().take(30).joinToString("\n")
        }
        assertTrue("$style ch.$chapter $lang $device $font %: the « Add » button left the finger\n" + jumps.joinToString("\n"), jumps.isEmpty())
        println("t9s4-add-stay $style: $byPanel adds from the panel")
    }

    @Test fun proHouseChapter12OnPhone360() = addsStay("house", 12, Lang.EN, "phone360", 100, simple = false)

    @Test fun simpleHouseChapter11OnPhone() = addsStay("house", 11, Lang.FR, "phone", 100, simple = true)
}
