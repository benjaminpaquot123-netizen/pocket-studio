package com.pocketstudio.app.coquille

import com.pocketstudio.app.session.songChordsUi
import com.pocketstudio.model.InstrumentTrack
import com.pocketstudio.model.Project
import com.pocketstudio.model.DefaultNames
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** SEA-19 (names): « Quand je regarde mes pistes, leurs noms sont ceux de ma chanson » (« Accords du morceau »'s chips). */
@RunWith(RobolectricTestRunner::class)
class Coquille4TrackNamesTest {
    @Test
    fun theChordsSheetsTrackChipsSayTheSongsNames() {
        val p = Project(
            name = "Essai", tracks = listOf(InstrumentTrack(1, "Basse acide"), InstrumentTrack(2, "Ma nappe")),
        ).sanitized()
        val names = songChordsUi(p, null, english = false).tracks.map { it.name }
        assertFalse("the old raw default name is not shown: $names", "Basse acide" in names)
        assertEquals("each chip says the name the song shows", p.tracks.map { DefaultNames.shown(it.name) }, names.filter { n -> p.tracks.any { DefaultNames.shown(it.name) == n } })
        assertEquals("a name of my own stays mine", true, "Ma nappe" in names)
    }
}
