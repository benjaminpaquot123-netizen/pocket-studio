package com.pocketstudio.app.remix

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import com.pocketstudio.model.Remix
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File
import kotlin.coroutines.EmptyCoroutineContext

/**
 * Lot F52, CMA-16 (tour 6, seats Ba-2 and Ba-3 in Spanish): « ✂ Cortar lo que quiero » and « ✂ Cortar la canción », the
 * same orange button with the same ✂ one above the other, and « Elegir una canción » twice. On Remix, whatever is there
 * (no model, the model, a song in the project and another one beside it, the home's Remix), one button per action:
 * one ✂, one « Choisir une chanson », one « Télécharger le modèle ».
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w392dp-h852dp")
class F52OneButtonEachTest {
    @get:Rule
    val compose = createComposeRule()

    private val inProject = StemSet(File("/tmp/stems/f52a"), "Ma chanson", 40.0, 1L, SongInfo(bpm = 120.0))
    private val other = StemSet(File("/tmp/stems/f52b"), "Une autre", 40.0, 2L, SongInfo(bpm = 100.0))

    private fun board() = StemBoardUi(
        inProject.id, inProject.name, 48_000L * 40, 120.0, 0.0,
        StemPeakSource { StemPeaks.of(48_000L * 40, 2) { _, c -> FloatArray(c * 2) } },
        peaksContext = EmptyCoroutineContext,
    )

    private fun count(text: String) = compose.onAllNodesWithText(text, substring = true).fetchSemanticsNodes().size

    @Test
    fun oneButtonPerActionWhateverIsThere() {
        val states = listOf(
            "no model" to RemixUi(false, SeparationState.Idle, emptyList()),
            "no model, home" to RemixUi(false, SeparationState.Idle, emptyList(), home = true),
            "the model" to RemixUi(true, SeparationState.Idle, emptyList()),
            "a song separated" to RemixUi(true, SeparationState.Idle, listOf(inProject)),
            "the song in the project, another beside" to RemixUi(
                true, SeparationState.Idle, listOf(inProject, other),
                remix = Remix(setId = inProject.id, name = inProject.name, songBpm = 120.0), board = board(),
            ),
            "the home's Remix, two songs" to RemixUi(true, SeparationState.Idle, listOf(inProject, other), home = true),
        )
        var ui by mutableStateOf(states.first().second)
        compose.setContent { PocketStudioTheme { RemixScreen(ui, RemixActions()) } }
        val wrong = states.mapNotNull { (name, state) ->
            ui = state
            compose.waitForIdle()
            val cuts = count("Découper la chanson") + count("Découper ce que je veux")
            val picks = count("Choisir une chanson")
            val downloads = count("Télécharger le modèle")
            "$name: ✂ $cuts, « Choisir une chanson » $picks, « Télécharger le modèle » $downloads"
                .takeIf { cuts > 1 || picks > 1 || downloads > 1 }
        }
        assertTrue("two buttons for one action:\n" + wrong.joinToString("\n"), wrong.isEmpty())
    }
}
