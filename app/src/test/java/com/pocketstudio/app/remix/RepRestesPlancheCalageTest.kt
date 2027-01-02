package com.pocketstudio.app.remix

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.text.TextLayoutResult
import com.pocketstudio.app.rhythm.StemOverview
import com.pocketstudio.model.Remix
import com.pocketstudio.ui.Neon
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/**
 * C18-remix-125: « Quand la chanson est trop loin de mon tempo pour être calée, sa longueur et la fin du morceau suivent
 * ce que j'entends, et l'écran ne dit pas qu'elle est calée. » The line said it, in the calm grey of a fitted song.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w411dp-h914dp-xhdpi")
class RepRestesPlancheCalageTest {
    @get:Rule
    val compose = createComposeRule()

    private var calm = Color.Unspecified
    private var warned = Color.Unspecified

    /** The colour of the line under a song at [songBpm], « Caler au tempo » [follows], in a project at [projectBpm]. */
    private fun colour(follows: Boolean, songBpm: Double, projectBpm: Double): Color {
        val song = StemSet(File("/tmp/stems/abc"), "Ma chanson", 40.0, 1L, SongInfo(bpm = songBpm, root = 9, minor = true))
        val ui = RemixUi(
            true, SeparationState.Idle, listOf(song), remix = Remix(setId = song.id, name = song.name, songBpm = songBpm, followTempo = follows),
            projectBpm = projectBpm, projectKey = "Do majeur", board = BoardTestKit.ui(song.id),
            overview = StemOverview(List(4) { FloatArray(400) { 0.4f } }, 48_000L * 40),
        )
        compose.setContent { PocketStudioTheme { calm = Neon.TextSecondary; warned = Neon.Amber; RemixScreen(ui, RemixActions(effects = {})) } }
        val line = compose.onNode(hasText(tempoLine(follows, songBpm, projectBpm))).performScrollTo()
        val layouts = mutableListOf<TextLayoutResult>()
        line.fetchSemanticsNode().config[SemanticsActions.GetTextLayoutResult].action!!.invoke(layouts)
        return layouts.single().layoutInput.style.color
    }

    @Test
    fun aSongTooFarToBeFittedIsWarnedOf() {
        val seen = colour(true, 85.0, 174.0)
        assertEquals(warned, seen)
    }

    @Test
    fun aFittedSongStaysCalm() {
        val seen = colour(true, 85.0, 100.0)
        assertEquals(calm, seen)
    }

    @Test
    fun aSongThatDoesNotFollowIsWarnedOf() {
        val seen = colour(false, 85.0, 100.0)
        assertEquals(warned, seen)
    }
}
