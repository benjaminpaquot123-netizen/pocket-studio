package com.pocketstudio.app.audio

import com.pocketstudio.engine.NativeEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** REV-8: a full command queue never loses a gesture silently. */
class LiveGestureDropTest {
    @Test
    fun aGestureTheQueueRefusedIsCountedAndOneItTookIsNot() {
        val before = NativeEngine.droppedLiveGestures
        assertTrue(NativeEngine.noteLiveGesture(true))
        assertEquals(before, NativeEngine.droppedLiveGestures)
        assertFalse(NativeEngine.noteLiveGesture(false))
        assertFalse(NativeEngine.noteLiveGesture(false))
        assertEquals(before + 2, NativeEngine.droppedLiveGestures)
    }
}
