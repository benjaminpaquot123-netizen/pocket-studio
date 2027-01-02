package com.pocketstudio.app.record

import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.Project
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.SongVersion
import com.pocketstudio.model.copySceneTo
import com.pocketstudio.model.songBars
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * SEA-12 (reste): « Quand je compte les parties, le même nombre s'affiche sur tous les écrans. »
 * « Versions du morceau » counted the song's rows (19 passages) as « 19 parties »; it now says what the
 * share sheet says (CS-8, ShareSheet.kt): « 19 passages · 9 parties différentes ».
 */
class Sea12VersionsPartCountTest {
    private fun project(): Project {
        I18n.lang = Lang.FR
        var p = Project(drums = DrumPattern().toggle(0, 0)).sanitized()
        for (i in 1 until 9) p = p.copySceneTo(i)
        return p.copy(song = (0 until 19).map { SongPart(it % 9, 1) }).sanitized()
    }

    @Test
    fun the_song_now_counts_passages_and_different_parts() {
        val p = project()
        assertTrue("setup", p.song.size == 19 && p.song.map { it.scene }.distinct().size == 9)
        assertEquals("19 passages · 9 parties différentes · ${p.songBars} mes.", versionSizeWords(p.song, p.songBars))
    }

    @Test
    fun a_version_put_aside_counts_the_same_way() {
        val p = project()
        val q = p.copy(songVersions = listOf(SongVersion(at = 0L, song = p.song, scenes = p.scenes)))
        val detail = versionRows(q, now = 0L).single().detail
        assertTrue("version says « $detail »", detail.startsWith("19 passages · 9 parties différentes · "))
    }

    @Test
    fun a_song_without_repeats_still_says_parties() {
        I18n.lang = Lang.FR
        val song = listOf(SongPart(0, 1), SongPart(1, 1), SongPart(2, 1))
        assertEquals("3 parties · 12 mes.", versionSizeWords(song, 12))
    }
}
