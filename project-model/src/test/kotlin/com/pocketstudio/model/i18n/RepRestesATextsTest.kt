package com.pocketstudio.model.i18n

import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Test

/** Lot REP-RESTES-A: two leftovers in the translated texts. */
class RepRestesATextsTest {
    @After
    fun back() {
        I18n.everyday = false
        I18n.lang = Lang.FR
    }

    /** JA-PACKS: « only if you want » had become « whenever you like », as if the download had to be done some day. */
    @Test
    fun aPackIsOptionalInJapaneseNotToBeDownloadedSomeDay() {
        val keys = listOf(
            "Plus de sons %s : %s (%s), à télécharger seulement si tu veux.",
            "Plus de sons %1\$s : un pack de %2\$s (%3\$s), à télécharger seulement si tu veux.",
            "À télécharger seulement si tu veux ; chaque pack peut se supprimer pour libérer la place.",
            "Une collection de sons pour un style (techno, UK garage, trap…), une machine célèbre (TR-808, Juno, DX7…) ou des sons actuels. À télécharger seulement si tu veux, et à supprimer quand tu veux.",
        )
        val bad = keys.mapNotNull { key ->
            val text = I18n.table(Lang.JA)[key]
            if (text == null) "no translation: $key"
            else if ("ダウンロードは好きなときに" in text || "ダウンロードは任意" !in text) text
            else null
        }
        assertTrue(bad.joinToString("\n"), bad.isEmpty())
    }

    /** HI-SNARE: the snare's help calls it as its pad does, in both modes. */
    @Test
    fun theSnaresHelpInHindiCallsItAsThePadDoes() {
        I18n.lang = Lang.HI
        for (everyday in listOf(false, true)) {
            I18n.everyday = everyday
            val pad = tr("Caisse claire")
            val help = tr("Caisse claire : le « clac » sec de la batterie.")
            assertTrue("simple mode $everyday: the pad is « $pad », its help « $help »", help.startsWith("$pad:"))
        }
    }
}
