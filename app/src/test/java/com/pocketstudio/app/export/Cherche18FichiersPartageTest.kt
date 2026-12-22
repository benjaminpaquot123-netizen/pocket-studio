package com.pocketstudio.app.export

import android.app.Application
import android.content.ContentProvider
import android.content.ContentValues
import android.database.Cursor
import android.database.MatrixCursor
import android.net.Uri
import android.provider.MediaStore
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import org.junit.After
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import java.io.File

/** CHERCHE-18, zone « fichiers »: where an exported file is said to be, red on the frozen code. */
@RunWith(RobolectricTestRunner::class)
class Cherche18FichiersPartageTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    @After
    fun end() {
        ExportRun.end(null)
        ExportRun.startedAt = null
    }

    /** Android's shared folders with no room left: they take no new file and hold none. */
    class FullMedia : ContentProvider() {
        override fun onCreate() = true
        override fun query(uri: Uri, p: Array<out String>?, s: String?, a: Array<out String>?, o: String?): Cursor = MatrixCursor(p ?: arrayOf())
        override fun getType(uri: Uri): String? = null
        override fun insert(uri: Uri, values: ContentValues?): Uri? = null
        override fun delete(uri: Uri, s: String?, a: Array<out String>?) = 0
        override fun update(uri: Uri, v: ContentValues?, s: String?, a: Array<out String>?) = 0
    }

    private fun made(name: String): File = WavExporter.newFile(app, name).apply { writeBytes(ByteArray(4_096)) }

    @Test
    fun aFileSaidInMyFilesIsThere() {
        I18n.lang = Lang.FR
        Robolectric.setupContentProvider(FullMedia::class.java, MediaStore.AUTHORITY)
        val file = made("Mon morceau")
        val inMusic = WavExporter.copyToMusic(app, file)
        assertFalse("the test's own premise: the copy could not be made", inMusic)
        val said = exportDoneText(listOf(file.name), inMusic).replace('\n', ' ')
        val listed = MyExports.list(app).map { it.name }
        assertTrue("said « $said », but « Mes fichiers » lists $listed", "Mes fichiers" !in said || file.name in listed)
    }

    /**
     * The same after « Partager mon morceau », the menu closed with no app picked. The window has [savedInMusic] at hand
     * but does not hand it over: a repair may add it as a parameter here.
     */
    @Test
    fun aSongNotSentIsNotSaidInMyFilesEither() {
        I18n.lang = Lang.FR
        Robolectric.setupContentProvider(FullMedia::class.java, MediaStore.AUTHORITY)
        val file = made("Mon morceau")
        val ready = listOf(shareReadyText(listOf(file), WavExporter.copyToMusic(app, file)))
        val said = shareBack(ready, listOf(file.name), returned = true, picked = false).second.joinToString(" ")
        val listed = MyExports.list(app).map { it.name }
        assertTrue("said « $said », but « Mes fichiers » lists $listed", "Mes fichiers" !in said || file.name in listed)
    }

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
