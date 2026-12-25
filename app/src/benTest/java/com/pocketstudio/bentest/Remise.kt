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
    /** True while another window (a dialog) covers the studio's own tags: a finger would not reach them. */
    private val couvert: () -> Boolean = { false },
) {
    /** Before each test ([Passage]'s « avant »): [rate] when the one before failed, [lignes] the logbook so far. */
    fun avantEtape(step: String, rate: Boolean, lignes: List<Carnet.Ligne>) {
        // v19 (FIX-PADLIVE): a screen a test opened late (Pad Live's slow first launch) lands after it, failed or not.
        val ferme = fermerPleinEcran(step)
        // v21 (D1): a sheet a test left open (Partager) covers the studio, whose tags the robot still reads.
        // v25 (R1): a dialog a test left open in its own window (the tutos' chooser, after a green test) covers the studio.
        val fenetre = runCatching { fermerFenetres(j, couvert) { appli.retour() } }.getOrNull()
        if (fenetre != null) carnet.add(Carnet.NOTE, step, "fenêtre « $fenetre » restée ouverte par-dessus le studio : elle est refermée")
        val feuille = runCatching { fermerFeuilles(j) { appli.retour() } }.getOrNull()
        if (feuille != null) carnet.add(Carnet.NOTE, step, "feuille « $feuille » restée ouverte : elle est refermée")
        val cible = cascade(lignes)
        when {
            cible != null -> aZero(step, cible)
            // Pad Live's ← goes home: the test after it starts in the studio, as after a failure.
            rate || ferme || fenetre != null || feuille != null -> avant(step)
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
                // v21 (D1): the studio's tags are read under a sheet; ready only once no sheet covers them.
                runCatching { fermerFeuilles(j) { appli.retour() } }
                // v25 (R1): the studio's tags are read under a dialog's window too (the tutos' chooser): ready only once none covers them.
                runCatching { fermerFenetres(j, couvert) { appli.retour() } }
                if (PRET.any { j.exists(it) } && feuilleOuverte(j) == null && fenetreOuverte(j, couvert) == null) break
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

        /**
         * v21 (D1): the sheets drawn over a screen, each with the buttons that close it (none: the phone's « retour »).
         * Any other tag ending in « _sheet » is closed by « retour » too.
         */
        val FEUILLES: Map<String, List<String>> = linkedMapOf(
            "share_sheet" to listOf("share_close", "share_done"),
            "part_sheet" to listOf("part_sheet_done", "part_sheet_close"),
            "pad_sheet" to listOf("pad_sheet_close"),
            "strip_sheet" to listOf("strip_sheet_close"),
            "track_sheet" to listOf("track_sheet_close"),
            "tempo_sheet" to listOf("tempo_close"),
            "automate_sheet" to listOf("automate_close"),
            "acid_sound_sheet" to listOf("acid_sound_close"),
            "bug_sheet" to listOf("bug_close"),
            "kit_sheet" to emptyList(),
            "track_add_sheet" to emptyList(),
            "track_menu_sheet" to emptyList(),
            "simple_track_sheet" to emptyList(),
            "song_chords_sheet" to emptyList(),
            "padlive_take_sheet" to listOf("padlive_take_drop"),
            // V26-01: drawn over the studio or the home screen, they blocked every recipe after them in the v26 run.
            "library" to listOf("library_close"),
            "padlive_pick" to listOf("padlive_pick_close"),
            "share_bilan" to listOf("share_bilan_ok"),
        )

        /**
         * Never closed: the robot's own note sheet, and two tags named « _sheet » that are no sheet (the Guide card's
         * « Voir le réglage » row, always drawn beside the studio lying down; a timeline menu item).
         */
        private val GARDEES = setOf("retours_note_sheet", "guide_sheet", "tl_part_sheet")
        private val FEUILLE = Regex(".+_sheet")

        /** The sheet open on the screen, else null. */
        fun feuilleOuverte(j: Journey): String? = FEUILLES.keys.firstOrNull { j.exists(it) }
            ?: runCatching { j.tagsMatching(FEUILLE) }.getOrDefault(emptyList()).firstOrNull { it !in GARDEES }

        /**
         * Closes every sheet open (its close button, else [retour]) and checks it went; the first one met, else null.
         * Throws nothing on a sheet that stays: the step after says what it sees.
         */
        fun fermerFeuilles(j: Journey, retour: () -> Unit): String? {
            var premiere: String? = null
            for (i in 0 until ESSAIS + 1) {
                val feuille = feuilleOuverte(j) ?: return premiere
                if (premiere == null) premiere = feuille
                val bouton = FEUILLES[feuille].orEmpty().firstOrNull { j.exists(it) }
                if (bouton != null) runCatching { j.tap(bouton, 2_000) }.onFailure { retour() } else retour()
                runCatching { j.awaitGone(feuille, 2_000) }
            }
            return premiere
        }

        /**
         * v25 (R1): the dialogs drawn in their own window over the studio, each with the buttons that close it (none:
         * the phone's « retour »). Any other window that covers the studio's [ANCRES] is closed by « retour » too.
         */
        val FENETRES: Map<String, List<String>> = linkedMapOf(
            "tuto_chooser" to listOf("tuto_chooser_back"),
        )

        /** The studio's own controls a dialog over it covers (the ones v25's 82 failures touched under the chooser). */
        val ANCRES = listOf("top_projects", "tab_Sons", "tab_Structure", "tab_Plus", "tab_Live", "tab_Mix", "space_bar")

        /** What the logbook calls a window over the studio the robot knows no tag of. */
        const val INCONNUE = "sans repère connu"

        /** The window open over the studio ([FENETRES]' tag, else [INCONNUE] when [couvert]), else null. */
        fun fenetreOuverte(j: Journey, couvert: () -> Boolean): String? =
            FENETRES.keys.firstOrNull { j.exists(it) } ?: INCONNUE.takeIf { runCatching(couvert).getOrDefault(false) }

        /**
         * Closes the windows open over the studio as a finger would (its own close button, else [retour]); the first one
         * met, else null. Throws nothing on a window that stays: the step after says what it sees.
         */
        fun fermerFenetres(j: Journey, couvert: () -> Boolean, retour: () -> Unit): String? {
            var premiere: String? = null
            for (i in 0 until ESSAIS + 1) {
                val fenetre = fenetreOuverte(j, couvert) ?: return premiere
                if (premiere == null) premiere = fenetre
                val bouton = FENETRES[fenetre].orEmpty().firstOrNull { j.exists(it) }
                if (bouton != null) runCatching { j.tap(bouton, 2_000) }.onFailure { retour() } else retour()
                if (fenetre in FENETRES) runCatching { j.awaitGone(fenetre, 2_000) } else j.idle(800)
            }
            return premiere
        }

        /** The tag a failure's text says it could not find (or see go), else null. */
        fun cible(text: String): String? = CIBLES.firstNotNullOfOrNull { it.find(text)?.groupValues?.get(1) }
    }
}
