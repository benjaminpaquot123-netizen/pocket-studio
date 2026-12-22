package com.pocketstudio.app.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** T12-26, TUTOB-41, T12-24: words of the app in the person's language, said the everyday way. */
@RunWith(RobolectricTestRunner::class)
class RepMotsWordsTest {
    @get:Rule
    val compose = createComposeRule()

    @After
    fun tearDown() {
        I18n.lang = Lang.FR
        I18n.everyday = false
    }

    private fun said(lang: Lang, key: String, vararg args: Any): String {
        I18n.lang = lang
        return tr(key, *args)
    }

    /** T12-26: the « Fait » line's button takes the action back: « Rückgängig » / « Undo », never « Abbrechen » / « Cancel ». */
    @Test
    fun theDoneLinesButtonSaysUndo() {
        var lang by mutableStateOf(Lang.FR)
        compose.setContent { I18n.lang = lang; key(lang) { PocketStudioTheme { DoneBar("Fait", undo = {}, dismiss = {}) } } }
        for ((l, word) in listOf(Lang.FR to "Annuler", Lang.DE to "Rückgängig", Lang.EN to "Undo", Lang.ES to "Deshacer", Lang.JA to "元に戻す")) {
            lang = l
            I18n.lang = l
            compose.waitForIdle()
            val found = compose.onAllNodes(hasText(word) and hasAnyAncestor(hasTestTag("done_undo")), useUnmergedTree = true).fetchSemanticsNodes()
            assertEquals("${l.code}: the button that takes back says « $word »", 1, found.size)
        }
    }

    @Test
    fun hindiSaysTheDelayInHindi() {
        for (key in listOf("Latence", "Latence aller-retour (< 20 ms)", "Latence de sortie", "Mesurer la latence")) {
            val text = said(Lang.HI, key)
            assertFalse("« $key » : $text", text.contains("Latency", ignoreCase = true))
        }
    }

    @Test
    fun portugueseChineseAndJapaneseHaveNoForeignNorObscureWord() {
        assertEquals("Som de Ana", said(Lang.PT_BR, "Son de : %s", "Ana"))
        assertEquals("布鲁斯", said(Lang.ZH_CN, "Blues"))
        for (key in listOf(
            "Le mode choisit aussi le niveau du tuto. Tu pourras changer de mode à tout moment avec la pastille en haut.",
            "Comment veux-tu voir ce morceau ? Tu pourras changer à tout moment avec la pastille en haut.",
        )) assertFalse(said(Lang.JA, key), "バッジ" in said(Lang.JA, key))
    }

    /** TUTOB-41. */
    @Test
    fun aHindiChapterIsAnAdhyay() {
        val text = said(Lang.HI, "Chapitre %1\$d · %2\$s", 3, "X")
        assertTrue(text, "अध्याय" in text && "चैप्टर" !in text)
    }

    /** T12-24: the tab and the texts that send to it say the same everyday word, « المزج » (mixing), not « المكس » (the trade's « mix »). */
    @Test
    fun theArabicMixTabHasAnEverydayWord() {
        for (simple in listOf(true, false)) {
            I18n.everyday = simple
            assertEquals("المزج", said(Lang.AR, "Mix"))
            for (key in listOf(
                "Voir dans Mix", "Les cinq espaces : Structure, Sons, Mix, Live, Plus", "Modifier la courbe dans Mix",
                "Mix : les volumes côte à côte, les effets, les courbes et le partage.", "Un effet de la page Live, sur tout le mélange.",
            )) {
                val text = said(Lang.AR, key)
                assertTrue("« $key » : $text", "المزج" in text && "المكس" !in text)
            }
            assertFalse(said(Lang.AR, "Mixeur"), "المكسر" in said(Lang.AR, "Mixeur"))
        }
    }

    /** T12-24: a « nappe » (held chords) is not said with the word of the pads one hits (« باد »). */
    @Test
    fun anArabicNappeIsNotAPad() {
        for (key in listOf(
            "Rien ne bouge encore. Idée : le filtre d'une nappe qui s'ouvre sur 8 mesures.",
            "Une ligne du morceau avec son propre instrument et ses notes : la basse, la nappe, le lead… Chacune a sa voie au mixeur.",
        )) assertFalse(said(Lang.AR, key), "باد" in said(Lang.AR, key))
    }
}
