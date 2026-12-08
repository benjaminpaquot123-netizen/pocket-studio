package com.pocketstudio.app.export

import android.content.Intent
import android.net.Uri
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf

/**
 * Lot F30, DIALOG-26 (seat tour-5 C d): a file sent again from « Mes fichiers » left as « Partager le morceau · 2 » and
 * « Ton morceau « 2 » part avec WhatsApp »: the phone's index number, not the file's name. « Quand je renvoie un fichier
 * depuis Mes fichiers, la feuille de partage et l'envoi portent le nom du fichier, pas · 1 ou · 2. »
 */
@RunWith(RobolectricTestRunner::class)
class F30ShareNameTest {
    private fun sent(e: MyExport): Pair<Intent, Intent> {
        I18n.lang = Lang.FR
        val app = RuntimeEnvironment.getApplication()
        assertTrue(MyExports.share(app, e))
        val chooser = shadowOf(app).nextStartedActivity
        assertNotNull(chooser)
        @Suppress("DEPRECATION")
        val send = chooser.getParcelableExtra<Intent>(Intent.EXTRA_INTENT)!!
        return chooser to send
    }

    @Test
    fun aSoundSentAgainCarriesItsOwnName() {
        val e = MyExport("Nuit-sur-la-ville-20261108-103000.m4a", Uri.parse("content://media/external/audio/media/2"), 900_000, 1_794_046_502, "audio/mp4")
        val (chooser, send) = sent(e)
        val title = chooser.getCharSequenceExtra(Intent.EXTRA_TITLE).toString()
        assertTrue("the menu's title « $title » names the file", title.contains(e.name))
        assertFalse("the menu's title « $title » ends with the index number", title.trimEnd().endsWith("· 2"))
        assertEquals("the sent file's name for the app it goes to", e.name, send.getStringExtra(Intent.EXTRA_TITLE))
        val clip = send.clipData
        assertNotNull("the file travels with a clip that names it", clip)
        assertEquals(e.name, clip!!.description.label.toString())
        assertEquals(e.uri, clip.getItemAt(0).uri)
    }

    @Test
    fun aMidiFileIsNotCalledASong() {
        val e = MyExport("Nuit-sur-la-ville.mid", Uri.parse("content://media/external/audio/media/3"), 4_000, 1_794_046_502, "audio/midi")
        val (chooser, send) = sent(e)
        assertEquals(e.name, send.getStringExtra(Intent.EXTRA_TITLE))
        val title = chooser.getCharSequenceExtra(Intent.EXTRA_TITLE).toString()
        assertTrue("« $title »", title.contains(e.name) && !title.contains("morceau"))
    }
}
