package com.pocketstudio.app.instruments

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.TestScreens
import com.pocketstudio.app.library.PackStore
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.model.MultiInstruments
import com.pocketstudio.model.track
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

/** V1-241: the real instrument in place, touched again in the list, announces no new sound and adds no undo step. */
@RunWith(RobolectricTestRunner::class)
class C18t54SameSoundTest {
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
}
