package com.pocketstudio.app.mixer

import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.CommandSink.Install
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.AutomationLane
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Test

/** Lot RESTES-2, CMA-62: « La courbe de la partie Break montre ses 8 mesures. » The engine is told the curve's whole loop. */
class Restes2CurveStepsTest {
    private val modes = mutableListOf<Int>()

    private val recorder = object : CommandSink {
        override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) { if (type == CMD_AUTOMATION_MODE) modes += b }
        override fun scheduleFrom(target: Long, frame: Long) = Unit
        override fun install(target: Long, kind: Install, index: Int, sample: Long) = Unit
        override fun sampleCreate(data: FloatArray, channels: Int, sampleRate: Int): Long = 0
        override fun sampleFrames(handle: Long): Long = 0
        override fun sampleRelease(handle: Long) = Unit
        override fun exportCreate(): Long = 0
        override fun exportRender(
            target: Long, path: String, frames: Long, tailFrames: Long, fadeOutFrames: Long, autoTail: Boolean, floatWav: Boolean,
            sampleRate: Int, bits: Int,
        ): ExportResult = throw UnsupportedOperationException()
        override fun exportRenderFloat(target: Long, frames: Long, tailFrames: Long): FloatArray = FloatArray(0)
        override fun exportDestroy(target: Long) = Unit
    }

    @After fun done() { NativeEngine.sink = null }

    /** A curve over a Break of 8 bars (128 steps) reaches the engine whole, not cut at 64. */
    @Test
    fun aCurveOfEightBarsIsSentWhole() {
        NativeEngine.sink = recorder
        NativeEngine.setAutomationMode(0, 0, AutomationLane.STEPS, loopSteps = AutomationLane.STEPS)
        assertEquals(1, modes.size)
        assertEquals(AutomationLane.STEPS, (modes[0] shr 8) and 0xFF)
    }

    private companion object { const val CMD_AUTOMATION_MODE = 58 }
}
