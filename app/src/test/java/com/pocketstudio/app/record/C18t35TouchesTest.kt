package com.pocketstudio.app.record

import androidx.activity.ComponentActivity
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.semantics.SemanticsActions
import com.pocketstudio.app.nav.AppHarness
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** C18T-35 (AIL-27, AIL-28): « Enregistrer » touched with a bigger text, the keys stay where they were. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp-xhdpi")
class C18t35TouchesTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    private val h = AppHarness(compose)

    @After fun end() {
        org.robolectric.RuntimeEnvironment.setFontScale(1f)
        h.finish()
    }

    private val keyTag = SemanticsMatcher("a key") { n -> n.config.getOrNull(SemanticsProperties.TestTag)?.matches(Regex("key_\\d+")) == true }

    private fun y(tag: String) = compose.onNodeWithTag(tag, useUnmergedTree = true).fetchSemanticsNode().let { it.positionInRoot.y / 2f to it.size.height / 2f }

    /** [scale]: the app's own size (Réglages, 130 % at most); [font]: the phone's letters (200 % at most). */
    private fun open(scale: Float, font: Float = 1f): String {
        org.robolectric.RuntimeEnvironment.setFontScale(font)
        h.start(simple = true, scale = scale)
        compose.onNodeWithTag("tab_simple_Clavier").performClick()
        compose.waitForIdle()
        h.vm.playingForTest = true
        h.vm.recordPositionForTest = 1.0
        h.vm.playedClockForTest = 1.0
        return compose.onAllNodes(keyTag, useUnmergedTree = true).fetchSemanticsNodes().first().config[SemanticsProperties.TestTag]
    }

    /** How far the first key goes, in dp, when the take starts, then when a first note is played. */
    private fun moved(scale: Float, font: Float = 1f): Float {
        val key = open(scale, font)
        val before = y(key)
        val tabs = y("tab_simple_Clavier")
        compose.onNodeWithTag("record_start").performSemanticsAction(SemanticsActions.OnClick)
        compose.waitForIdle()
        val taking = h.vm.recording.value
        val during = y(key)
        println("AIL10a $scale x $font: $key $before -> $during taking $taking tabs $tabs record_stop ${compose.onAllNodesWithTag("record_stop", useUnmergedTree = true).fetchSemanticsNodes().size}")
        assertTrue("the take runs", taking)
        return maxOf(kotlin.math.abs(during.first - before.first), kotlin.math.abs(during.second - before.second))
    }

    @Test fun theKeysStayWhenTheTakeStartsInBigText() = assertEquals("dp the keys moved", 0f, moved(1.3f), 1f)

    @Test fun theKeysStayWhenTheTakeStartsInHugeText() = assertEquals("dp the keys moved", 0f, moved(1f, 2f), 1f)

    @Test fun theKeysStayWhenTheTakeStartsAt115() = assertEquals("dp the keys moved", 0f, moved(1.15f), 1f)

    @Test fun theKeysStayWhenTheTakeStartsInTheLettersOf130() = assertEquals("dp the keys moved", 0f, moved(1f, 1.3f), 1f)

    @Test fun theKeysStayWhenTheTakeStartsInBothAt130() = assertEquals("dp the keys moved", 0f, moved(1.3f, 1.3f), 1f)

    @Test fun controlTheKeysStayWhenTheTakeStarts() = assertEquals("dp the keys moved", 0f, moved(1f), 1f)

    /** Point 10b: what is seen of the first key above the tabs, before any note, in dp. */
    private fun seen(scale: Float): Float {
        val (top, height) = y(open(scale))
        return (minOf(top + height, y("tab_simple_Clavier").first) - top).also { println("AIL10b $scale: seen $it of $height") }
    }

    @Test fun theKeysAreSeenAboveTheTabsInBigText() = assertTrue("dp of the first key above the tabs", seen(1.3f) >= 48f)

    @Test fun controlTheKeysAreSeenAboveTheTabs() = assertTrue("dp of the first key above the tabs", seen(1f) >= 48f)

    /** How far the first key and « Enregistrer » go, in dp, when a first note is played outside a take. */
    private fun movedByANote(scale: Float): Float {
        val key = open(scale)
        val before = y(key).first to y("record_start").first
        compose.onNodeWithTag(key, useUnmergedTree = true).performTouchInput { down(androidx.compose.ui.geometry.Offset(centerX, 40f)) }
        h.vm.recordPositionForTest = 2.0
        h.vm.playedClockForTest = 2.0
        compose.onNodeWithTag(key, useUnmergedTree = true).performTouchInput { up() }
        h.vm.recordPositionForTest = 2.5
        h.vm.playedClockForTest = 2.5
        compose.waitForIdle()
        assertTrue("something to keep", h.vm.canKeepPlayed.value)
        val after = y(key).first to y("record_start").first
        println("AIL10b note $scale: $before -> $after")
        return maxOf(kotlin.math.abs(after.first - before.first), kotlin.math.abs(after.second - before.second))
    }

    @Test fun myFirstNoteMovesNoKeyInBigText() = assertEquals(0f, movedByANote(1.3f), 1f)

    @Test fun controlMyFirstNoteMovesNoKey() = assertEquals(0f, movedByANote(1f), 1f)
}
