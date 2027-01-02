package com.pocketstudio.app.record

import androidx.activity.ComponentActivity
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import com.pocketstudio.app.nav.AppHarness
import androidx.compose.ui.unit.dp
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Lot REP-T17-MIX, T17-24: my first note, my first pad: the keys and the pads do not move by a pixel, on a narrow phone too. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp-xhdpi")
class RepT17MixKeepTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val h = AppHarness(compose)

    @After
    fun end() = h.finish()

    private fun bounds(tag: String) = compose.onNodeWithTag(tag, useUnmergedTree = true).getUnclippedBoundsInRoot()

    private val keyTag = SemanticsMatcher("a key") { n -> n.config.getOrNull(SemanticsProperties.TestTag)?.matches(Regex("key_\\d+")) == true }

    private fun open(tab: String, simple: Boolean, scale: Float) {
        h.start(simple = simple, scale = scale)
        compose.onNodeWithTag(tab).performClick()
        compose.waitForIdle()
        h.vm.playingForTest = true
        h.vm.recordPositionForTest = 1.0
        h.vm.playedClockForTest = 1.0
    }

    private fun check(tag: String, tabs: String? = null, press: () -> Unit) {
        val before = bounds(tag)
        val record = bounds("record_start")
        assertTrue("$tag is on screen, above the tabs", tabs == null || before.top + 48.dp <= bounds(tabs).top)
        press()
        h.vm.recordPositionForTest = 2.5
        h.vm.playedClockForTest = 2.5
        compose.waitForIdle()
        assertTrue("something to keep", h.vm.canKeepPlayed.value)
        println("T17-24 $tag $before -> ${bounds(tag)}")
        assertEquals("$tag stays under the finger", before, bounds(tag))
        assertEquals("« Enregistrer » stays too", record, bounds("record_start"))
    }

    private fun keys(simple: Boolean, scale: Float) {
        open(if (simple) "tab_simple_Clavier" else "tab_Clavier", simple, scale)
        val key = compose.onAllNodes(keyTag, useUnmergedTree = true).fetchSemanticsNodes().mapNotNull { it.config.getOrNull(SemanticsProperties.TestTag) }.first()
        check(key, tabs = if (simple) "tab_simple_Clavier" else "tab_Clavier") {
            compose.onNodeWithTag(key, useUnmergedTree = true).performTouchInput { down(androidx.compose.ui.geometry.Offset(centerX, 40f)) }
            h.vm.recordPositionForTest = 2.0
            h.vm.playedClockForTest = 2.0
            compose.onNodeWithTag(key, useUnmergedTree = true).performTouchInput { up() }
        }
    }

    private fun pads(scale: Float) {
        open("tab_simple_Rythme", true, scale)
        check("pad_1") { compose.onNodeWithTag("pad_1").performClick() }
    }

    @Test fun myFirstNoteMovesNoKey() = keys(simple = true, scale = 1f)

    @Test fun myFirstNoteMovesNoKeyInBigText() = keys(simple = true, scale = 1.3f)

    @Test
    @Config(qualifiers = "w360dp-h740dp-xhdpi")
    fun myFirstNoteMovesNoKeyOnAShortScreen() = keys(simple = true, scale = 1f)

    @Test fun myFirstPadMovesNoPad() = pads(1f)

    @Test fun myFirstPadMovesNoPadInBigText() = pads(1.3f)
}
