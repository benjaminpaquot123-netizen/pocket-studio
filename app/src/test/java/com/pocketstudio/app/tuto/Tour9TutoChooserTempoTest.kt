package com.pocketstudio.app.tuto

import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * Tour 9, lot « tuto-fix-0.22.1 » (T29, seat lotT/a): the chooser's card said « Techno · 132 BPM », and the course opened
 * at 120 (one sets the tempo in its first chapter). The card says the tempo is one to set: « Tu régleras le tempo à
 * 132 BPM », never a bare « 132 BPM » that reads as the song's tempo already.
 */
@RunWith(RobolectricTestRunner::class)
class Tour9TutoChooserTempoTest {
    @get:Rule
    val compose = createComposeRule()

    @After
    fun end() {
        I18n.lang = Lang.FR
    }

    @Test
    fun theStyleCardSaysTheTempoIsToSet() {
        val wrong = ArrayList<String>()
        var lang by androidx.compose.runtime.mutableStateOf(Lang.FR)
        compose.setContent { androidx.compose.runtime.key(lang) { PocketStudioTheme { TutoChooser(start = { _, _ -> }, close = {}) } } }
        for (l in listOf(Lang.FR, Lang.EN, Lang.ES, Lang.DE)) {
            I18n.lang = l
            lang = l
            compose.waitForIdle()
            val texts = compose.onAllNodes(hasAnyAncestor(hasTestTag("tuto_style_techno")), useUnmergedTree = true).fetchSemanticsNodes()
                .flatMap { it.config.getOrNull(SemanticsProperties.Text).orEmpty().map { t -> t.text } }
            val tempo = texts.firstOrNull { "132" in it }
            when {
                tempo == null -> wrong += "${l.code}: no 132 on the techno card ($texts)"
                tempo.trim() == "132 BPM" -> wrong += "${l.code}: a bare « 132 BPM »"
                l != Lang.FR && "régler" in tempo -> wrong += "${l.code}: in French « $tempo »"
            }
        }
        assertTrue(wrong.joinToString("\n"), wrong.isEmpty())
    }
}
