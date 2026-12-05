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
        if (rate) avant(step)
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

    private companion object {
        val PRET = listOf(*EssaiEclair.STUDIO, "launch", "projects", "welcome")
        const val ESSAIS = 3
    }
}
