package com.pocketstudio.app.rhythm

import android.app.Application
import android.os.Looper
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.mixer.QuickFxActions
import com.pocketstudio.app.mixer.QuickFxPanel
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.model.Channel
import com.pocketstudio.model.Macros
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectStore
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.io.File
import java.time.Duration

/** Lot C18T-60 (390, 391): a ready-made ambience over sends set by hand, and the one already lit touched again. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w392dp-h852dp-port-hdpi")
class C18t60AmbianceTest {
    @get:Rule
    val compose = createComposeRule()
    private val app: Application get() = ApplicationProvider.getApplicationContext()
    private val applied = mutableListOf<Pair<Int, String>>()

    private fun touchUnderwater(mine: Channel): Boolean {
        val actions = QuickFxActions(applyFx = { ch, id -> applied += ch to id })
        compose.setContent { PocketStudioTheme { Column(Modifier.verticalScroll(rememberScrollState())) { QuickFxPanel(1, mine, actions) } } }
        compose.waitForIdle()
        compose.onNodeWithTag("fx_preset_underwater").performClick()
        compose.waitForIdle()
        return compose.onAllNodesWithTag("fx_overwrite").fetchSemanticsNodes().isNotEmpty()
    }

    @Test
    fun anAmbienceOverSendsSetByHandAsksFirst() {
        val asked = touchUnderwater(Channel(sends = listOf(0.4f, 0f)))
        assertTrue("the reverb send set by hand is replaced without a question: $applied", asked && applied.isEmpty())
    }

    @Test
    fun control_anAmbienceOverQuickControlsSetByHandAsksFirst() {
        val mine = Channel(macros = Macros.DEFAULTS.toMutableList().also { it[1] = 0.7f })
        assertTrue(touchUnderwater(mine) && applied.isEmpty())
    }

    private fun open(): RhythmViewModel {
        val id = "c18a-${System.nanoTime()}"
        ProjectStore(File(app.filesDir, "projects")).save(id, Project().copy(name = id))
        CurrentProject.set(app, id)
        val vm = RhythmViewModel(app)
        val until = System.currentTimeMillis() + 20_000
        while (vm.project.value.name != id) {
            assertTrue("the project never opened", System.currentTimeMillis() < until)
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(20)); Thread.sleep(5)
        }
        return vm
    }

    /** The lit ambience, touched again (the panel sends the same call). */
    @Test
    fun theAmbienceAlreadyLitTouchedAgainKeepsItsParts() {
        val vm = open()
        vm.duplicateScene()
        vm.applyFx(2, "cathedral")
        vm.setInsertScenes(2, 0, setOf(1))
        val mine = vm.project.value.mixer.channels[2]
        assertEquals("kept to the second part", setOf(1), mine.inserts[0].scenes)
        var touched = false
        val actions = QuickFxActions(applyFx = { ch, id -> touched = true; vm.applyFx(ch, id) })
        compose.setContent { PocketStudioTheme { Column(Modifier.verticalScroll(rememberScrollState())) { QuickFxPanel(2, mine, actions) } } }
        compose.waitForIdle()
        compose.onNodeWithTag("fx_preset_cathedral").performClick()
        compose.waitForIdle()
        val asked = compose.onAllNodesWithTag("fx_overwrite").fetchSemanticsNodes().isNotEmpty()
        assertEquals("the lit ambience touched again (applied: $touched, asked: $asked) plays everywhere",
            setOf(1), vm.project.value.mixer.channels[2].inserts[0].scenes)
    }

    /** Over sends alone, the question names the reverb and the echo; « Annuler » keeps them, « Remplacer » puts the ambience. */
    @Test
    fun theQuestionOverSendsNamesThemAndBothAnswersHold() {
        assertTrue(touchUnderwater(Channel(sends = listOf(0f, 0.3f))))
        compose.onNodeWithText("la réverbe et l'écho", substring = true).assertExists()
        compose.onNodeWithTag("fx_overwrite_cancel").performClick()
        compose.waitForIdle()
        assertTrue("$applied", applied.isEmpty())
        compose.onNodeWithTag("fx_preset_underwater").performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("fx_overwrite_ok").performClick()
        compose.waitForIdle()
        assertEquals(listOf(1 to "underwater"), applied)
    }

    /** Control: nothing set on the strip, nothing asked. */
    @Test
    fun control_anAmbienceOverABareStripIsPutAtOnce() {
        assertFalse(touchUnderwater(Channel()))
        assertEquals(listOf(1 to "underwater"), applied)
    }
}
