package com.pocketstudio.app.acid

import android.app.Application
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.TestScreens
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.model.AcidPattern
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

/** V1-051, V1-154: « Copier → 2 » of the 303 says what it did, warns of what it replaced, and shows the bar copied. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w411dp-h891dp")
class C18t54CopyBarTest {
    @get:Rule val compose = createComposeRule()
    private val app: Application = ApplicationProvider.getApplicationContext()
    private val screens = TestScreens()

    @After
    fun close() = screens.closeAll()

    /** Two bars: the first with a note on its step 0, the second [filled] or empty. */
    private fun twoBars(filled: Boolean): RhythmViewModel {
        File(app.filesDir, "projects").deleteRecursively()
        val vm = screens.open { RhythmViewModel(app) }
        vm.session.edit { p ->
            val spb = p.stepsPerBar
            p.copy(acid = p.acid.copy(length = 2 * spb, steps = p.acid.steps.mapIndexed { i, s ->
                s.copy(gate = i == 0 || (filled && i == spb + 3), note = if (i == spb + 3) 7 else 0)
            }))
        }
        return vm
    }

    @Test
    fun copyingOverAFilledBarWarnsAndIsUndone() {
        val vm = twoBars(filled = true)
        val before = vm.project.value.acid
        vm.copyAcidPage(0, 1)
        assertFalse("the bar was replaced", before == vm.project.value.acid)
        val said = vm.done.value
        assertNotNull("nothing says the filled bar was replaced", said)
        assertTrue("it does not say it replaced something: $said", said!!.contains("remplacé"))
        vm.undo()
        assertEquals("« Annuler » gives it back", before, vm.project.value.acid)
    }

    @Test
    fun copyingOnAnEmptyBarSaysItIsCopied() {
        val vm = twoBars(filled = false)
        vm.copyAcidPage(0, 1)
        val said = vm.done.value
        assertNotNull("nothing says the bar is copied", said)
        assertFalse("nothing was replaced: $said", said!!.contains("remplacé"))
    }

    /** « déjà pareilles » does not stay beside the copy written next. */
    @Test
    fun aRealCopyTakesTheOldWordAway() {
        val vm = twoBars(filled = false)
        vm.copyAcidPage(0, 0)
        assertNotNull("control: nothing changed is said", vm.notice.value)
        vm.copyAcidPage(0, 1)
        assertEquals(null, vm.notice.value)
    }

    /** Another message, not read yet, stays. */
    @Test
    fun aCopyLeavesTheOtherMessages() {
        val vm = twoBars(filled = false)
        vm._notice.value = "La prise s'est arrêtée"
        vm.copyAcidPage(0, 1)
        assertEquals("La prise s'est arrêtée", vm.notice.value)
    }

    @Test
    fun copyingShowsTheBarCopiedTo() {
        compose.setContent {
            PocketStudioTheme { AcidScreen(AcidPattern(length = 32), playing = false, currentStep = -1, selected = 0, actions = AcidActions()) }
        }
        compose.onNodeWithTag("acid_copy_page").performScrollTo().performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("acid_page_1").assertIsSelected()
    }
}
