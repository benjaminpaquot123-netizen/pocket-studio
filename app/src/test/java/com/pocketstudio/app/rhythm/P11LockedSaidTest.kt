package com.pocketstudio.app.rhythm

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.model.AcidPattern
import com.pocketstudio.model.AcidStep
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration

/** V2-399: « Je génère un motif : le message dit que mes cases 🔒 n'ont pas bougé. » */
@RunWith(RobolectricTestRunner::class)
class P11LockedSaidTest {
    private val app: Application = ApplicationProvider.getApplicationContext()
    private lateinit var vm: RhythmViewModel

    @Before
    fun open() {
        File(app.filesDir, "projects").deleteRecursively()
        vm = RhythmViewModel(app)
        idle(300)
    }

    @After fun tearDown() = idle(3_000)

    private fun idle(ms: Long) = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))

    private fun line(locked: Set<Int>, length: Int = 16) {
        val steps = AcidPattern().steps.mapIndexed { i, s -> if (i % 3 == 0) AcidStep(note = 5, gate = true) else s }
        vm.session.edit { it.copy(acid = it.acid.copy(steps = steps, length = length, locked = locked)) }
        vm.dismissDone()
    }

    @Test
    fun theLockedCellsAreSaidKept() {
        line(setOf(3, 6))
        val kept = listOf(3, 6).map { vm.project.value.acid.steps[it] }
        vm.generateAcid()
        assertEquals("witness: they did not move", kept, listOf(3, 6).map { vm.project.value.acid.steps[it] })
        val said = vm.done.value.orEmpty()
        assertTrue("said: « $said »", "🔒" in said && "pas bougé" in said)
    }

    /** Control: nothing locked in the line (a lock past its end is not seen): the message of before. */
    @Test
    fun control_withoutALockNothingIsSaidOfIt() {
        line(setOf(20))
        vm.generateAcid()
        assertEquals("Nouveau pattern : il remplace l'ancien.", vm.done.value)
    }
}
