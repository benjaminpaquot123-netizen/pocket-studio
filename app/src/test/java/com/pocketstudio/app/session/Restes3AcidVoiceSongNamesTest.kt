package com.pocketstudio.app.session

import com.pocketstudio.app.nav.acidTechnoSong
import com.pocketstudio.app.ui.simpleTracks
import com.pocketstudio.app.ui.timelineRows
import com.pocketstudio.model.AudioClip
import com.pocketstudio.model.AudioTrack
import com.pocketstudio.model.DefaultNames
import com.pocketstudio.model.SongPart
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * Lot RESTES-3, SONS-54 (« Quand le morceau a une piste Acid 303 et une piste Voix, je les retrouve sous ces noms
 * dans Mon morceau »): the Mode simple's « Mes pistes » and the pro timeline's rows (the names Mon morceau shows,
 * through [DefaultNames.shown]) say « Acid 303 » and « Voix ». The Mix side is F36AcidAndVoiceNamesTest.
 */
@RunWith(RobolectricTestRunner::class)
class Restes3AcidVoiceSongNamesTest {
    private val song = acidTechnoSong().let {
        it.copy(audioTracks = it.audioTracks + AudioTrack(0, "Voix", clip = AudioClip("voix.wav", "Voix", seconds = 2.0, start = 0, song = true)))
    }

    @Test
    fun myTracksNameTheAcidAndTheVoice() {
        val tracks = simpleTracks(song)
        assertEquals("Acid 303", tracks.single { it.key == SongPart.ACID }.name)
        assertEquals("Voix", tracks.single { it.key == SongPart.audio(0) }.name)
    }

    @Test
    fun theTimelineRowsNameTheAcidAndTheVoice() {
        val rows = timelineRows(song)
        assertEquals("Acid 303", DefaultNames.shown(rows.single { it.key == SongPart.ACID }.name))
        assertEquals("Voix", DefaultNames.shown(rows.single { it.key == SongPart.audio(0) }.name))
    }
}
