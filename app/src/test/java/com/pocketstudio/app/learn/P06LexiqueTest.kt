package com.pocketstudio.app.learn

import androidx.activity.ComponentActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.text.TextLayoutResult
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Lot P-06, V2-168 on the page itself: « Je cherche « tonalité » dans le lexique : je lis sa définition. » */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp-xhdpi")
class P06LexiqueTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun typingTheKeyShowsItsDefinitionWhole() {
        var query by mutableStateOf("")
        compose.setContent { PocketStudioTheme { GlossaryPage(query, null, GlossaryActions(search = { query = it })) } }
        compose.onNodeWithTag("glossary_search").performTextInput("tonalité")
        compose.waitForIdle()
        assertEquals("tonalité", query)

        compose.onNodeWithTag("glossary_word_key").assertIsDisplayed()
        val lines = compose.onAllNodes(hasAnyAncestor(hasTestTag("glossary_word_key")), useUnmergedTree = true).fetchSemanticsNodes()
            .filter { SemanticsProperties.Text in it.config }
        val words = lines.map { n -> n.config[SemanticsProperties.Text].joinToString("") { it.text } }
        assertEquals("the word and its definition: $words", 2, words.size)
        assertTrue("$words", "maison" in words[1] && "gamme" in words[1])
        lines.forEach { n ->
            val laid = ArrayList<TextLayoutResult>()
            n.config[SemanticsActions.GetTextLayoutResult].action!!.invoke(laid)
            val l = laid.single()
            // (hasVisualOverflow is no help: a short text laid out narrower than its box says it overflows.)
            val whole = !l.didOverflowHeight && (0 until l.lineCount).none { l.isLineEllipsized(it) || l.getLineRight(it) > n.size.width + 1f }
            assertTrue("cut: ${l.layoutInput.text}", whole && l.getLineEnd(l.lineCount - 1, true) == l.layoutInput.text.length)
        }
        val root = compose.onNodeWithTag("glossary").fetchSemanticsNode().boundsInRoot
        lines.forEach { assertTrue("on the screen", it.boundsInRoot.bottom <= root.bottom && it.boundsInRoot.height > 0) }
    }
}
