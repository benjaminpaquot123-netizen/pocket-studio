package com.pocketstudio.model.tuto

import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.model.i18n.tr
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * T16-03 (tour 16, seat Gb, es, reggaeton ch.12): the step said « pad de los timbales »; no pad bears that name, the
 * perc lane the step goes to is shown « Rim ». In every language, the steps that send the user to that pad name it as
 * the grid shows it. T16-03 (end): the French source says it too (« pad « Rim » (les timbales) »), and every language
 * still translates those very steps.
 */
class T16TimbalesPadTest {
    private val keys = listOf(
        "À toi : « Passer à 2 mesures », puis sur le pad « Rim » (les timbales), les 4 cases en pointillé à la fin de la mesure 2 : un petit roulement qui relance la boucle.",
        "À toi : dans la partie « Pré-refrain », dernière mesure, pad « Rim » (les timbales) : touche 2 cases à la suite juste avant le dernier temps, un roulement.",
        "À toi : dernière mesure, pad « Rim » (les timbales) : touche 3 cases à la suite juste avant le dernier temps.",
        "À toi : « Passer à 2 mesures », puis sur le pad « Rim » (les timbales), les 4 cases en pointillé à la fin de la mesure 2 : un petit roulement qui relance la boucle. Touche ces cases.",
    )

    @After fun back() { I18n.lang = Lang.FR }

    @Test fun timbalesStepsNameThePadShown() {
        val bad = Lang.entries.flatMap { l ->
            I18n.lang = l
            val pad = tr("Rim")
            keys.filter { k -> !tr(k).contains(pad) || (l != Lang.FR && tr(k) == k) }.map { "${l.code}: ${tr(it)} (pad shown: $pad)" }
        }
        assertTrue(bad.joinToString("\n"), bad.isEmpty())
    }
}
