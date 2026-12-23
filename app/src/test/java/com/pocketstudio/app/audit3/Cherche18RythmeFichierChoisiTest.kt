package com.pocketstudio.app.audit3

import android.app.Activity
import android.app.Application
import android.content.Intent
import android.media.AudioFormat
import android.media.MediaFormat
import android.net.Uri
import android.os.Bundle
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.lifecycle.ViewModelProvider
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.MainActivity
import com.pocketstudio.app.human.BenchEngine
import com.pocketstudio.app.playback.PlaybackService
import com.pocketstudio.app.playback.PlaybackStatus
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.app.settings.SettingsStore
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectStore
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowMediaCodec
import org.robolectric.shadows.ShadowMediaExtractor
import org.robolectric.shadows.util.DataSource
import java.io.File

/** CHERCHE-18, zone « rythme »: a sound asked for pad 6 in the phone's picker, the app closed by Android meanwhile. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class Cherche18RythmeFichierChoisiTest {
    @get:Rule
    val compose = createEmptyComposeRule()
    private val app: Application get() = ApplicationProvider.getApplicationContext()

    /** As [ChaosAndroidTest]: the first test's Application is forgotten. */
    private fun forgetViewModelFactory() {
        val c = ViewModelProvider.AndroidViewModelFactory::class.java
        c.declaredFields.filter { java.lang.reflect.Modifier.isStatic(it.modifiers) && c.isAssignableFrom(it.type) }.forEach {
            it.isAccessible = true
            it.set(null, null)
        }
    }

    @Before
    fun setUp() {
        forgetViewModelFactory()
        NativeEngine.sink = BenchEngine()
        File(app.filesDir, "projects").deleteRecursively()
        listOf("nav", "missions", "settings", "next_steps", "song_ready", "share", "tools", "launch", "project_modes").forEach {
            app.getSharedPreferences(it, 0).edit().clear().commit()
        }
        val id = "chosen-" + System.nanoTime()
        ProjectStore(File(app.filesDir, "projects")).save(id, Project(name = "Choix", drums = DrumPattern().toggle(0, 0)).sanitized())
        CurrentProject.set(app, id)
        SettingsStore.forgetForTests()
        SettingsStore.update(app) { it.copy(guideSeen = true, simpleMode = false) }
        com.pocketstudio.app.onboarding.LaunchRule.askAtStartForTest = false
    }

    @After
    fun end() {
        NativeEngine.sink = null
        ShadowMediaCodec.clearCodecs()
        com.pocketstudio.app.onboarding.LaunchRule.askAtStartForTest = true
        SettingsStore.forgetForTests()
        PlaybackService.update(PlaybackStatus())
        CurrentProject.set(app, RhythmViewModel.PROJECT_ID)
    }

    private fun nodes(tag: String) = compose.onAllNodesWithTag(tag, useUnmergedTree = true)
    private fun shown(tag: String) = nodes(tag).fetchSemanticsNodes().isNotEmpty()

    private fun await(what: String, done: () -> Boolean) {
        val until = System.currentTimeMillis() + 15_000
        while (!done()) {
            check(System.currentTimeMillis() < until) { "never: $what" }
            org.robolectric.shadows.ShadowLooper.idleMainLooper()
            compose.waitForIdle()
            Thread.sleep(20)
        }
    }

    private fun tap(tag: String) {
        await(tag) { shown(tag) }
        runCatching { nodes(tag)[0].performScrollTo() }
        nodes(tag)[0].performClick()
        compose.waitForIdle()
    }

    /** A short sound the shadow decoder reads. */
    private fun sound(): Uri {
        val copy = ShadowMediaCodec.CodecConfig.Codec { input, output ->
            val n = minOf(input.remaining(), output.remaining())
            output.put(input.duplicate().also { it.limit(it.position() + n) })
            input.position(input.position() + n)
        }
        ShadowMediaCodec.addDecoder(MediaFormat.MIMETYPE_AUDIO_VORBIS, ShadowMediaCodec.CodecConfig(64 * 1024, 64 * 1024, copy))
        val uri = Uri.fromFile(File(app.cacheDir, "clap.ogg").apply { writeText("x") })
        val format = MediaFormat.createAudioFormat(MediaFormat.MIMETYPE_AUDIO_VORBIS, 48_000, 2).apply {
            setLong(MediaFormat.KEY_DURATION, 100_000L)
            setInteger(MediaFormat.KEY_PCM_ENCODING, AudioFormat.ENCODING_PCM_8BIT)
        }
        ShadowMediaExtractor.addTrack(DataSource.toDataSource(app, uri, null), format, ByteArray(9_600) { (128 + it % 40).toByte() })
        return uri
    }

    /** Pad 6 touched, « Importer un son »; Android closes the app or not; the file comes back: the pads that got it. */
    private fun padsGivenTheFile(closedMeanwhile: Boolean): List<Int> {
        val uri = sound()
        var activity = Robolectric.buildActivity(MainActivity::class.java).setup()
        await("the project open") { shown("space_bar") }
        var vm = ViewModelProvider(activity.get())[RhythmViewModel::class.java]
        await("the project read") { vm.project.value.name == "Choix" }
        tap("tab_Sons")
        tap("sons_Rythme")
        compose.runOnIdle { vm.selectPad(5) }
        tap("import_sample")
        val asked = shadowOf(activity.get()).nextStartedActivityForResult
        assertNotNull("the phone's picker is asked", asked)
        activity.pause().stop()
        if (closedMeanwhile) {
            val saved = Bundle()
            activity.saveInstanceState(saved)
            activity.destroy()
            com.pocketstudio.app.rhythm.ClosingSaves.awaitIdleBlocking(15_000)
            activity = Robolectric.buildActivity(MainActivity::class.java).setup(saved)
            await("the project open again") { shown("space_bar") }
            vm = ViewModelProvider(activity.get())[RhythmViewModel::class.java]
            await("the project read back") { vm.project.value.name == "Choix" }
        } else {
            activity.start().resume()
        }
        shadowOf(activity.get()).receiveResult(asked.intent, Activity.RESULT_OK, Intent().setData(uri))
        await("a pad has the file") { vm.project.value.drums.lanes.any { it.sample != null } }
        val got = vm.project.value.drums.lanes.indices.filter { vm.project.value.drums.lanes[it].sample != null }
        activity.pause().stop().destroy()
        return got
    }

    @Test
    fun aFileChosenForAPadGoesToItAfterAndroidClosedTheApp() = assertEquals("pad 6 got it", listOf(5), padsGivenTheFile(true))

    @Test
    fun control_aFileChosenForAPadGoesToIt() = assertEquals("pad 6 got it", listOf(5), padsGivenTheFile(false))
}
