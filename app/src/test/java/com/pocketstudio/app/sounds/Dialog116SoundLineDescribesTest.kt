package com.pocketstudio.app.sounds

import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.model.SoundLibrary
import com.pocketstudio.model.i18n.tr
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * DIALOG-116 (« باص تناظري تناظري »): in Arabic, a sound button says a name, then a short description, with no word said
 * twice. The line under a Plaits sound used the model's name (key « Analogique », shared with the Plaits panel), which only
 * repeats « Basse analogique »; it now says what the model does (its one-line hint). Replaces nothing: SoundTileNameOnceTest
 * still hides a line that only repeats the name, this test asks that the line be there and new.
 */
class Dialog116SoundLineDescribesTest {
    @After
    fun back() {
        I18n.lang = Lang.FR
    }

    @Test
    fun eachPlaitsSoundGetsANewShortLine() {
        val bad = ArrayList<String>()
        for (l in listOf(Lang.AR, Lang.FR, Lang.EN)) {
            I18n.lang = l
            SoundLibrary.PLAITS.forEach { s ->
                val name = tr(s.name)
                val line = SoundLooks.describe(s.sound)
                val said = words(name)
                val told = words(line)
                // Arabic: no word of the name said again; every language: the line is there and says something new.
                val repeated = if (l == Lang.AR) told.any { it in said } else told.all { it in said }
                if (line.isBlank() || repeated) bad += "${l.code}: « $name » then « $line »"
            }
        }
        assertTrue(bad.joinToString("\n"), bad.isEmpty())
    }

    private fun words(text: String) = text.lowercase().split(' ', '·', ',', '،').filter { it.isNotBlank() }
}
