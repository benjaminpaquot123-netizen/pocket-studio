package com.pocketstudio.app.audiotracks

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.pocketstudio.app.rhythm.AudioRecordingUi
import com.pocketstudio.model.AudioClip
import com.pocketstudio.model.AudioTrack
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Lot T18-04, « Pistes audio »: what must be in sight, and the trim handles under the wave they trim. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)  // real letters: their widths decide the lines
@Config(qualifiers = "w360dp-h780dp")
class T1804RecordInSightTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val ui = mutableStateOf(AudioTracksUi(emptyList()))

    /** The page alone, in the room the app's bars leave it on a phone 360 dp wide. */
    private fun show(first: AudioTracksUi, fontScale: Float = 1f, high: Int = 480, direction: LayoutDirection = LayoutDirection.Ltr, actions: AudioTracksActions = AudioTracksActions()) {
        ui.value = first
        compose.setContent {
            val density = LocalDensity.current.density
            CompositionLocalProvider(LocalLayoutDirection provides direction, LocalDensity provides Density(density, fontScale)) {
                PocketStudioTheme { Box(Modifier.size(360.dp, high.dp).testTag("page")) { AudioTracksScreen(ui.value, actions) } }
            }
        }
        compose.waitForIdle()
    }

    private fun whole(tag: String) {
        val page = compose.onNodeWithTag("page").getUnclippedBoundsInRoot()
        val b = compose.onNodeWithTag(tag).getUnclippedBoundsInRoot()
        assertTrue("$tag at ${b.top}..${b.bottom}, the page shows ${page.top}..${page.bottom}", b.top >= page.top && b.bottom <= page.bottom)
    }

    private fun empty(rec: AudioRecordingUi? = null) = AudioTracksUi(listOf(AudioTrack(0, "Voix")), recording = rec, sceneTitle = "Refrain", songParts = listOf("Intro", "Refrain"))

    private fun recording(waiting: Boolean) = AudioRecordingUi(0, waiting = waiting, seconds = 3f, beatsLeft = 4)

    // V2-063: « Pendant une prise au micro, « Arrêter et garder » est visible en entier sans défiler, même en grands caractères. »

    @Test
    fun stopAndKeepIsWholeDuringATake() { show(empty(recording(false)), high = 300); whole("audio_stop") }

    @Test
    fun stopAndKeepIsWholeInBigLetters() { show(empty(recording(false)), fontScale = 2f); whole("audio_stop") }

    /** T17-25: it does not move under the finger when the count-in ends. */
    @Test
    fun control_itStaysPutWhenTheTakeStarts() {
        show(empty(recording(true)), fontScale = 2f)
        val before = compose.onNodeWithTag("audio_stop").getUnclippedBoundsInRoot()
        ui.value = empty(recording(false))
        compose.waitForIdle()
        assertEquals(before, compose.onNodeWithTag("audio_stop").getUnclippedBoundsInRoot())
    }

    // V2-071: « J'ouvre une piste audio vide : « Enregistrer » est visible en entier sans défiler, même en grande police. »

    @Test
    fun recordIsWholeOnAnEmptyTrack() { show(empty(), high = 300); whole("audio_record_0") }

    @Test
    fun recordIsWholeOnAnEmptyTrackInBigLetters() { show(empty(), fontScale = 2f); whole("audio_record_0") }

    @Test
    fun recordIsWholeWithNoTrackInBigLetters() {
        show(AudioTracksUi(emptyList()), fontScale = 2f, high = 400, actions = AudioTracksActions(recordNew = {}))
        whole("audio_record_new")
    }

    /** The fresh review: « + Piste audio » under a track that has its take. */
    private fun recordOnATrackAdded(fontScale: Float) {
        val sung = AudioTrack(0, "Voix", clip = AudioClip("a.wav", "Prise 12:00", seconds = 8.0, take = 1))
        show(AudioTracksUi(listOf(sung)), fontScale = fontScale)
        ui.value = AudioTracksUi(listOf(sung, AudioTrack(1, "Guitare")))
        compose.waitForIdle()
        whole("audio_record_1")
    }

    @Test
    fun recordIsWholeOnATrackAddedUnderAnother() = recordOnATrackAdded(1f)

    @Test
    fun recordIsWholeOnATrackAddedInBigLetters() = recordOnATrackAdded(2f)

    /** The second fresh review: « Enregistrer » with no empty track makes one and starts its take: « Arrêter et garder » stays. */
    private fun stopOnATrackMadeByItsTake(before: List<AudioTrack>, trackFirst: Boolean) {
        val made = before + AudioTrack(before.size, "Voix 2")
        show(AudioTracksUi(before), fontScale = 2f)
        if (trackFirst) { ui.value = AudioTracksUi(made); compose.waitForIdle() }
        ui.value = AudioTracksUi(made, recording = AudioRecordingUi(before.size, waiting = true, seconds = 0f, beatsLeft = 4))
        compose.waitForIdle()
        whole("audio_stop")
    }

    private val sungTrack = AudioTrack(0, "Voix", clip = AudioClip("a.wav", "Prise 12:00", seconds = 8.0, take = 1))

    @Test
    fun stopIsWholeOnTheFirstTrackMadeByItsTake() = stopOnATrackMadeByItsTake(emptyList(), trackFirst = false)

    @Test
    fun stopIsWholeOnATrackMadeByItsTakeUnderAnother() = stopOnATrackMadeByItsTake(listOf(sungTrack), trackFirst = false)

    @Test
    fun stopIsWholeWhenTheTrackComesJustBeforeItsTake() = stopOnATrackMadeByItsTake(listOf(sungTrack), trackFirst = true)

    /** Where the take goes stays on the page, one scroll away, and still says it. */
    @Test
    fun control_whereToRecordIsStillThere() {
        show(empty(), fontScale = 2f)
        compose.onNodeWithTag("audio_target_scene").performScrollTo()
        compose.onNodeWithTag("audio_target_song").performScrollTo()
    }

    // V2-050: « En arabe, la poignée gauche est sous la gauche de l'onde ; « Garder la sélection » garde la zone colorée. »

    /** The left handle dragged inwards, then « Garder la sélection »: what is asked to be kept (parts of the clip). */
    private fun keptAfterDraggingTheLeftHandle(direction: LayoutDirection): Pair<Float, Float> {
        val kept = ArrayList<Pair<Float, Float>>()
        val clip = AudioClip("a.wav", "Prise 12:00", seconds = 8.0, take = 1)
        show(AudioTracksUi(listOf(AudioTrack(0, "Voix", clip = clip))), high = 760, direction = direction, actions = AudioTracksActions(trim = { _, from, to -> kept += Pair(from, to) }))
        compose.onNodeWithTag("audio_trim_0").performScrollTo().performTouchInput {
            down(androidx.compose.ui.geometry.Offset(12f, centerY))
            moveTo(androidx.compose.ui.geometry.Offset(width * 0.2f, centerY)); moveTo(androidx.compose.ui.geometry.Offset(width * 0.5f, centerY))
            up()
        }
        compose.waitForIdle()
        compose.onNodeWithText("Garder la sélection").performScrollTo().performTouchInput { down(center); up() }
        compose.waitForIdle()
        return kept.single()
    }

    @Test
    fun theLeftHandleTrimsTheLeftOfTheWaveInArabic() {
        val (from, to) = keptAfterDraggingTheLeftHandle(LayoutDirection.Rtl)
        assertTrue("kept $from..$to", from > to * 0.25f && to > 0.9f)
    }

    @Test
    fun control_theLeftHandleInFrench() {
        val (from, to) = keptAfterDraggingTheLeftHandle(LayoutDirection.Ltr)
        assertTrue("kept $from..$to", from > to * 0.25f && to > 0.9f)
    }
}
