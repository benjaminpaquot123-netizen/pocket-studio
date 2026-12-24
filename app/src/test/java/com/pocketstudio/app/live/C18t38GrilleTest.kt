package com.pocketstudio.app.live

import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import com.pocketstudio.app.audit.CutWords
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.LiveState
import com.pocketstudio.model.Project
import com.pocketstudio.model.Scene
import com.pocketstudio.model.liveRowsShown
import com.pocketstudio.ui.PocketStudioTheme
import androidx.compose.runtime.mutableStateOf
import com.pocketstudio.model.LiveSlots
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** V1-009, V1-100, V1-227: the first loop's bubble, the rows' letters under an open panel, the tab kept in full screen. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp-xxhdpi")
class C18t38GrilleTest {
    @get:Rule
    val compose = createComposeRule()

    @After
    fun tearDown() = RuntimeEnvironment.setFontScale(1f)

    private val one = Project(scenes = emptyList(), drums = DrumPattern().toggle(0, 0)).sanitized()
    private var visit by mutableIntStateOf(0)

    private fun show(tab: LivePanelTab = LivePanelTab.Effets, p: Project = one) = compose.setContent {
        key(visit) { PocketStudioTheme { LiveScreen(LiveScreenUi(p, LiveState.on(0), clock = 3, playing = true, reducedMotion = true), LiveActions(), initialTab = tab) } }
    }

    private fun there(tag: String) = compose.onAllNodes(androidx.compose.ui.test.hasTestTag(tag)).fetchSemanticsNodes().isNotEmpty()

    private fun bubbleClearOfTheDots(font: Float = 1f) {
        RuntimeEnvironment.setFontScale(font)
        show(LivePanelTab.Briques)
        val bubble = compose.onNodeWithTag("live_first_loop").assertIsDisplayed().getBoundsInRoot()
        val under = liveColumnsOf(one).flatMap { c -> (0 until one.liveRowsShown).map { "live_pad_${c.key}_$it" } }.filter(::there).filter {
            // What is seen of the dot (the rows scrolled out are clipped).
            val d = compose.onNodeWithTag(it).fetchSemanticsNode().boundsInRoot
            val r = compose.density.density
            d.width > 0f && d.height > 0f && d.top / r < bubble.bottom.value - 0.5f && d.bottom / r > bubble.top.value + 0.5f && d.left / r < bubble.right.value && d.right / r > bubble.left.value
        }
        assertEquals("dots under the bubble", emptyList<String>(), under)
    }

    @Test fun theFirstLoopBubbleCoversNoDot() = bubbleClearOfTheDots()

    @Test @Config(qualifiers = "w360dp-h640dp-xxhdpi") fun theFirstLoopBubbleCoversNoDotOnASmallPhone() = bubbleClearOfTheDots()

    @Test @Config(qualifiers = "w780dp-h360dp-land-xxhdpi") fun theFirstLoopBubbleCoversNoDotLyingDown() = bubbleClearOfTheDots()

    @Test fun theFirstLoopBubbleCoversNoDotAt200() = bubbleClearOfTheDots(2f)

    /** Where all the rows fit without the bubble, they still do under it: none is pushed out of view. */
    private fun rowsAllSeenUnderTheBubble() {
        show(LivePanelTab.Briques)
        compose.onNodeWithTag("live_first_loop").assertIsDisplayed()
        compose.waitForIdle()
        val cut = (0 until one.liveRowsShown).filter { row ->
            val n = compose.onNodeWithTag("live_row_$row").fetchSemanticsNode()
            n.boundsInRoot.height < n.size.height - 1f
        }
        assertEquals("rows pushed out of view", emptyList<Int>(), cut)
    }

    @Test @Config(qualifiers = "w400dp-h890dp-xxhdpi") fun theFirstLoopBubblePushesNoRowOut() = rowsAllSeenUnderTheBubble()

    @Test fun theFirstLoopBubblePushesNoRowOutOnAUsualPhone() = rowsAllSeenUnderTheBubble()

    /** The panel open: every bit of height is the rows' (V1-100), the bubble waits for it to fold. */
    @Test
    fun theFirstLoopBubbleLeavesTheRowsAloneUnderAnOpenPanel() {
        show()
        compose.onNodeWithTag("live_first_loop").assertDoesNotExist()
        compose.onNodeWithTag("live_row_0").assertIsDisplayed()
    }

    @Test
    fun theFirstLoopBubbleClosedStaysClosed() {
        show(LivePanelTab.Briques)
        compose.onNodeWithTag("live_first_loop").assertIsDisplayed()
        compose.onNodeWithTag("live_first_loop_close").performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("live_first_loop").assertDoesNotExist()
        visit++ // The Live left, then opened again.
        compose.waitForIdle()
        compose.onNodeWithTag("live_first_loop").assertDoesNotExist()
    }

    private fun lettersWhole(font: Float) {
        RuntimeEnvironment.setFontScale(font)
        show(p = one.copy(scenes = List(6) { Scene() }).sanitized())
        assertTrue("the panel is open", there("live_fx_acid"))
        val wrong = (0..5).flatMap { row ->
            val b = compose.onNodeWithTag("live_row_$row").getBoundsInRoot()
            val cut = CutWords.under(compose, "live_row_$row").map { "row $row: $it" }
            if (b.bottom - b.top < 29.5.dp) cut + "row $row is ${b.bottom - b.top} high" else cut
        }
        assertEquals("at $font", emptyList<String>(), wrong)
    }

    @Test fun everyRowLetterIsWholeUnderAnOpenPanel() = lettersWhole(1f)

    /** A finished song adds the « La prise » line above the grid: row F still whole. */
    @Test fun everyRowLetterIsWholeWithASongUnderAnOpenPanel() = rowFWholeWithASong(1f)

    @Test fun everyRowLetterIsWholeWithASongUnderAnOpenPanelAt200() = rowFWholeWithASong(2f)

    /** The line above the grid can take two lines in a long language: the panel gives way, not row F. */
    @Test @Config(qualifiers = "w360dp-h890dp-xxhdpi") fun everyRowLetterIsWholeInEveryLanguage() = rowFWholeInEveryLanguage()

    @Test fun everyRowLetterIsWholeInEveryLanguageOnAUsualPhone() = rowFWholeInEveryLanguage()

    @Test fun everyRowLetterIsWholeWithASongInEveryLanguage() = rowFWholeInEveryLanguage(com.pocketstudio.app.nav.acidTechnoSong())

    /** A small phone: « Lancer à » and « Cases » wait while the panel is open, folding it gives them back. */
    @Test @Config(qualifiers = "w360dp-h640dp-xxhdpi")
    fun theTopLineComesBackWhenThePanelFolds() {
        show()
        assertTrue("hidden under the open panel", !there("live_quantum") && !there("live_cases_more"))
        compose.onNodeWithTag(if (there("live_panel_fold")) "live_panel_fold" else "live_panel_handle").performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("live_quantum").assertIsDisplayed()
        compose.onNodeWithTag("live_cases_more").assertIsDisplayed()
    }

    /** Touching « Lancer à » changes its words, never its place: the line does not go away under the finger, row F stays
     *  whole. Where « La prise » itself takes two lines the line waits for the panel to fold, whatever the value. */
    @Test fun launchAtStaysWhateverItsValue() {
        val song = com.pocketstudio.app.nav.acidTechnoSong()
        var p by mutableStateOf(song)
        val wrong = mutableListOf<String>()
        val hidden = mutableSetOf<String>()
        compose.setContent {
            key(visit) { PocketStudioTheme { LiveScreen(LiveScreenUi(p, LiveState.on(0), clock = 3, playing = true, reducedMotion = true), LiveActions(), initialTab = LivePanelTab.Effets) } }
        }
        try {
            for (l in com.pocketstudio.model.i18n.Lang.entries) {
                com.pocketstudio.model.i18n.I18n.lang = l
                p = song
                visit++
                compose.waitForIdle()
                val shown = there("live_quantum")
                if (!shown) hidden += l.code
                if (there("live_cases_more")) wrong += "${l.code}: « Cases » squeezes the panel"
                for ((bars, fine) in listOf(1 to 0, 2 to 0, 4 to 0, 1 to LiveSlots.QUANTUM_BEAT, 1 to LiveSlots.QUANTUM_HALF_BAR)) {
                    p = song.copy(liveQuantum = bars, liveQuantumFine = fine)
                    compose.waitForIdle()
                    if (there("live_quantum") != shown) wrong += "${l.code} $bars/$fine: ${if (shown) "gone" else "back"}"
                    val panel = compose.onNodeWithTag("live_panel").getBoundsInRoot()
                    if (panel.bottom - panel.top < 264.dp) wrong += "${l.code} $bars/$fine: the panel is ${panel.bottom - panel.top} high"
                    val f = compose.onNodeWithTag("live_row_5").getBoundsInRoot()
                    if (f.bottom - f.top < 29.5.dp) wrong += "${l.code} $bars/$fine: row F is ${f.bottom - f.top} high"
                }
            }
        } finally { com.pocketstudio.model.i18n.I18n.lang = com.pocketstudio.model.i18n.Lang.FR }
        assertEquals(emptyList<String>(), wrong)
        assertEquals("only where « La prise » takes two lines", setOf("de", "es", "nl", "id"), hidden)
    }

    private fun rowFWholeInEveryLanguage(p: Project = one.copy(scenes = List(6) { Scene() }).sanitized()) {
        val wrong = mutableListOf<String>()
        try {
            show(p = p)
            for (l in com.pocketstudio.model.i18n.Lang.entries) {
                com.pocketstudio.model.i18n.I18n.lang = l
                visit++
                compose.waitForIdle()
                val f = compose.onNodeWithTag("live_row_5").getBoundsInRoot()
                if (f.bottom - f.top < 29.5.dp) wrong += "${l.code}: row F is ${f.bottom - f.top} high"
            }
        } finally { com.pocketstudio.model.i18n.I18n.lang = com.pocketstudio.model.i18n.Lang.FR }
        assertEquals(emptyList<String>(), wrong)
    }

    private fun rowFWholeWithASong(font: Float) {
        RuntimeEnvironment.setFontScale(font)
        show(p = com.pocketstudio.app.nav.acidTechnoSong())
        assertTrue("the take's line is there", there("live_take_choices"))
        val f = compose.onNodeWithTag("live_row_5").getBoundsInRoot()
        assertTrue("row F is ${f.bottom - f.top} high", f.bottom - f.top >= 29.5.dp)
    }

    @Test fun everyRowLetterIsWholeUnderAnOpenPanelAt130() = lettersWhole(1.3f)

    @Test fun everyRowLetterIsWholeUnderAnOpenPanelAt200() = lettersWhole(2f)

    @Test @Config(qualifiers = "w360dp-h640dp-xxhdpi") fun everyRowLetterIsWholeOnASmallPhoneAt200() = lettersWhole(2f)

    /** V1-227: « Effets » open, full screen: « Effets » stays open; a folded panel stays folded. */
    @Test
    fun fullScreenKeepsTheOpenTab() {
        show()
        compose.onNodeWithTag("live_fx_settings").assertIsDisplayed()
        compose.onNodeWithTag("live_fullscreen").performClick()
        compose.onNodeWithTag("live_fx_settings").assertIsDisplayed()
        compose.onNodeWithTag("live_fullscreen").performClick()
        compose.onNodeWithTag("live_fx_settings").assertIsDisplayed()
    }
}
