package com.pocketstudio.app.sounds

import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import com.pocketstudio.app.library.shelfSearch
import com.pocketstudio.model.PlaitsPatch
import com.pocketstudio.model.SoundCategories
import com.pocketstudio.model.SoundLibrary
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Lot F10 (lane BIBLIO): DIALOG-78 (« keman » finds the strings) and DIALOG-81 (the Mode simple's words in the synth sounds). */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w411dp-h2400dp-xxhdpi")
class F10SoundBrowserTest {
    @get:Rule
    val compose = createComposeRule()

    @After
    fun tearDown() {
        I18n.lang = Lang.FR
        I18n.everyday = false
    }

    /** DIALOG-78: « Quand je cherche « keman » dans les sons du synthé, je trouve les cordes. » */
    @Test
    fun dialog78_kemanFindsTheStringsInTurkish() {
        I18n.lang = Lang.TR
        for (simple in listOf(false, true)) {
            I18n.everyday = simple
            val shelves = presetShelves(SoundBrowserUi(SoundCategories.SYNTH, SoundLibrary.SYNTH, emptyList(), null))
            val found = shelfSearch(shelves, "keman").map { it.name.substringBefore(" · ") }
            assertTrue("simple=$simple: $found", found.any { tr(it) == tr("Cordes") })
        }
    }

    /**
     * DIALOG-81: « En mode simple, les noms des sons disent des mots de tous les jours, sans jargon » (seen: « FM-Piano
     * 6-op FM · Bank 2 », in Arabic « بيانو fm fm بـ6 مشغلات · البنك 2 »).
     */
    @Test
    fun dialog81_theSimpleModesSynthSoundsSayNoJargon() {
        val jargon = Regex("(?i)\\bfm\\b|\\bop\\.|-op\\b|\\bbank\\b|banque|بـ6 مشغلات|البنك|\\bDX7\\b")
        val problems = ArrayList<String>()
        I18n.everyday = true
        val lang = androidx.compose.runtime.mutableStateOf(Lang.FR)
        compose.setContent {
            val l = lang.value
            I18n.lang = l
            androidx.compose.runtime.key(l) {
                PocketStudioTheme {
                    androidx.compose.foundation.layout.Column(androidx.compose.ui.Modifier.verticalScroll(androidx.compose.foundation.rememberScrollState())) {
                        SoundBrowser(SoundBrowserUi(SoundCategories.PLAITS, SoundLibrary.PLAITS, emptyList(), "Piano FM", tag = "plaits_sounds",
                            describe = { (it.sound as? PlaitsPatch)?.let(SoundLooks::describe) }))
                    }
                }
            }
        }
        for (l in listOf(Lang.FR, Lang.EN, Lang.DE, Lang.AR)) {
            lang.value = l
            compose.waitForIdle()
            val texts = compose.onAllNodes(hasAnyAncestor(hasTestTag("plaits_sounds")) and SemanticsMatcher.keyIsDefined(SemanticsProperties.Text), useUnmergedTree = true)
                .fetchSemanticsNodes(atLeastOneRootRequired = false).map { n -> n.config[SemanticsProperties.Text].joinToString(" ") { it.text } }
            assertTrue("${l.code}: the Pluck folder shows its sounds: $texts", texts.size > 3)
            texts.filter { jargon.containsMatchIn(it) }.forEach { problems += "${l.code}: « $it »" }
        }
        // Each family's words, as the browser lists them (all the folders, not only the one shown).
        for (l in listOf(Lang.FR, Lang.AR)) {
            I18n.lang = l
            presetShelves(SoundBrowserUi(SoundCategories.PLAITS, SoundLibrary.PLAITS, emptyList(), null, describe = { (it.sound as? PlaitsPatch)?.let(SoundLooks::describe) }))
                .flatMap { it.all }.map { o -> tr(o.name.substringBefore(" · ")) + " · " + tr(o.name.substringAfter(" · ", "")) }
                .filter { jargon.containsMatchIn(it) }.forEach { problems += "${l.code} list: « $it »" }
        }
        assertTrue(problems.joinToString("\n"), problems.isEmpty())
    }
}
