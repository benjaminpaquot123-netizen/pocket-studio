package com.pocketstudio.model.i18n

import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** L34: the words a person reads, right in every language (counts, « morceau », plain words, no promise the app does not keep). */
class L34WordsTest {
    @After
    fun french() { I18n.lang = Lang.FR }

    private fun withLang(lang: Lang, block: () -> Unit) { I18n.lang = lang; block() }

    /** LOT-C-2, REV-212: a count shown by a plain key reads right whatever the number (« Kawałki: 5 », not « 5 kawałki »). */
    @Test
    fun boutsCountsReadRightForEveryNumber() {
        val keys = listOf(
            "%d bouts",
            "%1\$d bouts gardés dans Ma bibliothèque, dans le dossier %2\$s.",
            "%1\$d bouts sur la nouvelle piste audio « %2\$s », à leur place dans la chanson.",
            "%d bouts gardés dans Ma bibliothèque.",
        )
        val faults = mutableListOf<String>()
        for (lang in listOf(Lang.AR, Lang.PL)) for (k in keys) {
            val v = I18n.table(lang)[k] ?: continue.also { faults += "$lang: no value for $k" }
            if (!Regex("""(: |· |：)%(1\$)?d""").containsMatchIn(v)) faults += "$lang « $v » puts a noun's form next to the count"
        }
        assertTrue(faults.joinToString("\n"), faults.isEmpty())
    }

    /** REV-231: « 0 mesure » in French (0 takes the singular), the count kept. */
    @Test
    fun zeroTakesTheSingularInFrench() {
        I18n.lang = Lang.FR
        assertEquals("0 mesure", trCount(0, "1 mesure", "%d mesures"))
        assertEquals("0 partie", trCount(0, "1 partie", "%d parties"))
        assertEquals("1 mesure", trCount(1, "1 mesure", "%d mesures"))
        assertEquals("2 mesures", trCount(2, "1 mesure", "%d mesures"))
        // A singular with other values keeps the plural's (review): never « Joue dans 1 partie sur 0. ».
        assertEquals("Joue dans 0 parties sur 8.", trCount(0, "Joue dans 1 partie sur %d.", "Joue dans %1\$d parties sur %2\$d.", 0, 8))
    }

    /** REV-92: English says « song » for the song; « track » only where French says piste/voie/stem. */
    @Test
    fun englishSaysSongForTheSong() {
        val track = Regex("""\btracks?\b""", RegexOption.IGNORE_CASE)
        // « chanson » (an imported recording) beside « morceau » keeps English's two words (song, track).
        val trackInFrench = Regex("""piste|stem|track|voie|tranche|couche|chanson""", RegexOption.IGNORE_CASE)
        // The tutorial's own words are another lot's (one lot for the tutorial).
        val tuto = java.io.File("src/main/resources/i18n/en").listFiles { f -> f.name.startsWith("tuto") }.orEmpty()
            .flatMap { Regex("""^\s*"((?:[^"\\]|\\.)*)"\s*:""", RegexOption.MULTILINE).findAll(it.readText()).map { m -> m.groupValues[1] }.toList() }
            .map { it.replace("\\\"", "\"").replace("\\\\", "\\") }.toSet()
        check(tuto.isNotEmpty()) { "tutorial keys not found" }
        val faults = I18n.table(Lang.EN).filter { (k, v) -> track.containsMatchIn(v) && !trackInFrench.containsMatchIn(k) && "|" !in k && k !in tuto }
            .map { (k, v) -> "« $k » → « $v »" }
        assertTrue(faults.joinToString("\n"), faults.isEmpty())
    }

    /** LOT-ECRANS-RESTES-1: no « projet » on the screens this lot owns, in French. */
    @Test
    fun frenchSaysMorceauNotProjet() {
        val keys = listOf(
            "Renommer le projet", "Copie du projet", "Import du projet", "Joindre le projet", "Liste des projets",
            "Le nom et les réglages du projet ouvert (style, tempo, position)", "Le projet « %s » (sans ses sons)",
            "Le projet n'a pas pu être relu ; un nouveau projet commence.",
            "Le projet n'a pas pu être relu. Il est mis de côté (%s) et un nouveau projet commence.",
            "Le projet n'a pas pu être sauvegardé (appareil plein ?) : libère de la place (la corbeille peut se vider), puis réessaie.",
            "%d son(s) du projet ne sont plus sur l'appareil : le .zip part sans eux.",
            "Projet importé : « %s », sans %d son(s) absent(s) du .zip.", "Projet importé : « %s ». Touche-le pour l'ouvrir.",
            "Projets retrouvés dans la sauvegarde du téléphone : %d. Leurs sons n'y étaient pas : choisis-les à nouveau sur les pads et les pistes.",
            "Titre, tempo et tonalité viennent du projet.",
            "Plus : tes projets, l'aide, les réglages, le clavier MIDI.",
            "⋮ en haut : tes projets, le Live, le Remix, les réglages et l'aide.",
            "📁 Le nom du projet : touche-le pour ouvrir, créer ou partager tes projets.",
            "BenStudio s'est fermé deux fois en ouvrant « %s ». Le projet est gardé tel quel : rouvre-le depuis Mes projets, ou commence un projet vide.",
        )
        I18n.lang = Lang.FR
        // « Mes projets » is the screen's own name (kept); every other « projet » becomes « morceau ».
        val faults = keys.map { tr(it) }.filter { Regex("""[Pp]rojet""").containsMatchIn(it.replace("Mes projets", "")) }
        assertTrue(faults.joinToString("\n"), faults.isEmpty())
        assertEquals("Renommer le morceau", tr("Renommer le projet"))
    }

    /** REV-242: plain words on the mix screens. */
    @Test
    fun plainWordsOnTheMixScreens() {
        I18n.lang = Lang.FR
        // FIX-L34: short enough to stay whole on the simple mix at the phone's font 200 %.
        assertEquals("Tout remettre", tr("Tout à zéro"))
        assertEquals("Enregistrer autrement", tr("Autres fichiers"))
        assertEquals("Montrer le bouton", tr("Voir le réglage"))
        assertEquals("Montrer le bouton : Écho", tr("Voir le réglage : %s", "Écho"))
        val help = "Monte le curseur de ce qui doit s'entendre, baisse ce qui gêne. Sous « Sortie », un mot juge le volume final : « Bien » ou « Fort et propre », c'est prêt à partager ; « Ça sature », baisse la sortie. « Tout à zéro » remet les volumes du départ."
        assertTrue(tr(help), "« Tout remettre »" in tr(help))
    }

    /** T14-N33: the stems help promises no with/without-sends choice, in no language. */
    @Test
    fun stemsHelpPromisesNoSendsChoice() {
        val key = "Un fichier par piste (batterie, basse, synthé…), pour continuer le morceau dans un autre logiciel. Avec ou sans les envois : la réverbe et l'écho restent sur chaque piste, ou à part."
        val sends = Regex("""envois|sends|Sends|センド|发送|إرسال|envíos|envios|mandate|kirim|gönder|wysył|भेज|센드|zonder""")
        val faults = Lang.entries.mapNotNull { lang -> I18n.lang = lang; tr(key).takeIf { sends.containsMatchIn(it) }?.let { "$lang: $it" } }
        assertTrue(faults.joinToString("\n"), faults.isEmpty())
    }

    /** REV-243: the level line never doubles its brackets (« à la cible (Auto (style)) »). */
    @Test
    fun levelLinesWithoutDoubledBrackets() {
        for (key in listOf("Niveau : à la cible · %s", "Niveau : moins fort que la cible · %s", "Niveau : plus fort que la cible · %s")) {
            for (lang in Lang.entries) {
                I18n.lang = lang
                val shown = tr(key, "Auto (style)")
                assertFalse("$lang: $shown", Regex("""[(（][^)）]*[(（]""").containsMatchIn(shown))
                if (lang != Lang.FR) assertTrue("$lang has no value for $key", I18n.table(lang)[key]?.isNotEmpty() == true)
            }
        }
    }
}
