package com.pocketstudio.app.acid

import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.text.TextLayoutResult
import com.pocketstudio.model.AcidPattern
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.time.Duration

/** T18-12, seen by P-10: « Je lis « Verrou » et « Slide » en entier, texte à 200 % sur un petit écran. » */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w320dp-h640dp-port-xhdpi", fontScale = 2f)
class T1812AcidSmallScreenTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    private fun show(simple: Boolean) {
        compose.setContent {
            PocketStudioTheme { AcidScreen(AcidPattern(length = 16), playing = false, currentStep = -1, selected = 9, actions = AcidActions(), simple = simple) }
        }
        repeat(5) { shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(80)); compose.mainClock.advanceTimeBy(80); compose.waitForIdle() }
        compose.onNodeWithTag("acid_step_marks").performScrollTo()
        compose.waitForIdle()
    }

    /** What is wrong with the word as drawn, null when it reads whole on one line inside the page. */
    private fun cut(n: SemanticsNode, page: Float): String? {
        val layouts = mutableListOf<TextLayoutResult>()
        n.config.getOrNull(SemanticsActions.GetTextLayoutResult)?.action?.invoke(layouts)
        val l = layouts.firstOrNull() ?: return "no layout"
        val left = n.positionInRoot.x
        return when {
            l.lineCount > 1 -> "on ${l.lineCount} lines"
            l.isLineEllipsized(0) || l.getLineRight(0) - l.getLineLeft(0) > n.size.width + 1 -> "cut (${n.size.width} px)"
            left < 0f || left + n.size.width > page -> "past the edge (${left + n.size.width} of $page)"
            n.boundsInRoot.width < n.size.width - 1 -> "clipped (${n.boundsInRoot} of ${n.size})"
            else -> null
        }
    }

    private fun wordsReadWhole(simple: Boolean, words: List<String>) {
        show(simple)
        val page = compose.onNodeWithTag("acid").fetchSemanticsNode().size.width.toFloat()
        val bad = words.mapNotNull { w ->
            // The step's own mark first (« Accent » is a slider's name too, lower on the page).
            val marks = compose.onAllNodes(hasText(w) and hasAnyAncestor(hasTestTag("acid_step_marks")), useUnmergedTree = true).fetchSemanticsNodes()
            val nodes = marks.ifEmpty { compose.onAllNodes(hasText(w), useUnmergedTree = true).fetchSemanticsNodes() }
                .filter { it.config.getOrNull(SemanticsProperties.Text) != null }
            assertTrue("« $w » is not there", nodes.isNotEmpty())
            nodes.mapNotNull { cut(it, page) }.firstOrNull()?.let { "$w: $it" }
        }
        assertEquals(emptyList<String>(), bad)
    }

    @Test fun verrouAndSlideReadWhole() = wordsReadWhole(false, listOf("Verrou", "Note", "Accent", "Slide"))

    @Test fun garderAndGlisseReadWhole() = wordsReadWhole(true, listOf("Garder", "Plus fort", "Glisse"))
}
