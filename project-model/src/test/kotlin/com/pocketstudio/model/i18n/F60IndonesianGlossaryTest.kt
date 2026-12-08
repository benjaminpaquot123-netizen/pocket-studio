package com.pocketstudio.model.i18n

import com.pocketstudio.model.learn.SoundGlossary
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Lot F60 (CMA-94): the help's glossary « Les mots de la musique » reads as natural Indonesian, not as French
 * copied word for word: no « ia »/« dia » for a thing (a melody, a kick), no « Awalnya tanpa, lalu dengan »
 * (« D'abord sans, puis avec »), no « jantung » (« le cœur du trap »), no « Di sini, » (« Ici, »), no « untuk
 * didengar » (« à écouter »), no « dimainkan dengan tangan » (« joué à la main »), no « waktu » for the beat.
 */
class F60IndonesianGlossaryTest {
    @After
    fun back() {
        I18n.lang = Lang.FR
    }

    private val calques = listOf(
        Regex("\\b[IiDd]ia\\b") to "ia/dia for a thing",
        Regex("Awalnya tanpa") to "« D'abord sans » word for word",
        Regex("lalu dengan( reverb| echo)?\\.") to "« puis avec » word for word",
        Regex("[Jj]antung") to "« le cœur de » word for word",
        Regex("(^|\\. )Di sini,") to "« Ici, » word for word",
        Regex("untuk didengar") to "« à écouter » word for word",
        Regex("dengan tangan") to "« à la main » word for word",
        Regex("dan waktu") to "« le temps » (the beat) as « waktu »",
        Regex("menahan akor") to "« tenir les accords » word for word",
        Regex("Mendekatkan bagian") to "« rapprocher » word for word",
    )

    @Test
    fun theGlossaryReadsAsNaturalIndonesian() {
        I18n.lang = Lang.ID
        val texts = SoundGlossary.ALL.flatMap { listOf(it.term, it.text) } +
            SoundGlossary.GROUPS.map { it.first } +
            listOf(tr("Les mots de la musique, à écouter"), tr("Les mots de la musique"), tr("Touche ▶ pour entendre chaque mot."), tr("Joué à la main"))
        val bad = texts.flatMap { t -> calques.filter { it.first.containsMatchIn(t) }.map { "${it.second}: « $t »" } }
        assertTrue("${bad.size}:\n" + bad.joinToString("\n"), bad.isEmpty())
    }
}
