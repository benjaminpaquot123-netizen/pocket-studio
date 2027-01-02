package com.pocketstudio.app.rhythm

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.model.AcidSound
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.time.Duration

/** P-40, S-89-5: « Je tourne deux fois un bouton de la 303 puis j'annule une fois : l'appli demande encore avant de remplacer mon réglage. » */
@RunWith(RobolectricTestRunner::class)
class P40AcidUndoTest {
    private val vm = RhythmViewModel(ApplicationProvider.getApplicationContext<Application>())
        .also { shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(200)) }

    private val sound: AcidSound get() = vm.project.value.acid.sound

    /** Longer than what the undo history folds into one step. */
    private fun fingerUp() = Thread.sleep(800)

    @Test
    fun twoTurnsOfAKnobThenOneUndoStillAsks() {
        vm.setAcidSound(1, 0.21f)
        val first = sound
        fingerUp()
        vm.setAcidSound(1, 0.83f)
        vm.undo()
        assertEquals("one turn undone", first, sound)
        assertTrue("the first turn is still mine", vm.acidTunedUnkept())
    }

    /** One drag is one tuning: the sounds it went through are not each somebody's own. */
    @Test
    fun controlTheSoundsADragWentThroughAreNotMine() {
        for (v in listOf(0.2f, 0.3f, 0.4f)) vm.setAcidSound(1, v)
        assertTrue(vm.acidTunedUnkept())
        vm.session.edit { it.copy(acid = it.acid.copy(sound = it.acid.sound.with(1, 0.3f))) }
        assertFalse(vm.acidTunedUnkept())
    }

    @Test
    fun controlAllUndoneNothingIsMine() {
        vm.setAcidSound(1, 0.21f)
        fingerUp()
        vm.setAcidSound(1, 0.83f)
        vm.undo()
        vm.undo()
        assertFalse(vm.acidTunedUnkept())
    }

    /** The two turns one after the other without lifting the finger are one: undone, nothing is left of them. */
    @Test
    fun controlOneDragUndoneIsNotMine() {
        vm.setAcidSound(1, 0.21f)
        vm.setAcidSound(1, 0.83f)
        vm.undo()
        assertFalse(vm.acidTunedUnkept())
    }
}
