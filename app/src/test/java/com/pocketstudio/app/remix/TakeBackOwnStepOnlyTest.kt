package com.pocketstudio.app.remix

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.rhythm.RhythmViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * Remix code 1215, fresh review of the packet 24 fix: the workshop banner's « Annuler » goes through the project's one
 * undo ([StemBoardHost.takeBack]) and takes back only the step its own put made. A put that left no step (null) has
 * nothing of the project's to take back: the user's next gesture (here a tempo) must never be undone in its place.
 */
@RunWith(RobolectricTestRunner::class)
class TakeBackOwnStepOnlyTest {

    @Test
    fun aPutThatMadeNoStepNeverTakesBackAnotherOne() {
        val vm = RhythmViewModel(ApplicationProvider.getApplicationContext<Application>())
        val tempo = vm.project.value.tempoBpm + 7.0
        vm.setTempo(tempo)

        assertFalse("nothing of the put's to take back", vm.stemBoardHost.takeBack(null))
        assertEquals("the tempo set since stays", tempo, vm.project.value.tempoBpm, 0.0)
    }
}
