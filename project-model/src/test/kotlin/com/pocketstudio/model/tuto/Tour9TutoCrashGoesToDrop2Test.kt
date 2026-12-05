package com.pocketstudio.model.tuto

import com.pocketstudio.model.Project
import com.pocketstudio.model.allScenes
import com.pocketstudio.model.switchScene
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Tour 9, tuto series 0.22.1-2, U24: « pose une cymbale sur le Drop et le Drop 2 »: once the Drop has its cymbal,
 * the panel offers « Aller dans la partie « Drop 2 » » (it used to keep pointing at the Drop, done already).
 */
class Tour9TutoCrashGoesToDrop2Test {
    private fun upTo(style: String, id: String): Project {
        val target = TutoTarget.of(style)!!
        var p = target.blank()
        for (s in TutoCourse.of(style)!!.chaptersFor(TutoLevel.Pro).flatMap { it.steps }) {
            if (s.id == id) return p
            if (s.listening) continue
            var tries = 0
            while (!TutoChecks.done(s, p, target, null) && tries++ < 8) {
                val need = TutoChecks.need(s, p, target, null)
                val q = need?.let { TutoChecks.fulfil(it, s, p, target)?.first } ?: TutoChecks.show(s, p, target) ?: break
                if (q == p) break
                p = q
            }
        }
        error("no step $id")
    }

    @Test
    fun theDropDoneTheNeedIsTheDrop2() {
        for (style in listOf("house", "speed_garage")) {
            val target = TutoTarget.of(style)!!
            val s = TutoCourse.of(style)!!.chaptersFor(TutoLevel.Pro).flatMap { it.steps }.first { it.check == "crash" && "Drop 2" in it.part }
            val p = upTo(style, s.id)
            val crashed = TutoChecks.inScene(p, "Drop") { q -> q.copy(drums = q.drums.setHit(TutoChecks.CRASH_LANE, 0, true)) }!!
            val onDrop = crashed.switchScene(crashed.allScenes.indexOfFirst { TutoChecks.labelIs(it.label, "Drop") })
            assertEquals("$style: the Drop has its cymbal: go to the Drop 2", TutoNeed.Scene("Drop 2"), TutoChecks.need(s, onDrop, target, null))
            val fulfilled = TutoChecks.fulfil(TutoNeed.Scene("Drop 2"), s, onDrop, target)!!.first
            assertTrue("$style: now on the Drop 2", TutoChecks.labelIs(fulfilled.allScenes[fulfilled.scene].label, "Drop 2"))
        }
    }
}
