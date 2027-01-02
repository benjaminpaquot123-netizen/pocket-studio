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
 * Lot F30, SEA-58 (seat tour-5 C c: « chaque fichier affiche 1 KB »): guard. The index may hold a wrong size that is not
 * zero (1 Ko for a file of several Mo): « Quand je regarde Mes fichiers, chaque fichier affiche sa vraie taille. »
 */
@RunWith(RobolectricTestRunner::class)
class F30SizeTest {
    class Media : ContentProvider() {
        override fun onCreate() = true
        override fun query(uri: Uri, p: Array<out String>?, s: String?, a: Array<out String>?, o: String?): Cursor {
            val c = MatrixCursor(p ?: arrayOf())
            if (uri.toString().contains("/audio/")) {
                c.addRow(arrayOf<Any?>(8L, "Beat-20261108-103000.m4a", 1_024L, 1_794_046_502L, "audio/mp4"))
                c.addRow(arrayOf<Any?>(9L, "Beat-20261108-104500.wav", 1_024L, 1_794_047_400L, "audio/wav"))
            }
            return c
        }
        override fun openFile(uri: Uri, mode: String): ParcelFileDescriptor =
            ParcelFileDescriptor.open(if (uri.lastPathSegment == "8") small else big, ParcelFileDescriptor.MODE_READ_ONLY)
        override fun getType(uri: Uri): String? = null
        override fun insert(uri: Uri, values: ContentValues?): Uri? = null
        override fun delete(uri: Uri, s: String?, a: Array<out String>?) = 0
        override fun update(uri: Uri, v: ContentValues?, s: String?, a: Array<out String>?) = 0
    }

    companion object {
        lateinit var small: File
        lateinit var big: File
    }

    private fun file(bytes: Long) = File.createTempFile("f30", ".bin").apply { deleteOnExit(); RandomAccessFile(this, "rw").use { it.setLength(bytes) } }

    @Test
    fun eachFileShowsItsOwnSizeNotTheIndexs() {
        I18n.lang = Lang.FR
        small = file(3_250_586L) // 3,1 Mo
        big = file(28_311_552L) // 27,0 Mo
        Robolectric.setupContentProvider(Media::class.java, MediaStore.AUTHORITY)
        val shown = MyExports.list(RuntimeEnvironment.getApplication()).associate { it.name to MyExports.detail(it) }
        assertTrue("$shown", shown["Beat-20261108-103000.m4a"]!!.endsWith("3,1 Mo"))
        assertTrue("$shown", shown["Beat-20261108-104500.wav"]!!.endsWith("27,0 Mo"))
    }
}
