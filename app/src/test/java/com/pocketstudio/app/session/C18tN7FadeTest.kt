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

/**
 * Lot C18T-N7, V1-173: « Un fondu réglé dans la feuille d'une partie, ou sur une piste audio, se voit sur son bloc dans
 * la ligne du temps, comme celui d'une piste séparée. »
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w360dp-h780dp-xxhdpi")
class C18tN7FadeTest {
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

    // ---- A part's fade (its sheet): on the blocks of its tracks, on that part only.

    private val song = Project(tempoBpm = 120.0, drums = DrumPattern(), song = List(3) { SongPart(0, 2) }).sanitized()
    private val drums = { _: Project -> TimelineRow(SongPart.DRUMS, "Batterie", Color.Red) }

    @Test
    fun aPartsFadeInShowsOnItsBlock() {
        val x = changed(song, song.fadeIn(0), drums)
        assertTrue("$x", x.size > 30 && x.first() < 5 && x.last() <= 80)
    }

    @Test
    fun aPartsFadeOutShowsOnItsBlock() {
        val x = changed(song, song.fadeOut(1), drums)
        assertTrue("$x", x.size > 30 && x.first() >= 80 && x.last() <= 160)
    }

    @Test
    fun aOneBarPartsFadeShowsToo() {
        val one = song.copy(song = List(3) { SongPart(0, 1) })
        val x = changed(one, one.fadeOut(1), drums)
        assertTrue("$x", x.size > 15 && x.first() >= 40 && x.last() <= 80)
    }

    // ---- An audio track's own fade.

    private fun audio(clip: AudioClip) = Project(tempoBpm = 120.0, drums = DrumPattern(), song = List(2) { SongPart(0, 4) }, audioTracks = listOf(AudioTrack(0, "Voix", clip = clip))).sanitized()
    private val voice = { p: Project -> TimelineRow(SongPart.audio(0), "Voix", Color.Blue, spans = p.audioSpans(0)) }

    // Eight bars of song (320 dp); the take: 8 s from the song's start, four bars.
    private val sung = AudioClip("voix.wav", "Voix", seconds = 10.0, song = true)

    @Test
    fun aTakesFadesShowWhereItStartsAndEnds() {
        val x = changed(audio(sung), audio(sung.copy(fadeIn = 2f)), voice)
        assertTrue("$x", x.size > 25 && x.first() < 5 && x.last() <= 41)
    }

    /** It ends a bar into the second part: its fade out is there, and only there. */
    @Test
    fun aTakesFadeOutShowsInThePartItEndsIn() {
        val x = changed(audio(sung), audio(sung.copy(fadeOut = 2f)), voice)
        assertTrue("$x", x.size > 25 && x.first() >= 158 && x.last() in 190..201)
    }

    /** The usual hundredth of a second against clicks is not a fade to show. */
    @Test
    fun theFadeAgainstClicksIsNotShown() {
        val x = changed(audio(sung.copy(fadeOut = 0f)), audio(sung), voice)
        assertTrue("$x", x.isEmpty())
    }
}
