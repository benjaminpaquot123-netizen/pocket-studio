package com.pocketstudio.app.petits

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import androidx.compose.ui.unit.dp
import com.pocketstudio.ui.ScrollHintBox
import com.pocketstudio.ui.rememberScrollHint
import com.pocketstudio.ui.scrollHintItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * T17-60: after a touch on « ↓ 4 autres » the chip stays and says how many remain, until the last one is in view.
 * Seen at tour 17: the chip went away at the first touch, three cards still below.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp-xxhdpi")
class RepT17PetitsScrollHintTest {
    @get:Rule
    val compose = createComposeRule()

    private val cards = 9

    private fun show() {
        compose.setContent {
            val hint = rememberScrollHint()
            ScrollHintBox(hint, Modifier.fillMaxSize()) {
                Column(Modifier.testTag("list").fillMaxSize().verticalScroll(hint.scroll)) {
                    repeat(cards) { i -> Box(Modifier.fillMaxWidth().padding(8.dp).height(150.dp).testTag("card_$i").scrollHintItem(hint)) }
                }
            }
        }
        compose.waitForIdle()
    }

    private fun words(): String? = compose.onAllNodesWithTag("scroll_hint_words", useUnmergedTree = true).fetchSemanticsNodes(false)
        .firstOrNull()?.config?.getOrNull(SemanticsProperties.Text)?.joinToString("") { it.text }

    private fun below(): Int {
        val end = compose.onNodeWithTag("list").fetchSemanticsNode().boundsInRoot.bottom
        return (0 until cards).count { i ->
            val c = compose.onNodeWithTag("card_$i").fetchSemanticsNode()
            c.positionInRoot.y + c.size.height > end + 1f
        }
    }

    private fun expected(n: Int): String? = when (n) { 0 -> null; 1 -> "↓ 1 autre"; else -> "↓ $n autres" }

    @Test
    fun theChipStaysAndCountsDownToTheLastCard() {
        show()
        var left = below()
        assertTrue("several touches are needed: $left below", left > 4)
        assertEquals(expected(left), words())
        val said = mutableListOf(words())
        repeat(cards) {
            if (left == 0) return@repeat
            compose.onNodeWithTag("scroll_hint").performClick()
            compose.waitForIdle()
            val now = below()
            assertTrue("a touch brings the next ones up: $left then $now", now < left)
            left = now
            assertEquals("after ${said.joinToString()}", expected(left), words())
            said += words()
        }
        assertEquals("the last card is in view", 0, left)
        assertTrue("it counted down on the way: $said", said.filterNotNull().size >= 2)
    }

    @Test
    fun scrolledByHandItCountsWhatRemainsAndGoesAtTheEnd() {
        show()
        compose.onNodeWithTag("list").performTouchInput { swipeUp(startY = height * 0.6f, endY = height * 0.4f, durationMillis = 800) }
        compose.waitForIdle()
        assertTrue("still some below", below() > 0)
        assertEquals(expected(below()), words())
        repeat(8) { compose.onNodeWithTag("list").performTouchInput { swipeUp() }; compose.waitForIdle() }
        assertEquals("the end is reached", 0, below())
        assertEquals("nothing more is said at the end", null, words())
    }
}
