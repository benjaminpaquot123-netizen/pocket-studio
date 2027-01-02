package com.pocketstudio.app.human

import android.app.Application
import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTouchInput
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.TestScreens
import com.pocketstudio.app.live.LiveActions
import com.pocketstudio.app.live.LiveScreen
import com.pocketstudio.app.live.LiveScreenUi
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.app.remix.RemixActions
import com.pocketstudio.app.remix.RemixScreen
import com.pocketstudio.app.remix.RemixUi
import com.pocketstudio.app.remix.SeparationState
import com.pocketstudio.app.remix.SongInfo
import com.pocketstudio.app.remix.StemBoardUi
import com.pocketstudio.app.remix.StemPeakSource
import com.pocketstudio.app.remix.StemPeaks
import com.pocketstudio.app.remix.StemSet
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.app.synth.PianoRoll
import com.pocketstudio.app.synth.PianoRollActions
import com.pocketstudio.app.ui.GestureBudget
import com.pocketstudio.app.ui.liveActionsOf
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.Harmony
import com.pocketstudio.model.Note
import com.pocketstudio.model.NoteClip
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectStore
import com.pocketstudio.model.Remix
import com.pocketstudio.model.RemixCell
import com.pocketstudio.model.Scene
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.allScenes
import com.pocketstudio.model.cellHasContent
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.time.Duration
import kotlin.coroutines.EmptyCoroutineContext

/**
 * LOT-AUDIT-2-2: the « ≤ 3 touchers » rule (docs/audits/CARTE-FONCTIONS.md) checked for the four functions audit 2
 * left unchecked, each from the screen it lives on, on a small phone: copying a brick (Live), launching a Remix
 * cell (Live), opening the cut of a song already in the project (Remix), writing a chord (the notes' grid).
 * Each one also proves its result, so a gesture that does nothing does not pass.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp-xxhdpi")
class HumanThreeTouchesTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val app: Application = ApplicationProvider.getApplicationContext()
    private val screens = TestScreens()

    @After
    fun end() = screens.closeAll()

    private fun idle() = repeat(6) { shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50)); compose.waitForIdle() }

    @Test
    fun copyingABrickIsThreeTouches() {
        val p = Project(
            name = "Cases",
            scenes = listOf(Scene("A", DrumPattern().toggle(0, 0).toggle(0, 8)), Scene("B")),
            scene = 0, drums = DrumPattern().toggle(0, 0).toggle(0, 8),
        ).sanitized()
        val id = "touches-" + System.nanoTime()
        ProjectStore(File(app.filesDir, "projects")).save(id, p)
        CurrentProject.set(app, id)
        val vm = screens.open { RhythmViewModel(app) }
        compose.setContent {
            val project by vm.project.collectAsState()
            PocketStudioTheme { LiveScreen(LiveScreenUi(project), liveActionsOf(vm)) }
        }
        idle()
        val g = GestureBudget(compose, "Copier une brique")
        g.tap("live_pad_${SongPart.DRUMS}_1")
        g.tap("live_cell_copy")
        g.tap("live_pad_${SongPart.DRUMS}_0")
        idle()
        g.assertWithin(3)
        assertTrue("« Copier une brique »: brick B's drums still empty after ${g.describe()}", vm.project.value.cellHasContent(SongPart.DRUMS, 1))
        assertEquals(vm.project.value.allScenes[0].drums.lanes[0].hits, vm.project.value.allScenes[1].drums.lanes[0].hits)
    }

    @Test
    fun launchingARemixCellIsOneTouch() {
        val p = Project(
            tempoBpm = 113.0, drums = DrumPattern().toggle(0, 0),
            scenes = listOf(Scene("A", DrumPattern().toggle(0, 0)), Scene("B", DrumPattern().toggle(0, 0))),
            remix = Remix("s", "Chanson", songBpm = 113.0, seconds = 180.0, cells = listOf(RemixCell(1, "v.wav", "Voix", 2, 113.0, 3, 42.0))),
        ).sanitized()
        var launched: Pair<String, Int>? = null
        compose.setContent { PocketStudioTheme { LiveScreen(LiveScreenUi(p), LiveActions(press = { k, s -> if (k != null) launched = k to s; k != null }, launchPad = { k, s -> launched = k to s })) } }
        idle()
        val g = GestureBudget(compose, "Lancer une case Remix")
        g.tap("live_pad_${SongPart.REMIX}_1")
        g.assertWithin(1)
        assertEquals("« Lancer une case Remix »: after ${g.describe()}", SongPart.REMIX to 1, launched)
    }

    @Test
    fun openingTheCutOfASongInTheProjectIsOneTouch() {
        val song = StemSet(File("/tmp/stems/touches"), "Ma chanson", 40.0, 1L, SongInfo(bpm = 120.0))
        val board = StemBoardUi(
            song.id, song.name, 48_000L * 40, 120.0, 0.0,
            StemPeakSource { StemPeaks.of(48_000L * 40, 2) { _, c -> FloatArray(c * 2) } },
            peaksContext = EmptyCoroutineContext,
        )
        compose.setContent {
            PocketStudioTheme {
                RemixScreen(RemixUi(true, SeparationState.Idle, listOf(song), remix = Remix(setId = song.id, name = song.name, songBpm = 120.0), board = board), RemixActions())
            }
        }
        idle()
        val g = GestureBudget(compose, "Découper la chanson")
        g.tap("remix_cut_thumb")
        idle()
        g.assertWithin(1)
        compose.onNodeWithTag("cut_screen").assertExists("« Découper la chanson »: no cut screen after ${g.describe()}")
    }

    @Test
    fun writingAChordIsTwoTouches() {
        val t = NoteClip.TICKS_PER_STEP
        val chord = listOf(Note(0, 16 * t, 53), Note(0, 16 * t, 56), Note(0, 16 * t, 60))
        var clip by mutableStateOf(NoteClip(steps = 64))
        compose.setContent {
            PocketStudioTheme {
                PianoRoll(clip, emptyList(), -1, PianoRollActions(add = { clip = clip.copy(notes = clip.notes + it) }, replaceClip = { c, _ -> clip = c }),
                    harmony = Harmony(), hints = chord)
            }
        }
        idle()
        val g = GestureBudget(compose, "Écrire un accord")
        g.tap("chord_mode")
        idle()
        fun seen(tag: String) = compose.onNodeWithTag(tag, useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
        compose.onNodeWithTag("piano_roll").performTouchInput { click(Offset(20f, seen("roll_key_53").center.y - seen("piano_roll").top)) }
        g.count("touch the dotted chord")
        idle()
        g.assertWithin(2)
        assertEquals("« Écrire un accord »: after ${g.describe()}", chord.map { it.pitch }.toSet(), clip.notes.map { it.pitch }.toSet())
    }
}
