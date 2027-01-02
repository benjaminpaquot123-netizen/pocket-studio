package com.pocketstudio.model

import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.model.i18n.tr
import org.junit.After
import org.junit.Test
import org.junit.Assert.assertTrue

/** Lot REP-SYNTHE, SONS-45: in Chinese and in Hindi the synth's « Sous-basse » is a word of the language, not « Sub ». */
class RepSyntheSubTest {
    @After fun reset() { I18n.lang = Lang.FR }

    @Test
    fun theSubBassHasASpeakingName() {
        for (code in listOf("zh-CN", "hi")) {
            I18n.lang = Lang.entries.first { it.code == code }
            val name = tr("Sous-basse")
            assertTrue("$code: « $name »", name != "Sous-basse" && name.none { it in 'a'..'z' || it in 'A'..'Z' })
        }
    }
}
