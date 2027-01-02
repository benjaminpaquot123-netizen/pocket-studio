package com.pocketstudio.app.live

import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.LiveSlots
import com.pocketstudio.model.LiveState
import com.pocketstudio.model.Project
import com.pocketstudio.model.Scene
import com.pocketstudio.model.cellHasContent
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * PAD-HARMONIE-V38, PAD-VIDE: « Un pad vide du Live (aucun son, aucun clip) ne montre jamais la bordure
 * « en attente » ; un pad plein lancé hors temps la montre toujours. » Every track is queued on row 1, where
 * only the drums have something: the empty pads look exactly as when nothing waits, the full one does not.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class V38EmptyPadNeverWaitsTest {
    @get:Rule
    val compose = createComposeRule()

    private val project = Project(
        scenes = listOf(Scene("A", DrumPattern().toggle(0, 0), label = "Intro"), Scene("B", DrumPattern().toggle(1, 4), label = "Drop")),
        scene = 0,
    ).sanitized()

    private fun rowOnePads(): List<String> =
        compose.onAllNodes(SemanticsMatcher("a row 1 pad") { n ->
            n.config.getOrNull(SemanticsProperties.TestTag)?.let { it.startsWith("live_pad_") && it.endsWith("_1") } == true
        }).fetchSemanticsNodes().map { it.config[SemanticsProperties.TestTag].removePrefix("live_pad_").removeSuffix("_1") }

    private fun pixels(key: String) = compose.onNodeWithTag("live_pad_${key}_1", useUnmergedTree = true).captureToImage().toPixelMap()
        .let { m -> IntArray(m.width * m.height) { m[it % m.width, it / m.width].hashCode() }.toList() }

    @Test
    fun anEmptyPadNeverShowsItWaitsAFullOneAlwaysDoes() {
        var live by mutableStateOf(LiveState.on(0))
        compose.mainClock.autoAdvance = false
        compose.setContent { PocketStudioTheme { LiveScreen(LiveScreenUi(project, live, clock = 5, playing = true), LiveActions()) } }
        compose.mainClock.advanceTimeBy(1_000)
        val keys = rowOnePads()
        val empty = keys.filter { !project.cellHasContent(it, 1) }
        val full = keys.filter { project.cellHasContent(it, 1) }
        assertTrue("an empty pad and a full one on row 1: $keys", empty.isNotEmpty() && full.isNotEmpty())
        val before = keys.associateWith(::pixels)

        live = LiveState.on(0).armed(LiveSlots.ALL, 1)
        compose.mainClock.advanceTimeBy(1_000)
        for (key in empty) assertEquals("$key: an empty pad queued looks as when nothing waits", before[key], pixels(key))
        for (key in full) assertNotEquals("$key: a full pad queued shows it waits", before[key], pixels(key))
    }
}
