package com.pocketstudio.bentest

import com.pocketstudio.app.journey.Journey

/**
 * v18 (W3): after a test that failed or crashed, the robot goes back to a known screen (home, then the studio
 * with the project reopened) before the next one, so a screen left wrong never fails the tests after it.
 * Never throws: a recovery that does not work is noted and the next test says what it sees.
 */
class Remise(
    private val j: Journey,
    private val appli: Appli,
    private val carnet: Carnet,
    private val essai: EssaiEclair,
) {
    /** Before each test ([Passage]'s « avant »): [rate] when the one before failed, [lignes] the logbook so far. */
    fun avantEtape(step: String, rate: Boolean, lignes: List<Carnet.Ligne>) {
        // v19 (FIX-PADLIVE): a screen a test opened late (Pad Live's slow first launch) lands after it, failed or not.
        val ferme = fermerPleinEcran(step)
        val cible = cascade(lignes)
        when {
            cible != null -> aZero(step, cible)
            // Pad Live's ← goes home: the test after it starts in the studio, as after a failure.
            rate || ferme -> avant(step)
        }
    }

    /** Closes a full screen drawn over the studio (Pad Live), by its own « retour » arrow, else the phone's. */
    private fun fermerPleinEcran(step: String): Boolean {
        var ferme = false
        runCatching {
            for (i in 0 until ESSAIS + 1) {
                val ouvert = InAppDriver.PLEIN_ECRAN.firstOrNull { j.exists(it) } ?: return@runCatching
                ferme = true
                if (i == 0) carnet.add(Carnet.NOTE, step, "écran « $ouvert » resté ouvert : il est refermé")
                if (j.exists("padlive_back")) runCatching { j.tap("padlive_back", 2_000) }.onFailure { appli.retour() } else appli.retour()
                j.idle(800)
            }
        }
        return ferme
    }

    /**
     * The target three tests in a row could not find (the last three ends failed on the same one), else null: the
     * app is on a screen the ordinary way back does not leave.
     */
    private fun cascade(lignes: List<Carnet.Ligne>): String? {
        val fins = lignes.withIndex().filter { (_, l) -> l.kind == Carnet.REUSSI || l.kind == Carnet.ECHEC || l.kind == Carnet.PLANTAGE }.takeLast(CASCADE)
        if (fins.size < CASCADE || fins.any { it.value.kind != Carnet.ECHEC }) return null
        // One reset per cascade: the tests after it fail on their own, not again and again on the same screen.
        if (lignes.drop(fins.first().index).any { it.kind == Carnet.NOTE && it.text.startsWith(ZERO) }) return null
        val cibles = fins.map { cible(it.value.text) ?: return null }
        return cibles.first().takeIf { c -> cibles.all { it == c } }
    }

    /** Everything again: back until home, the studio reopened if it left, then the studio in Pro as at the start. */
    private fun aZero(step: String, cible: String) {
        runCatching {
            for (i in 0 until ESSAIS + 1) {
                if (appli.studioDevant() == false || ACCUEIL.any { j.exists(it) }) break
                runCatching { essai.fermerAssistant() }
                appli.retour()
                j.idle(800)
            }
            if (appli.studioDevant() == false) {
                appli.ouvrirStudio()
                runCatching { j.awaitAny("intro", "welcome", "launch", "projects", "wizard", *EssaiEclair.STUDIO, timeoutMs = 30_000) }
                runCatching { j.awaitGone("intro", 60_000) }
            }
            essai.auStudioPro()
        }.onFailure { carnet.add(Carnet.NOTE, step, "$ZERO (« $cible » introuvable $CASCADE fois) : ratée ($it)") }
            .onSuccess { carnet.add(Carnet.NOTE, step, "$ZERO : « $cible » introuvable $CASCADE fois de suite, retour à l'accueil puis au studio") }
    }

    fun avant(step: String) {
        runCatching {
            if (appli.studioDevant() == false) {
                carnet.add(Carnet.NOTE, step, "remise après un échec : le studio n'est pas devant, il est rouvert")
                appli.ouvrirStudio()
                runCatching { j.awaitAny("intro", "welcome", "launch", "projects", "wizard", *EssaiEclair.STUDIO, timeoutMs = 30_000) }
                runCatching { j.awaitGone("intro", 60_000) }
            }
            for (i in 0 until ESSAIS) {
                runCatching { essai.fermerAssistant() }
                if (PRET.any { j.exists(it) }) break
                appli.retour()
                j.idle(800)
            }
            essai.auStudioPro()
        }.onFailure { carnet.add(Carnet.NOTE, step, "remise après un échec : ratée ($it)") }
            .onSuccess { carnet.add(Carnet.NOTE, step, "remise après un échec : studio rouvert") }
    }

    internal companion object {
        val PRET = listOf(*EssaiEclair.STUDIO, "launch", "projects", "welcome")
        private val ACCUEIL = listOf("launch", "projects", "welcome")
        const val ESSAIS = 3
        const val CASCADE = 3
        private const val ZERO = "remise à zéro"

        private val CIBLES = listOf(
            Regex("«\\s*([A-Za-z][A-Za-z0-9_ ]*?)\\s*» (?:n'apparaît pas|introuvable|est encore)"),
            Regex("nothing (?:enabled )?tagged (.+?) after"),
            Regex("(\\S+) (?:is not there once|still there)"),
        )

        /** The tag a failure's text says it could not find (or see go), else null. */
        fun cible(text: String): String? = CIBLES.firstNotNullOfOrNull { it.find(text)?.groupValues?.get(1) }
    }
}
