package com.pocketstudio.app.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import com.pocketstudio.app.human.SeatOptions
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Lot BARRE-5 (from F27-B), DIALOG-98: in the Mode simple's « Plus » held in one hand, « Remix » stood in the page's upper right, out of
 * the left thumb. Its tile is in the screen's lower half, within either thumb, with « Mes fichiers » offered or not, and
 * one touch opens Remix once.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w411dp-h914dp-port-hdpi")
class Barre5RemixThumbTest {
    @get:Rule
    val compose = createComposeRule()

    @After
    fun tearDown() {
        I18n.lang = Lang.FR
    }

    private fun remixWithinReach(lang: Lang, withFiles: Boolean) {
        I18n.lang = lang
        var remix = 0
        compose.setContent {
            PocketStudioTheme {
                val entries = plusEntries(
                    home = {}, projects = {}, glossary = {}, missions = {}, simple = true, setSimple = {}, bugReport = {},
                    simpleWays = SimplePlusWays({}, { remix++ }, {}, {}, {}), files = if (withFiles) ({}) else null,
                )
                // As in PlusLiveThumbTest: the top bar above, the Guide's bar, the thumb's bar and the tabs below.
                Column(Modifier.fillMaxSize()) {
                    Spacer(Modifier.height(170.dp))
                    Box(Modifier.weight(1f).fillMaxWidth()) {
                        PlusSpace(entries, page = null, open = {}, back = {}, widePage = ToolPage.Aide, leave = {}, tiles = true) {}
                    }
                    Spacer(Modifier.height(230.dp))
                }
            }
        }
        compose.waitForIdle()
        val root = compose.onRoot().getBoundsInRoot()
        val density = compose.density.density
        val w = (root.right.value * density).toInt()
        val h = (root.bottom.value * density).toInt()
        val b = compose.onNodeWithTag("plus_remix").getBoundsInRoot()
        val x = (b.left.value + b.right.value) / 2 * density
        val y = (b.top.value + b.bottom.value) / 2 * density
        val at = "Remix (${lang.code}, files=$withFiles) at ${x.toInt()},${y.toInt()} on ${w}x$h"
        assertTrue("$at: not in the lower half", y > h / 2f)
        for (hand in listOf(SeatOptions.Hand.LEFT, SeatOptions.Hand.RIGHT)) {
            assertTrue("$at: out of the ${hand.word} thumb", SeatOptions.reachable(hand, x, y, w, h, density))
        }
        compose.onNodeWithTag("plus_remix").performClick()
        compose.waitForIdle()
        assertEquals("one touch on « Remix » opens it once", 1, remix)
    }

    @Test fun remixWithinEitherThumbInFrench() = remixWithinReach(Lang.FR, withFiles = false)

    @Test fun remixWithinEitherThumbInFrenchWithFiles() = remixWithinReach(Lang.FR, withFiles = true)

    @Test fun remixWithinEitherThumbInTurkish() = remixWithinReach(Lang.TR, withFiles = false)

    @Test fun remixWithinEitherThumbInTurkishWithFiles() = remixWithinReach(Lang.TR, withFiles = true)
}
