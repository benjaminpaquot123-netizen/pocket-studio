package com.pocketstudio.app.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.dp
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Report 0.22.1: on a narrow phone, ↶ stood in the top bar without ↷ (the thumb's bar holds both). The two go together
 * in the top bar: where ↷ does not fit and the thumb's bar has them both, ↶ leaves the top bar too.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w480dp-h900dp")
class TopBarUndoPairTest {
    @get:Rule
    val compose = createComposeRule()

    private val scenes = SceneChipUi(current = 1, titles = listOf("A · Intro", "B · Refrain", "C"), empty = setOf(2))

    private fun show(width: Int, scene: SceneChipUi?, atThumb: Boolean) = compose.setContent {
        PocketStudioTheme {
            Box(Modifier.width(width.dp)) {
                TopBar(
                    TopBarUi(projectName = "House 3", playing = false, canUndo = true, canRedo = false, scene = scene, undoAtThumb = atThumb),
                    TopBarActions(),
                )
            }
        }
    }

    @Test
    fun aNarrowPhoneWithTheThumbsBarShowsNeitherHalfUpTop() {
        show(360, scenes, atThumb = true)
        compose.onNodeWithTag("top_redo").assertDoesNotExist()
        compose.onNodeWithTag("top_undo").assertDoesNotExist()
        compose.onNodeWithTag("top_record").assertExists()
    }

    @Test
    fun aWidePhoneShowsBothUpTop() {
        show(470, null, atThumb = true)
        compose.onNodeWithTag("top_undo").assertExists()
        compose.onNodeWithTag("top_redo").assertExists()
    }

    @Test
    fun withoutTheThumbsBarUndoStaysUpTop() {
        show(360, scenes, atThumb = false)
        compose.onNodeWithTag("top_undo").assertExists()
    }
}
