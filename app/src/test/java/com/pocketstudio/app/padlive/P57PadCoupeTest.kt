package com.pocketstudio.app.padlive

import com.pocketstudio.model.LiveClip
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** Lot P-57, S-20-6: « Je vide ou je remplace un pad à longue « Fin » pendant qu'il s'éteint : la prise garde ce que j'ai entendu. » */
@RunWith(RobolectricTestRunner::class)
class P57PadCoupeTest : P57PadBench() {
    private fun taken(meanwhile: (com.pocketstudio.app.rhythm.RhythmViewModel) -> Unit): com.pocketstudio.model.PadTakeRecord {
        val vm = ready { it.copy(release = 2f) }
        begin(vm)
        touch(vm, 17, 0)
        sink.clock = 45
        meanwhile(vm)
        idle()
        end(vm)
        written(vm)
        return PerfExport.takeOf(vm.project.value)!!
    }

    /** The engine cuts a pad emptied short: no « Fin » of two seconds was heard. */
    @Test
    fun aPadEmptiedIsCutShortInTheTake() {
        val take = taken { it.clearLive(0) }
        val span = take.spans.single()
        assertEquals(45.0, span.until, 0.01)
        assertEquals("its « Fin » was not heard", 0f, take.clips[span.pad]!!.release, 0f)
    }

    /** Another sound put on it: the first one is cut short, the second keeps its own « Fin ». */
    @Test
    fun aPadReplacedIsCutShortInTheTake() {
        val take = taken { vm ->
            val other = sound(vm, "Autre son")
            changePad(vm, 0, LiveClip(other, "Autre son", beats = 4, release = 2f))
        }
        val first = take.spans.first { take.clips[it.pad]!!.name == "Son 0" }
        assertEquals("the first one's « Fin » was not heard", 0f, take.clips[first.pad]!!.release, 0f)
        val second = take.spans.first { take.clips[it.pad]!!.name == "Autre son" }
        assertEquals(2f, take.clips[second.pad]!!.release, 0f)
    }

    /** Control: stopped by the finger, its « Fin » is heard, and kept. */
    @Test
    fun control_aPadStoppedByTheFingerKeepsItsFin() {
        val take = taken { it.toggleLive(0) }
        assertEquals(2f, take.clips[take.spans.first().pad]!!.release, 0f)
    }
}
