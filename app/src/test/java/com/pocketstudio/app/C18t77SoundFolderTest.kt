package com.pocketstudio.app

import com.pocketstudio.app.rhythm.*
import android.app.Application
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.ui.SoundChooserSheet
import com.pocketstudio.model.*
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

/** C18T-77 (from the search's own tests): the folder « Changer le son » opens on, first track against added track. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h890dp-xhdpi")
class C18t77SoundFolderTest {
    @get:Rule
    val compose = createComposeRule()

    private val nappe = SoundLibrary.SYNTH.first { it.category == "Nappes" }

    /** A « Nappe » track, first or added, its sound tuned by hand; its sounds opened. A « Nappes » sound is shown. */
    private fun opened(first: Boolean) {
        val app: Application = ApplicationProvider.getApplicationContext()
        File(app.filesDir, "projects").deleteRecursively()
        val vm = RhythmViewModel(app)
        val tuned = nappe.sound.with(SynthPatch.RESONANCE, 0.777f).with(SynthPatch.CUTOFF, 0.123f)
        vm.session.edit { p ->
            if (first) p.withTrack(p.track(0).copy(synth = tuned, engine = 0, instrument = null)).copy(synthTrackName = "Nappe")
            else p.addTrack("Nappe")!!.let { q -> q.withTrack(q.track(q.tracks.last().id).copy(synth = tuned, engine = 0, instrument = null)) }
        }
        val id = if (first) 0 else vm.project.value.tracks.last().id
        assertEquals("Nappe", vm.project.value.track(id).name)
        assertEquals("a sound of nobody's list", null, SoundLibrary.synthNameOf(vm.project.value.track(id).synth))
        compose.setContent { PocketStudioTheme { SoundChooserSheet(vm, id, close = {}) } }
        compose.waitForIdle()
        compose.onNodeWithText(nappe.name).assertExists()
    }

    @Test
    fun theFirstTracksPadOpensOnThePads() = opened(first = true)

    @Test
    fun control_anAddedPadOpensOnThePads() = opened(first = false)
}
