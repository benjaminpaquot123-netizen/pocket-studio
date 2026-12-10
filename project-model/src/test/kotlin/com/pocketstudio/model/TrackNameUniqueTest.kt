package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Lot COQUILLE-1, T12-76: « Deux pistes n'ont jamais le même nom. » (three « Mélodie » tracks side by side). */
class TrackNameUniqueTest {
    private fun names(p: Project) = p.instrumentTracks.map { it.name }

    @Test
    fun threeMelodyTracksHaveThreeNames() {
        var p = Project()
        repeat(3) { p = NewTracks.add(p, TrackKind.Melody, null)!! }
        val n = names(p)
        assertEquals(n.toString(), n.size, n.toSet().size)
        assertTrue(n.toString(), n.containsAll(listOf("Mélodie", "Mélodie 2", "Mélodie 3")))
    }

    @Test
    fun aCopyOfACopyTakesTheNextNumber() {
        var p = Project().addTrack("Basse")!!
        val id = p.instrumentTracks.first { it.name == "Basse" }.id
        p = p.duplicateTrack(id)!!
        p = p.duplicateTrack(id)!!
        val n = names(p)
        assertEquals(n.toString(), n.size, n.toSet().size)
        assertTrue(n.toString(), n.containsAll(listOf("Basse", "Basse 2", "Basse 3")))
    }

    @Test
    fun aLongNameStaysWithinTheLimitAndUnique() {
        val long = "x".repeat(InstrumentTrack.MAX_NAME)
        var p = Project().addTrack(long)!!
        p = p.addTrack(long)!!
        val n = names(p)
        assertEquals(n.toString(), n.size, n.toSet().size)
        assertTrue(n.toString(), n.all { it.length <= InstrumentTrack.MAX_NAME })
    }

    @Test
    fun theDefaultNameNeverRepeatsATrackLeft() {
        // Two tracks, the first added removed: « Piste 3 » counted from the size would meet the one left.
        var p = Project().addTrack()!!.addTrack()!!
        p = p.removeTrack(p.instrumentTracks.first { it.name == "Piste 2" }.id)
        p = p.addTrack()!!
        val n = names(p)
        assertEquals(n.toString(), n.size, n.toSet().size)
        assertTrue(n.toString(), n.all { Regex("""Piste \d+""").matches(it) || !it.startsWith("Piste") })
    }

    @Test
    fun aCopyKeepsANumberThatIsPartOfTheName() {
        val p = Project().addTrack("Basse 808")!!
        val copy = p.duplicateTrack(p.instrumentTracks.single { it.name == "Basse 808" }.id)!!
        assertTrue(names(copy).toString(), "Basse 808 2" in names(copy))
    }
}
