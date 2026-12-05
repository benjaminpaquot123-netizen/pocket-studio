package com.pocketstudio.app.remix

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.performSemanticsAction
import com.pocketstudio.app.generate.GenerateActions
import com.pocketstudio.app.generate.GenerateScreen
import com.pocketstudio.app.generate.GenerateState
import com.pocketstudio.app.generate.GenerateUi
import com.pocketstudio.app.generate.ModelDownload
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

/**
 * REV-89 (L23): « Générer et Remix gardent leur défilement. » On a phone, the screen ran back to its top when the first
 * result came (the sound made, the first separated song): the column was swapped for another with its own scroll.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h560dp")
class ScrollKeptOnResultTest {
    @get:Rule
    val compose = createComposeRule()

    private val column get() = compose.onNode(SemanticsMatcher.keyIsDefined(SemanticsProperties.VerticalScrollAxisRange), useUnmergedTree = true)
    private fun scrolled(): Float = column.fetchSemanticsNode().config[SemanticsProperties.VerticalScrollAxisRange].value()
    private fun scrollDown() {
        column.performSemanticsAction(SemanticsActions.ScrollBy) { it(0f, 150f) }
        compose.waitForIdle()
    }

    @Test
    fun generateKeepsItsPlaceWhenTheSoundArrives() {
        val idle = GenerateUi(true, ModelDownload.Idle, GenerateState.Idle, "124 BPM house drum loop with hi-hats", 8f)
        var ui by mutableStateOf(idle)
        compose.setContent { PocketStudioTheme { GenerateScreen(ui, GenerateActions()) } }
        compose.waitForIdle()
        scrollDown()
        val before = scrolled()
        assertTrue("the screen did not scroll in the test", before > 0f)
        ui = GenerateUi(true, ModelDownload.Idle, GenerateState.Idle, idle.prompt, 8f, result = "124 BPM house", resultSeconds = 8.0)
        compose.waitForIdle()
        assertTrue("the sound came and the screen ran back to its top", scrolled() >= before - 1f)
    }

    @Test
    @Config(qualifiers = "w320dp-h170dp")  // a small screen: the start card overflows
    fun remixKeepsItsPlaceWhenTheFirstSongArrives() {
        var ui by mutableStateOf(RemixUi(true, SeparationState.Idle, emptyList(), home = true))
        compose.setContent { PocketStudioTheme { RemixScreen(ui, RemixActions()) } }
        compose.waitForIdle()
        scrollDown()
        val before = scrolled()
        assertTrue("the screen did not scroll in the test (max " + column.fetchSemanticsNode().config[SemanticsProperties.VerticalScrollAxisRange].maxValue() + ")", before > 0f)
        val set = StemSet(File("build/l23-scroll/song"), "Ma chanson", 180.0, 1L)
        ui = RemixUi(true, SeparationState.Idle, listOf(set), home = true)
        compose.waitForIdle()
        assertTrue("the first song came and the screen ran back to its top", scrolled() >= before - 1f)
    }
}
