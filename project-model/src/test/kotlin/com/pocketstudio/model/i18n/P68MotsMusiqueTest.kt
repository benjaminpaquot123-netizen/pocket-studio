package com.pocketstudio.model.i18n

import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** The words of music in Arabic, Hindi, Japanese and Chinese. */
class P68MotsMusiqueTest {
    /** Zones held by other lots while this one is open, and « mots_simples »: the everyday words of the Mode simple, their own table. */
    private val others = setOf("aide1", "restes", "tuto", "t18_09", "t18_15", "t18_18", "mots_simples")

    @After
    fun back() {
        I18n.everyday = false
        I18n.lang = Lang.FR
    }

    /**
     * S-mots-2: « les mots de musique sont courants et les mêmes partout (Mix, nappe, fill, chapitre, badge) », « L'onglet
     * Mix change avec le tuto ». The knob « Mélange » (« مزج ») and a DJ's own mixing keep their word.
     */
    @Test
    fun theArabicMixIsTheTabsWord() {
        assertEquals("المكس", I18n.table(Lang.AR)["Mix"])
        val mix = Regex("(?i)\\bmix\\b")
        P68Zones.none("« مزج » for « Mix »", P68Zones.refused(Lang.AR, others) { _, fr, said ->
            mix.containsMatchIn(fr) && "DJ" !in fr && "mélange" !in fr.lowercase() && "مزج" in said
        })
    }

    @Test
    fun theArabicNappeIsNeverAPad() {
        val nappe = Regex("(?i)\\bnappes?\\b")
        val pad = Regex("(?i)\\bpads?\\b")
        P68Zones.none("« باد » for a nappe", P68Zones.refused(Lang.AR, others) { _, fr, said ->
            nappe.containsMatchIn(fr) && !pad.containsMatchIn(fr) && ("باد" in said || "وسادة" in said)
        })
    }

    @Test
    fun theArabicFillSaysItIsDrums() {
        val bare = Regex("حشو(ة|ات)(?! (ال)?(طبول|تومز))")
        P68Zones.none("the bare word", P68Zones.refused(Lang.AR, others) { _, _, said -> bare.containsMatchIn(said) })
    }

    @Test
    fun hindiJapaneseAndChineseSayOneWord() {
        P68Zones.none("hi: a chapter is « अध्याय »", P68Zones.refused(Lang.HI, others) { _, _, said -> "चैप्टर" in said })
        P68Zones.none("ja: « バッジ » is not used", P68Zones.refused(Lang.JA, others) { _, _, said -> "バッジ" in said })
        P68Zones.none("zh: a nappe is « Pad »", P68Zones.refused(Lang.ZH_CN, others) { _, _, said -> "铺底" in said })
    }

    /** S-t17mots-4: « En chinois, « 采样 » ne se lit pas deux fois de suite », in the Mode pro and the Mode simple. */
    @Test
    fun theChineseSampleIsSaidOnce() {
        I18n.lang = Lang.ZH_CN
        val twice = Regex("采样[”」\"]?\\s*[（(]\\s*采样")
        for (simple in listOf(false, true)) {
            I18n.everyday = simple
            val wrong = I18n.table(Lang.ZH_CN).keys.map { tr(it) }.filter { twice.containsMatchIn(it) }
            assertEquals("simple=$simple", "", wrong.joinToString("\n"))
        }
    }

    /** S-t17mots-4: « en arabe, la techno industrielle porte le même nom partout. » */
    @Test
    fun theArabicIndustrialTechnoHasOneName() {
        val said = I18n.table(Lang.AR).filterKeys { "industrial techno" in it.lowercase() || "techno industrielle" in it.lowercase() }
        assertTrue(said.isNotEmpty())
        P68Zones.none("another name", said.values.filter { "Industrial techno" !in it })
        assertFalse(I18n.table(Lang.AR).values.any { "صناعي" in it && Regex("(?i)techno|تكنو").containsMatchIn(it) })
    }
}
