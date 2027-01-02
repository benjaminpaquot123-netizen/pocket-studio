package com.pocketstudio.app.synth

import androidx.activity.ComponentActivity
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.dp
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

/**
 * C18T-92, T17-24: the app's own size (Réglages › Taille de l'interface) counts as the phone's big letters do: in the
 * Mode simple's Clavier, the whole key stands above the tabs and plays from its foot, before and after my first note.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp-xhdpi")
class C18t92KeysZoomTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val h = AppHarness(compose)

    @After
    fun end() {
        org.robolectric.RuntimeEnvironment.setFontScale(1f)
        h.finish()
    }

    private fun bounds(tag: String) = compose.onNodeWithTag(tag, useUnmergedTree = true).getUnclippedBoundsInRoot()

    private fun there(tag: String) = compose.onAllNodes(hasTestTag(tag), useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()

    private val keyTag = SemanticsMatcher("a key") { n -> n.config.getOrNull(SemanticsProperties.TestTag)?.matches(Regex("key_\\d+")) == true }

    private fun open(scale: Float) {
        h.start(simple = true, scale = scale)
        compose.onNodeWithTag("tab_simple_Clavier").performClick()
        compose.waitForIdle()
        h.vm.playingForTest = true
        h.vm.recordPositionForTest = 1.0
        h.vm.playedClockForTest = 1.0
    }

    private fun wholeAndPlayable(scale: Float) {
        open(scale)
        val key = compose.onAllNodes(keyTag, useUnmergedTree = true).fetchSemanticsNodes().mapNotNull { it.config.getOrNull(SemanticsProperties.TestTag) }.first()
        val floor = listOf("tab_simple_Clavier", "guide_bar").filter(::there).minOf { bounds(it).top }
        val before = bounds(key)
        println("C18T-92 zoom $scale: $key $before, floor $floor, record ${bounds("record_start")}")
        assertTrue("before: $key $before goes under $floor", before.top >= 0.dp && before.bottom <= floor)
        // From the key's foot, the part that was under the tabs.
        compose.onNodeWithTag(key, useUnmergedTree = true).performTouchInput { down(Offset(centerX, height - 12f)) }
        h.vm.recordPositionForTest = 2.0
        h.vm.playedClockForTest = 2.0
        compose.onNodeWithTag(key, useUnmergedTree = true).performTouchInput { up() }
        h.vm.recordPositionForTest = 2.5
        h.vm.playedClockForTest = 2.5
        compose.waitForIdle()
        assertTrue("the note is heard", h.vm.canKeepPlayed.value)
        assertEquals("after: the key stays", before, bounds(key))
    }

    @Test fun theWholeKeyIsAboveTheTabsAt130() = wholeAndPlayable(1.3f)

    @Test fun theWholeKeyIsAboveTheTabsAt115() = wholeAndPlayable(1.15f)

    @Test
    @Config(qualifiers = "w360dp-h740dp-xhdpi")
    fun theWholeKeyIsAboveTheTabsAt130OnAShortScreen() = wholeAndPlayable(1.3f)

    /** What must not change: the phone's own big letters put the keys first, the app's size at 85 % too. */
    @Test
    fun thePhonesBigLettersStillPutTheKeysFirstAt85() {
        org.robolectric.RuntimeEnvironment.setFontScale(1.3f)
        wholeAndPlayable(0.85f)
        assertTrue("the keys come first", there("synth_keys_first"))
    }

    /** What must not change: at 100 % the keyboard's card keeps its order (its keys inside it, not first). */
    @Test
    fun at100TheKeyboardKeepsItsOrder() {
        wholeAndPlayable(1f)
        assertTrue("the keys are in their card", !there("synth_keys_first"))
    }
}
