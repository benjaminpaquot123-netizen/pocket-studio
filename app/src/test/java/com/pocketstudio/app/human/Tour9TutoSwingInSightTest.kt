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
 * Tour 9, T26 (swing): the techno tutorial's swing step › « Y aller » opened the drums with the Swing setting's
 * title in sight but its « − », slider and « + » below the tutorial's panel (or off the screen): the step asks
 * for a value and the controls to reach it were not there. Each case: the swing's « − » and « + » are drawn whole
 * above the panel, in fr/en/es/de, at 100, 130 and 200 %, on a phone, a small phone and a tablet.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = HumanTester.PHONE)
class Tour9TutoSwingInSightTest : HumanTester("t26swing") {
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

    /** The node tagged [tag], drawn whole above the tutorial's panel. */
    private fun aboveTheTuto(tag: String): Boolean {
        val m = app.resources.displayMetrics
        val node = compose.onAllNodes(hasTestTag(tag), useUnmergedTree = true).fetchSemanticsNodes().firstOrNull() ?: return false
        val panelTop = compose.onAllNodes(hasTestTag("tuto_panel")).fetchSemanticsNodes().firstOrNull()
            ?.let { BenchWindows.drawnBounds(it, m).top } ?: Float.MAX_VALUE
        return shownWhole(node) && BenchWindows.drawnBounds(node, m).bottom <= panelTop
    }

    private fun swingStep(seat: SeatOptions) {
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
        act("attends 2")
        val missing = listOf("swing_minus", "swing_plus").filterNot(::aboveTheTuto)
        assertTrue("$seat: the swing's controls out of sight: $missing\n" + screenLines().joinToString("\n"), missing.isEmpty())
    }

    @Test fun phoneFrench() = swingStep(SeatOptions(lang = Lang.FR, device = "phone", simple = false))
    @Test fun phoneFrenchAt130() = swingStep(SeatOptions(lang = Lang.FR, device = "phone", font = 130, simple = false))
    @Test fun phoneGermanAt200() = swingStep(SeatOptions(lang = Lang.DE, device = "phone", font = 200, simple = false))
    @Test fun smallPhoneSpanishAt200() = swingStep(SeatOptions(lang = Lang.ES, device = "phone360", font = 200, simple = false))
    @Test fun phoneEnglishAt130() = swingStep(SeatOptions(lang = Lang.EN, device = "phone", font = 130, simple = false))
    @Test fun tabletGerman() = swingStep(SeatOptions(lang = Lang.DE, device = "tablet8", simple = false))
}
