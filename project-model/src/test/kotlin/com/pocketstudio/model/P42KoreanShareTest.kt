package com.pocketstudio.model

import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.model.i18n.tr
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** N-t17-mots-2: in Korean, « Partager le morceau (.zip) » says share (공유), not save (저장); the help names the same button. */
class P42KoreanShareTest {
    @After
    fun french() = run { I18n.lang = Lang.FR }

    private val help = "Reprendre ton morceau sur un autre appareil : « Partager » › « Partager le morceau (.zip) » (un .zip avec tous ses sons), " +
        "puis, sur l'autre appareil, Mes projets › « Importer un morceau (.zip) »."

    @Test
    fun theButtonSaysShare() {
        I18n.lang = Lang.KO
        val button = tr("Partager le morceau (.zip)")
        assertTrue(button, "공유" in button && "저장" !in button && ".zip" in button)
    }

    @Test
    fun theHelpNamesTheButtonAsItIsWritten() {
        I18n.lang = Lang.KO
        val said = tr(help)
        assertTrue(said, "“${tr("Partager le morceau (.zip)")}”" in said && "저장" !in said)
    }

    /** The real « save » keeps its word. */
    @Test
    fun control_savingStillSaysSave() {
        I18n.lang = Lang.KO
        assertEquals("곡을 .zip으로 저장", tr("Sauvegarder le morceau en .zip"))
    }
}
