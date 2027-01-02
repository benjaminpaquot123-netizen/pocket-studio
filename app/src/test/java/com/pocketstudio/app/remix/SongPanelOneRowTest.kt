package com.pocketstudio.app.remix

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.github.takahirom.roborazzi.captureRoboImage
import com.pocketstudio.model.Remix
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/**
 * Lot CODE-REMIX (v36), D3: the song's panel in the project took three lines (its title, then « Jouer », the time and
 * « Effets »). It holds on one: the title on one line, cut cleanly (…) when long, the actions on its right, the time
 * still there. 360 dp, 100 % and 130 %.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h640dp-xxhdpi")
class SongPanelOneRowTest {
    @get:Rule
    val compose = createComposeRule()

    private val song = StemSet(File("/tmp/stems/abc"), "Une chanson au titre vraiment très long pour un téléphone", 40.0, 1L, SongInfo(bpm = 120.0, root = 9, minor = true))
    private val inProject = Remix(setId = song.id, name = song.name, songBpm = 120.0, startBar = 1)

    @Test fun atTheNormalSize() = check(1f, "normal")

    @Test fun atTheLargeText() = check(1.3f, "large")

    private fun check(scale: Float, name: String) {
        compose.setContent {
            val d = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(d.density, scale)) {
                PocketStudioTheme {
                    Box(Modifier.size(360.dp, 640.dp).testTag("frame")) {
                        RemixScreen(RemixUi(true, SeparationState.Idle, listOf(song), remix = inProject, projectBpm = 120.0,
                            overview = com.pocketstudio.app.rhythm.StemOverview(List(4) { FloatArray(400) { 0.4f } }, 48_000L * 40)), RemixActions(effects = {}))
                    }
                }
            }
        }
        compose.waitForIdle()
        compose.onNodeWithTag("remix_project").captureRoboImage("screenshots/remix/song_panel_one_row_$name.png")
        val title = compose.onNode(hasText("Chanson :", substring = true, ignoreCase = true), useUnmergedTree = true).fetchSemanticsNode()
        val layouts = mutableListOf<TextLayoutResult>()
        title.config[SemanticsActions.GetTextLayoutResult].action!!.invoke(layouts)
        assertEquals("$scale: the title's lines", 1, layouts.first().lineCount)
        val t = title.boundsInRoot
        val play = compose.onNodeWithTag("remix_play").fetchSemanticsNode().boundsInRoot
        val effects = compose.onNodeWithTag("remix_effects").fetchSemanticsNode().boundsInRoot
        assertTrue("$scale: title $t not beside « Jouer » $play", t.bottom > play.top && t.top < play.bottom && t.right <= play.left + 0.5f)
        assertTrue("$scale: « Effets » $effects not on the row of « Jouer » $play", effects.center.y in play.top..play.bottom)
        val card = compose.onNodeWithTag("remix_project").fetchSemanticsNode().boundsInRoot
        assertTrue("$scale: « Effets » $effects out of the card $card", effects.right <= card.right + 0.5f)
        // Nothing lost: the time is still said.
        compose.onNode(hasText(" / 0:40", substring = true), useUnmergedTree = true).assertExists()
    }
}
