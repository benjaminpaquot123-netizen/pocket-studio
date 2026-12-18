package com.pocketstudio.app.export

import android.content.ContentProvider
import android.content.ContentValues
import android.database.Cursor
import android.database.MatrixCursor
import android.net.Uri
import android.os.ParcelFileDescriptor
import android.provider.MediaStore
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import java.io.File
import java.io.RandomAccessFile

/**
 * Tour 12, P-g14 (seat compo-pro lotB/a): a 69 MB WAV read « 1 Ko » in « Mes fichiers », Android's index
 * still holding no size for the file the app had just written. « Mes fichiers affiche la vraie taille. »
 */
@RunWith(RobolectricTestRunner::class)
class T13MyFilesSizeTest {
    class Media : ContentProvider() {
        override fun onCreate() = true
        override fun query(uri: Uri, p: Array<out String>?, s: String?, a: Array<out String>?, o: String?): Cursor {
            val c = MatrixCursor(p ?: arrayOf())
            // Only the music collection holds the file; its SIZE column was never filled.
            if (uri.toString().contains("/audio/")) c.addRow(arrayOf<Any?>(7L, "Retro techno.wav", 0L, 1_764_000_000L, "audio/wav"))
            return c
        }
        override fun openFile(uri: Uri, mode: String): ParcelFileDescriptor = ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY)
        override fun getType(uri: Uri): String? = null
        override fun insert(uri: Uri, values: ContentValues?): Uri? = null
        override fun delete(uri: Uri, s: String?, a: Array<out String>?) = 0
        override fun update(uri: Uri, v: ContentValues?, s: String?, a: Array<out String>?) = 0
    }

    companion object {
        lateinit var file: File
    }

    @Test
    fun pg14_aWavOf69MbReads69MbNot1Kb() {
        I18n.lang = Lang.FR
        file = File.createTempFile("wav", ".wav").apply { deleteOnExit() }
        RandomAccessFile(file, "rw").use { it.setLength(72_351_744L) } // 69,0 Mo
        Robolectric.setupContentProvider(Media::class.java, MediaStore.AUTHORITY)
        val shown = MyExports.list(RuntimeEnvironment.getApplication()).map { MyExports.detail(it) }
        assertTrue("« Mes fichiers » shows $shown", shown.size == 1 && shown[0].endsWith("69,0 Mo"))
    }
}
