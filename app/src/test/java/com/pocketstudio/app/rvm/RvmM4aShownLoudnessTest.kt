package com.pocketstudio.app.rvm

import com.pocketstudio.app.audio.AudioDecoder
import com.pocketstudio.app.rhythm.m4aShownLufs
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * LOT-COMPO-SORTIE-2: an M4A that [com.pocketstudio.app.export.M4aGuard] encoded lower says the
 * loudness of the file written, not the mix's. REV-156 (4): the M4A check reads samples without boxing.
 */
class RvmM4aShownLoudnessTest {
    @Test
    fun anM4aEncodedLowerSaysItsOwnLoudness() {
        // Encoded 2 dB lower (gain 10^(-2/20)): −9 LUFS mix, −11 LUFS file.
        assertEquals(-11.0, m4aShownLufs(-9.0, Math.pow(10.0, -2.0 / 20).toFloat())!!, 0.01)
        assertEquals(-9.0, m4aShownLufs(-9.0, 1f)!!, 0.0)
        assertNull(m4aShownLufs(null, 0.5f))
    }

    @Test
    fun theDecodedSamplesAreNotBoxed() {
        val scan = AudioDecoder::class.java.methods.first { it.name == "scan" }
        val sink = scan.parameterTypes.last()
        assertTrue("sample sink $sink", !kotlin.jvm.functions.Function2::class.java.isAssignableFrom(sink))
    }
}
