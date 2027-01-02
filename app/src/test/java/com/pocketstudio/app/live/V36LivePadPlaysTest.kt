package com.pocketstudio.app.live

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.junit4.createComposeRule
import com.pocketstudio.model.AcidPattern
import com.pocketstudio.model.AcidStep
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.LiveState
import com.pocketstudio.model.Project
import com.pocketstudio.model.Scene
import com.pocketstudio.model.cellHasContent
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * BenStudio Test v36 (CMA-103): a Live pad says « · joue » only when it really plays: the transport running, its
 * track on its row, and something in it to play. A track launched on an empty cell plays nothing there (the pad
 * does not light up), so it is not « joue »; transport stopped, no pad is.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class V36LivePadPlaysTest {
    @get:Rule
    val compose = createComposeRule()

    private val oneNote = AcidPattern(steps = List(AcidPattern.MAX_STEPS) { AcidStep(gate = it == 0) })

    // Drums and the 303 have something on row 0; the other tracks' row 0 is empty.
    private val project = Project(
        scenes = listOf(Scene("A", DrumPattern().toggle(0, 0), label = "Intro", acid = oneNote), Scene("B", DrumPattern().toggle(1, 4))),
        scene = 0, acid = oneNote,
    ).sanitized()

    private fun pads(): Map<String, String> =
        compose.onAllNodes(SemanticsMatcher("a row 0 pad") { n ->
            n.config.getOrNull(SemanticsProperties.TestTag)?.let { it.startsWith("live_pad_") && it.endsWith("_0") } == true
        }).fetchSemanticsNodes().associate { n ->
            n.config[SemanticsProperties.TestTag].removePrefix("live_pad_").removeSuffix("_0") to
                n.config.getOrNull(SemanticsProperties.ContentDescription).orEmpty().joinToString()
        }

    @Test
    fun aPadSaysItPlaysOnlyWhenItSoundsSomething() {
        compose.setContent { PocketStudioTheme { LiveScreen(LiveScreenUi(project, LiveState.on(0), clock = 5, playing = true), LiveActions()) } }
        compose.waitForIdle()
        val seen = pads()
        assertTrue("the row 0 pads are there: $seen", seen.size >= 3)
        assertTrue("a pad with something in it: $seen", seen.keys.any { project.cellHasContent(it, 0) })
        assertTrue("an empty pad: $seen", seen.keys.any { !project.cellHasContent(it, 0) })
        for ((key, said) in seen) {
            assertEquals("$key: « · joue » ($said)", project.cellHasContent(key, 0), said.endsWith("· joue"))
        }
    }

    @Test
    fun transportStoppedNoPadSaysItPlays() {
        compose.setContent { PocketStudioTheme { LiveScreen(LiveScreenUi(project, LiveState.on(0), clock = 5, playing = false), LiveActions()) } }
        compose.waitForIdle()
        val seen = pads()
        assertTrue("the row 0 pads are there: $seen", seen.isNotEmpty())
        for ((key, said) in seen) assertTrue("$key: « · joue » while stopped ($said)", !said.endsWith("· joue"))
    }
}
