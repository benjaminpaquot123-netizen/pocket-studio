package com.pocketstudio.app.tuto

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.model.Harmony
import com.pocketstudio.model.Scale
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.model.i18n.tr
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** S-tuto5-3: « J'ouvre la feuille Tonalité du tuto : je vois tout de suite le bouton pour valider. » */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h640dp-xhdpi")
internal class P65KeySheetTest : P65Screen() {
    private val wanted = Harmony(root = 5, scale = Scale.Minor, lock = true)
    private var harmony by mutableStateOf(Harmony(0, Scale.Major, lock = true))
    private var closed = 0

    private fun open(l: Lang, f: Float) {
        harmony = Harmony(0, Scale.Major, lock = true)
        show(l, f) { TutoKeySheet(harmony, wanted, { harmony = it }, { closed++ }) }
        compose.mainClock.advanceTimeBy(1_500)
        compose.waitForIdle()
    }

    private fun button() = compose.onAllNodes(hasText(tr("Revenir au tuto"))).fetchSemanticsNodes()

    /** What is wrong with the way back as it shows (null: whole, on the screen). */
    private fun fault(): String? {
        val b = button().singleOrNull() ?: return "${button().size} buttons"
        val r = b.boundsInWindow
        return if (r.height < b.size.height - 1f || b.size.height == 0) "shows $r of ${b.size}" else null
    }

    /** A sheet is a window of its own: it reads the phone's text size ([Config]), never the one [show] gives. */
    private fun everywhere(f: Float) {
        val wrong = ArrayList<String>()
        for (l in listOf(Lang.FR, Lang.DE, Lang.KO, Lang.AR)) {
            open(l, f)
            assertEquals("the sheet's text size", f, layouts().first().layoutInput.density.fontScale, 0.01f)
            fault()?.let { wrong += "$l at $f: $it" }
        }
        assertTrue(wrong.joinToString("\n"), wrong.isEmpty())
    }

    @Test
    fun theWayBackIsInSightAtOpening() = everywhere(1f)

    @Test
    @Config(fontScale = 1.3f)
    fun theWayBackIsInSightAt130() = everywhere(1.3f)

    @Test
    @Config(fontScale = 2f)
    fun theWayBackIsInSightAt200() = everywhere(2f)

    @Test
    @Config(qualifiers = "w640dp-h360dp-land-xhdpi")
    fun theWayBackIsInSightOnItsSide() = everywhere(1f)

    @Test
    @Config(qualifiers = "w640dp-h360dp-land-xhdpi", fontScale = 2f)
    fun theWayBackIsInSightOnItsSideAt200() = everywhere(2f)

    /** Off until the key asked for is there, then one touch goes back; the chips did not move. */
    @Test
    @Config(fontScale = 1.3f)
    fun theWayBackWorksOnceTheKeyIsRight() {
        open(Lang.FR, 1.3f)
        assertTrue("off at opening", button().single().config.getOrNull(SemanticsProperties.Disabled) != null)
        compose.onNode(hasTestTag("tuto_scale_Minor")).performScrollTo().performClick()
        compose.onNode(hasTestTag("tuto_root_5")).performScrollTo().performClick()
        compose.mainClock.advanceTimeBy(1_500)
        compose.waitForIdle()
        assertEquals(wanted, harmony)
        assertEquals("one way back", null, fault())
        assertTrue("« Réussi ! » is read", nodes("tuto_key_done").any { it.boundsInWindow.height > 0f })
        compose.onNode(hasTestTag("tuto_key_continue")).performClick()
        assertEquals(1, closed)
    }
}
