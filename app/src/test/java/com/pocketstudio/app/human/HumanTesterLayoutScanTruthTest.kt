package com.pocketstudio.app.human

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.createFontFamilyResolver
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.audit.LayoutScan
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.GraphicsMode

/**
 * Lot L04 (REV-237, REV-238): the bench's « cut text » probe says what a person sees. It judges a text at the
 * size it really has on the screen (its last kept layout can be an intrinsic measure's), refuses to judge where
 * Robolectric draws no real text (outside NATIVE nothing ends in « … »), says a text both ellipsized and cut, and
 * judges the across axis in a row that scrolls sideways (only what the row's own window hides is excused).
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class HumanTesterLayoutScanTruthTest {
    @get:Rule val compose = createComposeRule()

    private val app get() = ApplicationProvider.getApplicationContext<android.content.Context>()
    private val density get() = app.resources.displayMetrics.density
    private fun cuts() = LayoutScan.scan(compose, density, setOf(LayoutScan.Kind.CUT))

    private fun measured(text: String, width: Int) = TextMeasurer(createFontFamilyResolver(app), Density(density), LayoutDirection.Ltr).measure(
        text, TextStyle(fontSize = 14.sp), TextOverflow.Ellipsis, softWrap = true, maxLines = 1, constraints = Constraints(maxWidth = width),
    )

    /** REV-238: a layout kept from an intrinsic measure (6 px) is not what the screen shows: measured again at the node's size. */
    @Test fun aKeptLayoutIsJudgedAtTheNodesRealSize() {
        compose.setContent { }
        val narrow = measured("Avancé", 6)
        assertTrue("setup: « Avancé » at 6 px is ellipsized", (0 until narrow.lineCount).any { narrow.isLineEllipsized(it) })
        val real = LayoutScan.atRealSize(narrow, 400, 60)
        assertFalse("« Avancé » in a 400 px box read as ellipsized (its 6 px intrinsic layout was judged)", (0 until real.lineCount).any { real.isLineEllipsized(it) })
        val wide = measured("Un texte bien trop long pour sa case", Constraints.Infinity)
        val cut = LayoutScan.atRealSize(wide, 60, 60)
        assertTrue("a long text in a 60 px box not read as ellipsized (its unbounded layout was judged)", (0 until cut.lineCount).any { cut.isLineEllipsized(it) })
    }

    /** REV-238: outside NATIVE Robolectric draws no real letters: the cut probe refuses instead of saying « nothing cut ». */
    @Test @GraphicsMode(GraphicsMode.Mode.LEGACY)
    fun theCutProbeRefusesOutsideNative() {
        compose.setContent { Text("Bonjour") }
        val refused = runCatching { cuts() }.exceptionOrNull()
        assertTrue("the cut probe judged a LEGACY screen (no exception)", refused is IllegalStateException && "NATIVE" in refused.message.orEmpty())
    }

    /** REV-237: a text ellipsized and also drawn past its clipping parent says both. */
    @Test fun aTextBothEllipsizedAndCutSaysBoth() {
        compose.setContent {
            Box(Modifier.height(8.dp).clipToBounds()) {
                Text("Un texte bien trop long pour sa case", fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.width(60.dp).wrapContentHeight(Alignment.Top, unbounded = true))
            }
        }
        val f = cuts().singleOrNull { it.what.startsWith("Un texte") }
        assertTrue("not found: ${cuts()}", f != null)
        assertTrue("« … » not said: $f", "ellipsized" in f!!.detail)
        assertTrue("cut at its bottom not said: $f", "drawn past its parent's edge (down" in f.detail)
    }

    /** REV-237: in a row that scrolls sideways, a text cut across by its own box (not by the row's window) is found. */
    @Test fun aTextCutAcrossInsideARowThatScrollsIsFound() {
        compose.setContent {
            Row(Modifier.width(300.dp).horizontalScroll(rememberScrollState())) {
                Box(Modifier.width(40.dp).clipToBounds()) {
                    Text("Supercalifragilistique", fontSize = 14.sp, softWrap = false, maxLines = 1,
                        modifier = Modifier.wrapContentWidth(Alignment.Start, unbounded = true))
                }
                Box(Modifier.width(600.dp))
            }
        }
        val f = cuts()
        assertTrue("cut across in a sideways row not found: $f", f.any { it.what == "Supercalifragilistique" && "across" in it.detail })
    }

    /** REV-237: in a row that scrolls sideways, a line wider than its own box (clipped, no « … ») is found. */
    @Test fun aLineWiderThanItsBoxInARowThatScrollsIsFound() {
        compose.setContent {
            Row(Modifier.width(300.dp).horizontalScroll(rememberScrollState())) {
                Text("Supercalifragilistique", fontSize = 14.sp, softWrap = false, maxLines = 1, overflow = TextOverflow.Clip, modifier = Modifier.width(30.dp))
                Box(Modifier.width(600.dp))
            }
        }
        val f = cuts()
        assertTrue("a line wider than its box in a sideways row not found: $f", f.any { it.what == "Supercalifragilistique" })
    }
}
