package com.pocketstudio.model.tuto

import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Tour 9, lot CYMBALE-RIDE, D1 (Benjamin's video of the acid techno course, 2026-12-14): « Dans les tutos acid
 * techno, hard techno et trance, à l'étape Cymbale, aucune case à toucher n'est une case du charleston ouvert. »
 * The ride's dotted cells were the offbeats the open hat had just taken: the cymbal fell on its hits and was lost in them.
 */
class Tour9CymbalNotOnOpenHatTest {
    private fun dotted(target: TutoTarget, id: String): Pair<Int, Set<Int>> {
        val step = TutoCourse.of(target.style.id)!!.chapters.flatMap { it.steps }.first { it.id == id }
        return TutoKind.of(step.check).dotted(step, target, 64) ?: error("${target.style.id} $id: no dotted cells")
    }

    @Test
    fun theCymbalsCellsAreNoneOfTheOpenHats() {
        val bad = ArrayList<String>()
        for (style in listOf("acid_techno", "hard_techno", "trance")) {
            val target = TutoTarget.of(style)!!
            val (rideLane, ride) = dotted(target, "ride_do")
            val (hatLane, open) = dotted(target, "open_hat_do")
            if (rideLane != 12 || hatLane != 6) bad += "$style: lanes $rideLane / $hatLane"
            if (ride.isEmpty()) bad += "$style: no cymbal cell"
            val shared = ride.intersect(open)
            if (shared.isNotEmpty()) bad += "$style: cymbal cells $ride, open hat $open, shared ${shared.sorted()}"
        }
        assertTrue(bad.joinToString("\n"), bad.isEmpty())
    }

    /**
     * Relecture of the lot: the Cymbal pad is also the crash's (CRASH_LANE). A ride on cell 0 lit the cell the
     * « crash » step asks for, so that step was done before the student touched anything.
     */
    @Test
    fun theRideLeavesTheCrashCellFree() {
        val bad = ArrayList<String>()
        for (style in listOf("acid_techno", "hard_techno", "trance")) {
            val target = TutoTarget.of(style)!!
            val (lane, ride) = dotted(target, "ride_do")
            if (lane == TutoChecks.CRASH_LANE && 0 in ride) bad += "$style: the ride takes the crash's cell 0 ($ride)"
        }
        assertTrue(bad.joinToString("\n"), bad.isEmpty())
    }
}
