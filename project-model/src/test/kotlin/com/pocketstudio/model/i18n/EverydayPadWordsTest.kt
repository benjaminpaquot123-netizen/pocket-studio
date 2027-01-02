package com.pocketstudio.model.i18n

import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Audit ultra round 2, n° 28 (seat A a, a senior in the Mode simple: « BPM »; seat B b in Korean: « 노멀라이즈 »,
 * « 리버스 »): the Mode simple shows the tempo and the takes' tools in the person's own words, in every language.
 * CMA-99: the pads keep their names in the Mode simple (« Kick » stays « Kick », « Rumble » stays « Rumble »): the
 * pad, the sound list and the tutorial's « sur le pad « Rumble » » say the same word as in the Mode pro.
 */
class EverydayPadWordsTest {
    @After
    fun back() {
        I18n.everyday = false
        I18n.lang = Lang.FR
    }

    /** The kit's pads and the studio voices as the code names them (DrumKitInfo, padVoiceName). */
    private val trade = listOf("Kick", "Kick 2", "Clap", "Rim", "Cowbell", "Shaker", "Zap", "Kick studio", "Kick dur", "Rumble", "Kicks", "Claps")

    @Test
    fun theSimpleModeKeepsThePadNames() {
        I18n.everyday = true
        trade.forEach { assertEquals("« $it » renamed in the Mode simple", it, tr(it)) }
        assertEquals("Tempo", tr("BPM"))
        assertEquals("Tempo : 132 battements par minute", tr("Tempo : %d BPM", 132))
        assertEquals("Volume au max", tr("Normaliser"))
        I18n.everyday = false
        assertEquals("Kick", tr("Kick"))
        assertEquals("BPM", tr("BPM"))
    }

    @Test
    fun everyLanguageShowsThePadAsTheModePro() {
        for (lang in Lang.entries - Lang.FR) {
            I18n.lang = lang
            trade.forEach { k ->
                I18n.everyday = false
                val pro = tr(k)
                I18n.everyday = true
                // Only a language's own script words (mots_simples.json: Hindi « किक », Spanish « bombo », Tour 9 T18) may
                // change the trade's Latin word; the app's list never renames a pad.
                val expected = EverydayWords.apply(lang, pro)
                assertEquals("$lang: « $k » in the Mode simple", expected, tr(k))
            }
        }
        I18n.lang = Lang.KO
        I18n.everyday = true
        assertEquals("최대 음량", tr("Normaliser"))
        assertEquals("거꾸로", tr("Inverser"))
    }

    /** The tutorial's « sur le pad « Rumble » » names the pad as it reads, the same in both modes. */
    @Test
    fun aQuotedPadNameStays() {
        val key = "À toi : sur le pad « Rumble » (le grondement), touche les mêmes cases que le kick."
        for (lang in listOf(Lang.FR, Lang.EN, Lang.KO)) {
            I18n.lang = lang
            I18n.everyday = false
            val pro = tr(key)
            I18n.everyday = true
            assertEquals("$lang", pro, tr(key))
        }
        I18n.lang = Lang.FR
        assertTrue(tr(key), "« Rumble »" in tr(key))
    }

    @Test
    fun aKoreanParticleFollowsTheNewName() {
        val names = setOf("마라카스", "손뼉", "큰북 2", "낮은 울림")
        assertEquals("“손뼉”을 탭", KoreanParticles.follow("“손뼉”를 탭", names))
        assertEquals("“마라카스”를 탭", KoreanParticles.follow("“마라카스”을 탭", names))
        assertEquals("“손뼉”과 “큰북 2”를", KoreanParticles.follow("“손뼉”와 “큰북 2”을", names))
        assertEquals("“낮은 울림”으로", KoreanParticles.follow("“낮은 울림”로", names))
        assertEquals("“마라카스”예요", KoreanParticles.follow("“마라카스”이에요", names))
        assertEquals("unknown names stay", "“셰이커”를", KoreanParticles.follow("“셰이커”를", names))
    }
}
