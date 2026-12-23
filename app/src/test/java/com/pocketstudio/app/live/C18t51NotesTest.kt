package com.pocketstudio.app.live

import android.app.Application
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performSemanticsAction
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.app.ui.liveActionsOf
import com.pocketstudio.model.AcidPattern
import com.pocketstudio.model.AcidStep
import com.pocketstudio.model.LiveState
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

/** C18T-51: the Notes tab comes back as it was left. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class C18t51NotesTest {
    @get:Rule
    val compose = createComposeRule()

    private val app: Application = ApplicationProvider.getApplicationContext()
    private var shown by mutableStateOf(true)

    private fun freshVm(): RhythmViewModel {
        File(app.filesDir, "projects").deleteRecursively()
        return RhythmViewModel(app).also { vm ->
            vm.toggleHit(0, 0)
            vm.session.edit { it.copy(acid = AcidPattern(steps = List(AcidPattern.MAX_STEPS) { s -> AcidStep(gate = s % 4 == 0) })) }
        }
    }

    @Composable
    private fun Page(vm: RhythmViewModel, tab: LivePanelTab, actions: LiveActions) {
        val p by vm.project.collectAsState()
        val fx by vm.liveFx.collectAsState()
        val chops by vm.liveChops.collectAsState()
        if (shown) LiveScreen(LiveScreenUi(p, LiveState.on(0), clock = 5, playing = true, chops = chops, fx = fx), actions, initialTab = tab)
    }

    private fun show(vm: RhythmViewModel, tab: LivePanelTab = LivePanelTab.Effets, actions: LiveActions = liveActionsOf(vm)) =
        compose.setContent { PocketStudioTheme { Page(vm, tab, actions) } }

    private fun choose(tag: String) {
        compose.onNodeWithTag(tag).performSemanticsAction(SemanticsActions.OnClick)
        compose.waitForIdle()
    }

    /** « Clavier » and an octave chosen, a look at the effects, back to Notes: both are still there. */
    @Test
    fun theKeyboardChosenStaysAfterAnotherTab() {
        val vm = freshVm()
        show(vm, LivePanelTab.Notes)
        choose("live_notes_piano")
        compose.onNodeWithTag("live_notes_piano").assertIsSelected()
        compose.onNodeWithContentDescription("Octave plus aiguë").performSemanticsAction(SemanticsActions.OnClick)
        compose.onNodeWithText("Do5").assertExists()
        choose("live_tab_Effets")
        choose("live_tab_Notes")
        compose.onNodeWithTag("live_notes_piano").assertIsSelected()
        compose.onNodeWithText("Do5").assertExists()
    }
}
