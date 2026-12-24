package com.pocketstudio.app.nav

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Lot C18T-47B (C18-morceau-24): the pro chain and Annuler, in the app's own view model. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w411dp-h891dp")
class C18t47bEffectsTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    private val h = AppHarness(compose)

    @After
    fun end() = h.finish()

    private fun undoStepsBackTo(before: com.pocketstudio.model.Project): Int {
        var n = 0
        while (h.vm.project.value.mixer != before.mixer && n < 12) {
            h.vm.undo()
            compose.waitForIdle()
            n++
        }
        assertEquals("Annuler comes back to the start", before.mixer, h.vm.project.value.mixer)
        return n
    }

    /** « Mettre la chaîne pro »: one button, one Annuler. */
    @Test
    fun theProChainIsOneUndoStep() {
        h.start(simple = false)
        val before = h.vm.project.value
        h.vm.masterPro.putChain()
        compose.waitForIdle()
        assertEquals("touches on Annuler for one button", 1, undoStepsBackTo(before))
    }

    /** « Montre-moi » on screen (its picture has a name of its own), then one button: Annuler gives the project back, never the picture. */
    private fun undoneDuringADemo(button: () -> Unit) {
        h.start(simple = false)
        val before = h.vm.project.value
        h.vm.tutoDemo(before.copy(name = "démonstration"))
        compose.waitForIdle()
        button()
        compose.waitForIdle()
        assertEquals("the button works on the project", before.name, h.vm.project.value.name)
        h.vm.undo()
        compose.waitForIdle()
        assertEquals("the demonstration came back", before.name, h.vm.project.value.name)
        assertEquals(before.mixer, h.vm.project.value.mixer)
    }

    @Test
    fun undoingTheProChainNeverBringsADemonstrationBack() = undoneDuringADemo { h.vm.masterPro.putChain() }

    @Test
    fun undoingAFilterSweepNeverBringsADemonstrationBack() = undoneDuringADemo { h.vm.addFilterAutomation(5) }
}
