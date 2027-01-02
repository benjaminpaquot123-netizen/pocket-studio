package com.pocketstudio.app.tuto

import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

/**
 * Tour 10, MIN-5: the « Il reste à adoucir » hint was made in the language of the moment it was said, and stayed in it
 * when the app's language changed during the step. Acceptance: l'aide change de langue avec l'appli en cours d'étape.
 */
class Tour10L6SoftHintLanguageTest {
    private val was = I18n.lang

    @After
    fun back() {
        I18n.lang = was
    }

    @Test
    fun theSoftHintFollowsTheLanguageChangedDuringTheStep() {
        for (hint in listOf(TutoController.SOFT_LEFT, TutoController.SOFT_NOTES_LEFT)) {
            I18n.lang = Lang.FR
            assertEquals(hint, TutoController.shownMade(hint))
            I18n.lang = Lang.EN
            val en = TutoController.shownMade(hint)
            assertNotEquals("the hint still in French after the switch to English", hint, en)
            assertEquals(com.pocketstudio.model.i18n.tr(hint), en)
        }
        assertEquals("any other text shown as made", "Bravo", TutoController.shownMade("Bravo"))
    }
}
