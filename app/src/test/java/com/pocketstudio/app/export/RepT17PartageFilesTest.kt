package com.pocketstudio.app.export

import android.content.Intent
import android.media.AudioManager
import android.media.MediaPlayer
import android.net.Uri
import android.os.Looper
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.pocketstudio.app.mixer.MixerActions
import com.pocketstudio.app.mixer.MixerScreen
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.Project
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowMediaPlayer
import org.robolectric.shadows.util.DataSource

/** Lot REP-T17-PARTAGE: « Mes fichiers » says its three folders, plays a sound before it is sent, and gives the Mix back where it was. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp-xxhdpi")
class RepT17PartageFilesTest {
    @get:Rule
    val compose = createComposeRule()

    private val players = ArrayList<MediaPlayer>()

    @Before
    fun setUp() {
        I18n.lang = Lang.FR
        for (id in 1..3) ShadowMediaPlayer.addMediaInfo(DataSource.toDataSource(RuntimeEnvironment.getApplication(), uri(id)), ShadowMediaPlayer.MediaInfo(5_000, 0))
        ShadowMediaPlayer.setCreateListener { player, _ -> players += player }
    }

    @After
    fun back() {
        I18n.lang = Lang.FR
        ShadowMediaPlayer.setCreateListener(null)
        ShadowMediaPlayer.resetStaticState()
    }

    private fun uri(id: Int) = Uri.parse("content://media/external/audio/media/$id")
    private fun sound(id: Int) = MyExport("Mon-tube-$id.m4a", uri(id), 1_200_000, 1_797_000_000L + id, "audio/mp4")
    private fun playing() = players.filter { p -> shadowOf(p).state == ShadowMediaPlayer.State.STARTED }

    // T17-139: the empty list names the three folders, as the full one does.
    @Test
    fun theEmptyListNamesTheThreeFolders() {
        compose.setContent { PocketStudioTheme { MyExportsDialog(shown = emptyList()) {} } }
        val said = compose.onNodeWithTag("my_exports_empty").fetchSemanticsNode().config[SemanticsProperties.Text].joinToString { it.text }
        for (folder in listOf("Musique", "Films", "Documents")) assertTrue("$folder: $said", "$folder › BenStudio" in said)
    }

    // T17-101: a touch plays the sound, another one stops it.
    @Test
    fun aSoundIsHeardBeforeItIsSent() {
        compose.setContent { PocketStudioTheme { MyExportsDialog(shown = listOf(sound(1))) {} } }
        compose.onNodeWithTag("my_export_listen").performClick()
        compose.waitForIdle()
        assertEquals("one sound plays", 1, playing().size)
        compose.onNodeWithTag("my_export_listen").performClick()
        compose.waitForIdle()
        assertEquals("stopped", 0, playing().size)
    }

    // T17-101: one sound at a time, and none once the window is closed.
    @Test
    fun onlyOneSoundPlaysAndClosingTheWindowStopsIt() {
        val open = androidx.compose.runtime.mutableStateOf(true)
        compose.setContent { PocketStudioTheme { if (open.value) MyExportsDialog(shown = listOf(sound(2), sound(1))) { open.value = false } } }
        compose.onAllNodesWithTag("my_export_listen")[0].performClick()
        compose.waitForIdle()
        compose.onAllNodesWithTag("my_export_listen")[1].performClick()
        compose.waitForIdle()
        assertEquals("the second one alone", 1, playing().size)
        compose.onNodeWithTag("my_exports_close").performClick()
        compose.waitForIdle()
        assertEquals("closed: silence", 0, playing().size)
    }

    /** « Mes fichiers » with one sound, played. */
    private fun heard(owner: LifecycleOwner? = null) {
        compose.setContent {
            CompositionLocalProvider(LocalLifecycleOwner provides (owner ?: LocalLifecycleOwner.current)) {
                PocketStudioTheme { MyExportsDialog(shown = listOf(sound(1))) {} }
            }
        }
        compose.onNodeWithTag("my_export_listen").performClick()
        compose.waitForIdle()
        assertEquals("one sound plays", 1, playing().size)
    }

    // T17-101: what is sent is no longer heard here.
    @Test
    fun sendingTheFileStopsIt() {
        heard()
        compose.onNodeWithTag("my_export_send").performClick()
        compose.waitForIdle()
        assertEquals(0, playing().size)
    }

    // T17-101: the app left, silence.
    @Test
    fun leavingTheAppStopsIt() {
        val owner = object : LifecycleOwner { override val lifecycle = LifecycleRegistry(this) }
        compose.runOnUiThread { owner.lifecycle.currentState = Lifecycle.State.RESUMED }
        heard(owner)
        compose.runOnUiThread { owner.lifecycle.currentState = Lifecycle.State.CREATED }
        compose.waitForIdle()
        assertEquals(0, playing().size)
    }

    // T17-101: headphones pulled out, the file never goes on aloud (as the song, PlaybackService).
    @Test
    fun headphonesPulledOutStopIt() {
        heard()
        RuntimeEnvironment.getApplication().sendBroadcast(Intent(AudioManager.ACTION_AUDIO_BECOMING_NOISY))
        shadowOf(Looper.getMainLooper()).idle()
        compose.waitForIdle()
        assertEquals(0, playing().size)
    }

    // T17-101: during a call Android refuses the sound: nothing plays over it, and it is said.
    @Test
    fun aSoundAndroidRefusesIsNotPlayedAndIsSaid() {
        compose.setContent {
            shadowOf(LocalContext.current.getSystemService(AudioManager::class.java)).setNextFocusRequestResponse(AudioManager.AUDIOFOCUS_REQUEST_FAILED)
            PocketStudioTheme { MyExportsDialog(shown = listOf(sound(1))) {} }
        }
        compose.onNodeWithTag("my_export_listen").performClick()
        compose.waitForIdle()
        assertEquals(0, playing().size)
        compose.onNodeWithTag("my_exports_listen_failed").assertExists()
    }

    // T17-101: a project's .zip is no sound.
    @Test
    fun aProjectIsNotPlayed() {
        val zip = MyExport("Mon-tube.zip", uri(3), 1_200_000, 1_797_000_000L, "application/zip", MyExport.Kind.Project)
        compose.setContent { PocketStudioTheme { MyExportsDialog(shown = listOf(sound(1), zip)) {} } }
        compose.onAllNodesWithTag("my_export_send").assertCountEquals(2)
        compose.onAllNodesWithTag("my_export_listen").assertCountEquals(1)
    }

    // T17-17: « Mes fichiers » opened from the bottom of the Mix, then closed: the Mix is at the height it was.
    @Test
    fun closingMyFilesLeavesTheMixWhereItWas() {
        compose.setContent {
            PocketStudioTheme {
                Box(Modifier.fillMaxSize()) {
                    MixerScreen(Project().mixer.channels, { FloatArray(NativeEngine.METERS) }, MixerActions(), loudness = { FloatArray(7) { NativeEngine.LOUDNESS_NONE } })
                }
            }
        }
        fun top() = compose.onNodeWithTag("export_my_exports").fetchSemanticsNode().positionInRoot.y
        val opened = top()
        compose.onNodeWithTag("export_my_exports").performScrollTo()
        compose.waitForIdle()
        assertTrue("the Mix is scrolled down", top() < opened - 100f)
        val before = top()
        compose.onNodeWithTag("export_my_exports").performClick()
        compose.waitForIdle()
        compose.waitUntil(10_000) { compose.onAllNodesWithTag("my_exports_close").fetchSemanticsNodes().isNotEmpty() }
        compose.onNodeWithTag("my_exports_close").performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("my_exports_close").assertDoesNotExist()
        assertEquals("the Mix moved", before, top(), 0.5f)
    }
}
