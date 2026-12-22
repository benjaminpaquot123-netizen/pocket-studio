package com.pocketstudio.app.human

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/**
 * Tour 18 (SONS-GARDES): « Le dossier d'un siège commité se rejoue en strict sans diverger au premier écran. » Most of the
 * seats committed in wave 1 hold their screens and their journal, not their sound-N.txt nor their cmd-N.txt: the strict
 * replay compared a screen with its sound to one without and diverged at once. The journal holds what is missing.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = HumanTester.PHONE)
class BenchCommittedSeatReplayTest : HumanTester("siege-commite") {
    @Before
    fun notOnTheBench() = assumeTrue("not while the bench runs seats", System.getProperty("ps.human.dir").isNullOrBlank())

    private fun played(name: String): File {
        val dir = kotlin.io.path.createTempDirectory(name).toFile()
        listOf("attends", "attends", "fin").forEachIndexed { i, c -> File(dir, "cmd-${i + 1}.txt").writeText(c) }
        seatLoop(dir, SeatOptions(), File(dir, "journal.txt"))
        return dir
    }

    /** A seat played on this screen, as it is committed: without the files [dropped]. */
    private fun committed(dropped: Regex): File {
        begin()
        // The first screen settles before the origin is played: both seats then start on the same one.
        played("avant")
        val origin = played("commite")
        val gone = origin.listFiles()!!.filter { it.name.matches(dropped) }
        assertTrue("files to leave out: ${origin.list()!!.toList()}", gone.isNotEmpty())
        gone.forEach { it.delete() }
        return origin
    }

    private fun replay(origin: File): String {
        val seat = kotlin.io.path.createTempDirectory("rejeu").toFile()
        File(seat, "start.txt").writeText("rejeu=${origin.path}\nrejeu.n=2\n")
        val (o, _) = SeatOptions.read(File(seat, "start.txt"))
        seatLoop(seat, o, File(seat, "journal.txt"))
        return File(seat, "rejeu.txt").readText()
    }

    @Test
    fun aSeatWithoutItsSoundFilesReplays() = assertEquals("reproduit", replay(committed(Regex("sound-\\d+\\.txt"))))

    @Test
    fun aSeatWithoutItsSoundsNorItsGesturesReplays() = assertEquals("reproduit", replay(committed(Regex("(sound|cmd)-\\d+\\.txt"))))

    @Test
    fun aScreenThatDiffersStillDiverges() {
        val origin = committed(Regex("sound-\\d+\\.txt"))
        File(origin, "journal.txt").let { j -> j.writeText(j.readText().replace(Regex("(?m)^(#1 ROUTE .*EMPREINTE )\\w+"), "\$1" + "0000")) }
        val verdict = replay(origin)
        assertTrue(verdict, verdict.startsWith("divergé au pas 0"))
    }
}
