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

/** C18T-07: « Partager » on a file that is gone since. */
@RunWith(RobolectricTestRunner::class)
class C18t07PartageTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    @After
    fun end() {
        ExportRun.end(null)
        ExportRun.startedAt = null
    }

    private fun made(name: String): File = WavExporter.newFile(app, name).apply { writeBytes(ByteArray(4_096)) }

    /** A song exported, over an hour goes by, a video or a performance's files are made, then Mix's « Partager » on the song. */
    @Test
    fun aFileGoneSinceIsNotOfferedToTheOtherApp() {
        ExportRun.begin(app, "Premier") {}
        val first = made("Premier")
        ExportRun.end(null)
        val then = System.currentTimeMillis() - 61 * 60_000L
        assertTrue(first.setLastModified(then))
        ExportRun.startedAt = then - 1_000
        made("Sauvegarde")
        assertTrue("the test's own premise: with no newer export begun, the file stays", first.exists())
        ExportRun.begin(app, "Vidéo") {}
        made("Video")
        ExportRun.end(null)
        assertFalse("the test's own premise: the newer export took the first file away", first.exists())
        assertFalse("Android's share menu opens on ${first.name}, a file that is gone", WavExporter.share(app, first))
    }
}
