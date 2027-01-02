package com.pocketstudio.app.library

import android.app.Application
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.model.StarterWizard
import com.pocketstudio.ui.PocketStudioTheme
import com.pocketstudio.ui.LocalFoldStore
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.JUnitCore
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * REV-68 (L35): folding a line's card (its title) hid « Utiliser cette ligne » with the rest: the line could
 * no longer be switched on or off without opening it again. The switch now sits on the title's row.
 * REV-69 (L35): a style family folded by hand stays folded only while the step is shown: coming back to the
 * style step, the chosen style's family is open again.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w392dp-h2400dp")
class L35WizardFoldsTest {
    @get:Rule
    val compose = createComposeRule()
    private val app: Application = ApplicationProvider.getApplicationContext()
    private val techno = StarterWizard.style("techno")!!

    private fun show(vm: SoundLibraryViewModel) = compose.setContent {
        val ui by vm.wizard.collectAsState()
        PocketStudioTheme { WizardScreen(ui, PacksUi(), null, WizardActions()) }
    }

    @Test
    fun aFoldedLineCardStillShowsItsSwitch() {
        val vm = SoundLibraryViewModel(app)
        vm.openWizard()
        vm.chooseStyle(techno.id)
        vm.stopPreview()
        val kick = techno.lines.first()
        while (vm.wizard.value.current != StarterWizard.Step.Drum(kick)) vm.next()
        show(vm)
        val card = hasTestTag("wizard_line_${kick.role.id}")
        // Folded by its title, as a touch on it does.
        compose.onNode(hasText(tr(kick.role.title), ignoreCase = true).and(hasAnyAncestor(card)), useUnmergedTree = true).performClick()
        compose.waitForIdle()
        val switch = compose.onNode(hasTestTag("wizard_enabled").and(hasAnyAncestor(card))).getUnclippedBoundsInRoot()
        val explanation = compose.onNode(hasText(tr(kick.role.explanation)).and(hasAnyAncestor(card)), useUnmergedTree = true).getUnclippedBoundsInRoot()
        // A folded card shows its title row only: the switch is on it, above everything it folds away.
        assertTrue("switch bottom ${switch.bottom} above the explanation ${explanation.top}", switch.bottom <= explanation.top)
    }

    @Test
    fun theChosenStylesFamilyIsOpenAgainWhenComingBack() {
        val vm = SoundLibraryViewModel(app)
        vm.openWizard()
        vm.chooseStyle(techno.id)
        vm.stopPreview()
        while (vm.wizard.value.current != StarterWizard.Step.Style) vm.back()
        show(vm)
        val family = "wizard_family_${techno.family}"
        compose.onNodeWithTag(family).performScrollTo().performClick()  // folded by hand
        compose.waitForIdle()
        vm.next()
        compose.waitForIdle()
        vm.back()
        compose.waitForIdle()
        compose.onNodeWithTag(family).performScrollTo()
        compose.onNode(hasTestTag("wizard_style_${techno.id}")).performScrollTo().assertIsDisplayed()
    }
}

/**
 * PLIS-NEUFS: a card one class leaves folded is open again for the class after it, its header not measured yet, as in a
 * just-started process (the fold store and the header heights are the process's: the classes of one fork share them).
 * [L35WizardFoldsTest] folds the kick's card, then [FoldsAsJustStartedTest] looks, both played here in that order.
 */
class FoldsStartAfreshBetweenClassesTest {
    @Test
    fun aCardLeftFoldedIsOpenForTheNextClass() {
        val result = JUnitCore().run(L35WizardFoldsTest::class.java, FoldsAsJustStartedTest::class.java)
        assertEquals("a class did not run whole", 3 to 0, result.runCount to result.ignoreCount)
        assertTrue(result.failures.joinToString(" | ") { "${it.testHeader}: ${it.message}" }, result.wasSuccessful())
    }
}

/** What a class finds of the folds when it starts: nothing of the classes before it (green alone, wherever it runs). */
@RunWith(RobolectricTestRunner::class)
class FoldsAsJustStartedTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun noCardIsFoldedAndNoHeaderIsMeasured() {
        val kick = StarterWizard.style("techno")!!.lines.first().role.title
        var folded: Boolean? = null
        compose.setContent { folded = LocalFoldStore.current.isFolded(kick) }
        compose.waitForIdle()
        val heights = Class.forName("com.pocketstudio.ui.ComponentsKt").getDeclaredField("headerBottoms").apply { isAccessible = true }.get(null) as Map<*, *>
        assertEquals("« $kick » folded, header heights kept", false to emptySet<Any?>(), folded to heights.keys.toSet())
    }
}
