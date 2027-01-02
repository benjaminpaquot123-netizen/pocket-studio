package com.pocketstudio.app.generate

import android.app.Application
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.ui.PocketStudioTheme
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Lot P-41: a question stays through a turn of the phone (S-10-4); « Annuler » is seen to be heard (S-10-2). */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class P41GenerateTest {
    @get:Rule val compose = createComposeRule()
    private val app: Application = ApplicationProvider.getApplicationContext()

    private fun ui(state: GenerateState = GenerateState.Idle, result: String? = "Son", installed: Boolean = true) = GenerateUi(
        installed = installed, download = ModelDownload.Idle, state = state, prompt = "warm pad", seconds = 8f, result = result, resultSeconds = 8.0,
    )

    private fun turned(open: String, dialog: String) {
        val turn = StateRestorationTester(compose)
        turn.setContent { PocketStudioTheme { GenerateScreen(ui(), GenerateActions()) } }
        compose.onNodeWithTag(open).performScrollTo().performClick()
        compose.onNodeWithTag(dialog).assertExists()
        turn.emulateSavedInstanceStateRestore()
        compose.onNodeWithTag(dialog).assertExists()
    }

    @Test
    fun theQuestionBeforeThrowingASoundStaysAsITurnThePhone() = turned("generate_discard", "generate_discard_dialog")

    @Test
    fun theQuestionBeforeRemovingTheModelStaysAsITurnThePhone() = turned("generate_remove", "generate_remove_dialog")

    /** The two cards change place with the width (one column, two panes): the question stays there too. */
    @Test
    fun theQuestionStaysWhenTheTurnMakesTwoPanes() {
        var wide by mutableStateOf(false)
        compose.setContent {
            PocketStudioTheme {
                Box(if (wide) Modifier.requiredSize(1000.dp, 700.dp) else Modifier.requiredSize(400.dp, 800.dp)) { GenerateScreen(ui(), GenerateActions()) }
            }
        }
        compose.onNodeWithTag("generate_discard").performScrollTo().performClick()
        wide = true
        compose.waitForIdle()
        compose.onNodeWithTag("generate_discard_dialog").assertExists()
    }

    /** Control: a question about a sound that is gone goes with it, and does not come back with the next one. */
    @Test
    fun control_aQuestionGoesWithItsSound() {
        var shown by mutableStateOf(ui())
        compose.setContent { PocketStudioTheme { GenerateScreen(shown, GenerateActions()) } }
        compose.onNodeWithTag("generate_discard").performScrollTo().performClick()
        shown = ui(result = null)
        compose.waitForIdle()
        compose.onNodeWithTag("generate_discard_dialog").assertDoesNotExist()
        shown = ui(result = "Autre")
        compose.waitForIdle()
        compose.onNodeWithTag("generate_discard_dialog").assertDoesNotExist()
    }

    @Suppress("UNCHECKED_CAST")
    private fun cancelled(from: GenerateState): GenerateState {
        val vm = GenerateViewModel(app)
        (GenerateViewModel::class.java.getDeclaredField("_state").apply { isAccessible = true }.get(vm) as MutableStateFlow<GenerateState>).value = from
        vm.cancel()
        return vm.state.value
    }

    @Test
    fun annulerIsSeenToBeHeardDuringTheCheck() {
        val after = cancelled(GenerateState.Checking)
        assertNotEquals("the screen still says the check goes on", GenerateState.Checking, after)
        compose.setContent { PocketStudioTheme { GenerateScreen(ui(after, null), GenerateActions()) } }
        compose.onNodeWithText("Annulation…").performScrollTo().assertExists()
        compose.onNodeWithTag("generate_cancel").assertDoesNotExist()
        compose.onNodeWithTag("generate_go").assertDoesNotExist()
        compose.onNodeWithTag("generate_remove").assertIsNotEnabled()
    }

    @Test
    fun annulerIsSeenToBeHeardDuringTheMaking() {
        val after = cancelled(GenerateState.Running(0.4f))
        compose.setContent { PocketStudioTheme { GenerateScreen(ui(after, null), GenerateActions()) } }
        compose.onNodeWithText("Annulation…").performScrollTo().assertExists()
    }

    /** Control: nothing going on, nothing to cancel. */
    @Test
    fun control_annulerWithNothingGoingOnChangesNothing() = assertEquals(GenerateState.Idle, cancelled(GenerateState.Idle))
}
