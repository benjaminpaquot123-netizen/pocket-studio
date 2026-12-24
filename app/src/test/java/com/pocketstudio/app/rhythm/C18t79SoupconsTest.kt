package com.pocketstudio.app.rhythm

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.*
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

/** C18T-79 (from CHERCHE-18, zone « rythme »). */
@RunWith(RobolectricTestRunner::class)
class C18t79SoupconsTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    @After
    fun tearDown() {
        NativeEngine.sink = null
        CurrentProject.set(app, RhythmViewModel.PROJECT_ID)
    }

    private fun vm(prepare: (Project) -> Project = { it }): RhythmViewModel {
        File(app.filesDir, "projects").deleteRecursively()
        return RhythmViewModel(app).also { it.playingForTest = true; it.session.edit { p -> prepare(p) } }
    }

    /** « Accords » after « Arpège » on the same track: chords, no longer an arpeggio. */
    @Test
    fun chordsMadeAfterAnArpeggioArePlayedAsChords() {
        val vm = vm()
        vm.applyArpeggio(Progression.Pop)
        assertEquals("the arpeggio", ArpMode.UpDown, vm.project.value.synthNotes.performance.arp)
        vm.applyProgression(Progression.Pop)
        assertEquals("still arpeggiated", ArpMode.Off, vm.project.value.synthNotes.performance.arp)
    }

    @Test
    fun control_chordsMadeFirstArePlayedAsChords() {
        val vm = vm()
        vm.applyProgression(Progression.Pop)
        assertEquals(ArpMode.Off, vm.project.value.synthNotes.performance.arp)
    }
}
