package com.pocketstudio.model.i18n

import org.junit.Test
import org.junit.Assert.assertTrue

/**
 * SEA-55 (lot RESTES-4): « Quand l'appli est en japonais, les termes de l'export et de TalkBack sont justes et
 * cohérents » : the export's « Fréquence du fichier » (ExportOptions.kt) and the studio's « Fréquence du flux »
 * (StudioScreen.kt) are a sampling rate, said with the same word on both screens, never « 周波数 » (a pitch's frequency).
 */
class Restes4Sea55RateTest {
    @Test
    fun theSampleRateIsTheSameRightWordInJapanese() {
        val before = I18n.lang
        try {
            I18n.lang = Lang.JA
            val shown = listOf("Fréquence du fichier", "Fréquence du flux").map { tr(it) }
            shown.forEach {
                assertTrue("« $it » is not « サンプリングレート »", "サンプリングレート" in it && "周波数" !in it)
            }
        } finally {
            I18n.lang = before
        }
    }
}
