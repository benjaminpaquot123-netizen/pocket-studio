package com.pocketstudio.app.padlive

import com.pocketstudio.model.LiveClip
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** Lot P-57, S-20-1: « Je recharge un pad pendant une prise : dans « Pistes séparées », ses fichiers portent des noms clairs. » */
@RunWith(RobolectricTestRunner::class)
class P57NomsPistesTest : P57PadBench() {
    private fun names(same: Boolean): List<String> {
        val vm = ready()
        begin(vm)
        touch(vm, 17, 0)
        sink.clock = 45
        val other = sound(vm, if (same) "Son 0" else "Cloche")
        changePad(vm, 0, LiveClip(other, if (same) "Son 0" else "Cloche", beats = 4))
        idle()
        end(vm)
        written(vm)
        var shared: List<java.io.File>? = null
        vm.padLive.perf.shareForTest = { shared = it }
        vm.padLive.perf.shareStems(app)
        settle { shared != null }
        return shared!!.map { it.name }
    }

    @Test
    fun bothSoundsOfAPadSayTheirPad() {
        val names = names(same = false)
        assertEquals("$names", 2, names.size)
        assertTrue("$names", names.all { "-a1-" in it })
        assertTrue("$names", names.any { "cloche" in it } && names.any { "son-0" in it })
    }

    /** Two sounds of one name: numbered, so each file is told apart. */
    @Test
    fun twoSoundsOfOneNameAreNumbered() {
        val names = names(same = true)
        assertEquals("$names", 2, names.size)
        assertTrue("$names", names.any { "-a1-son-0-2" in it })
    }
}
