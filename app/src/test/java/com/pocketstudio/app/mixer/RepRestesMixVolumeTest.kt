package com.pocketstudio.app.mixer

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.dp
import com.pocketstudio.app.nav.AppHarness
import com.pocketstudio.app.nav.acidTechnoSong
import com.pocketstudio.app.ui.simpleTracks
import com.pocketstudio.model.AutoTarget
import com.pocketstudio.model.AutomationLane
import com.pocketstudio.model.Project
import com.pocketstudio.model.SongPart
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * S23 « Un volume qui suit une courbe me le dit en Mode simple. » and V2-165 (« +3 » alone says nothing): what the Mode
 * simple writes beside a volume.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w411dp-h891dp")
class RepRestesMixVolumeTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    private val h = AppHarness(compose)

    @After fun done() = h.finish()

    private val sentence = "Une courbe fait bouger ce réglage pendant la lecture."

    private fun curve(ch: Int, drawn: Boolean = true) =
        AutomationLane(AutoTarget(AutoTarget.VOLUME, ch), mode = AutomationLane.SONG).let { if (drawn) it.withSongPoint(0, 0.2f).withSongPoint(3, 0.9f) else it }

    private fun mix(p: Project) {
        compose.setContent {
            PocketStudioTheme {
                SimpleMixScreen(
                    SimpleMixUi("Essai", simpleTracks(p, mix = true), emptyMap(), 0f, false, null, null),
                    { FloatArray(64) }, { FloatArray(8) { -60f } }, SimpleMixActions(),
                )
            }
        }
        compose.waitForIdle()
    }

    private fun saidIn(tag: String) = compose.onAllNodes(hasText(sentence, substring = true) and hasAnyAncestor(hasTestTag(tag)), useUnmergedTree = true)

    private fun said() = compose.onAllNodes(hasText(sentence, substring = true), useUnmergedTree = true)

    /** The strip whose volume follows a curve says so under its fader, the others say nothing; « Tout remettre à normal » says it too. */
    @Test
    fun aVolumeThatFollowsACurveSaysSo() {
        mix(acidTechnoSong().copy(automation = listOf(curve(1))))
        saidIn("mix_strip_1").assertCountEquals(1)
        saidIn("mix_strip_0").assertCountEquals(0)
        said().assertCountEquals(2)
        val all = said().fetchSemanticsNodes().map { it.boundsInRoot }
        val fader = compose.onNodeWithTag("mix_fader_1").fetchSemanticsNode().boundsInRoot
        val reset = compose.onNodeWithTag("mix_reset").fetchSemanticsNode().boundsInRoot
        assertTrue("not under the fader", all.any { it.top >= fader.bottom - 1f })
        assertTrue("not beside « Tout remettre à normal »", all.any { it.top >= reset.bottom - 1f && it.top - reset.bottom < 40f && it.bottom < fader.top })
        // The page's line names the track it speaks of.
        compose.onAllNodes(hasText("Acid 303", substring = true) and hasText(sentence, substring = true), useUnmergedTree = true).assertCountEquals(1)
    }

    @Test
    fun theDrumsVolumeSaysItToo() {
        mix(acidTechnoSong().copy(automation = listOf(curve(0))))
        saidIn("mix_strip_0").assertCountEquals(1)
    }

    /** Nothing said for no curve, a curve with no point drawn, or a curve on another setting. */
    @Test
    fun control_noCurveOnTheVolumeSaysNothing() {
        mix(acidTechnoSong().copy(automation = listOf(curve(1, drawn = false), AutomationLane(AutoTarget(AutoTarget.MACRO, 1, 0, 0)).withPoint(0, 0.5f, 0))))
        said().assertCountEquals(0)
    }

    /** The track's sheet of « Mon morceau » shows the same volume: the same sentence. */
    @Test
    fun aTracksSheetSaysItsVolumeFollowsACurve() {
        h.start(simple = true) { session.edit { acidTechnoSong().copy(automation = listOf(curve(0))) } }
        compose.onNodeWithTag("simple_volume_${SongPart.DRUMS}").performScrollTo().performClick()
        compose.waitForIdle()
        saidIn("simple_track_sheet").assertCountEquals(1)
    }

    /** V2-165: a word says which way, the figure stays (the lessons name it), and « Normal » and « Muet » stay alone. */
    @Test
    fun aLevelSaysInAWordIfItIsLouder() {
        assertTrue(levelWords(3f), levelWords(3f).contains("+3") && levelWords(3f).contains("plus fort"))
        assertTrue(levelWords(-6f), levelWords(-6f).contains("−6") && levelWords(-6f).contains("moins fort"))
        val loud = acidTechnoSong().let { p -> p.copy(mixer = p.mixer.copy(channels = p.mixer.channels.mapIndexed { i, c -> if (i == 1) c.copy(volume = 0.95f) else c })) }
        mix(loud)
        compose.onAllNodes(hasText("plus fort", substring = true) and hasAnyAncestor(hasTestTag("mix_strip_1")), useUnmergedTree = true).assertCountEquals(1)
    }

    /** The strips keep their height from « Normal » to « +3, plus fort »: nothing jumps under the finger. */
    @Test
    fun theWordMovesNothingUnderTheFinger() {
        val volume = androidx.compose.runtime.mutableStateOf(0.8f)
        compose.setContent {
            PocketStudioTheme {
                val t = com.pocketstudio.app.ui.SimpleTrack("t", 1, "Basse", androidx.compose.ui.graphics.Color.Cyan, volume.value, mute = false, solo = false)
                SimpleMixScreen(SimpleMixUi("Essai", listOf(t), emptyMap(), 0f, false, null, null), { FloatArray(64) }, { FloatArray(8) { -60f } }, SimpleMixActions())
            }
        }
        fun mute() = compose.onNodeWithTag("mix_mute_1").getUnclippedBoundsInRoot().top
        val before = mute()
        volume.value = 0.95f
        compose.waitForIdle()
        assertTrue("the buttons moved by ${mute() - before}", (mute() - before) in (-0.6).dp..0.6.dp)
    }
}
