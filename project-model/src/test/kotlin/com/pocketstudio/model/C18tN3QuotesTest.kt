package com.pocketstudio.model

import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.model.i18n.tr
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Test

/** Lot C18T-N3, V1-181: a party sound's or a Live pad's name has the quotes of the app's language, wherever it is shown. */
class C18tN3QuotesTest {
    @After
    fun french() { I18n.lang = Lang.FR }

    @Test
    fun aSoundsNameHasTheQuotesOfTheAppsLanguage() {
        val quoted = (PartySounds.ALL.map { it.name } + LiveStarter.PADS.map { it.name }).filter { '«' in it }.distinct()
        assertEquals("control: names in quotes", true, quoted.size >= 9)
        val wrong = ArrayList<String>()
        // French quotes are only right in a language that writes them itself.
        for (lang in Lang.entries.filter { it != Lang.FR }) {
            I18n.lang = lang
            val own = '«' in tr("C'est prêt : le pack « %s » est sur ton téléphone.", "x")
            for (name in quoted) for (said in listOf(tr(name), DefaultNames.shown(name), DefaultNames.shownSample(name))) {
                if (('«' in said) != own) wrong += "$lang: $name is said $said"
            }
        }
        assertEquals(emptyList<String>(), wrong)
    }
}
