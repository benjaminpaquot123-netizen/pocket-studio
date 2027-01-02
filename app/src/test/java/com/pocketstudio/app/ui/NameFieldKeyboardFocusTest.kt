package com.pocketstudio.app.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextInputSelection
import androidx.compose.ui.text.TextRange
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * REV-230 m5 « curseur pas avalé »: a field focused without a touch (keyboard, TalkBack) keeps the user's first cursor
 * move, made later; only a touch's own cursor, right with the focus, is swallowed (Tour3NameFieldIdleTest keeps that one).
 */
@RunWith(RobolectricTestRunner::class)
class NameFieldKeyboardFocusTest {
    @get:Rule
    val compose = createComposeRule()

    private fun firstCursorMoveIsKept() {
        compose.onNodeWithTag("field").performSemanticsAction(SemanticsActions.RequestFocus)
        compose.waitForIdle()
        compose.mainClock.advanceTimeBy(2_000)
        compose.waitForIdle()
        compose.onNodeWithTag("field").performTextInputSelection(TextRange(1))
        compose.waitForIdle()
        val sel = compose.onNodeWithTag("field").fetchSemanticsNode().config[SemanticsProperties.TextSelectionRange]
        assertEquals("the first cursor move after a focus without a touch was swallowed", TextRange(1), sel)
    }

    @Test
    fun aNameFieldFocusedByKeyboardKeepsTheFirstCursorMove() {
        compose.setContent {
            PocketStudioTheme {
                var name by remember { mutableStateOf("Mon rythme") }
                NameField(name, { name = it }, max = 40, label = "Nom", modifier = Modifier.testTag("field"))
            }
        }
        firstCursorMoveIsKept()
    }

    @Test
    fun aSelectAllFieldFocusedByKeyboardKeepsTheFirstCursorMove() {
        compose.setContent {
            PocketStudioTheme {
                var name by remember { mutableStateOf("Audio 1") }
                SelectAllTextField(name, { name = it }, modifier = Modifier.testTag("field"))
            }
        }
        firstCursorMoveIsKept()
    }
}
