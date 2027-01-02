package com.pocketstudio.app.guide

import android.app.ActivityManager
import android.app.Application
import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.isDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.instruments.InstrumentLibrary
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.app.rhythm.AloneEngineSink
import com.pocketstudio.app.rhythm.P41BanquesTest
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.app.rhythm.loadTrackFonts
import com.pocketstudio.app.rhythm.pruneSounds
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.InstrumentChoice
import com.pocketstudio.model.InstrumentTrack
import com.pocketstudio.model.Project
import com.pocketstudio.model.SampledPatch
import com.pocketstudio.model.SoundLibrary
import com.pocketstudio.model.addTrack
import com.pocketstudio.model.track
import com.pocketstudio.model.withTrack
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.io.File
import java.io.RandomAccessFile
import java.time.Duration

/** Lot P-21, V2-391: a sound « Ramener » brings back is heard again, even when its bank or its file left memory meanwhile. */
@RunWith(RobolectricTestRunner::class)
// A sandbox of its own, as P41BanquesTest: NativeEngine keeps the shadow of the first class that used it.
@Config(qualifiers = "w400dp-h890dp", instrumentedPackages = ["com.pocketstudio.p21"])
class P21SoundBackTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val app: Application = ApplicationProvider.getApplicationContext()
    private lateinit var vm: RhythmViewModel
    private val files = ArrayList<File>()

    @After
    fun tearDown() {
        // The engine's memory is swept twice after a sound left, the second time 11 s later: over before the next test.
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofSeconds(12))
        NativeEngine.sink = null
        files.forEach { it.delete() }
        CurrentProject.set(app, RhythmViewModel.PROJECT_ID)
    }

    private fun pass(times: Int = 1) = repeat(times) {
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(100))
        compose.waitForIdle()
    }

    private fun until(what: String, done: () -> Boolean) {
        val end = System.currentTimeMillis() + 20_000
        while (!done()) {
            pass()
            check(System.currentTimeMillis() < end) { "$what: not in time" }
            Thread.sleep(5)
        }
    }

    private fun song(sound: (InstrumentTrack) -> InstrumentTrack): Project {
        val p = Project().addTrack("Deux", 0)!!
        return p.withTrack(sound(p.tracks.last()))
    }

    private fun openSheet(id: Int) {
        compose.setContent {
            PocketStudioTheme { TrackSheetRoute(vm, "inst:$id", close = {}, changeSound = {}, layers = {}, effects = {}, reuse = { _, _ -> }) }
        }
        until("the sheet") { compose.onAllNodesWithTag("track_sheet_elsewhere").fetchSemanticsNodes().isNotEmpty() }
    }

    /** Another sound chosen, the one before leaves the track. */
    private fun chooseALead(id: Int) {
        val lead = SoundLibrary.SYNTH.first { it.category == "Leads" }
        vm.selectTrack(id)
        // Another bank looked at in the library: the one of the sound left is no longer kept for it.
        vm.selectBank("generaluser")
        vm.applySynthPreset(lead.sound, name = lead.name)
        until("its line") { line() != null }
    }

    private fun line() = vm.project.value.guide.history.lastOrNull()?.takeIf { l -> compose.onAllNodesWithTag("track_sheet_revert_${l.id}").fetchSemanticsNodes().isNotEmpty() }

    private fun bringBack() {
        val node = compose.onNodeWithTag("track_sheet_revert_${line()!!.id}")
        if (!node.isDisplayed()) runCatching { node.performScrollTo() }
        node.performClick()
    }

    @Suppress("UNCHECKED_CAST")
    private fun fonts() = RhythmViewModel::class.java.getDeclaredField("fonts").apply { isAccessible = true }.get(vm) as Map<String, Any>

    @Test
    @Config(shadows = [P41BanquesTest.Fonts::class, P41BanquesTest.Whole::class])
    fun theBankOfASoundBroughtBackIsOpenAgain() {
        shadowOf(app.getSystemService(ActivityManager::class.java))
            .setMemoryInfo(ActivityManager.MemoryInfo().apply { totalMem = 8_000_000_000L; availMem = 6_000_000_000L })
        val bank = InstrumentLibrary.bank("musescore")
        InstrumentLibrary.file(app, bank).let { f ->
            f.parentFile!!.mkdirs()
            RandomAccessFile(f, "rw").use { it.setLength(bank.sizeBytes) }
            files += f
        }
        vm = RhythmViewModel(app)
        val p = song { it.copy(instrument = InstrumentChoice(0, 0, "Piano", "musescore")) }
        val id = p.tracks.last().id
        vm.session.edit { p }
        vm.loadTrackFonts()
        until("control: the bank opens") { "musescore" in fonts() }
        openSheet(id)
        chooseALead(id)
        assertFalse("control: the bank left memory", "musescore" in fonts())
        bringBack()
        until("the sound before") { vm.project.value.track(id).instrument?.bankId == "musescore" }
        until("the bank of the sound brought back stays shut: the synth is heard") { "musescore" in fonts() }
    }

    @Test
    fun theFileOfASoundBroughtBackIsReadAgain() {
        NativeEngine.sink = AloneEngineSink()
        vm = RhythmViewModel(app)
        val (sample, made) = vm.padSamples.add(Pcm(FloatArray(4_800) { 0.1f }, 1, 48_000), "Son")
        made.native.close()
        vm.padSamples.reload(setOf(sample.file)).forEach(vm.padSamples::register)  // as a project opened: read from its file
        val p = song { it.copy(engine = 2, sampled = SampledPatch(file = sample.file, name = "Son")) }
        val id = p.tracks.last().id
        vm.session.edit { p }
        openSheet(id)
        assertNotNull("control: in memory", vm.padSamples.native(sample.file))
        chooseALead(id)
        // The synth keeps the sampled sound aside; another sound on the keyboard takes its place, then memory is swept.
        vm.session.editQuietly { q -> q.withTrack(q.track(id).copy(sampled = SampledPatch())) }
        vm.pruneSounds()
        assertNull("control: left memory", vm.padSamples.native(sample.file))
        bringBack()
        until("the sound before") { vm.project.value.track(id).let { it.engine == 2 && it.sampled.file == sample.file } }
        until("the file of the sound brought back is not read again") { vm.padSamples.native(sample.file) != null }
        assertEquals(sample.file, vm.project.value.track(id).sampled.file)
    }
}
