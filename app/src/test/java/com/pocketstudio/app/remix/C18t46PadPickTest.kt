package com.pocketstudio.app.remix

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

/**
 * C18T-46, from CHERCHE-18: « Quel pad ? » with the phone lying down (docs/DESIGN.md, rule 22), at the normal text size.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w800dp-h360dp-land-xxhdpi")
class C18t46PadPickTest {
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

    private fun pads() = show { PadPickDialog(List(16) { "Son ${it + 1}" }, {}, {}) }

    @Test
    fun lyingDownTheLastPadCanBeChosen() { pads(); assertReached("pad_pick_15", 52) }

    @Test
    fun lyingDownTheFirstPadCanBeChosen() { pads(); assertReached("pad_pick_0", 52) }

    @Test
    @Config(qualifiers = "w400dp-h890dp-port-xxhdpi")
    fun standingUpTheLastPadCanBeChosen() { pads(); assertReached("pad_pick_15", 52) }
}
