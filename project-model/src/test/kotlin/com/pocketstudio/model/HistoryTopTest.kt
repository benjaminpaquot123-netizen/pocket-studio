package com.pocketstudio.model

import org.junit.Assert.assertNotSame
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Test

/**
 * Remix code 1215, R2: the workshop banner's « Annuler » takes back the piece it put only while that put is still the
 * last step. [History.top] names that step: the same while it merges, another one for any other change.
 */
class HistoryTopTest {
    @Test
    fun aStepKeepsItsNameOnlyUntilSomethingElseHappens() {
        val h = History(0, coalesceWindowMs = 600)
        assertNull(h.top)
        h.push(1, "vol", nowMs = 0)
        val put = h.top
        h.push(2, "vol", nowMs = 100)
        assertSame("a merged edit is the same step", put, h.top)
        h.push(3, "pan", nowMs = 200)
        assertNotSame(put, h.top)
        h.undo()
        assertSame(put, h.top)
        h.redo()
        assertNotSame("a redone step is another one", put, h.top)
        h.rebase { it }
        assertNotSame(put, h.top)
    }
}
