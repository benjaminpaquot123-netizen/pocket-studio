package com.pocketstudio.app.rhythm

import android.app.Application
import androidx.activity.ComponentActivity
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import com.github.takahirom.roborazzi.captureRoboImage
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.ui.SimpleTrack
import com.pocketstudio.app.ui.SimpleTracksActions
import com.pocketstudio.app.ui.SimpleTracksCard
import com.pocketstudio.model.SongPart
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
 * Lot C02, CMA-87 (« Mes deux pistes de voix ont des noms différents et « Changer le son » n'est pas
 * proposé pour un enregistrement micro »).
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class C02VoiceTrackTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val app: Application = ApplicationProvider.getApplicationContext()

    private fun freshVm(): RhythmViewModel {
        File(app.filesDir, "projects").deleteRecursively()
        return RhythmViewModel(app)
    }

    @Test
    fun twoVoiceTracksNeverShareAName() {
        val vm = freshVm()
        vm.micTakeTrack()
        vm.cancelAudioRecording()
        vm.addAudioTrack()
        vm.addAudioTrack()
        val first = vm.project.value.audioTracks.first().id
        vm.removeAudioTrack(first)
        vm.addAudioTrack()
        val names = vm.project.value.audioTracks.map { it.name }
        assertEquals("every voice track has its own name: $names", names.size, names.toSet().size)
    }

    @Test
    fun aMicrophoneTrackOffersToOpenItNotToChangeItsSound() {
        val key = SongPart.audio(0)
        val changed = mutableListOf<String>()
        val voice = SimpleTrack(key, 12, "Voix", Color.Red, 0.8f, mute = false, solo = false, deletable = true)
        compose.setContent { PocketStudioTheme { SimpleTracksCard(listOf(voice), SimpleTracksActions(changeSound = { changed += it })) } }
        compose.waitForIdle()
        // Looked at by the lot (whole card): build/outputs/roborazzi/c02_voice_row.png.
        compose.onRoot().captureRoboImage("build/outputs/roborazzi/c02_voice_row.png")
        val row = compose.onNodeWithTag("simple_track_$key").fetchSemanticsNode()
        val texts = mutableListOf<String>()
        fun walk(n: androidx.compose.ui.semantics.SemanticsNode) {
            n.config.getOrNull(SemanticsProperties.Text)?.forEach { texts += it.text }
            n.config.getOrNull(SemanticsActions.OnClick)?.label?.let { texts += it }
            n.children.forEach(::walk)
        }
        walk(row)
        assertTrue("no « Changer le son » on a microphone track: $texts", texts.none { it.contains("Changer le son") })
        assertTrue("the row says it opens the track: $texts", texts.any { it == "Ouvrir la piste" })
        compose.onNodeWithTag("simple_volume_$key").performClick()
        compose.waitForIdle()
        val sheet = mutableListOf<String>()
        compose.onAllNodes(androidx.compose.ui.test.isRoot(), useUnmergedTree = true).fetchSemanticsNodes().forEach { r ->
            fun w(n: androidx.compose.ui.semantics.SemanticsNode) { n.config.getOrNull(SemanticsProperties.Text)?.forEach { sheet += it.text }; n.children.forEach(::w) }
            w(r)
        }
        assertTrue("the microphone track's sheet opened and offers to open the track: $sheet", sheet.count { it.trim() == "Ouvrir la piste" } >= 2)
        assertTrue("no « Changer le son » in the microphone track's sheet: $sheet", sheet.none { it.contains("Changer le son") })
    }
}
