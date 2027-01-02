package com.pocketstudio.app.padlive

import kotlinx.coroutines.launch
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** Lot P-57, S-20-3: « Une nouvelle version remplace ma prise : l'appli ne me dit pas que ses pads « sont sur la piste audio ». » */
@RunWith(RobolectricTestRunner::class)
class P57PadsRemplacesTest : P57PadBench() {
    private fun saidAfter(append: Boolean): Pair<List<String>, com.pocketstudio.model.Project> {
        val vm = ready()
        val said = ArrayList<String>()
        val listen = kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.Unconfined).launch { vm.notice.collect { n -> n?.let(said::add) } }
        begin(vm)
        touch(vm, 17, 0)
        end(vm)
        // Its pads are still being written when the next take is done.
        vm.setTakeAppend(append)
        begin(vm)
        end(vm)
        written(vm)
        listen.cancel()
        return said to vm.project.value
    }

    @Test
    fun aTakeReplacedDoesNotSayItsPadsAreOnTheirTrack() {
        val (said, p) = saidAfter(append = false)
        assertEquals("control: they wait in « Prises »", null, padTracks(p).single().clip)
        assertTrue("$said", said.none { "Les pads live de ta prise sont sur la piste audio" in it })
    }

    /** Control: the next take came after it in the song: its pads play, and it is said. */
    @Test
    fun control_aTakeFollowedSaysIt() {
        val (said, p) = saidAfter(append = true)
        assertTrue(padTracks(p).single().clip != null)
        assertTrue("$said", said.any { "Les pads live de ta prise sont sur la piste audio" in it })
    }
}
