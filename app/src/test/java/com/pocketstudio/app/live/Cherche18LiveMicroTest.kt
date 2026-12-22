package com.pocketstudio.app.live

import android.Manifest
import android.app.Application
import android.content.pm.PackageManager
import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.human.BenchEngine
import com.pocketstudio.app.nav.AppHarness
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.SongPart
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.time.Duration

/** CHERCHE-18, zone live: red proofs on the microphone of an audio cell (refused, and what the phone is told). */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class Cherche18LiveMicroTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()
    private val h = AppHarness(compose)

    @After
    fun back() {
        if (h.vm.cellRecording.value != null) h.vm.cancelCellRecording()
        if (h.vm.transport.value.playing) h.vm.togglePlay()
        compose.waitForIdle()
        NativeEngine.sink = null
        h.finish()
    }

    private fun idle() { shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50)); compose.waitForIdle() }

    /** The app on its Live page, « Jouer et enregistrer ici » touched on an empty audio cell; [granted]: the phone's answer. */
    private fun ask(granted: Boolean): String {
        NativeEngine.sink = BenchEngine()
        h.start { toggleHit(0, 0); addAudioTrack() }
        val key = SongPart.audio(h.vm.project.value.audioTracks.first().id)
        h.vm.cellMicForTest = Pcm(FloatArray(4800) { 0.2f }, 1, 48_000) to 0.0
        shadowOf(h.app as Application).denyPermissions(Manifest.permission.RECORD_AUDIO)
        compose.onNodeWithTag("tab_Live").performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("live_pad_${key}_0").performClick()
        compose.onNodeWithTag("live_cell_record").performClick()
        compose.waitForIdle()
        val asked = shadowOf(compose.activity).lastRequestedPermission
        assertTrue("the microphone is asked for", Manifest.permission.RECORD_AUDIO in asked.requestedPermissions)
        if (granted) shadowOf(h.app as Application).grantPermissions(Manifest.permission.RECORD_AUDIO)
        compose.runOnIdle {
            @Suppress("DEPRECATION")
            compose.activity.onRequestPermissionsResult(
                asked.requestCode, asked.requestedPermissions,
                IntArray(asked.requestedPermissions.size) { if (granted) PackageManager.PERMISSION_GRANTED else PackageManager.PERMISSION_DENIED },
            )
        }
        idle()
        return key
    }

    /** Witness: the microphone granted, the cell records. */
    @Test
    fun grantedTheCellRecords() {
        val key = ask(granted = true)
        assertEquals(CellRecording(key, 0), h.vm.cellRecording.value)
    }

    /** Refused: the page says so, as the six other microphone buttons do. */
    @Test
    fun refusedThePageSaysSo() {
        ask(granted = false)
        assertNull(h.vm.cellRecording.value)
        val said = compose.onAllNodes(hasText("micro est refusé", substring = true), useUnmergedTree = true).fetchSemanticsNodes().size
        assertTrue("nothing said once the microphone is refused", said > 0 || h.vm.notice.value != null)
    }

    /** An audio cell records the microphone: the playback service is told, as for an audio track's take. */
    @Test
    fun thePhoneIsToldTheCellUsesTheMicrophone() {
        ask(granted = true)
        repeat(5) { idle() }
        assertTrue("the cell records", h.vm.cellRecording.value != null)
        assertTrue("the playback service does not know the microphone is used", h.vm.playbackShownForTest.microphone)
    }
}
