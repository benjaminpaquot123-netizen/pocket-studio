package com.pocketstudio.app.library

import android.app.Application
import androidx.activity.ComponentActivity
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.Dp
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.model.PackEntry
import com.pocketstudio.model.PackIndex
import com.pocketstudio.model.StarterWizard
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.math.hypot

/**
 * Lot F11 (assistant couloir).
 * DIALOG-123: on a 360 × 780 phone held in one (right) hand, the style families sat at the top of
 * the first step, out of the thumb's reach, and the step did not scroll: « Techno » could not be opened.
 * DIALOG-114: « Retour » (the phone's back) on a line step went back to the line's sound folder, not to
 * the step before.
 * DIALOG-120: the style's sounds downloading showed « 0 % » for ever, with no way to stop it.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp-port-hdpi")
class F11WizardTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()
    private val app: Application = ApplicationProvider.getApplicationContext()
    private val techno = StarterWizard.style("techno")!!

    /** The bench's one-hand reach (SeatOptions.reachable, THUMB_REACH_DP), from the right bottom corner. */
    private val thumbReach = 500f

    @Test
    fun technoFamilyIsInTheRightThumbsReachOnTheFirstStep() {
        val vm = SoundLibraryViewModel(app)
        vm.openWizard()
        compose.setContent {
            val ui by vm.wizard.collectAsState()
            PocketStudioTheme { WizardScreen(ui, PacksUi(), null, WizardActions()) }
        }
        compose.waitForIdle()
        val root = compose.onRoot().getUnclippedBoundsInRoot()
        val header = compose.onNodeWithTag("wizard_family_Techno").getUnclippedBoundsInRoot()
        val x = (header.left + header.right).value / 2
        val y = (header.top + header.bottom).value / 2
        val distance = hypot(root.right.value - x, root.bottom.value - y)
        assertTrue("Techno at ($x, $y) is $distance dp from the thumb (reach $thumbReach)", distance <= thumbReach)
        assertTrue("Techno on screen", header.bottom <= root.bottom && header.top >= Dp(0f))
    }

    @Test
    fun backOnALineStepGoesToTheStepBefore() {
        val vm = SoundLibraryViewModel(app)
        vm.openWizard()
        vm.chooseStyle(techno.id)
        vm.stopPreview()
        val kick = techno.lines.first()
        while (vm.wizard.value.current != StarterWizard.Step.Drum(kick)) vm.next()
        val before = vm.wizard.value.step
        var folderClosed = false
        compose.setContent {
            val ui by vm.wizard.collectAsState()
            // Stands for the line's sound folder opened (SoundShelfBrowser's own back handler, composed inside the step).
            androidx.activity.compose.BackHandler(enabled = true) { folderClosed = true }
            PocketStudioTheme { WizardScreen(ui, PacksUi(), null, WizardActions(back = vm::back)) }
        }
        compose.waitForIdle()
        compose.runOnUiThread { compose.activity.onBackPressedDispatcher.onBackPressed() }
        compose.waitForIdle()
        assertEquals("one step back (folder handler took it: $folderClosed)", before - 1, vm.wizard.value.step)
        assertTrue("the folder handler did not take it", !folderClosed)
    }

    @Test
    fun theStylesSoundsDownloadingCanBeCancelled() {
        val vm = SoundLibraryViewModel(app)
        vm.openWizard()
        vm.chooseStyle(techno.id)
        vm.stopPreview()
        val kick = techno.lines.first()
        while (vm.wizard.value.current != StarterWizard.Step.Drum(kick)) vm.next()
        val ids = techno.packs
        assertTrue("techno has packs of its own", ids.isNotEmpty())
        val packs = PacksUi(
            IndexState.Ready(PackIndex(ids.map { PackEntry(it, "Pack $it", "$it.zip", "a".repeat(64), 1_500_000, 12) })),
            downloading = ids.associateWith { 0f },
        )
        val cancelled = mutableListOf<String>()
        compose.setContent {
            val ui by vm.wizard.collectAsState()
            PocketStudioTheme { WizardScreen(ui, packs, null, WizardActions(cancelDownload = { cancelled += it })) }
        }
        compose.waitForIdle()
        compose.onNodeWithTag("wizard_style_packs_progress").assertExists()
        compose.onNodeWithTag("wizard_style_packs_cancel").performScrollTo().performClick()
        assertEquals(ids.toSet(), cancelled.toSet())
    }
}
