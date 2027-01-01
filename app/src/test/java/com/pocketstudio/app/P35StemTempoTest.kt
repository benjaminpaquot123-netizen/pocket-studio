package com.pocketstudio.app

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.remix.SongInfo
import com.pocketstudio.app.remix.StemSet
import com.pocketstudio.app.remix.StemStore
import com.pocketstudio.separation.Demucs
import java.io.File
import java.util.concurrent.Callable
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import org.json.JSONObject
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** S-28a-3: a song analysed by an older app gets the finer tempo without being chosen again. */
@RunWith(RobolectricTestRunner::class)
class P35StemTempoTest {
    private val app: Application = ApplicationProvider.getApplicationContext()
    private val real = StemStore.tempoOf
    @Volatile private var analyses = 0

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

    /** The song as the list reads it, once the analysis behind the list has [come]. */
    private fun finerSet(come: (StemSet) -> Boolean): StemSet {
        val until = System.currentTimeMillis() + 10_000
        while (true) {
            val set = StemStore.list(app).single()
            if (come(set)) return set
            assertTrue("the finer tempo never came: $set", System.currentTimeMillis() < until)
            Thread.sleep(10)
        }
    }

    /** The first opening shows the songs at once, and a project opened meanwhile never waits for the analysis. */
    @Test
    fun theAnalysisHoldsUpNothing() {
        val dir = oldSong()
        val started = CountDownLatch(1)
        val letGo = CountDownLatch(1)
        StemStore.tempoOf = { started.countDown(); letGo.await(10, TimeUnit.SECONDS); 124.37 to 0.215 }
        try {
            val first = Executors.newSingleThreadExecutor().submit(Callable { StemStore.list(app).single().name })
            assertEquals("Vieille", first.get(5, TimeUnit.SECONDS))
            assertTrue(started.await(5, TimeUnit.SECONDS))
            Executors.newSingleThreadExecutor().submit { StemStore.pin(app, null) }.get(5, TimeUnit.SECONDS)
            StemStore.touch(StemStore.read(dir)!!.copy(name = "Autre nom"))
        } finally {
            letGo.countDown()
        }
        assertEquals("Autre nom", finerSet { it.info.bpm == 124.37 }.name)
    }

    @Test
    fun aSongAnalysedBeforeGetsTheFinerTempoOnce() {
        oldSong()
        finds(124.37, 0.215)
        val set = finerSet { it.info.bpm == 124.37 }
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
        // touch() already writes « "analysis":1 »: only version 2 says that the analysis behind the list is over.
        assertEquals(124.0, finerSet { "\"analysis\":2" in File(dir, "stems.json").readText() }.info.bpm, 0.0)
        assertEquals(1, analyses)
        StemStore.commit(dir, "Neuve", 60.0, SongInfo(bpm = 90.0))
        assertEquals(90.0, StemStore.list(app).single().info.bpm, 0.0)
        assertEquals(1, analyses)
    }
}
