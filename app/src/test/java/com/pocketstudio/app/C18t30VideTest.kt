package com.pocketstudio.app

import com.pocketstudio.app.remix.RemixFromHome
import com.pocketstudio.app.remix.RemixWay
import com.pocketstudio.app.remix.SongInfo
import com.pocketstudio.app.remix.StemSet
import com.pocketstudio.model.ProjectJson
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** V1-200: « Dans un nouveau morceau » opens a song with nothing placed; the separated song waits in the Remix. */
class C18t30VideTest {
    private val set = StemSet(File("build/c18t30/song"), "Ma chanson", 60.0, 1L, SongInfo(bpm = 120.0, firstBeat = 0.0, root = 9, minor = true))

    @Test
    fun anEmptySongHasNothingPlacedAndTheSongWaitsInTheRemix() {
        val made = RemixFromHome.projectFor(set, RemixWay.Source)
        assertEquals("something is placed in the « morceau vide »", emptyList<Any>(), made.song)
        assertEquals(set.id, made.remix.setId)
        assertTrue("the song waits in silence", made.remix.stems.all { it.mute })
    }

    @Test
    fun openedAgainItIsStillEmpty() {
        val again = ProjectJson.decode(ProjectJson.encode(RemixFromHome.projectFor(set, RemixWay.Source)))
        assertEquals("the song placed itself when the project was opened again", emptyList<Any>(), again.song)
        assertEquals(set.id, again.remix.setId)
    }

    /** Control: a song made from it still has it placed from the first bar. */
    @Test
    fun controlASongBuiltOnItHasItPlaced() {
        assertEquals(1, RemixFromHome.projectFor(set, RemixWay.Build).song.size)
    }
}
