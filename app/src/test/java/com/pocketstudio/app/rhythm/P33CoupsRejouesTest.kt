package com.pocketstudio.app.rhythm

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.record.TakePhase
import com.pocketstudio.app.record.TakeSource
import com.pocketstudio.model.Hit
import com.pocketstudio.model.switchScene
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

/** P-33, S-23-2 (« Je rejoue seulement des coups dans une autre partie : l'écran me montre la partie de ma prise »). */
@RunWith(RobolectricTestRunner::class)
class P33CoupsRejouesTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    @Test
    fun theScreenShowsThePartWhoseHitsWerePlayedAgain() {
        File(app.filesDir, "projects").deleteRecursively()
        val vm = RhythmViewModel(app).also { it.playingForTest = true }
        vm.session.edit { p -> p.copy(drums = p.drums.copy(lanes = p.drums.lanes.toMutableList().also { it[0] = it[0].copy(hits = mapOf(4 to Hit(0.9f))) })) }
        vm.session.edit { it.switchScene(1).switchScene(0) }
        vm.recordTake(TakeSource.PADS)
        vm.recordPositionForTest = 4.1
        vm.midiNote(9, 36, 0.6f, true)
        assertEquals("the hit already there, softer: none added", 0, vm.takeHits.size)
        assertEquals(1, vm.takeReplacedHits.size)
        // Another part on the screen before the take ends.
        vm.session.editQuietly { it.switchScene(1) }
        assertEquals("before", 1, vm.project.value.scene)
        vm.recordTake(TakeSource.PADS)
        assertEquals(TakePhase.DONE, vm.noteTake.value?.phase)
        // At once, or on the next bar line while the music plays.
        assertEquals("the part of the take", 0, vm.sessionUi.value.pending ?: vm.project.value.scene)
    }
}
