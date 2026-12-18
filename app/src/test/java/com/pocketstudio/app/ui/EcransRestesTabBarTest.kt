package com.pocketstudio.app.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.dp
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.LayoutDirection
import com.github.takahirom.roborazzi.captureRoboImage
import org.robolectric.annotation.GraphicsMode

/**
 * Lot ECRANS-RESTES, E1 (captures S2): at a 200 % text size on a small phone every tab is under 52 dp and takes the
 * compact entry. The bar keeps a bar's height (it no longer stretches up over the screen) and every tab's name reads
 * whole: nothing ellipsized, nothing cut, no word split over two lines.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp-xxhdpi", fontScale = 2f)
class EcransRestesTabBarTest {
    @get:Rule
    val compose = createComposeRule()

    private val labels = listOf("Mon morceau", "Rythme", "Clavier", "Sons", "Mix", "Partager", "Plus")

    @Test
    fun compactTabsKeepABarAndWholeNames() = check(LayoutDirection.Ltr, "tab_bar_200")

    /** The same bar read right to left (Arabic). */
    @Test
    fun rightToLeftTabsKeepABarAndWholeNames() = check(LayoutDirection.Rtl, "tab_bar_200_rtl")

    private fun check(dir: LayoutDirection, shot: String) {
        compose.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides dir) {
                PocketStudioTheme {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.BottomCenter) {
                        SpaceBar(labels.mapIndexed { i, l -> NavEntry("t$i", l, l, Icons.Filled.Star, i == 0) {} })
                    }
                }
            }
        }
        compose.waitForIdle()
        compose.onRoot().captureRoboImage("screenshots/ecrans-restes/$shot.png")
        val problems = ArrayList<String>()
        val bar = compose.onNodeWithTag("space_bar").getBoundsInRoot()
        val h = bar.bottom - bar.top
        if (h > 160.dp) problems += "the bar is $h high (stretched over the screen)"
        for (i in labels.indices) {
            val nodes = compose.onAllNodes(hasAnyAncestor(hasTestTag("tab_t$i")), useUnmergedTree = true)
                .fetchSemanticsNodes(atLeastOneRootRequired = false)
            var read = false
            for (n in nodes) {
                val results = ArrayList<TextLayoutResult>()
                n.config.getOrNull(SemanticsActions.GetTextLayoutResult)?.action?.invoke(results)
                val t = results.firstOrNull() ?: continue
                read = true
                val text = n.config.getOrNull(SemanticsProperties.Text)?.joinToString { it.text }.orEmpty()
                if (t.hasVisualOverflow || t.isLineEllipsized(t.lineCount - 1)) problems += "« $text » cut"
                for (l in 0 until t.lineCount - 1) {
                    val end = t.getLineEnd(l)
                    if (end in 1 until text.length && text[end - 1] != ' ' && text[end] != ' ') problems += "« $text » split inside a word"
                }
            }
            if (!read) problems += "tab ${labels[i]} shows no name"
        }
        assertTrue(problems.joinToString("\n"), problems.isEmpty())
    }
}
