package com.pocketstudio.app.record

import androidx.compose.runtime.Composable
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Lot C18T-10, C18-remix-166: « Que veux-tu enregistrer ? » with the phone lying down (docs/DESIGN.md, rule 22). */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w800dp-h360dp-land-xxhdpi")
class C18t10CoucheTest {
    @get:Rule
    val compose = createComposeRule()

    private val screen: Rect
        get() = ApplicationProvider.getApplicationContext<android.content.Context>().resources.displayMetrics.let {
            Rect(0f, 0f, it.widthPixels.toFloat(), it.heightPixels.toFloat())
        }

    private fun node(tag: String): SemanticsNode = compose.onNodeWithTag(tag, useUnmergedTree = true).fetchSemanticsNode()

    private fun scrolls(tag: String): Boolean {
        var n: SemanticsNode? = node(tag)
        while (n != null) {
            if (n.config.contains(SemanticsActions.ScrollBy)) return true
            n = n.parent
        }
        return false
    }

    /** [tag] can be seen whole, at least [least] dp high, scrolling to it when something scrolls. */
    private fun assertReached(tag: String, least: Int) {
        if (scrolls(tag)) compose.onNodeWithTag(tag, useUnmergedTree = true).performScrollTo()
        compose.waitForIdle()
        val n = node(tag)
        val seen = n.boundsInWindow.intersect(screen)
        val dp = seen.height / n.layoutInfo.density.density
        assertTrue("« $tag » : $dp dp seen of the $least dp it needs, scrolls: ${scrolls(tag)}", dp >= least - 1)
    }

    private fun show(content: @Composable () -> Unit) {
        compose.setContent { PocketStudioTheme { content() } }
        compose.waitForIdle()
    }

    private fun record(acid: Boolean) =
        show { RecordChoiceDialog(keys = {}, pads = {}, mic = {}, dismiss = {}, acid = if (acid) ({}) else null) }

    @Test
    fun lyingDownTheChoiceOfThe303IsWhole() { record(acid = true); assertReached("record_choice_acid", 52) }

    /** Whole, and on nobody else's place. */
    private fun assertCountInAlone() {
        assertReached("record_count_in", 48)
        val mine = node("record_count_in").boundsInWindow
        for (other in listOf("record_choice_mic", "record_choice_keys", "record_choice_pads", "record_choice_acid", "record_choice_cancel")) {
            val o = node(other).boundsInWindow
            assertTrue("« record_count_in » $mine lies on « $other » $o", mine.intersect(o).let { it.width <= 1f || it.height <= 1f })
        }
    }

    @Test
    fun lyingDownTheCountInBelowThe303HasItsOwnPlace() { record(acid = true); assertCountInAlone() }

    @Test
    @Config(qualifiers = "w400dp-h890dp-port-xxhdpi")
    fun standingUpTheCountInBelowThe303HasItsOwnPlace() { record(acid = true); assertCountInAlone() }

    @Test
    fun lyingDownTheMicrophoneIsWhole() { record(acid = true); assertReached("record_choice_mic", 52) }

    @Test
    @Config(qualifiers = "w400dp-h890dp-port-xxhdpi")
    fun standingUpTheRecordQuestionIsWhole() {
        record(acid = true)
        assertReached("record_choice_acid", 52)
        assertReached("record_count_in", 48)
    }
}
