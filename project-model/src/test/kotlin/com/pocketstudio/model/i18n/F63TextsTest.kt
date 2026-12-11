package com.pocketstudio.model.i18n

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Lot F63 (Turkish and Chinese texts). Each test reads the shipped catalogue, every area, for the key the screen shows.
 * - DIALOG-23: the Pro card of the mode choice names the Live tab « Live » (its tab name), not « canlı ».
 * - LP-17: while the pads load, the text says they are being prepared, not that they are ready.
 * - SEA-46: the Guide's « go to the setting » titles read naturally in Turkish (« Oraya git », « Burası »).
 * - SONS-34: the unison slider counts « 声部 », never « 复音 ».
 */
class F63TextsTest {
    private fun all(lang: Lang, key: String): List<String> =
        I18n.AREAS.mapNotNull { I18n.area(lang, it)[key] }.also { assertTrue("$lang has no « $key »", it.isNotEmpty()) }

    @Test
    fun turkishProCardSaysLive() {
        val tab = all(Lang.TR, "Live").distinct().single()
        all(Lang.TR, "Pour aller loin : tous les outils, structure, sons, mix et live.").forEach {
            assertTrue(it, it.contains(tab))
            assertFalse(it, Regex("""(?i)canlı""").containsMatchIn(it))
        }
    }

    @Test
    fun loadingPadsAreNotCalledReady() {
        val key = "Préparation des pads prêts à jouer…"
        all(Lang.TR, key).forEach {
            assertTrue(it, it.contains("hazırlanıyor"))
            assertFalse(it, Regex("""(?i)(?<!\p{L})hazır(?!\p{L})""").containsMatchIn(it))
        }
        all(Lang.ZH_CN, key).forEach {
            assertTrue(it, it.contains("准备"))
            assertFalse(it, it.contains("即弹即用") || it.contains("就绪") || it.contains("准备好"))
        }
    }

    @Test
    fun turkishGuideTitlesReadNaturally() {
        all(Lang.TR, "Voir le réglage").forEach { assertEquals("Oraya git", it) }
        all(Lang.TR, "Voir le réglage : %s").forEach { assertEquals("Oraya git: %s", it) }
        all(Lang.TR, "Le réglage est ici. Le Guide t'attend dans sa barre, en bas.").forEach {
            assertTrue(it, it.startsWith("Burası."))
        }
        val keys = listOf("Voir le réglage", "Voir le réglage : %s", "Le réglage est ici. Le Guide t'attend dans sa barre, en bas.")
        keys.forEach { k -> all(Lang.TR, k).forEach { assertFalse(it, Regex("""(?i)(?<!\p{L})ayar""").containsMatchIn(it)) } }
    }

    @Test
    fun chineseUnisonCountsVoices() {
        listOf("1 voix", "%d voix").forEach { k ->
            all(Lang.ZH_CN, k).forEach { assertTrue(it, it.contains("声部")); assertFalse(it, it.contains("复音")) }
        }
        val bad = I18n.AREAS.flatMap { a -> I18n.area(Lang.ZH_CN, a).filterValues { "复音" in it.replace("重复音", "") }.values }
        assertTrue(bad.joinToString("\n"), bad.isEmpty())
    }
}
