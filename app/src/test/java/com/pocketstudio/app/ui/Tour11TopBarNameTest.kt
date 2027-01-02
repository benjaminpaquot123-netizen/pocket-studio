package com.pocketstudio.app.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Tour 11, lot C, mo25 (acid_pro_sons.png: « Mon pre… » in the top bar). Acceptance: « Je lis les noms en entier, ou je
 * peux les lire en touchant le nom (Charley ouvert, Voix · Ma chanson). » The song's name in the bar, wherever it is
 * shown, reads whole: smaller, never « … », on the bars of 316 to 411 dp, at the phone's font 100 %, 130 % and 200 %.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w480dp-h900dp-xxhdpi")
class Tour11TopBarNameTest {
    @get:Rule val compose = createComposeRule()

    private fun cut(l: TextLayoutResult) = l.didOverflowHeight || (0 until l.lineCount).any { l.isLineEllipsized(it) } ||
        (l.lineCount == 1 && l.multiParagraph.intrinsics.maxIntrinsicWidth > l.size.width + 1f)

    private fun readsWhole(name: String, simple: Boolean) {
        var case by mutableStateOf(360 to 1f)
        compose.setContent {
            val d = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(d.density, case.second)) {
                PocketStudioTheme {
                    Box(Modifier.width(case.first.dp)) {
                        TopBar(
                            TopBarUi(name, playing = false, canUndo = true, canRedo = true, saved = true, mode = simple, undo = !simple, redo = !simple),
                            TopBarActions(more = if (simple) ({}) else null),
                        )
                    }
                }
            }
        }
        var seen = 0
        for ((width, fontScale) in listOf(316 to 1f, 360 to 1f, 411 to 1f, 360 to 1.3f, 411 to 1.3f, 360 to 2f, 411 to 2f)) {
            case = width to fontScale
            compose.waitForIdle()
            val nodes = compose.onAllNodesWithText(name, useUnmergedTree = true).fetchSemanticsNodes()
            // A bar too narrow shows the folder alone (Tour 5, moyens2): no name there, nothing to read.
            seen += nodes.size
            nodes.forEach { n ->
                val out = mutableListOf<TextLayoutResult>()
                n.config[SemanticsActions.GetTextLayoutResult].action!!.invoke(out)
                assertTrue(out.isNotEmpty())
                // CI 46743911076 (paquet CSB): a name rolling by (marquee) was laid out wider than the box that shows it:
                // letters past the box's edge, cut on the screen whatever the text's own layout says.
                out.single().let { l -> assertFalse("$width dp at ${fontScale}x (simple=$simple): « $name » is drawn past its box: ${l.size.width} px shown in ${n.boundsInRoot.width} px", l.size.width > n.boundsInRoot.width + 1f) }
                out.single().let { l -> assertFalse("$width dp at ${fontScale}x (simple=$simple): « $name » is cut: lines ${l.lineCount} w ${l.size} intr ${l.multiParagraph.intrinsics.maxIntrinsicWidth} ovh ${l.didOverflowHeight} ell ${(0 until l.lineCount).map { l.isLineEllipsized(it) }}", cut(l)) }
            }
        }
        assertTrue("« $name » was never on the bar: the test checked nothing", seen > 0)
    }

    @Test fun theProBarReadsTheNameWhole() = readsWhole("Mon projet 3", simple = false)

    @Test fun theProBarReadsALongerNameWhole() = readsWhole("Mon premier rythme", simple = false)

    @Test fun theSimpleBarReadsTheNameWhole() = readsWhole("Mon premier rythme", simple = true)

    // CI 46743911076 (paquet CSB, CaptureMatrix top_bar): the capture's name, rolling by at 11 sp, past its box.
    @Test fun theProBarReadsTheCapturesNameWhole() = readsWhole("Da Funk (remix)", simple = false)
}
