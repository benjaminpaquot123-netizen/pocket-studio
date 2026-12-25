package com.pocketstudio.app

import androidx.activity.ComponentActivity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.text.TextLayoutResult
import com.github.takahirom.roborazzi.captureRoboImage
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
 * C18-langues-01: « Téléphone couché, je lis le nom de chaque espace sous son icône, sans loupe, dans les deux modes. »
 * The whole app on a phone lying down: 3 dp a letter at least in the rail, each name whole and inside its entry.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w780dp-h360dp-land-xxhdpi")
class C18t44RailTest {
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
        compose.onRoot().captureRoboImage("screenshots/c18t-44/rail_${if (simple) "simple" else "pro"}.png")
        val density = compose.activity.resources.displayMetrics.density
        val rail = compose.onNodeWithTag("space_rail", useUnmergedTree = true).fetchSemanticsNode()
        val cut = ArrayList<String>()
        val widths = texts(rail).map { n ->
            val out = mutableListOf<TextLayoutResult>()
            n.config[SemanticsActions.GetTextLayoutResult].action!!(out)
            // The width drawn: « layoutInput » keeps the size asked, not the one « autoSize » chose.
            val r = out.first()
            val word = r.layoutInput.text.text
            if (r.hasVisualOverflow || r.isLineEllipsized(0)) cut += word
            if (n.boundsInRoot.height + 0.5f < n.size.height) cut += "$word (clipped by its entry)"
            word to (r.getLineRight(0) - r.getLineLeft(0)) / density / word.length
        }
        assertTrue("five names: $widths", widths.size >= 5)
        assertEquals("names too small to read (dp a letter)", emptyList<Pair<String, Float>>(), widths.filter { it.second < 3f })
        assertEquals("names cut", emptyList<String>(), cut)
    }

    private fun texts(n: SemanticsNode): List<SemanticsNode> =
        (if (SemanticsProperties.Text in n.config && SemanticsActions.GetTextLayoutResult in n.config) listOf(n) else emptyList()) + n.children.flatMap { texts(it) }
}
