package com.pocketstudio.app.ui

import androidx.activity.ComponentActivity
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onRoot
import com.github.takahirom.roborazzi.captureRoboImage
import com.pocketstudio.app.nav.AppHarness
import com.pocketstudio.app.nav.songWithTracks
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.model.songBars
import com.pocketstudio.model.songStepOf
import com.pocketstudio.model.switchScene
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Tour 10, F105 (tour 9 sorting, tuto series 4; T31 « Intro mesure 1/128 » while the Drop was the part open):
 * « L'indicateur du haut nomme la partie que j'édite, avec ses mesures en entier, et ▶ part de cette partie. »
 * Stopped, 8 parts in the Mode avancé, 360 dp at 130 % and 200 %: the part shown is changed by the tuto's « Montre-moi »
 * and by « + Nouvelle partie » (not by a touch on its chip, which tour 9 already covers); the indicator then names it,
 * its bar figures whole, and ▶ starts the song there.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp")
class Tour10CoquilleTopBarTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()
    private val h = AppHarness(compose)

    @After
    fun end() = h.finish()

    /** The harness's song (Intro, Refrain, Drop) and five parts more: 8 parts, one bar each. */
    private fun RhythmViewModel.eightParts() {
        songWithTracks()
        for (i in 3 until 8) {
            selectScene(i - 1)
            duplicateScene()
            renameScene(i, "Partie $i")
            addSongPart(i)
        }
        selectScene(0)
    }

    private fun texts(tag: String, unmerged: Boolean = true) = compose.onAllNodesWithTag(tag, useUnmergedTree = unmerged).fetchSemanticsNodes()
        .flatMap { it.config.getOrNull(SemanticsProperties.Text).orEmpty() }.joinToString(" ") { it.text }

    /** What the top indicator says, and its bar figure's text laid out whole (no « … », one line). */
    private fun said(): String = texts("top_position", unmerged = false) + " " + texts("top_position_bar")

    private fun check(case: String, shot: String) {
        compose.waitForIdle()
        val p = h.vm.project.value
        val name = partName(p, p.scene)
        val k = p.song.indexOfFirst { it.scene == p.scene }
        assertTrue("$case: the part shown is in the song", k >= 0)
        val bar = p.songStepOf(k) / p.stepsPerBar + 1
        val text = said()
        println("F105($case): shown « $name » (song part $k), the indicator says « $text »")
        compose.onRoot().captureRoboImage("screenshots/tour10-L4/$shot.png")
        assertTrue("$case: the indicator names « $name »: « $text »", name in text)
        assertTrue("$case: its bar whole « $bar/${p.songBars} »: « $text »", "$bar/${p.songBars}" in text && "…" !in text)
        h.vm.playStartsForTest = mutableListOf()
        compose.runOnUiThread { h.vm.togglePlay() }
        compose.waitForIdle()
        assertEquals("$case: ▶ starts the song at the part shown", "song $k", h.vm.playStartsForTest?.firstOrNull())
    }

    @Test
    fun theTutosShowMeNamesThePartAt130() {
        h.start(simple = false, scale = 1.3f, build = { eightParts() })
        compose.runOnUiThread { h.vm.tutoEdit { switchScene(5) } }
        check("tuto, 130 %", "f105_tuto_130")
    }

    @Test
    fun theTutosShowMeNamesThePartAt200() {
        h.start(simple = false, scale = 2f, build = { eightParts() })
        compose.runOnUiThread { h.vm.tutoEdit { switchScene(2) } }
        check("tuto, 200 %", "f105_tuto_200")
    }

    @Test
    fun aNewPartIsNamedAt130() {
        h.start(simple = false, scale = 1.3f, build = { songWithTracks() })
        compose.runOnUiThread { h.vm.newSongPart(copy = true) }
        check("new part, 130 %", "f105_new_part_130")
    }
}
