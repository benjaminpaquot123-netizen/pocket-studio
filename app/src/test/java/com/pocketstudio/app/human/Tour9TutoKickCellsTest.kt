package com.pocketstudio.app.human

import androidx.compose.ui.test.hasTestTag
import com.pocketstudio.model.i18n.Lang
import org.junit.Assert.assertEquals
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
 * Tour 9, T38: Pro tutorial (techno) in German, the swing step done with « Bring mich hin », the kit put off, then
 * on to « kick_do »: the drums' grid showed no cells to touch until « Zeig's mir ». Arriving on the step, its dotted
 * cells are drawn whole above the tutorial's panel, with nothing more touched.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = HumanTester.PHONE)
class Tour9TutoKickCellsTest : HumanTester("t38kick") {
    private val app: android.app.Application get() = androidx.test.core.app.ApplicationProvider.getApplicationContext()

    @Before
    fun notOnTheBench() = assumeTrue("not while the bench runs seats", System.getProperty("ps.human.dir").isNullOrBlank())

    private fun tap(tag: String) {
        val at = reachTag(tag) ?: centerOf(tag)
        assertNotNull("nothing to touch: $tag\n" + screenLines().joinToString("\n"), at)
        act("touche ${at!!.first} ${at.second}")
    }

    private fun waitFor(what: String, seconds: Int = 60, done: () -> Boolean) {
        val until = System.currentTimeMillis() + seconds * 1_000L
        while (!done()) {
            assertTrue("$what never came\n" + screenLines().joinToString("\n"), System.currentTimeMillis() < until)
            act("attends 0.5")
        }
    }

    private fun hintsAboveTheTuto(): Int {
        val m = app.resources.displayMetrics
        val panelTop = compose.onAllNodes(hasTestTag("tuto_panel")).fetchSemanticsNodes().firstOrNull()
            ?.let { BenchWindows.drawnBounds(it, m).top } ?: Float.MAX_VALUE
        return compose.onAllNodes(hasTestTag("tuto_hint"), useUnmergedTree = true).fetchSemanticsNodes()
            .count { n -> shownWhole(n) && BenchWindows.drawnBounds(n, m).bottom <= panelTop }
    }

    private fun arriveOnKick(seat: SeatOptions) {
        begin(seat)
        tap("launch_learn")
        if (centerOf("mode_card_pro") != null) tap("mode_card_pro")
        tap("tuto_style_techno")
        val tuto = { com.pocketstudio.app.tuto.PrefsTutoStore(app).load(rhythm()!!.projectId)?.current }
        waitFor("the tutorial's first step") { centerOf("tuto_next") != null || centerOf("tuto_do") != null }
        tap("tuto_next")
        tap("tuto_do")
        for (k in listOf("tempo_key_1", "tempo_key_3", "tempo_key_2", "tempo_key_ok")) tap(k)
        tap("tuto_next_folded")
        tap("tuto_do")
        tap("tuto_scale_Phrygian")
        tap("tuto_root_5")
        tap("tuto_key_continue")
        tap("tuto_next_folded")
        assertEquals("the swing step", "swing", tuto())
        repeat(2) { if (centerOf("tuto_kit_later") != null) tap("tuto_kit_later") }
        tap("tuto_do")
        act("attends 1")
        var guard = 0
        // Up to the style's swing, not past it: past it the step is no longer done (series 4, a step taken back is to do again).
        val ticked = { com.pocketstudio.app.tuto.PrefsTutoStore(app).load(rhythm()!!.projectId)?.done?.contains("swing") == true }
        while (tuto() == "swing" && !ticked() && guard++ < 40) tap("swing_plus")
        // On to « kick_do »: each step's way forward (the kit put off when it is offered).
        guard = 0
        while (tuto() != "kick_do" && guard++ < 20) {
            val next = listOf("tuto_kit_later", "tuto_next_folded", "tuto_chapter_next_folded", "tuto_next_big", "tuto_next").firstOrNull { centerOf(it) != null }
            assertNotNull("no way on from « ${tuto()} »\n" + screenLines().joinToString("\n"), next)
            tap(next!!)
            act("attends 0.5")
        }
        assertEquals("the kick step", "kick_do", tuto())
        repeat(2) { if (centerOf("tuto_kit_later") != null) tap("tuto_kit_later") }
        act("attends 2")
        // Where the panel is open over everything (200 %), the way in is « Bring mich hin », never « Zeig's mir ».
        if (hintsAboveTheTuto() == 0 && centerOf("tuto_do") != null) { tap("tuto_do"); act("attends 2") }
        assertTrue("$seat: no kick cell to touch on arriving\n" + screenLines().joinToString("\n"), hintsAboveTheTuto() > 0)
    }

    @Test fun phoneGerman() = arriveOnKick(SeatOptions(lang = Lang.DE, device = "phone", simple = false))
    @Test fun phoneGermanAt200() = arriveOnKick(SeatOptions(lang = Lang.DE, device = "phone", font = 200, simple = false))
    @Test fun phoneFrenchAt130() = arriveOnKick(SeatOptions(lang = Lang.FR, device = "phone", font = 130, simple = false))
    @Test fun tabletSpanish() = arriveOnKick(SeatOptions(lang = Lang.ES, device = "tablet8", simple = false))
    @Test fun smallPhoneEnglish() = arriveOnKick(SeatOptions(lang = Lang.EN, device = "phone360", simple = false))
}
