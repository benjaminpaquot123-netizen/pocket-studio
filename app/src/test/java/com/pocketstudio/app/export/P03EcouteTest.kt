package com.pocketstudio.app.export

import android.media.AudioManager
import android.net.Uri
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.ui.PocketStudioTheme
import java.io.IOException
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowMediaPlayer
import org.robolectric.shadows.util.DataSource

/** Lot P-03, V2-414: a file of « Mes fichiers » that cannot be heard says why. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp-xxhdpi")
class P03EcouteTest {
    @get:Rule
    val compose = createComposeRule()

    private val uri = Uri.parse("content://media/external/audio/media/7")
    private val source get() = DataSource.toDataSource(RuntimeEnvironment.getApplication(), uri)

    @Before
    fun french() { I18n.lang = Lang.FR }

    @After
    fun back() {
        ShadowMediaPlayer.setCreateListener(null)
        ShadowMediaPlayer.resetStaticState()
    }

    private fun listen() {
        compose.setContent { PocketStudioTheme { MyExportsDialog(shown = listOf(MyExport("Mon-tube.m4a", uri, 1_200_000, 1_797_000_000L, "audio/mp4"))) {} } }
        compose.onNodeWithTag("my_export_listen").performClick()
        compose.waitForIdle()
    }

    /** The file is still on the phone (MediaStore opens it). */
    private fun thereIsAFile() {
        val file = java.io.File.createTempFile("p03", ".m4a").apply { deleteOnExit() }
        org.robolectric.shadows.ShadowContentResolver.registerProviderInternal("media", object : android.content.ContentProvider() {
            override fun onCreate() = true
            override fun openFile(uri: Uri, mode: String): android.os.ParcelFileDescriptor =
                android.os.ParcelFileDescriptor.open(file, android.os.ParcelFileDescriptor.MODE_READ_ONLY)
            override fun query(uri: Uri, p: Array<String>?, s: String?, a: Array<String>?, o: String?): android.database.Cursor? = null
            override fun getType(uri: Uri): String = "audio/mp4"
            override fun insert(uri: Uri, values: android.content.ContentValues?): Uri? = null
            override fun delete(uri: Uri, s: String?, a: Array<String>?) = 0
            override fun update(uri: Uri, values: android.content.ContentValues?, s: String?, a: Array<String>?) = 0
        })
    }

    private fun says(why: String) = compose.onNodeWithTag("my_exports_listen_failed").assertTextEquals("L'écoute n'a pas pu démarrer. $why")

    @Test
    fun aCallHoldingTheSoundIsSaid() {
        ShadowMediaPlayer.addMediaInfo(source, ShadowMediaPlayer.MediaInfo(5_000, 0))
        shadowOf(RuntimeEnvironment.getApplication().getSystemService(AudioManager::class.java)).setNextFocusRequestResponse(AudioManager.AUDIOFOCUS_REQUEST_FAILED)
        listen()
        says("Un appel ou une autre appli utilise le son : réessaie après.")
    }

    /** As the phone does it: the player only says « bad », whatever kept it from the file; the file itself is gone. */
    @Test
    fun aFileGoneIsSaid() {
        ShadowMediaPlayer.addException(source, IOException("bad"))
        listen()
        says("Ce fichier n'est plus sur le téléphone.")
    }

    @Test
    fun aFileThatCannotBeReadIsSaid() {
        thereIsAFile()
        ShadowMediaPlayer.addException(source, IOException("bad"))
        listen()
        says("Son illisible.")
    }

    @Test
    fun aPlayerErrorIsSaid() {
        thereIsAFile()
        ShadowMediaPlayer.addMediaInfo(source, ShadowMediaPlayer.MediaInfo(5_000, 0))
        var player: android.media.MediaPlayer? = null
        ShadowMediaPlayer.setCreateListener { p, _ -> player = p }
        listen()
        compose.onNodeWithTag("my_exports_listen_failed").assertDoesNotExist()
        compose.runOnUiThread { shadowOf(player!!).invokeErrorListener(android.media.MediaPlayer.MEDIA_ERROR_UNKNOWN, 0) }
        compose.waitForIdle()
        says("Son illisible.")
    }
}
