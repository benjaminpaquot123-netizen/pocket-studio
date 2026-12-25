package com.pocketstudio.app.rhythm

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.model.*
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

/** Lot C18T-88: the bars written, said and in the song's meter. */
@RunWith(RobolectricTestRunner::class)
class C18t88EcrireTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    private fun vm(prepare: (Project) -> Project = { it }): RhythmViewModel {
        File(app.filesDir, "projects").deleteRecursively()
        return RhythmViewModel(app).also { it.playingForTest = true; it.session.edit { p -> prepare(p) } }
    }

    /** « Écrire une mélodie pour moi »: as many bars as the message says. */
    @Test
    fun theMelodyWrittenForMeHasTheBarsItSays() {
        val vm = vm()
        vm.addTrackOf(TrackKind.Melody, write = true)
        val said = Regex("(\\d+) mesures").find(vm.notice.value.orEmpty())?.groupValues?.get(1)?.toInt()
        assertNotNull("said: ${vm.notice.value}", said)
        val p = vm.project.value
        assertEquals("bars written against bars said", said, p.instrumentTracks.last().notes.steps / p.stepsPerBar)
    }
}
