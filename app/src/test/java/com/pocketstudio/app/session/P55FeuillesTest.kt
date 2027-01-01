package com.pocketstudio.app.session

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.junit4.createComposeRule
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.Project
import com.pocketstudio.model.Scene
import com.pocketstudio.model.SongPart
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Lot P-55, S-n7-1: « Une partie sans nom posée deux fois : je distingue ses deux feuilles. » */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp")
class P55FeuillesTest {
    @get:Rule
    val compose = createComposeRule()

    private val project = Project(drums = DrumPattern(steps = 16).toggle(0, 0), scenes = listOf(Scene(), Scene()), song = listOf(SongPart(0), SongPart(1), SongPart(0)))

    private fun words(): List<String> = compose.onAllNodes(SemanticsMatcher("text") { true }, useUnmergedTree = true).fetchSemanticsNodes()
        .flatMap { it.config.getOrNull(SemanticsProperties.Text).orEmpty() }.map { it.text }

    @Test
    fun aPartWithoutANamePlacedTwiceHasTwoSheetsToldApart() {
        var index by mutableIntStateOf(0)
        compose.setContent { PocketStudioTheme { PartSheet(partSheetUi(project, index)!!, onIntent = {}, close = {}, project = project) } }
        compose.waitForIdle()
        val first = words()
        index = 2
        compose.waitForIdle()
        assertNotEquals("the two sheets read the same", first, words())
    }

    /** A part placed once says nothing more than before. */
    @Test
    fun control_aPartPlacedOnceSaysNoPlace() {
        compose.setContent { PocketStudioTheme { PartSheet(partSheetUi(project, 1)!!, onIntent = {}, close = {}, project = project) } }
        compose.waitForIdle()
        assertEquals(emptyList<String>(), words().filter { "dans le morceau" in it })
    }
}
