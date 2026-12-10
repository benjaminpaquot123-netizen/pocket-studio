package com.pocketstudio.app.guide

import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.isDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.app.nav.AppHarness
import com.pocketstudio.model.Project
import com.pocketstudio.model.guide.GuideAnalyzer
import com.pocketstudio.model.guide.GuideStart
import com.pocketstudio.model.guide.GuideStatus
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.time.Duration

/**
 * V26-12 (SEA-72): « Quand le guide me dit de générer la ligne Acid, je vois sa carte avec le bouton
 * nommé, et l'étape ne se coche qu'une fois la ligne générée. » A song made by hand: once its beat is
 * down, the Guide's card is « start.bassline » with its « guide_open_acid » button, not ticked; the
 * Acid line generated, the step ticks.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h890dp")
class V26GuideAcidCardTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val h = AppHarness(compose)

    @After
    fun back() = h.finish()

    private fun await(what: String, ok: () -> Boolean) {
        val end = System.currentTimeMillis() + 60_000
        while (!ok()) {
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(100))
            compose.waitForIdle()
            check(System.currentTimeMillis() < end) { "$what: not in time" }
            Thread.sleep(5)
        }
        compose.waitForIdle()
    }

    private fun shown(tag: String) = compose.onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty()

    private fun tap(tag: String) {
        val node = compose.onNodeWithTag(tag)
        if (!node.isDisplayed()) node.performScrollTo()
        node.performClick()
        compose.waitForIdle()
    }

    @Test
    fun theAcidCardShowsItsNamedButtonAndTicksOnlyOnceTheLineIsMade() {
        val empty = Project(name = "À la main")
        // A new empty song asks for its beat first (GuideStartTest.aSongMadeByHandGetsTheOldNextSteps).
        assertEquals("start.beat", GuideAnalyzer.analyze(empty, simple = true).next!!.card.id)
        h.start(simple = true) { session.edit { empty.copy(drums = empty.drums.toggle(0, 0).toggle(0, 8)) } }
        await("first analysis") { !h.vm.guide.ui.value.loading && h.vm.guide.ui.value.next != null }
        tap("guide_bar")
        await("acid card") { shown("guide_card_start.bassline") }
        assertTrue("the named button", shown("guide_open_acid"))
        assertFalse("not ticked before the line", shown("guide_card_status"))
        assertFalse(GuideStart.bassline(h.vm.project.value))
        assertFalse(GuideAnalyzer.analyze(h.vm.project.value, simple = true).cards.first { it.card.id == "start.bassline" }.status.done)
        // The named button makes the line (GuideAuditTest.generateAnAcidBassMakesOne) and shows the Acid.
        tap("guide_open_acid")
        await("line made") { GuideStart.bassline(h.vm.project.value) }
        await("acid shown") { shown("acid_generate") || shown("acid_sound_sheet") }
        val st = GuideAnalyzer.analyze(h.vm.project.value, simple = true).cards.first { it.card.id == "start.bassline" }.status
        assertTrue("ticked once made: $st", st.done || st == GuideStatus.DONE_ELSEWHERE)
    }

    /** The guide's card tags on screen (a card's own and its tick's). */
    private fun cards(): List<String> = compose.onAllNodes(
        SemanticsMatcher("guide card") { it.config.getOrNull(SemanticsProperties.TestTag)?.startsWith("guide_card_") == true },
    ).fetchSemanticsNodes().mapNotNull { it.config.getOrNull(SemanticsProperties.TestTag) }

    /** Review note of V26-12: the tick is read on the screen too, back in the guide once the line is made. */
    @Test
    fun backInTheGuideTheAcidStepShowsTickedOnScreen() {
        val empty = Project(name = "À la main")
        h.start(simple = true) { session.edit { empty.copy(drums = empty.drums.toggle(0, 0).toggle(0, 8)) } }
        await("first analysis") { !h.vm.guide.ui.value.loading && h.vm.guide.ui.value.next != null }
        tap("guide_bar")
        await("acid card") { shown("guide_card_start.bassline") }
        tap("guide_open_acid")
        await("line made") { GuideStart.bassline(h.vm.project.value) }
        await("acid shown") { shown("acid_generate") || shown("acid_sound_sheet") }
        if (shown("acid_sound_close")) tap("acid_sound_close")
        compose.activity.onBackPressedDispatcher.onBackPressed()
        compose.waitForIdle()
        if (!shown("guide_card_status") && shown("guide_bar")) tap("guide_bar")
        val end = System.currentTimeMillis() + 20_000
        while (System.currentTimeMillis() < end && cards().let { it.isEmpty() || "guide_card_start.bassline" in it && "guide_card_status" !in it }) {
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(100))
            compose.waitForIdle()
        }
        val cards = cards()
        assertTrue("the acid step ticked on screen, or the guide moved past it: $cards", "guide_card_status" in cards || cards.none { it == "guide_card_start.bassline" })
        if ("guide_card_start.bassline" in cards) assertTrue("ticked on its card: $cards", "guide_card_status" in cards)
    }
}
