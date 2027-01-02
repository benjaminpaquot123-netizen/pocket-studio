package com.pocketstudio.app.session

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.dp
import com.pocketstudio.model.AudioClip
import com.pocketstudio.model.AudioTrack
import com.pocketstudio.model.AutomationLane
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.Project
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.audioSpans
import com.pocketstudio.model.fadeIn
import com.pocketstudio.model.fadeOut
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Lot P-17, S-n7-6: « Un fondu se voit sur le bloc même si j'ai retouché sa courbe, ou sur une prise en boucle. » */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w360dp-h780dp-xxhdpi")
class P17FadeShownTest {
    @get:Rule val compose = createComposeRule()

    private val project = mutableStateOf(Project())

    /** The columns (in dp; a bar is 40) of the row's blocks drawn differently in [after] than in [before]. */
    private fun changed(before: Project, after: Project, row: (Project) -> TimelineRow): List<Int> {
        project.value = before
        compose.setContent {
            PocketStudioTheme {
                val p = project.value
                Box(Modifier.height(780.dp)) { TimelineScreen(TimelineUi(p, listOf(row(p))), TimelineActions(), barDp = 40.dp, embedded = true) }
            }
        }
        fun shot() = compose.waitForIdle().let { compose.onNodeWithTag("timeline_grid").captureToImage().asAndroidBitmap() }
        val a = shot()
        project.value = after
        val b = shot()
        assertEquals(a.width, b.width)
        // The first row alone: the fade's own curve shows lower down.
        val h = minOf(a.height, b.height, 56 * 3)
        return (0 until a.width).filter { x -> (0 until h).any { y -> a.getPixel(x, y) != b.getPixel(x, y) } }.map { it / 3 }.distinct()
    }

    // Three parts of four bars (160 dp each).
    private val song = Project(tempoBpm = 120.0, drums = DrumPattern(), song = List(3) { SongPart(0, 4) }).sanitized()
    private val drums = { _: Project -> TimelineRow(SongPart.DRUMS, "Batterie", Color.Red) }

    /** The song's volume curve with its points changed by [touch], as a finger on it would. */
    private fun Project.touched(touch: (MutableList<Float?>) -> Unit): Project = copy(
        automation = automation.map { l -> if (l.mode == AutomationLane.SONG) l.copy(songValues = l.songValues.toMutableList().also(touch)) else l },
    )

    @Test
    fun aFadeOutWhoseEndWasRaisedStillShows() {
        val out = song.fadeOut(1).touched { v -> v.indices.forEach { if ((v[it] ?: 1f) < 0.1f) v[it] = 0.2f } }
        val x = changed(song, out, drums)
        assertTrue("$x", x.size > 30 && x.first() >= 160 && x.last() <= 320)
    }

    @Test
    fun aFadeInWhoseEndsWereMovedStillShows() {
        val x = changed(song, song.fadeIn(0).touched { v -> v[0] = 0.1f; v.indices.last { (v[it] ?: 0f) > 0.9f }.let { v[it] = 0.9f } }, drums)
        assertTrue("$x", x.size > 30 && x.first() < 5 && x.last() <= 160)
    }

    /** A small move of the volume is no fade. */
    @Test
    fun aSmallMoveOfTheVolumeIsNoFade() {
        val x = changed(song, song.fadeOut(1).touched { v -> v.indices.forEach { if ((v[it] ?: 1f) < 0.1f) v[it] = 0.8f } }, drums)
        assertEquals(emptyList<Int>(), x)
    }

    // ---- A looped take: two parts of four bars, the take back every bar (40 dp), at 120 BPM a bar lasts 2 s.

    private fun looped(clip: AudioClip) = Project(tempoBpm = 120.0, drums = DrumPattern(), song = List(2) { SongPart(0, 4) }, audioTracks = listOf(AudioTrack(0, "Voix", clip = clip))).sanitized()
    private val voice = { p: Project -> TimelineRow(SongPart.audio(0), "Voix", Color.Blue, spans = p.audioSpans(0)) }
    /** The bars changed; the screen shows six of the eight. */
    private fun bars(x: List<Int>) = x.map { it / 40 }.distinct()

    /** 1.5 s of sound in its 2 s loop. */
    @Test
    fun aLoopedTakesFadesShowAtEachTurn() {
        val take = AudioClip("voix.wav", "Voix", seconds = 1.5, loopSteps = 16, fadeOut = 0f)
        val x = changed(looped(take), looped(take.copy(fadeOut = 1f)), voice)
        assertTrue("$x", bars(x).containsAll((0..3).toList()) && x.none { it % 40 in 32..37 })
    }

    /** 2.5 s of sound cut by its 2 s loop: the fade begins at 1 s and is heard until the cut. */
    @Test
    fun aFadeBegunBeforeTheLoopsCutShows() {
        val take = AudioClip("voix.wav", "Voix", seconds = 2.5, loopSteps = 16, fadeOut = 0f)
        val x = changed(looped(take), looped(take.copy(fadeOut = 1.5f)), voice)
        assertTrue("$x", bars(x).containsAll((0..3).toList()) && x.none { it % 40 in 3..17 })
    }

    /** The cut comes first: nothing of the fade is heard. */
    @Test
    fun aFadeAfterTheLoopsCutDoesNotShow() {
        val take = AudioClip("voix.wav", "Voix", seconds = 3.0, loopSteps = 16, fadeOut = 0f)
        assertEquals(emptyList<Int>(), changed(looped(take), looped(take.copy(fadeOut = 0.5f)), voice))
    }

    /** A finger drew a point of the rise and its loud end: the one before the end stands a little over it. */
    @Test
    fun aFadeInWithAPointOverItsLoudEndStillShows() {
        val x = changed(song, song.fadeIn(0).touched { v -> v[2] = 0.8f; v[3] = 0.65f }, drums)
        assertTrue("$x", x.size > 30 && x.first() < 5 && x.last() <= 160)
    }
}
