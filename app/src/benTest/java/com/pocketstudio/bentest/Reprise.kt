package com.pocketstudio.bentest

import java.io.File

/**
 * v18 (Benjamin's « Tout tester », 2026-12-04): what a restart plays again and why a crash happened.
 * A test that failed because of the robot itself (a control played outside its list, a touch under another
 * window, a missing mark in a cascade after a failure, a crash with no reason read) is played again, once;
 * a real failure of the app stays counted.
 */
object Reprise {
    /** A crash with neither a trace nor Android's reason. */
    const val APPLI_TUEE = "appli tuée sans raison lue"

    /** The note before a test failed by the robot is played again (once: a second failure counts). */
    const val REJOUEE_ROBOT = "raté à cause du robot : rejoué une fois"

    /** The note before a test cut by an exit from the app is played again (once: cut a second time, it stays grey). */
    const val REJOUEE_SORTIE = "l'appli est passée en arrière-plan : ramenée au premier plan, test rejoué une fois"

    /** True when [step]'s last try was cut by an exit from the app and the test was never played again for one. */
    fun aRejouerApresSortie(lines: List<Carnet.Ligne>, step: String): Boolean {
        // One replay per test in all: one already played again by the robot-replay path is not played a third time.
        if (lines.any { it.step == step && it.kind == Carnet.NOTE && (it.text == REJOUEE_SORTIE || it.text == REJOUEE_ROBOT) }) return false
        // Lot R2 (D10): the phone closed the app: no « crash » and « replayed » at once.
        if (causeTelephone(lines, step)) return false
        val from = lines.indexOfLast { it.step == step && it.kind == Carnet.DEBUT }
        return from >= 0 && lines.drop(from).any { it.step == step && it.kind == Carnet.FAUSSE }
    }

    private val ENDS = setOf(Carnet.REUSSI, Carnet.ECHEC, Carnet.PLANTAGE)
    private val FAILS = setOf(Carnet.ECHEC, Carnet.PLANTAGE)

    /** True when [step]'s last end is a failure that comes from the robot, not from the app. */
    fun causeRobot(lines: List<Carnet.Ligne>, step: String): Boolean {
        val at = lines.indexOfLast { it.step == step && it.kind in ENDS }
        if (at < 0) return false
        val end = lines[at]
        return when (end.kind) {
            // A crash v16/v17 noted with no reason at all (fuite_memoire, images_temoin): v18 notes one (W4), so a crash
            // noted by v18 is the app's, « appli tuée sans raison lue » included (a test cut twice stays a crash).
            // Lot R2 (D10): the phone closed the app (swiped from the recent apps, cleaned): not the app's crash.
            Carnet.PLANTAGE -> end.text.isBlank() || fermeeParTelephone(end.text)
            Carnet.ECHEC -> {
                val t = end.text
                // Lot H3 (B2): a robot recipe past its time budget is the robot's (its budget), not the app's.
                (step.startsWith(RecetteRobot.PREFIXE_ID) && (t.startsWith("trop longue") || ScenariosTour10.TROP_LONGUE in t)) ||
                "hors de sa liste" in t || "touché sous une autre fenêtre" in t ||
                    // A mark missing right after another test failed: the screen was left wrong (a cascade).
                    // The test's own earlier try (a robot failure played again at once, v21) is no cascade: the miss is the app's.
                    ((t.startsWith("nothing tagged") || INTROUVABLE.containsMatchIn(t)) && precedentRate(lines.subList(0, lines.indexOfLast { it.step == step && it.kind == Carnet.DEBUT }.coerceIn(0, at)).filter { it.step != step }))
            }
            else -> false
        }
    }

    /** The steps of [names] to play again: failed by the robot and not yet played again for it. */
    fun aRejouer(lines: List<Carnet.Ligne>, names: Collection<String>): Set<String> {
        val replayed = lines.filter { it.kind == Carnet.NOTE && it.text == REJOUEE_ROBOT }.map { it.step }.toSet()
        // Lot R2 (D10): a test the phone closed is not played again as the robot's fault (never « crash » and « replayed »).
        return names.filter { it !in replayed && causeRobot(lines, it) && !causeTelephone(lines, it) }.toSet()
    }

    /** True when the last test ended in [lines] failed or crashed. */
    fun precedentRate(lines: List<Carnet.Ligne>): Boolean = lines.lastOrNull { it.kind in ENDS }?.kind in FAILS

    /**
     * Android's exit reason ([android.app.ApplicationExitInfo]: its reason, status and description) in plain French.
     * The numbers are the platform's constants (REASON_*), kept literal so the JVM tests read them.
     */
    fun raisonSortie(reason: Int, status: Int, description: String?): String {
        // Lot R2 (D10): a swipe from the recent apps or a cleaner app, whatever code Android gives it.
        if (description != null && NETTOYAGE.containsMatchIn(description)) return TELEPHONE_FERME
        val why = when (reason) {
            1 -> "l'appli s'est arrêtée d'elle-même (code $status)"
            2 -> "tuée par un signal $status"
            3 -> "tuée par Android : mémoire basse"
            4 -> "plantage (exception Java)"
            5 -> "plantage natif"
            6 -> "l'appli ne répondait plus (ANR)"
            7 -> "échec au démarrage"
            8 -> "tuée après un changement de permission"
            9 -> "tuée par Android : trop de ressources utilisées"
            10 -> "arrêtée par l'utilisateur"
            11 -> "arrêtée par l'utilisateur (profil ou appareil)"
            12 -> "tuée : une appli dont elle dépend est morte"
            13 -> "tuée par Android (autre raison)"
            14 -> "gelée par Android"
            15 -> "tuée par Android : paquet changé"
            16 -> "tuée par Android : paquet mis à jour"
            else -> "tuée par Android (raison $reason)"
        }
        // L-B4a: Android's own sentence is English (« stop … due to installPackage »): never shown.
        return why
    }

    /** The last test begun and never ended in [lines] (the app stopped in it), or null. */
    private fun coupe(lines: List<Carnet.Ligne>): Carnet.Ligne? {
        val i = lines.indexOfLast { it.kind == Carnet.DEBUT }
        return lines.getOrNull(i)?.takeIf { d -> lines.drop(i + 1).none { it.step == d.step && it.kind in ENDS } }
    }

    private fun cle(debut: Carnet.Ligne) = "${debut.atMs}\t${debut.step}"

    /**
     * L-B4b: the app stopped in a test: its [journal] (the session before this one, song names out) is kept in [garde],
     * under a first line that names that test. Once per stop: the next start's journal says nothing of it.
     */
    fun garderJournal(garde: File, lines: List<Carnet.Ligne>, journal: () -> String) {
        val cle = cle(coupe(lines) ?: return)
        if (garde.isFile && garde.useLines { it.firstOrNull() } == cle) return
        val text = journal().ifBlank { return }.let(::sansNoms)
        garde.parentFile?.mkdirs()
        garde.writeText("$cle\n$text")
    }

    /** The app's lines that write a track's, a pack's or a sound's name without « »: the name stays on the phone, not the cause. */
    private val NOMS = Regex(
        "(Piste ajoutée|[Pp]iste supprimée|Piste gelée|\\b[Pp]acks?\\b|[Ss]on de pack illisible|Son au clavier|Aperçu illisible|" +
            "Écoute impossible|Instrument |Pads prêts à jouer|Banque|Bibliothèque|Téléchargement de|\\bKit\\b|son du kit|Son illisible).*",
    )
    private val CAUSE = Regex("mémoire (libre )?insuffisante|échec|aucun son")

    private fun sansNoms(journal: String): String =
        NOMS.replace(journal) { m -> listOfNotNull(m.groupValues[1].trim() + " …", CAUSE.find(m.value)?.value).joinToString(" ") }

    /** What [garderJournal] kept, when the test it stopped is one of this run's ([lines]); empty otherwise. */
    fun journalGarde(garde: File, lines: List<Carnet.Ligne>): String {
        if (!garde.isFile) return ""
        val text = garde.readText()
        val cle = text.substringBefore('\n')
        return if (lines.any { it.kind == Carnet.DEBUT && cle(it) == cle }) text.substringAfter('\n', "") else ""
    }

    /** Lot R2 (D10): the app closed by the phone (swiped from the recent apps or cleaned), never a crash. */
    const val TELEPHONE_FERME = "le téléphone a fermé l'appli (balayée ou nettoyée)"

    /** What Android writes for a swipe from the recent apps or a cleaner (MIUI, HyperOS, ColorOS…). */
    private val NETTOYAGE = Regex("SwipeUpClean|OneKeyClean|SwipeClean", RegexOption.IGNORE_CASE)

    /** The robot's own French for a mark it could not find (InAppDriver, ScenariosTour10). */
    private val INTROUVABLE = Regex("^« [^»]+ » introuvable")

    private fun fermeeParTelephone(text: String): Boolean =
        text.startsWith(TELEPHONE_FERME) || NETTOYAGE.containsMatchIn(text.lineSequence().firstOrNull().orEmpty())

    /** True when [step]'s last end is the phone closing the app (lot R2, D10). */
    fun causeTelephone(lines: List<Carnet.Ligne>, step: String): Boolean {
        val end = lines.lastOrNull { it.step == step && it.kind in ENDS } ?: return false
        return end.kind == Carnet.PLANTAGE && fermeeParTelephone(end.text)
    }

    /** What the robot says on screen when it comes back after the phone closed the app, or null (lot R2, D10). */
    fun messageRetour(lines: List<Carnet.Ligne>, nom: (String) -> String = { it }): String? {
        val end = lines.lastOrNull { it.kind in ENDS } ?: return null
        if (!causeTelephone(lines, end.step)) return null
        return "Pendant « ${nom(end.step)} », $TELEPHONE_FERME : ce n'est pas un plantage, le robot reprend."
    }

    /**
     * Lot R2 (D4): a control the robot could not play (a mark not found, off screen, cut, its time budget, its own
     * list or window): the robot could not check it, the app is not at fault. « n'apparaît pas » is not in it: after
     * gestures that worked, it may be the app's (it stays red, « à confirmer »).
     */
    fun fauteRobot(why: String): Boolean = "n'apparaît pas" !in why && FAUTES_ROBOT.any { it.containsMatchIn(why) }

    private val FAUTES_ROBOT = listOf(
        Regex("» introuvable"), Regex("est hors de l'écran"), Regex("coupée? par le bord"),
        Regex("nothing (?:enabled )?tagged"), Regex("trop longue"), Regex("hors de sa liste"),
        Regex("touché sous une autre fenêtre"), Regex("fil principal est occupé|main thread busy"),
    )

    /** Lot R2 (D8): the robot's English messages (Journey, older logbooks) in French; other text is kept. */
    fun enFrancais(text: String): String = ANGLAIS.fold(text) { t, (re, fr) -> re.replace(t, fr) }
        .replace(Regex("aucun de « ([^»]+) »")) { m -> "aucun de « " + m.groupValues[1].replace(" or ", " », « ") + " »" }

    private val ANGLAIS = listOf(
        // Journey waits for several marks at once: « nothing tagged a or b after 15000 ms ».
        Regex("nothing (enabled )?tagged (\\S+(?: or \\S+)+) after (\\d+) ms") to "aucun de « $2 » trouvé après $3 ms",
        Regex("nothing enabled tagged (\\S+) after (\\d+) ms") to "« $1 » introuvable ou inactif après $2 ms",
        Regex("nothing tagged (\\S+) after (\\d+) ms") to "« $1 » introuvable après $2 ms",
        Regex("nothing tagged (\\S+)") to "« $1 » introuvable à l'écran",
        Regex("(\\S+) still there after (\\d+) ms") to "« $1 » encore là après $2 ms",
        Regex("(\\S+) is not there once after (\\d+) ms") to "« $1 » jamais apparu en $2 ms",
        Regex("part sheet neither said « Fait » nor closed after (\\d+) ms") to "la fiche de la partie n'a ni dit « Fait » ni fermé en $1 ms",
        Regex("main thread busy for (\\d+) ms") to "le fil principal est occupé depuis $1 ms",
    )

    /** v37.6 (D4): the note when a tutorial's panel shows again after a scenario quit it. */
    const val TUTO_REVENU = "tuto revenu : son panneau est à l'écran alors qu'un scénario l'avait quitté"

    /** v37.6 (D4): true when the tutorial's panel is among [tags] (the screen) after a test already ended in [lines]. */
    fun tutoRevenu(lines: List<Carnet.Ligne>, tags: Collection<String>): Boolean = "tuto_panel" in tags && lines.any { it.kind in ENDS }

    /** The screens a failed mark is looked for on, the one drawn over the others first. */
    private val ECRANS = listOf(
        "launch_page" to "la page de lancement", "live_pads_full" to "les pads en plein écran", "cut_screen" to "la Découpe",
        "workshop" to "l'atelier", "board" to "la planche de la chanson", "remix_project" to "Remix, chanson ouverte",
        "remix_start" to "Remix", "live_screen" to "Live",
    )

    /** What can lie over a screen and take the finger. */
    private val PAR_DESSUS = listOf(
        "tuto_panel" to "le panneau du tuto", "pad_pick" to "le choix du pad", "cut_pads_again" to "la question « encore sur les pads »",
        "tempo_sheet" to "la feuille du tempo", "notice" to "une notice",
    )

    private val CIBLE = Regex("« ([^»]+) »|nothing (?:enabled )?tagged (\\S+)")

    /** v37.6 (D4): why the mark [why] names was not found, from [tags] (the screen then): the mark, the screen, what covers it. */
    fun pourquoi(why: String, tags: Collection<String>): String? {
        val m = CIBLE.find(why) ?: return null
        val cible = m.groupValues[1].ifEmpty { m.groupValues[2] }
        val ecran = ECRANS.firstOrNull { it.first in tags }?.second ?: "non reconnu"
        val dessus = PAR_DESSUS.filter { it.first in tags && it.first != cible }.map { it.second }
        return "cible « $cible » pas trouvée ; écran : $ecran ; " + if (dessus.isEmpty()) "rien par-dessus" else "par-dessus : " + dessus.joinToString(", ")
    }

    /** v37.6 (D4): the last test of [lines] when it failed on a mark, with [pourquoi]'s words for it. */
    fun pourquoiDernier(lines: List<Carnet.Ligne>, tags: Collection<String>): Pair<String, String>? {
        val end = lines.lastOrNull { it.kind in ENDS }?.takeIf { it.kind == Carnet.ECHEC } ?: return null
        return pourquoi(end.text, tags)?.let { end.step to it }
    }
}
