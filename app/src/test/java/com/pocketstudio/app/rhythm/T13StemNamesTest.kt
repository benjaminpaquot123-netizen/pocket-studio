package com.pocketstudio.app.rhythm

import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.Note
import com.pocketstudio.model.NoteClip
import com.pocketstudio.model.Project
import com.pocketstudio.model.addTrack
import com.pocketstudio.model.track
import com.pocketstudio.model.withTrack
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Tour 12, S-g19 (seat Ba #237, drill Pro) and P-g16 (compo-pro lotB/a): « Piste par piste » named its files
 * « synthe », « piste2-accords », « piste3-m-lodie », « piste4-arp-ge ». « Une piste = un fichier au nom lisible
 * et accentué, sans piste oubliée. »
 */
class T13StemNamesTest {
    private val notes = NoteClip(notes = listOf(Note(0, 4, 60)))

    private fun drill(vararg names: String): Project {
        var p = Project(drums = DrumPattern().toggle(0, 0))
        p = p.withTrack(p.track(0).copy(name = "Basse 808", notes = notes))
        for (n in names) p = p.addTrack(n)!!.let { q -> q.withTrack(q.tracks.last().copy(notes = notes)) }
        return p
    }

    @Test
    fun sg19_eachTrackFileIsNamedAfterItsTrackWithItsAccents() {
        assertEquals(listOf("batterie", "basse-808", "accords", "mélodie", "arpège"),
            stemExports(drill("Accords", "Mélodie", "Arpège"), song = false).map { it.first })
    }

    @Test
    fun pg16_twoTracksOfOneNameStillGiveTwoFiles() {
        val files = stemExports(drill("Accords", "Accords"), song = false)
        assertEquals(listOf("batterie", "basse-808", "accords", "accords-2"), files.map { it.first })
        assertEquals("one channel a file", files.size, files.map { it.second }.distinct().size)
    }
}
