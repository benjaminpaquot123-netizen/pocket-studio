package com.pocketstudio.app.nav

import androidx.activity.ComponentActivity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.text.TextLayoutResult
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
 * Searcher round 18, zone « langues »: the whole app (AppRoot) on a phone lying down. The names of the spaces, in the rail,
 * can be read: 3 dp a letter at least, about what 8 sp (the smallest size the app uses elsewhere) gives. Red on the frozen commit 3d7ac8d15.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w780dp-h360dp-land-xxhdpi")
class Cherche18LanguesCoucheTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val h = AppHarness(compose)

    @After
    fun back() = h.finish()

    @Test
    fun theSpacesKeepReadableNames_fullMode() = readable(simple = false)

    @Test
    fun theSpacesKeepReadableNames_simpleMode() = readable(simple = true)

    private fun readable(simple: Boolean) {
        h.start(simple = simple)
        h.awaitTag("space_rail")
        val widths = texts(compose.onNodeWithTag("space_rail", useUnmergedTree = true).fetchSemanticsNode()).map { n ->
            val out = mutableListOf<TextLayoutResult>()
            n.config[SemanticsActions.GetTextLayoutResult].action!!(out)
            // The width drawn: « layoutInput » keeps the size asked, not the one « autoSize » chose.
            val r = out.first()
            val word = r.layoutInput.text.text
            word to (r.getLineRight(0) - r.getLineLeft(0)) / compose.activity.resources.displayMetrics.density / word.length
        }
        assertTrue("five names: $widths", widths.size >= 5)
        assertEquals("names too small to read (dp a letter)", emptyList<Pair<String, Float>>(), widths.filter { it.second < 3f })
    }

    private fun texts(n: SemanticsNode): List<SemanticsNode> =
        (if (SemanticsProperties.Text in n.config && SemanticsActions.GetTextLayoutResult in n.config) listOf(n) else emptyList()) + n.children.flatMap { texts(it) }
}
