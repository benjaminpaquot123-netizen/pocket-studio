package com.pocketstudio.app.instruments

import android.app.Application
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.TestScreens
import com.pocketstudio.app.library.PackStore
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.model.MultiInstruments
import com.pocketstudio.model.track
import com.pocketstudio.model.viewOfTrack
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

/** V1-241: the real instrument in place, touched again in the list, announces no new sound and adds no undo step. */
@RunWith(RobolectricTestRunner::class)
class C18t54SameSoundTest {
    @get:Rule val compose = createComposeRule()

    private val app: Application = ApplicationProvider.getApplicationContext()
    private val screens = TestScreens()
    private val piano = MultiInstruments.KNOWN.first()

    @Before
    fun noNetwork() {
        PackStore.releasesBase = "http://127.0.0.1:9/"
        File(app.filesDir, "projects").deleteRecursively()
    }

    @After
    fun close() {
        screens.closeAll()
        PackStore.releasesBase = "https://github.com/benjaminpaquot123-netizen/pocket-studio/releases/download/"
    }

    @Test
    fun theRealInstrumentInPlaceTouchedAgainAnnouncesNothing() {
        val vm = screens.open { RhythmViewModel(app) }
        vm.useMultiInstrument(piano.pack, piano.name, piano.fallback, 0)
        assertTrue("control: a new sound is said", vm.done.value.orEmpty().isNotEmpty())
        vm.dismissDone()
        val before = vm.project.value
        vm.useMultiInstrument(piano.pack, piano.name, piano.fallback, 0)
        assertNull("the sound in place is announced as new: ${vm.done.value}", vm.done.value)
        assertEquals(before.track(0), vm.project.value.track(0))
    }

    /** The synth's, Plaits' and kept sounds of the list, as its tiles call them. */
    @Test
    fun theListsSoundInPlaceTouchedAgainAnnouncesNothing() {
        val vm = screens.open { RhythmViewModel(app) }
        vm.selectTrack(0)
        fun list() = com.pocketstudio.app.ui.trackSoundBrowser(vm, vm.project.value.viewOfTrack(0), vm.favorites.value)
        fun twice(what: String, touch: () -> Unit) {
            touch()
            assertTrue("control: $what is said once", vm.done.value.orEmpty().isNotEmpty())
            vm.dismissDone()
            val before = vm.project.value
            touch()
            assertNull("$what in place is announced as new: ${vm.done.value}", vm.done.value)
            assertEquals(before, vm.project.value)
        }
        twice("a synth sound") { list().pick(3) }
        vm.saveSynthFavorite("Gardé A")
        vm.dismissDone()
        list().pick(5)
        twice("a kept synth sound") { list().pickFavorite(0) }
        vm.applyPlaits(com.pocketstudio.model.SoundLibrary.PLAITS[0].sound, "Autre")
        twice("a Plaits sound") { list().pick(2) }
    }

    /** « Sons de synthé gardés », at the top of « Ma bibliothèque ». */
    @Test
    fun theLibrarysKeptSoundInPlaceAnnouncesNothing() {
        val vm = screens.open { RhythmViewModel(app) }
        vm.selectTrack(0)
        vm.applySynthPreset(com.pocketstudio.model.SoundLibrary.SYNTH[3].sound, name = "Essai")
        vm.saveSynthFavorite("Gardé A")
        vm.applySynthPreset(com.pocketstudio.model.SoundLibrary.SYNTH[5].sound, name = "Autre")
        vm.dismissDone()
        compose.setContent { com.pocketstudio.ui.PocketStudioTheme { com.pocketstudio.app.ui.KeptSynthSounds(vm, "Synthé") {} } }
        fun touch() { compose.onNodeWithTag("library_kept_synth_0").performClick(); compose.waitForIdle() }
        touch()
        assertTrue("control: a new sound is said", vm.done.value.orEmpty().isNotEmpty())
        vm.dismissDone()
        val before = vm.project.value
        touch()
        assertNull("the sound in place is announced as new: ${vm.done.value}", vm.done.value)
        assertEquals(before, vm.project.value)
    }
}
