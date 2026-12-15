package com.pocketstudio.app.remix

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.model.CutPiece
import com.pocketstudio.model.CutShelf
import com.pocketstudio.model.CutShelfJson
import com.pocketstudio.model.SongCuts
import com.pocketstudio.model.StemCuts
import com.pocketstudio.separation.Demucs
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/**
 * A4 (lot ATELIER-RANGEMENT): « Je sépare 5 autres chansons : les pistes d'une chanson qui a des bouts restent sur le
 * téléphone. » Text stands for the audio: no song here.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class StemsWithCutsNeverPurgedTest {
    private val app: Application = ApplicationProvider.getApplicationContext()
    private val frames = 60L * BOARD_RATE

    @After
    fun clean() {
        CutShelfStore.forget()
        listOf("stems", "projects", "projects-trash", "atelier").forEach { File(app.filesDir, it).deleteRecursively() }
        StemStore.pin(app, null)
    }

    private fun separated(key: String): StemSet {
        val dir = StemStore.dirFor(app, key).apply { mkdirs() }
        Demucs.STEMS.forEach { File(dir, "$it.wav").writeText("pcm") }
        Thread.sleep(3)  // distinct creation times
        return StemStore.commit(dir, "Chanson $key", 60.0, SongInfo())
    }

    @Test
    fun aSongWithPiecesKeepsItsStems() {
        val cut = separated("cut")
        CutShelfStore.of(app).sync(
            SongCuts(cut.id, listOf(StemCuts(3, listOf(CutPiece(0, 480_000), CutPiece(480_000, frames))))),
            "Chanson cut", frames,
        )
        val others = (1..5).map { separated("other$it") }
        StemStore.prune(app)
        val left = StemStore.list(app).map { it.id }.toSet()
        assertTrue("the song that has pieces keeps its stems: $left", cut.id in left)
        assertEquals("the others follow the usual rule (the ${StemStore.KEEP} most recent)", others.takeLast(StemStore.KEEP).map { it.id }.toSet() + cut.id, left)
    }

    @Test
    fun aSongWithoutPiecesFollowsTheUsualRule() {
        val old = separated("old")
        (1..5).forEach { separated("other$it") }
        StemStore.prune(app)
        assertTrue(old.id !in StemStore.list(app).map { it.id })
    }

    /** The list of pieces as the phone finds it at the next start: [index] and [backup] written as given. */
    private fun listOnDisk(index: String, backup: String?) {
        CutShelfStore.forget()
        val dir = File(app.filesDir, "atelier").apply { mkdirs() }
        File(dir, "index.json").writeText(index)
        backup?.let { File(dir, "index.bak").writeText(it) }
    }

    @Test
    fun anUnreadableListPurgesNothing() {
        val all = (1..6).map { separated("song$it") }
        listOnDisk(index = "{ broken", backup = "broken too")
        StemStore.prune(app)
        assertEquals(
            "nobody knows any more which songs have pieces: every song keeps its stems",
            all.map { it.id }.toSet(), StemStore.list(app).map { it.id }.toSet(),
        )
    }

    @Test
    fun aListBackFromItsBackupPurgesNothing() {
        val all = (1..6).map { separated("song$it") }
        // The backup is the list of before the last save: it may not know the song cut last.
        listOnDisk(index = "{ broken", backup = CutShelfJson.encode(CutShelf()))
        StemStore.prune(app)
        assertEquals(
            "the list came back one save late: every song keeps its stems",
            all.map { it.id }.toSet(), StemStore.list(app).map { it.id }.toSet(),
        )
    }

    @Test
    fun aListLostAtAnEarlierStartStillPurgesNothing() {
        val all = (1..6).map { separated("song$it") }
        listOnDisk(index = "{ broken", backup = null)  // saved once only: no backup yet
        CutShelfStore.of(app)   // first start: the broken file is set aside
        CutShelfStore.forget()  // the next start finds no list file at all
        StemStore.prune(app)
        assertEquals(
            "the list is still lost at the second start: every song keeps its stems",
            all.map { it.id }.toSet(), StemStore.list(app).map { it.id }.toSet(),
        )
    }
}
