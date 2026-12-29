package com.pocketstudio.app.live

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.Project
import com.pocketstudio.model.Scene
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** V2-036: « À l'arrêt, avant de toucher ●, l'écran dit que la partie affichée va jouer. » */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class T1807ArmSaysTest {
    @get:Rule
    val compose = createComposeRule()

    private val two = Project(scenes = listOf(Scene("A", DrumPattern().toggle(0, 0)), Scene("B", DrumPattern().toggle(0, 4))), scene = 1, drums = DrumPattern().toggle(0, 4))
    private val empty = two.sanitized()
    private val song = two.copy(song = listOf(SongPart(0), SongPart(1))).sanitized()
    private var playing by mutableStateOf(false)

    private fun line(p: Project): String {
        compose.setContent { PocketStudioTheme { LiveScreen(LiveScreenUi(p, playing = playing), LiveActions()) } }
        return read()
    }

    private fun read(): String {
        compose.waitForIdle()
        return compose.onAllNodes(
            androidx.compose.ui.test.hasAnyAncestor(androidx.compose.ui.test.hasTestTag("live_take")), useUnmergedTree = true,
        ).fetchSemanticsNodes().flatMap { it.config.getOrElseNullable(SemanticsProperties.Text) { null }.orEmpty() }.joinToString(" | ") { it.text }
    }

    private fun padTop() = compose.onNodeWithTag("live_pad_${SongPart.DRUMS}_0", useUnmergedTree = true).fetchSemanticsNode().boundsInRoot.top

    private fun saidThenGone(p: Project) {
        val stopped = line(p)
        assertTrue("stopped: « $stopped »", "● joue" in stopped && " B" in stopped)
        val top = padTop()
        playing = true
        val going = read()
        assertFalse("playing, nothing starts with ●: « $going »", "● joue" in going)
        assertEquals("the grid stays where it is", top, padTop(), 0.5f)
    }

    @Test
    fun withoutASong() = saidThenGone(empty)

    @Test
    fun withASong() = saidThenGone(song)

    @Test
    @Config(qualifiers = "w890dp-h400dp-land-xxhdpi")
    fun withoutASongLyingDown() = saidThenGone(empty)

    @Test
    @Config(qualifiers = "w890dp-h400dp-land-xxhdpi")
    fun withASongLyingDown() = saidThenGone(song)

    @Test
    @Config(qualifiers = "w360dp-h640dp-xxhdpi", fontScale = 2f)
    fun withASongInVeryBigText() = assertTrue("● joue" in line(song))
}
