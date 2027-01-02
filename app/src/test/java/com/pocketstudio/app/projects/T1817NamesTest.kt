package com.pocketstudio.app.projects

import androidx.activity.ComponentActivity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.text.TextLayoutResult
import com.pocketstudio.model.ProjectCatalog
import com.pocketstudio.model.ProjectInfo
import com.pocketstudio.model.TrashedProject
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Lot T18-17, V1-018: the end of every song's name is read, where a copy differs from its original. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w320dp-h780dp", fontScale = 1.3f)
class T1817NamesTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val original = "Grand morceau du dimanche soir WWWW MMMM"
    private val copy = "Grand morceau du dimanche soir WWWW MM 2"

    private fun whole(name: String): Boolean {
        val node = compose.onNode(hasText(name), useUnmergedTree = true)
        compose.onNode(hasScrollToNodeAction()).performScrollToNode(hasText(name))
        val out = mutableListOf<TextLayoutResult>()
        val config = node.fetchSemanticsNode().config
        compose.runOnUiThread { config[SemanticsActions.GetTextLayoutResult].action!!(out) }
        val r = out.single()
        return !r.hasVisualOverflow && (0 until r.lineCount).none(r::isLineEllipsized) && r.getLineEnd(r.lineCount - 1) == name.length
    }

    @Test
    fun theEndOfTheLongestNameIsReadInTheList() {
        assertEquals("mise en place", ProjectCatalog.MAX_NAME, original.length)
        assertEquals("mise en place", ProjectCatalog.MAX_NAME, copy.length)
        compose.setContent {
            PocketStudioTheme {
                ProjectsScreen(
                    ProjectsUi(loading = false, projects = listOf(original, copy).mapIndexed { i, n -> ProjectInfo("p$i", n, 1_800_000_000_000L, 124.0, 8, 1, false) }),
                    "z", emptyList(), ProjectsActions(), 1_800_000_100_000L,
                )
            }
        }
        assertTrue("V1-018 : la fin du nom de l'original se lit", whole(original))
        assertTrue("V1-018 : la fin du nom de la copie se lit", whole(copy))
    }

    /** The same in the bin, where the wrong one could be erased for good. */
    @Test
    fun theEndOfTheLongestNameIsReadInTheBin() {
        val now = 1_800_000_000_000L
        compose.setContent {
            PocketStudioTheme {
                ProjectsScreen(ProjectsUi(loading = false, trash = listOf(TrashedProject("p-1@${now - 86_400_000}", copy, now - 86_400_000))), "z", emptyList(), ProjectsActions(), now)
            }
        }
        compose.onNodeWithTag("project_trash").performScrollTo().performClick()
        assertTrue("V1-018 : la fin du nom se lit dans la corbeille", whole(copy))
    }
}
