package com.pocketstudio.app.restes

import com.pocketstudio.app.session.previewPasses
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Lot RESTES-C, défaut 5 (REVIEW.md phase 32, `drawPreview`): « Une longue boucle zoomée ne ralentit pas la ligne du temps. » */
class RestesCPreviewPassesTest {
    /** The passes a screen [width] px wide shows, counted one by one (the reference). */
    private fun shown(fromSteps: Int, partSteps: Int, loop: Int, left: Float, stepPx: Float, width: Float): List<Int> {
        val out = ArrayList<Int>()
        var base = -(fromSteps % loop)
        while (base < partSteps) {
            val l = left + base * stepPx
            if (l + loop * stepPx >= 0f && l <= width) out += base
            base += loop
        }
        return out
    }

    @Test
    fun aLongPartZoomedInWalksOnlyThePassesOnScreen() {
        // A long song part (a 16-step loop, 100 000 passes), zoomed in, scrolled deep into it.
        val loop = 16
        val part = loop * 100_000
        val stepPx = 12f
        val width = 1080f
        val left = -(loop * 70_000) * stepPx
        val passes = previewPasses(0, part, loop, left, stepPx, width).toList()
        assertTrue("${passes.size} passes walked for one screen", passes.size <= width / (loop * stepPx) + 3)
        val want = shown(0, part, loop, left, stepPx, width)
        assertTrue("the passes on screen were not drawn: $want", passes.containsAll(want) && want.isNotEmpty())
    }

    @Test
    fun everyPassOnScreenIsKeptAtTheEdges() {
        for (from in listOf(0, 5, 31)) for (left in listOf(-3000f, -100f, 0f, 400f)) for (px in listOf(1f, 3.5f, 20f)) {
            val want = shown(from, 200, 32, left, px, 800f)
            val got = previewPasses(from, 200, 32, left, px, 800f).toList()
            assertTrue("from=$from left=$left px=$px: $got misses $want", got.containsAll(want))
            assertTrue("from=$from left=$left px=$px: $got walks too much ($want)", got.size <= want.size + 2)
        }
        assertEquals(emptyList<Int>(), previewPasses(0, 0, 16, 0f, 4f, 800f).toList())
    }
}
