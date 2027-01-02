package com.pocketstudio.app.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * REP-BARRES, the top bar.
 * T17-137: « Dans la liste des parties, deux parties n'ont pas le même nom (« Fill 1 », « Fill 2 »). »
 * DIALOG-50: « Quand je rouvre un projet depuis Mes projets, la barre du haut a la même disposition qu'avant (360 dp, Simple). »
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w480dp-h900dp-xxhdpi")
class RepBarresSceneNamesTest {
    @get:Rule val compose = createComposeRule()

    private fun listed(titles: List<String>, empty: Set<Int> = emptySet()): List<String> {
        compose.setContent {
            PocketStudioTheme {
                Box(Modifier.width(411.dp)) {
                    TopBar(TopBarUi("Morceau", playing = false, canUndo = true, canRedo = true, saved = true, scene = SceneChipUi(0, titles, empty)), TopBarActions())
                }
            }
        }
        compose.onNodeWithTag("top_scene").performClick()
        compose.waitForIdle()
        return titles.indices.map { i ->
            compose.onAllNodes(hasTestTag("scene_pick_$i") or hasAnyAncestor(hasTestTag("scene_pick_$i")), useUnmergedTree = true).fetchSemanticsNodes()
                .flatMap { n -> n.config.getOrElse(SemanticsProperties.Text) { emptyList() }.map { it.text } }.first()
        }
    }

    @Test
    fun twoFillsAreNumberedInTheList() =
        assertEquals(listOf("A · Intro", "B · Fill 1", "C · Drop", "D · Fill 2"), listed(listOf("A · Intro", "B · Fill", "C · Drop", "D · Fill")))

    @Test
    fun aNumberAlreadyTakenIsLeftAlone() =
        assertEquals(listOf("A · Fill 1", "B · Fill 2", "C · Fill 3 (vide)"), listed(listOf("A · Fill", "B · Fill 2", "C · Fill"), empty = setOf(2)))

    @Test
    fun theBarIsLaidOutTheSameOnceTheProjectIsReopened() {
        fun ui(name: String, undo: Boolean) = TopBarUi(name, playing = false, canUndo = undo, canRedo = false, saved = true, mode = true, undo = false, redo = false)
        var shown by mutableStateOf(ui("Mon premier rythme", undo = true))
        var opened by mutableStateOf(0)
        compose.setContent { PocketStudioTheme { Box(Modifier.width(360.dp)) { key(opened) { TopBar(shown, TopBarActions(more = {})) } } } }
        fun layout(): Map<String, String> {
            compose.waitForIdle()
            return compose.onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsProperties.TestTag), useUnmergedTree = true).fetchSemanticsNodes()
                .associate { it.config[SemanticsProperties.TestTag] to it.boundsInRoot.toString() }
        }
        val before = layout()
        assertTrue("$before", before.size > 2)
        // Another project, then the first one again, its history gone: in the same bar, then in a new one.
        shown = ui("Da Funk", undo = false)
        layout()
        shown = ui("Mon premier rythme", undo = false)
        assertEquals("the same bar", before, layout())
        opened++
        assertEquals("a bar made again", before, layout())
    }
}
