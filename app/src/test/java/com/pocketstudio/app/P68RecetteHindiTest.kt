package com.pocketstudio.app

import com.pocketstudio.app.recette.LocalizedAssets
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

/** N-t17-mots-1: « En hindi, le suivi des essais montre le même titre d'étape à jour qu'en français. » */
@RunWith(RobolectricTestRunner::class)
class P68RecetteHindiTest {
    private fun read(name: String): String? = File("src/main/assets", name).takeIf { it.isFile }?.readText()

    @Test
    fun theHindiMilestoneSaysWhatTheFrenchOneSays() {
        val fr = LocalizedAssets.checklist("fr", ::read).milestone
        val hi = LocalizedAssets.checklist("hi", ::read).milestone
        assertEquals("Les essais à faire sur ton téléphone. Chaque point dit le mode, les gestes un par un, et la réponse à recopier.", fr)
        // The old title counted « 10 tests left, 8 done »: the French one counts nothing.
        assertFalse(hi, Regex("[0-9०-९]").containsMatchIn(hi))
        assertEquals("अपने फ़ोन पर करने वाले टेस्ट. हर पॉइंट में मोड, एक-एक करके कदम, और लिखने वाला जवाब है.", hi)
    }
}
