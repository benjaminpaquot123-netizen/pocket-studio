package com.pocketstudio.app.library

import android.app.Application
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipe
import androidx.compose.ui.unit.Density
import androidx.test.core.app.ApplicationProvider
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
 * Lot REP-PAQUET-57, third pass, found by its fresh reading: at 200 %, a family opened by a touch brings its first style on the
 * screen; a finger that moves the page, or opens a style, meanwhile decides where the page is: it never comes back by itself.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h740dp")
class RepPaquet57WizardFingerTest {
    @get:Rule
    val compose = createComposeRule()

    @After
    fun off() { WizardWithGuide.on = false }

    private fun node(tag: String): SemanticsNode? =
        compose.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().firstOrNull()

    private fun frames(n: Int) = repeat(n) { compose.mainClock.advanceTimeByFrame(); compose.waitForIdle() }

    /** The assistant at 200 % with the Guide's phrase, « Techno » just touched: its tiles are there, still sliding. */
    private fun technoJustOpened() {
        WizardWithGuide.on = true
        val vm = SoundLibraryViewModel(ApplicationProvider.getApplicationContext<Application>())
        vm.openWizard()
        compose.setContent {
            val ui by vm.wizard.collectAsState()
            CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, 2f)) {
                PocketStudioTheme { WizardScreen(ui, PacksUi(), null, WizardActions()) }
            }
        }
        compose.onNodeWithTag("wizard_family_Techno").performScrollTo()
        compose.waitForIdle()
        compose.mainClock.autoAdvance = false
        compose.onNodeWithTag("wizard_family_Techno").performClick()
        var n = 0
        while (node("wizard_style_techno") == null && n++ < 60) frames(1)
        assertTrue("« Techno » did not open", node("wizard_style_techno") != null)
    }

    @Test
    fun aFlickRightAfterTheOpeningKeepsThePageWhereItWent() {
        technoJustOpened()
        frames(12)
        compose.onNodeWithTag("wizard").performTouchInput { swipe(Offset(centerX, height * 0.85f), Offset(centerX, height * 0.25f), 200) }
        var highest = Float.MAX_VALUE
        repeat(180) { frames(1); highest = minOf(highest, node("wizard_style_techno")!!.positionInRoot.y) }
        assertTrue("the flick did not move the first style off the screen: $highest", highest < 0f)
        assertEquals("the page came back by itself", highest, node("wizard_style_techno")!!.positionInRoot.y, 1f)
    }

    @Test
    fun aStyleOpenedRightAfterKeepsItsButtonOnTheScreen() {
        technoJustOpened()
        val second = stylesIn("Techno")[1].id
        frames(12)
        compose.onNodeWithTag("wizard_style_$second").performScrollTo().performTouchInput { down(Offset(centerX, 20f)); up() }
        frames(180)
        val choose = node("wizard_style_choose_$second")
        assertTrue("the touch did not open « $second »", choose != null)
        assertEquals("« Choisir ce style » left the screen", choose!!.size.height.toFloat(), choose.boundsInRoot.height, 1f)
    }
}
