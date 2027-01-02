package com.pocketstudio.app.padlive

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** REP-GEL, S-81-6: « Quand un message est déjà affiché, l'appli me dit quand même sur quelle piste sont mes pads live. » */
@RunWith(RobolectricTestRunner::class)
class RepGelPadsSaidTest : P57PadBench() {
    private val where = "Les pads live de ta prise sont sur la piste audio « Pads live »."

    private fun saidAfter(lost: String?): String {
        val vm = ready()
        begin(vm)
        touch(vm, 17, 0)
        end(vm)
        // What the take lost, still on screen while its pads are written.
        vm.takeLossNotice = lost
        lost?.let { vm._notice.value = it }
        written(vm)
        assertTrue("control: the pads are written", padTracks(vm.project.value).single().clip != null)
        return vm.notice.value.orEmpty()
    }

    @Test
    fun theTrackOfMyPadsIsSaidAfterTheWordsOnScreen() = assertEquals("Un geste est perdu. $where", saidAfter("Un geste est perdu."))

    @Test
    fun control_withNothingOnScreenItIsSaidAlone() = assertEquals(where, saidAfter(null))
}
