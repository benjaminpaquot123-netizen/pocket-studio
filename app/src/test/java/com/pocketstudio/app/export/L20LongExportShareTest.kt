package com.pocketstudio.app.export

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import org.junit.After
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

/**
 * REV-62: « Partager » marche pour un export de plus d'une heure. An export's own files (a stems
 * export writes one per track) are never cleaned away by the files it asks for later, however long it runs.
 */
@RunWith(RobolectricTestRunner::class)
class L20LongExportShareTest {
    private val app: Application = ApplicationProvider.getApplicationContext()
    private val dir get() = File(app.cacheDir, "exports").apply { mkdirs() }

    @After
    fun end() {
        ExportRun.end(null)
        ExportRun.startedAt = null
    }

    @Test
    fun theFirstTrackOfAnExportLongerThanAnHourIsStillThereToShare() {
        val now = System.currentTimeMillis()
        ExportRun.begin(app, "Pistes") {}
        ExportRun.startedAt = now - 62 * 60_000L
        val firstTrack = File(dir, "first-track.wav").apply { writeText("x"); setLastModified(now - 61 * 60_000L) }
        WavExporter.newFile(app, "second track")
        assertTrue("the export's first file was deleted while it ran", firstTrack.exists())
    }

    @Test
    fun theFirstTrackIsStillThereToShareFromTheResultWindow() {
        // « Partager » comes after the export ends; a MIDI or project share made meanwhile asks for a file too.
        val now = System.currentTimeMillis()
        ExportRun.begin(app, "Pistes") {}
        ExportRun.startedAt = now - 62 * 60_000L
        val firstTrack = File(dir, "first-track.wav").apply { writeText("x"); setLastModified(now - 61 * 60_000L) }
        ExportRun.end("Prêt")
        WavExporter.newFile(app, "song.mid")
        assertTrue("the ended export's first file was deleted before it could be shared", firstTrack.exists())
    }

    @Test
    fun anOldExportIsStillCleanedAway() {
        val now = System.currentTimeMillis()
        val old = File(dir, "old.wav").apply { writeText("x"); setLastModified(now - 2 * 3_600_000L) }
        WavExporter.newFile(app, "song")
        assertFalse(old.exists())
        ExportRun.begin(app, "Pistes") {}
        val older = File(dir, "older.wav").apply { writeText("x"); setLastModified(now - 3 * 3_600_000L) }
        WavExporter.newFile(app, "song")
        assertFalse("a file from before the running export is cleaned", older.exists())
    }
}
