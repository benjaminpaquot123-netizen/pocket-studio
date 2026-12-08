package com.pocketstudio.bentest

/**
 * The app went to the background while the robot worked (an external app opened by something the robot
 * did not foresee): noted, brought back to the front, the step's timing marked as skewed (« faussé »).
 */
class Sorties(
    private val carnet: Carnet,
    private val clock: () -> Long = System::currentTimeMillis,
    private val ramener: () -> Unit,
) {
    /** The step running (null: no run). */
    @Volatile
    var etape: String? = null

    /** The robot itself put the app in the background (a question asked). */
    @Volatile
    var voulue = false

    /** The report is being sent (Android's share menu over the robot's screen, V17-3): until the studio is in front again, not an exit. */
    @Volatile
    private var envoi = false

    /** « Envoyer le rapport » during a run. */
    fun envoi() {
        envoi = true
    }

    private class Sortie(val etape: String, val depuis: Long) {
        /** BenStudio Test's own screen already brought the studio back once for this exit (D3: never a loop). */
        @Volatile
        var rappele = false
    }

    @Volatile
    private var sortie: Sortie? = null

    /**
     * The studio's ON_STOP. Nothing for what is expected: a turn of the phone, the screen off, a question, the screen-off step,
     * the report being sent, an older studio stopping under a new one in front ([remplace], v16-11: the app never left).
     */
    fun arret(ecranAllume: Boolean = true, rotation: Boolean = false, remplace: Boolean = false) {
        val step = etape ?: return
        if (rotation || !ecranAllume || voulue || envoi || remplace || step == "ecran_eteint" || sortie != null) return
        sortie = Sortie(step, clock())
        runCatching { ramener() }
    }

    /**
     * Lot C2, D3 (v23): BenStudio Test's own screen is in front (its launcher task) while the app is away: the studio is
     * brought back once, so the step goes on where it was instead of failing on a screen the robot does not know.
     */
    fun devantBanc() {
        val s = sortie ?: return
        if (voulue || envoi || s.rappele) return
        s.rappele = true
        runCatching { ramener() }
    }

    /** The studio is in front again. */
    fun retour() {
        envoi = false
        val s = sortie ?: return
        sortie = null
        val secondes = (clock() - s.depuis) / 1000
        // v23 (lot C2, D2): the robot waited for the app and goes on with the same step.
        carnet.add(Carnet.NOTE, s.etape, "interrompu par l'utilisateur, repris (étape ${s.etape}, après $secondes s)")
        carnet.add(Carnet.FAUSSE, s.etape, "sortie de l'appli ($secondes s)")
    }

    /**
     * Lot C2, D2 (v23): while the app is away the robot pauses here, on its own thread, until the studio is in front
     * again (or [maxMs]); the ms waited (0: the app is in front). [debut] runs once when a wait starts.
     */
    fun attendre(maxMs: Long = PAUSE_MAX_MS, debut: () -> Unit = {}): Long {
        if (sortie == null) return 0L
        val start = System.currentTimeMillis()
        runCatching(debut)
        while (sortie != null && System.currentTimeMillis() - start < maxMs) Thread.sleep(POLL_MS)
        return System.currentTimeMillis() - start
    }

    companion object {
        /** Past ten minutes away, the robot goes on (the step then fails on its own time). */
        const val PAUSE_MAX_MS = 10 * 60_000L
        private const val POLL_MS = 200L
    }
}
