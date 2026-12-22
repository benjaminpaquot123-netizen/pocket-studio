package com.pocketstudio.app.rhythm

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.export.ExportOptions
import com.pocketstudio.app.export.StemNullTest
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.AcidPattern
import com.pocketstudio.model.AutoTarget
import com.pocketstudio.model.AutomationLane
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.Mixer
import com.pocketstudio.model.Channel
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectStore
import com.pocketstudio.model.Remix
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.StemMix
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration

/** CHERCHE-18, zone « rythme »: the files « Sans les envois », and a song part heard alone. Red on the frozen code. */
@RunWith(RobolectricTestRunner::class)
class Cherche18RythmeEnvoisTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    private class Sink : CommandSink {
        private var next = 1L
        override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) = Unit
        override fun scheduleFrom(target: Long, frame: Long) = Unit
        override fun install(target: Long, kind: CommandSink.Install, index: Int, sample: Long) = Unit
        @Synchronized override fun sampleCreate(data: FloatArray, channels: Int, sampleRate: Int): Long = next++
        override fun sampleFrames(handle: Long): Long = 48_000
        override fun sampleRelease(handle: Long) = Unit
        @Synchronized override fun exportCreate(): Long = next++
        override fun exportRender(target: Long, path: String, frames: Long, tailFrames: Long, fadeOutFrames: Long, autoTail: Boolean, floatWav: Boolean, sampleRate: Int, bits: Int): ExportResult {
            StemNullTest.writeWav(File(path), 1000) { 0.1 }
            return ExportResult.Ok
        }
        override fun exportRenderFloat(target: Long, frames: Long, tailFrames: Long): FloatArray = FloatArray(0)
        override fun exportDestroy(target: Long) = Unit
    }

    @After
    fun tearDown() {
        NativeEngine.sink = null
    }

    private fun waitUntil(what: String, check: () -> Boolean) {
        val until = System.currentTimeMillis() + 60_000
        while (!check()) {
            assertTrue(what, System.currentTimeMillis() < until)
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50))
            Thread.sleep(5)
        }
    }

    private fun open(p: Project): RhythmViewModel {
        val id = "envois-${System.nanoTime()}"
        ProjectStore(File(app.filesDir, "projects")).save(id, p.copy(name = id))
        CurrentProject.set(app, id)
        val vm = RhythmViewModel(app)
        waitUntil("the project never opened") { vm.project.value.name == id }
        return vm
    }

    /** The names of the files of drums + acid, « un fichier par piste », « Sans les envois ». */
    private fun files(automation: List<AutomationLane> = emptyList(), acid: (Channel) -> Channel = { it }): List<String> {
        val pattern = AcidPattern().let { a -> a.copy(steps = a.steps.mapIndexed { i, s -> if (i == 0) s.copy(gate = true) else s }) }
        val mixer = Mixer().let { m ->
            m.copy(channels = m.channels.mapIndexed { i, c -> c.copy(sends = listOf(0f, 0f)).let { if (i == AutoTarget.ACID_CHANNEL) acid(it) else it } })
        }
        NativeEngine.sink = Sink()
        val vm = open(Project(drums = DrumPattern().toggle(0, 0), acid = pattern, mixer = mixer, song = listOf(SongPart(0)), automation = automation))
        assertEquals("the curve is kept", automation.size, vm.project.value.automation.size)
        vm.setExportWhat(ExportWhat.Stems)
        vm.setExportFormat(ExportFormat.Wav)
        vm.setExportOptions(ExportOptions(stemsDry = true))
        vm.exportWav()
        waitUntil("the export never ended") { !vm.export.value.running && (vm.export.value.files.isNotEmpty() || vm.export.value.error != null) }
        assertNull(vm.export.value.error)
        return vm.export.value.files.map { f -> f.name.also { f.delete() } }
    }

    private fun has(names: List<String>, what: String) = assertTrue("no « $what » file: $names", names.any { it.contains(what) })

    @Test
    fun control_aSendSetByHandGivesTheReverbItsFile() = has(files { it.copy(sends = listOf(0.6f, 0f)) }, "reverbe")

    @Test
    fun control_withoutAnySendThereAreTheTwoTracksOnly() = assertEquals(2, files().size)

    @Test
    fun theReverbOfASendCurveHasItsFile() =
        has(files(listOf(AutomationLane(AutoTarget(AutoTarget.SEND, AutoTarget.ACID_CHANNEL, 0), mode = AutomationLane.SONG, songValues = listOf(0.6f)))), "reverbe")

    @Test
    fun theReverbOfTheSpaceMacroHasItsFile() =
        has(files { it.copy(macros = it.macros.mapIndexed { i, v -> if (i == 3) 0.4f else v }) }, "reverbe")

    @Test
    fun theEchoOfAThrowHasItsFile() =
        has(files(listOf(AutomationLane(AutoTarget.macro(AutoTarget.ACID_CHANNEL, AutoTarget.MACRO_THROW_ECHO), mode = AutomationLane.SONG, songValues = listOf(1f)))), "echo")

    private fun loopWithASong(mute: Boolean) = open(
        Project(tempoBpm = 120.0, remix = Remix(setId = "s", name = "Chanson", songBpm = 120.0, firstBeat = 0.0, seconds = 180.0, placed = true, stems = List(4) { StemMix(mute = mute) })),
    )

    @Test
    fun control_theSpeakerOfAPartSaysTheSongRunsPastTheLoop() {
        val vm = loopWithASong(mute = true)
        vm.toggleStemMute(3)
        assertTrue("${vm.notice.value}", vm.notice.value.orEmpty().contains("de plus que ta boucle"))
    }

    @Test
    fun control_theHeadphonesSayNothingWhenTheSongWasHeardAlready() {
        val vm = loopWithASong(mute = false)
        vm.toggleStemSolo(3)
        assertNull(vm.notice.value)
    }

    @Test
    fun theHeadphonesOfAPartSayTheSongRunsPastTheLoop() {
        val vm = loopWithASong(mute = true)
        vm.toggleStemSolo(3)
        assertTrue("${vm.notice.value}", vm.notice.value.orEmpty().contains("de plus que ta boucle"))
    }
}
