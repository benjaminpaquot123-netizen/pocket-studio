package com.pocketstudio.app.tuto

import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.model.StarterWizard
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.model.tuto.TutoCourse
import com.pocketstudio.model.tuto.TutoLevel
import com.pocketstudio.model.tuto.TutoProgress
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** S-tuto5-4: « Petit écran à 130 % avec des cours en route : je vois un style en arrivant, et toucher une famille m'y amène. » */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h640dp-xhdpi")
internal class P65ChooserTest : P65Screen() {
    private val under = (1..3).map { TutoResume.UnderWay("p$it", "Morceau $it", TutoProgress(style = "techno")) }
    private val styles = StarterWizard.STYLES.filter { it.id in TutoCourse.STYLES }

    private fun open(l: Lang, f: Float, level: TutoLevel?) = show(l, f) { TutoChooser(start = { _, _ -> }, close = {}, fixedLevel = level, others = under) }

    /** The styles whose whole row is in sight. */
    private fun whole(): List<String> = styles.map { it.id }.filter { id -> nodes("tuto_style_$id").any { it.boundsInWindow.height >= it.size.height - 1f } }

    @Test
    fun aStyleIsInSightOnArrival() {
        val wrong = ArrayList<String>()
        for (l in listOf(Lang.FR, Lang.DE, Lang.AR)) for (f in listOf(1f, 1.3f)) for (level in listOf(TutoLevel.Facile, null)) {
            open(l, f, level)
            if (whole().firstOrNull() != styles.first().id) wrong += "$l at $f, level $level: in sight ${whole()}"
        }
        assertTrue(wrong.joinToString("\n"), wrong.isEmpty())
    }

    @Test
    fun aFamilyTouchedShowsItsFirstStyle() {
        val wrong = ArrayList<String>()
        for (f in listOf(1f, 1.3f)) for (level in listOf(TutoLevel.Facile, null)) {
            open(Lang.FR, f, level)
            val families = (StarterWizard.FAMILIES.filter { nodes("tuto_family_$it").isNotEmpty() }).flatMap { listOf(it, "all") }
            assertTrue("$families", families.size > 6)
            for (family in families) {
                compose.onNode(hasTestTag("tuto_family_$family")).performScrollTo().performClick()
                compose.waitForIdle()
                val first = styles.first { family == "all" || it.family == family }.id
                if (first !in whole()) wrong += "$family at $f, level $level: « $first » not whole, in sight ${whole()}"
            }
        }
        assertTrue(wrong.joinToString("\n"), wrong.isEmpty())
    }

    /** What the finger scrolled stays where it put it. */
    @Test
    fun thePageStaysWhereTheUserPutsIt() {
        open(Lang.FR, 1.3f, TutoLevel.Facile)
        compose.onNode(hasTestTag("tuto_under_way")).performScrollTo()
        compose.waitForIdle()
        val at = nodes("tuto_under_way").single().boundsInWindow
        compose.mainClock.advanceTimeBy(1_000)
        compose.waitForIdle()
        assertEquals(at, nodes("tuto_under_way").single().boundsInWindow)
        assertTrue("the courses under way can no longer be read: $at", at.height > 0f)
    }
}
