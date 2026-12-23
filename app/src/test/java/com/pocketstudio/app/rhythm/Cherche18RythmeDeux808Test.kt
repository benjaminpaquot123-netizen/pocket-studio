package com.pocketstudio.app.rhythm

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.model.InstrumentTrack
import com.pocketstudio.model.TrackKind
import com.pocketstudio.model.instrumentTracks
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

/** CHERCHE-18, zone « rythme »: the 808 kit says a « Basse 808 » track plays too, except when it is the first one. Red on the frozen code. */
@RunWith(RobolectricTestRunner::class)
class Cherche18RythmeDeux808Test {
    private val app: Application = ApplicationProvider.getApplicationContext()

    private fun vm(): RhythmViewModel {
        File(app.filesDir, "projects").deleteRecursively()
        return RhythmViewModel(app)
    }

    private fun assertTold(vm: RhythmViewModel, first: Boolean) {
        assertEquals("the 808 track is the first one", first, vm.project.value.instrumentTracks.first { it.engine == InstrumentTrack.ENGINE_808 }.id == 0)
        vm.chooseKit("kit808:trap")
        assertTrue("said: ${vm.done.value}", vm.done.value.orEmpty().contains("joue aussi"))
    }

    /** The first track deleted, a « Basse 808 » added: it takes the first place. */
    @Test
    fun an808TrackInTheFirstPlaceIsTold() {
        val vm = vm()
        vm.deleteTrack(0)
        vm.addTrackOf(TrackKind.Bass808)
        assertTold(vm, first = true)
    }

    /** The first track given the 808 sound. */
    @Test
    fun theFirstTrackTurned808IsTold() {
        val vm = vm()
        vm.use808(0)
        assertTold(vm, first = true)
    }

    @Test
    fun control_anAdded808TrackIsTold() {
        val vm = vm()
        vm.addTrackOf(TrackKind.Bass808)
        assertTold(vm, first = false)
    }
}
