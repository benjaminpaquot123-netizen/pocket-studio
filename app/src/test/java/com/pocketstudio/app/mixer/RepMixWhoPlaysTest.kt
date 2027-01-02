package com.pocketstudio.app.mixer

import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import com.pocketstudio.model.AudioClip
import com.pocketstudio.model.AudioTrack
import com.pocketstudio.model.DefaultNames
import com.pocketstudio.model.Freeze
import com.pocketstudio.model.Project
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.allScenes
import com.pocketstudio.model.instrumentTracks
import com.pocketstudio.model.partView
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** Lot REP-MIX, T12-74: « Qui joue où » names only the tracks with notes or a sound in that part. */
@RunWith(RobolectricTestRunner::class)
class RepMixWhoPlaysTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun anEmptyProjectPlaysNothing() {
        val who = whoPlaysWhere(Project().copy(song = listOf(SongPart(0))).sanitized())
        assertEquals("empty tracks named: $who", emptyList<String>(), who.single().second)
    }

    @Test
    fun eachPartNamesTheTracksWithSomethingInIt() {
        val p = com.pocketstudio.app.nav.acidTechnoSong()
        val who = whoPlaysWhere(p)
        assertEquals(p.song.size, who.size)
        assertTrue("nobody plays anywhere: $who", who.any { it.second.isNotEmpty() })
        p.song.forEachIndexed { i, part ->
            val v = p.partView(part)
            val drums = part.plays(SongPart.DRUMS) && v.drums.lanes.any { l -> l.hits.keys.any { it < v.drums.steps } }
            val acid = part.plays(SongPart.ACID) && v.acid.steps.take(v.acid.length).any { it.gate }
            assertEquals("part $i drums: ${who[i]}", drums, "Batterie" in who[i].second)
            assertEquals("part $i acid: ${who[i]}", acid, DefaultNames.shown(DefaultNames.ACID) in who[i].second)
        }
    }

    /** The acid techno song with parts [a] then [b], its audio track 0 holding [clip]. */
    private fun withClip(clip: AudioClip, a: SongPart, b: SongPart): Project {
        val p = com.pocketstudio.app.nav.acidTechnoSong().copy(song = listOf(a, b))
        return p.copy(audioTracks = listOf(AudioTrack(id = 0, name = "Voix", clip = clip)))
    }

    private fun partsOf(p: Project, name: String) = whoPlaysWhere(p).map { name in it.second }

    @Test
    fun aTakeOfOnePartIsNotNamedInTheOthers() {
        val p = withClip(AudioClip("voix.wav", "Voix", seconds = 2.0, scene = 0), SongPart(0), SongPart(1))
        assertEquals(listOf(true, false), partsOf(p, "Voix"))
    }

    @Test
    fun aShortSoundLaidOnTheSongIsNamedWhereItPlays() {
        val p = withClip(AudioClip("voix.wav", "Voix", seconds = 1.0, song = true), SongPart(0), SongPart(0))
        assertEquals(listOf(true, false), partsOf(p, "Voix"))
    }

    /** A frozen track's sound lasts the whole song, silence included: it is named where its notes are. */
    @Test
    fun aFrozenTrackIsNamedWhereItsNotesAre() {
        val base = com.pocketstudio.app.nav.acidTechnoSong()
        val id = base.instrumentTracks.first().id
        val filled = { p: Project, s: Int -> p.partView(SongPart(s)).let { v -> if (id == 0) v.synthNotes else v.tracks.first { it.id == id }.notes }.notes.isNotEmpty() }
        val scenes = base.allScenes.indices.toList()
        val with = scenes.first { filled(base, it) }
        val without = scenes.first { !filled(base, it) }
        val song = base.copy(song = listOf(SongPart(with), SongPart(without)))
        val p = requireNotNull(Freeze.frozen(song, id, "gele.wav", 600.0, "Gelée"))
        assertEquals(listOf(true, false), partsOf(p, "Gelée"))
    }

    /** Second review: the tracks are on, only empty (or the remix alone plays): « rien n'est allumé » was untrue. */
    @Test
    fun aPartWithoutNotesDoesNotSayThatNothingIsOn() {
        compose.setContent {
            com.pocketstudio.ui.PocketStudioTheme {
                WhatPlaysContent(emptyList(), null, null, emptyList(), {}, {}, {}, who = listOf("1. A" to emptyList()))
            }
        }
        compose.onNodeWithTag("what_plays_who_0").assertTextEquals("1. A : aucune de tes pistes n'y joue")
    }
}
