package com.pocketstudio.app.padlive

import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Lot PADLIVE-1 (LP-49, LP-56, LP-10, LP-50): the live pads' take and bar messages read naturally in Indonesian,
 * Japanese and Brazilian Portuguese. Read on every French text the live pads screen passes to tr().
 */
class PadLive1I18nTest {
    private val texts: Set<String> by lazy {
        val dir = listOf(File("src/main/java/com/pocketstudio/app/padlive"), File("app/src/main/java/com/pocketstudio/app/padlive"))
            .first { it.isDirectory }
        val re = Regex("""tr\("((?:[^"\\]|\\.)*)"""")
        dir.listFiles { f -> f.name.endsWith(".kt") }!!.flatMap { f -> re.findAll(f.readText()).map { it.groupValues[1].replace("\\\"", "\"").replace("\\\$", "\$") }.toList() }.toSet()
    }

    private val takeTexts get() = texts.filter { Regex("""\bprise\b""", RegexOption.IGNORE_CASE).containsMatchIn(it) }
    private val barTexts get() = texts.filter { Regex("""\bmesures?\b""", RegexOption.IGNORE_CASE).containsMatchIn(it) }

    @Test
    fun lp49TakeMessagesInIndonesianSayRekamanWithoutEnglish() {
        val id = I18n.table(Lang.ID)
        val bad = takeTexts.filter { fr ->
            val t = id[fr]
            t.isNullOrBlank() || Regex("""\b(take|record|recording)\b""", RegexOption.IGNORE_CASE).containsMatchIn(t) ||
                (fr.startsWith("Ta prise") && !t.startsWith("Rekamanmu"))
        }
        assertTrue("take texts not natural in Indonesian: $bad", takeTexts.isNotEmpty() && bad.isEmpty())
    }

    @Test
    fun lp56BarsAreBiramaEverywhereInIndonesian() {
        val id = I18n.table(Lang.ID)
        val bad = barTexts.filter { fr -> id[fr].let { it.isNullOrBlank() || !it.contains("birama", ignoreCase = true) } }
        assertTrue("bars not « birama » in Indonesian: $bad", barTexts.isNotEmpty() && bad.isEmpty())
    }

    @Test
    fun lp10TakeMessagesAreTranslatedInJapanese() {
        val ja = I18n.table(Lang.JA)
        val bad = takeTexts.filter { fr -> ja[fr].let { it.isNullOrBlank() || Regex("""\b(take|prise)\b""", RegexOption.IGNORE_CASE).containsMatchIn(it) } }
        assertTrue("take texts not translated in Japanese: $bad", bad.isEmpty())
        assertTrue("« Pads live » not translated in Japanese", !I18n.table(Lang.JA)["Pads live"].isNullOrBlank())
    }

    @Test
    fun lp50LiveEffectsHaveOneNaturalNameInPortuguese() {
        val pt = I18n.table(Lang.PT_BR)
        val fx = listOf("Bégaie", "Chute", "Écho", "Filtre", "Roulement", "Montée", "EFFETS LIVE", "Effets").filter { it in texts }
        val bad = fx.filter { pt[it].let { t -> t.isNullOrBlank() || t.contains("cena", ignoreCase = true) || t.contains("Gaguejo") } }
        assertTrue("live effects without one natural Portuguese name: $bad", fx.isNotEmpty() && bad.isEmpty())
    }
}
