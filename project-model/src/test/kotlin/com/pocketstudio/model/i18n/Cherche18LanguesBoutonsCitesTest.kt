package com.pocketstudio.model.i18n

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Searcher round 18, zone « langues »: a sentence that sends the reader to a button must call it by the words
 * the button shows in that language. Red on purpose (nothing repaired here): docs/audits/ultra/cherche-18/langues.md.
 */
class Cherche18LanguesBoutonsCitesTest {
    /** The languages whose [sentence] says another word than the one shown by [button] (« %s » cut off). */
    private fun check(button: String, sentence: String) {
        assertTrue("the French sentence itself names the button", "« $button »" in sentence)
        val wrong = Lang.entries.filter { it != Lang.FR }.mapNotNull { l ->
            val table = I18n.table(l)
            val shown = table[button] ?: return@mapNotNull null
            val said = table[sentence] ?: return@mapNotNull null
            if (said.contains(shown, ignoreCase = true)) null else "${l.code}: the button says « $shown », the sentence « $said »"
        }
        assertTrue("no language has the sentence: the test reads a key that is gone", Lang.entries.any { it != Lang.FR && I18n.table(it)[sentence] != null })
        assertEquals("", wrong.joinToString("\n"))
    }

    @Test
    fun theTapeStopHelpNamesItsKnob() = check(
        "Arrêt",
        "Le son ralentit jusqu'à s'arrêter, comme une cassette qu'on coupe. Pousse « Arrêt » au-delà du milieu (ou dessine-le en automation) pour le déclencher.",
    )

    @Test
    fun theProChainButtonNamesTheEffects() = check("Effets", "Mettre la chaîne pro (réglages dans « Effets »)")

    @Test
    fun theStrengthHelpNamesItsTool() = check(
        "Force",
        "La force d'un coup ou d'une note : plus c'est fort, plus ça tape. Dans Rythme, outil « Force » ou appui long sur une case. " +
            "En mode Pro, les « Couches » du pad donnent un autre son aux coups forts.",
    )

    @Test
    fun theRenameLineNamesTheShareButton() = check("Partager", "« Partager » renomme « %s » en « %s ».")

    @Test
    fun theCopiedPartNamesTheEmptyButton() =
        check("Vider", "Partie %1\$s : copie de la partie %2\$s. Change-la pour en faire une variante, ou « Vider ».")

    @Test
    fun theChallengeNamesTheHitPads() = check("coup", "Il faut des pads « coup » sur cette page : choisis un pack ou une autre page.")

    @Test
    fun theCutHelpNamesTheListenButton() = check(
        "Écouter le bout",
        "Glisse les barres Début et Fin, ou touche la courbe puis « Début ici » ou « Fin ici » : l'aimant les pose sur les temps de la règle. " +
            "Le gros ▶ joue la piste depuis la ligne orange, « Écouter le bout » juste le bout. Puis envoie-le. Coupes › Phrases, Attaques ou Mesures : plein de bouts.",
    )

    @Test
    fun theAcidHelpNamesTheWriteButton() =
        check("Écris-moi une ligne", "La basse qui couine de l'acid house. Touche « Écris-moi une ligne », puis touche une case pour changer sa note.")

    /** The share sheet's line is « Volume : … » (« Seviye: … » in Turkish). */
    @Test
    fun theShareLessonNamesTheVolumeLine() = check(
        "Volume",
        "À toi : touche « Partager » : l'appli fait un fichier son. « M4A » : léger, pour tes amis ; « WAV » : qualité studio. " +
            "« Volume » dit si ça sonne fort (« −14 » : comme en streaming). « Tout est prêt » : aucune piste oubliée en solo (toute seule) ni coupée.",
    )
}
