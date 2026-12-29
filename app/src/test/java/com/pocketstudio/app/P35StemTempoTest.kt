package com.pocketstudio.app

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.remix.SongInfo
import com.pocketstudio.app.remix.StemStore
import com.pocketstudio.separation.Demucs
import java.io.File
import org.json.JSONObject
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** S-28a-3: a song analysed by an older app gets the finer tempo without being chosen again. */
@RunWith(RobolectricTestRunner::class)
class P35StemTempoTest {
    private val app: Application = ApplicationProvider.getApplicationContext()
    private val real = StemStore.tempoOf
    private var analyses = 0

    @After
    fun tearDown() {
        StemStore.tempoOf = real
        File(app.filesDir, "stems").deleteRecursively()
    }

    /** A song as an older app left it: no version of the analysis in its file. */
    private fun oldSong(at: Long = 1_000L): File = StemStore.dirFor(app, "vieille").apply {
        mkdirs()
        Demucs.STEMS.forEach { File(this, "$it.wav").writeBytes(ByteArray(64)) }
        File(this, "stems.json").writeText(
            JSONObject().put("name", "Vieille").put("seconds", 60.0).put("createdAt", at)
                .put("bpm", 124.0).put("firstBeat", 0.2).put("root", 9).put("minor", true).toString(),
        )
    }

    private fun finds(bpm: Double, first: Double) {
        StemStore.tempoOf = { drums -> assertEquals("drums.wav", drums.name); analyses++; bpm to first }
    }

    @Test
    fun aSongAnalysedBeforeGetsTheFinerTempoOnce() {
        oldSong()
        finds(124.37, 0.215)
        val set = StemStore.list(app).single()
        assertEquals(SongInfo(124.37, 0.215, 9, true), set.info)
        assertEquals("its place in the list moved", 1_000L, set.createdAt)
        assertEquals(124.37, StemStore.list(app).single().info.bpm, 0.0)
        assertEquals("analysed again at each opening", 1, analyses)
    }

    /** Controls: no tempo found keeps the old one; a song of today is not analysed again; used meanwhile, still to do. */
    @Test
    fun nothingElseChanges() {
        val dir = oldSong()
        finds(0.0, 0.0)
        StemStore.touch(StemStore.read(dir)!!)
        assertEquals(124.0, StemStore.list(app).single().info.bpm, 0.0)
        assertEquals(1, analyses)
        StemStore.commit(dir, "Neuve", 60.0, SongInfo(bpm = 90.0))
        assertEquals(90.0, StemStore.list(app).single().info.bpm, 0.0)
        assertEquals(1, analyses)
    }
}
