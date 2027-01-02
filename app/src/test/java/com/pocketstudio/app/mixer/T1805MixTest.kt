package com.pocketstudio.app.mixer

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.doubleClick
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.dp
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.AutoTarget
import com.pocketstudio.model.AutomationLane
import com.pocketstudio.model.Channel
import com.pocketstudio.model.EffectType
import com.pocketstudio.model.Insert
import com.pocketstudio.model.Mixer
import com.pocketstudio.model.Project
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** T18-05, the Mix's cards one by one: V1-122 (remix), V2-127, V2-115, V2-128, V2-073, V2-074, V2-029. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h640dp-port-hdpi")
class T1805MixTest {
    @get:Rule
    val compose = createComposeRule()

    private val target = AutoTarget(AutoTarget.VOLUME, 5)
    private val lanes = mutableStateOf(listOf<AutomationLane>())
    private var step by mutableIntStateOf(-1)

    private fun texts(): List<String> =
        compose.onAllNodes(SemanticsMatcher("any text") { true }, useUnmergedTree = true).fetchSemanticsNodes()
            .flatMap { it.config.getOrNull(SemanticsProperties.Text).orEmpty() }.map { it.text }

    private fun said(vararg words: String) = texts().let { all ->
        assertTrue("no sentence with ${words.toList()} in $all", all.any { t -> words.all { it in t } })
    }

    private fun card(lane: AutomationLane, recording: Boolean = false, songBars: Int = 32) {
        lanes.value = listOf(lane)
        compose.setContent {
            PocketStudioTheme {
                Column(Modifier.height(640.dp).verticalScroll(rememberScrollState())) {
                    AutomationCard(
                        AutomationUi(lanes.value, 16, songBars = songBars, stepsPerBar = 16, recording = recording, playStep = { step }, playSongStep = { step }),
                        List(16) { Channel() }, emptyList(),
                        AutomationActions(
                            setPoint = { i, u, v -> lanes.value = lanes.value.mapIndexed { k, l -> if (k == i) l.withPoint(u, v, 0) else l } },
                            setSongPoint = { i, u, v -> lanes.value = lanes.value.mapIndexed { k, l -> if (k == i) l.withSongPoint(u, v) else l } },
                            edit = { i, _, t -> lanes.value = lanes.value.mapIndexed { k, l -> if (k == i) t(l, Project()) else l } },
                        ),
                    )
                }
            }
        }
        compose.waitForIdle()
    }

    private fun songPoints() = lanes.value[0].songValues.withIndex().filter { it.value != null }.map { it.index }
    private fun loopPoints() = lanes.value[0].valuesFor(0).withIndex().filter { it.value != null }.map { it.index }

    private fun doubleTouch(tag: String, x: (Int) -> Float, y: Float) {
        compose.onNodeWithTag(tag).performScrollTo().performTouchInput { doubleClick(Offset(x(width), height * y)) }
        compose.mainClock.advanceTimeBy(600)
        compose.waitForIdle()
    }

    private fun songLane(vararg points: Pair<Int, Float>) =
        points.fold(AutomationLane(target, mode = AutomationLane.SONG)) { l, (u, v) -> l.withSongPoint(u, v) }

    private fun songTag() = "song_lane_${target.pack()}"
    private fun loopTag() = "lane_${target.pack()}"

    /** V1-122, a remix: its tracks are tall, the volume is before them. */
    @Test
    fun v1_122_theVolumeShowsOnARemix() {
        compose.setContent {
            PocketStudioTheme {
                Box(Modifier.fillMaxSize()) {
                    MixerScreen(
                        Project().mixer.channels, { FloatArray(NativeEngine.METERS) }, MixerActions(),
                        automation = AutomationUi(lanes = listOf(AutomationLane(AutoTarget(AutoTarget.VOLUME, 0)))),
                        songTracks = { Box(Modifier.fillMaxWidth().height(1200.dp)) },
                    )
                }
            }
        }
        compose.waitForIdle()
        compose.onNodeWithTag("master_gain").assertIsDisplayed()
    }

    /** V2-127: a song's 32 bars over two windows of 16: a finger just left of bar 6's handle still takes bar 6's point. */
    @Test
    fun v2_127_aDoubleTouchBesideASongPointTakesItAway() {
        card(songLane(5 to 0.5f, 12 to 0.5f), songBars = 16)
        doubleTouch(songTag(), { w -> w * 4.8f / 16f }, 0.5f)
        assertEquals(listOf(12), songPoints())
    }

    /** On the right of the handle: the same point. */
    @Test
    fun v2_127_aDoubleTouchRightOfASongPointTakesItAway() {
        card(songLane(5 to 0.5f, 12 to 0.5f), songBars = 16)
        doubleTouch(songTag(), { w -> w * 5.2f / 16f }, 0.5f)
        assertEquals(listOf(12), songPoints())
    }

    /** Two neighbours: the one under the finger goes, not the one of the cell. */
    @Test
    fun v2_127_ofTwoNeighboursTheOneUnderTheFingerGoes() {
        card(songLane(4 to 0.9f, 5 to 0.2f), songBars = 16)
        doubleTouch(songTag(), { w -> w * 4.9f / 16f }, 0.8f)
        assertEquals(listOf(4), songPoints())
    }

    /** A loop: a finger just out of the bar's cell takes that bar. */
    @Test
    fun v2_127_aDoubleTouchBesideALoopPointTakesItAway() {
        card(AutomationLane(target).withPoint(5, 0.5f, 0).withPoint(12, 0.5f, 0))
        doubleTouch(loopTag(), { w -> w * 4.9f / 16f }, 0.7f)
        assertEquals(listOf(12), loopPoints())
    }

    /** Its own cell first: the neighbour stays. */
    @Test
    fun v2_127_aLoopPointInItsOwnCellGoesFirst() {
        card(AutomationLane(target).withPoint(4, 0.5f, 0).withPoint(5, 0.5f, 0))
        doubleTouch(loopTag(), { w -> w * 4.9f / 16f }, 0.7f)
        assertEquals(listOf(5), loopPoints())
    }

    /** Far from every point: nothing goes. */
    @Test
    fun v2_127_aDoubleTouchFarFromEveryPointTakesNothing() {
        card(songLane(2 to 0.5f, 14 to 0.5f), songBars = 16)
        doubleTouch(songTag(), { w -> w * 8f / 16f }, 0.5f)
        assertEquals(listOf(2, 14), songPoints())
    }

    /** V2-115: said before a volume is touched, not only by the refusal. */
    @Test
    fun v2_115_theRecordingCardSaysTheVolumeWantsTheWholeSong() {
        card(AutomationLane(target), recording = true)
        said("volume", "tout le morceau")
    }

    /** Without a song a volume records on the loop as any setting: nothing to warn of. */
    @Test
    fun v2_115_withoutASongNothingIsAskedOfTheVolume() {
        card(AutomationLane(target), recording = true, songBars = 0)
        assertTrue(texts().none { "tout le morceau" in it })
    }

    private fun window() = texts().single { it.startsWith("mes. ") }

    /** V2-128: moved by hand while it plays, the curve stays; it follows again once stopped and played anew. */
    @Test
    fun v2_128_theCurveMovedByHandWhilePlayingStays() {
        card(songLane(5 to 0.5f), songBars = 64)
        val home = window()
        step = 0
        compose.waitForIdle()
        compose.onNodeWithTag("auto_right_0").performScrollTo().performClick()
        compose.waitForIdle()
        val moved = window()
        assertTrue("the arrow moves the window", moved != home)
        repeat(3) { step += 4; compose.waitForIdle() }
        assertEquals("the curve stays where the hand put it", moved, window())
    }

    /** What is wanted stays: untouched, the window follows the music, also after a move made while stopped. */
    @Test
    fun v2_128_untouchedTheCurveStillFollows() {
        card(songLane(5 to 0.5f), songBars = 64)
        val home = window()
        compose.onNodeWithTag("auto_right_0").performScrollTo().performClick()
        compose.waitForIdle()
        step = 0
        compose.waitForIdle()
        assertEquals("moved while stopped: the play brings it back", home, window())
        compose.onNodeWithTag("auto_right_0").performClick()
        compose.waitForIdle()
        step = -1
        compose.waitForIdle()
        step = 1
        compose.waitForIdle()
        assertEquals("played anew: it follows", home, window())
    }

    /** V2-073. */
    @Test
    @Config(qualifiers = "w360dp-h800dp-port-hdpi")
    fun v2_073_theSimpleMixSaysTheVibesAreInPro() {
        compose.setContent { PocketStudioTheme { SimpleMixScreen(SimpleMixUi("Essai", emptyList(), emptyMap(), 0f, false, null, null), { FloatArray(64) }, { FloatArray(8) }, SimpleMixActions()) } }
        compose.waitForIdle()
        said("ambiances", "Pro")
    }

    private fun picker(chain: List<Insert>) {
        compose.setContent {
            PocketStudioTheme { Column(Modifier.verticalScroll(rememberScrollState())) { EffectsBox(1, Channel(inserts = chain), MixerActions()) } }
        }
        compose.onNodeWithTag("fx_add_1").performScrollTo().performClick()
        compose.waitForIdle()
    }

    /** V2-074: the last place taken, a hole before it. */
    @Test
    fun v2_074_theLastPlaceTakenThePickerNamesTheFirstFreeOne() {
        picker(List(Mixer.INSERTS) { if (it == Mixer.INSERTS - 1) Insert.of(EffectType.CHORUS) else Insert() })
        said("première place libre")
    }

    /** The others keep their sentence: after the last one, in order. */
    @Test
    fun v2_074_otherwiseTheyStillGoAfterTheLast() {
        picker(List(Mixer.INSERTS) { if (it == 0) Insert.of(EffectType.CHORUS) else Insert() })
        said("à la suite, dans l'ordre")
    }

    /** V2-029. */
    @Test
    fun v2_029_thePadsSentenceSaysToStartFromTheDot() {
        compose.setContent { PocketStudioTheme { Column(Modifier.verticalScroll(rememberScrollState())) { QuickFxPanel(1, Channel(), MixerActions().quick) } } }
        compose.waitForIdle()
        said("point", "glisse")
    }
}
