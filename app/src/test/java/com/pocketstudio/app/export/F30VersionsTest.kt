package com.pocketstudio.app.export

import android.net.Uri
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Lot F30, SEA-57 (seat tour-5 C c: « aucune marque de version »): two exports of the same song, one made before a change,
 * looked alike in « Mes fichiers ». « Quand j'ouvre Mes fichiers, je vois quelle version est à jour et laquelle date d'avant
 * un changement. »
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp-xxhdpi")
class F30VersionsTest {
    @get:Rule
    val compose = createComposeRule()

    private fun file(name: String, id: Int, at: Long) = MyExport(name, Uri.parse("content://media/external/audio/media/$id"), 900_000, at, null)

    @Test
    fun theNewestOfASongSaysItIsUpToDateTheOlderOneSaysBefore() {
        I18n.lang = Lang.FR
        val list = listOf(
            file("Nuit-sur-la-ville-20261108-104500.m4a", 3, 1_794_047_400),
            file("Solo.m4a", 4, 1_794_047_000),
            file("Nuit-sur-la-ville-20261108-103000.m4a", 2, 1_794_046_502),
        )
        compose.setContent { PocketStudioTheme { MyExportsList(list) {} } }
        val details = compose.onAllNodesWithTag("my_export_detail").fetchSemanticsNodes()
            .map { n -> n.config.getOrNull(SemanticsProperties.Text)!!.joinToString(" ") { it.text } }
        assertEquals(3, details.size)
        assertTrue("newest: ${details[0]}", details[0].contains("dernière version"))
        assertFalse("alone: ${details[1]}", details[1].contains("version"))
        assertTrue("older: ${details[2]}", details[2].contains("version d'avant"))
    }

    @Test
    fun anM4aAndAWavOfTheSameMomentAreNotVersions() {
        val marks = versionMarks(listOf(
            file("Beat-20261108-104500.m4a", 1, 2), file("Beat-20261108-104500.wav", 2, 2),
            file("Beat-20261108-103000.m4a", 3, 1), file("Beat (1).m4a", 4, 0),
        ))
        assertEquals(VersionMark.Latest, marks[Uri.parse("content://media/external/audio/media/1")])
        assertEquals(null, marks[Uri.parse("content://media/external/audio/media/2")])
        assertEquals(VersionMark.Older, marks[Uri.parse("content://media/external/audio/media/3")])
        assertEquals(VersionMark.Older, marks[Uri.parse("content://media/external/audio/media/4")])
    }
}
