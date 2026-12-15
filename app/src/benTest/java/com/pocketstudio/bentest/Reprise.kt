package com.pocketstudio.bentest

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
            Carnet.PLANTAGE -> end.text.isBlank()
            Carnet.ECHEC -> {
                val t = end.text
                // Lot H3 (B2): a robot recipe past its time budget is the robot's (its budget), not the app's.
                (step.startsWith(RecetteRobot.PREFIXE_ID) && (t.startsWith("trop longue") || ScenariosTour10.TROP_LONGUE in t)) ||
                "hors de sa liste" in t || "touché sous une autre fenêtre" in t ||
                    // A mark missing right after another test failed: the screen was left wrong (a cascade).
                    // The test's own earlier try (a robot failure played again at once, v21) is no cascade: the miss is the app's.
                    (t.startsWith("nothing tagged") && precedentRate(lines.subList(0, lines.indexOfLast { it.step == step && it.kind == Carnet.DEBUT }.coerceIn(0, at)).filter { it.step != step }))
            }
            else -> false
        }
    }

    /** The steps of [names] to play again: failed by the robot and not yet played again for it. */
    fun aRejouer(lines: List<Carnet.Ligne>, names: Collection<String>): Set<String> {
        val replayed = lines.filter { it.kind == Carnet.NOTE && it.text == REJOUEE_ROBOT }.map { it.step }.toSet()
        return names.filter { it !in replayed && causeRobot(lines, it) }.toSet()
    }

    /** True when the last test ended in [lines] failed or crashed. */
    fun precedentRate(lines: List<Carnet.Ligne>): Boolean = lines.lastOrNull { it.kind in ENDS }?.kind in FAILS

    /**
     * Android's exit reason ([android.app.ApplicationExitInfo]: its reason, status and description) in plain French.
     * The numbers are the platform's constants (REASON_*), kept literal so the JVM tests read them.
     */
    fun raisonSortie(reason: Int, status: Int, description: String?): String {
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
        return description?.takeIf { it.isNotBlank() }?.let { "$why : ${it.take(200)}" } ?: why
    }

    // Lot R2: red-step stubs, filled by the green commit.
    const val TELEPHONE_FERME = "le téléphone a fermé l'appli (balayée ou nettoyée)"
    fun causeTelephone(lines: List<Carnet.Ligne>, step: String): Boolean = false
    fun messageRetour(lines: List<Carnet.Ligne>): String? = null
    fun enFrancais(text: String): String = text
}
