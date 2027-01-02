package com.pocketstudio.bentest

/**
 * Where a run stands, read from its logbook alone (the one truth that outlives the process): the test in
 * progress, how many of [etapes] are played, the part just ended. The robot's screen and the home's count
 * both read it, so the line « Étape : … » and « Test N sur M » can never tell two stories.
 */
object Progression {
    data class Point(
        /** The step begun and not ended yet (its name), or null between two tests. */
        val enCours: String?,
        /** Its label, as Benjamin reads it. */
        val label: String?,
        /** « Test [numero] sur [total] »: [enCours]'s place in [etapes] (0 when none). */
        val numero: Int,
        val total: Int,
        /** How many of [etapes] are ended (passed, failed or crashed) and not to be played again. */
        val joues: Int,
        /** True once the run wrote its end. */
        val fini: Boolean,
        /** « Partie k sur n finie » when the run stands at the end of a part, else null. */
        val partieFinie: String? = null,
        /** Ended tests failed by the robot, played again at the restart (v18): not in [joues]. */
        val aRejouer: Int = 0,
    ) {
        /** The home's line: « 12 déjà faits, 3 à rejouer ». */
        fun accueil(): String = "$joues déjà fait" + (if (joues > 1) "s" else "") + ", $aRejouer à rejouer"

        /**
         * « partiel : 83 joués sur 240 » for a report sent before the run's end, null once it is over. v21 (D7): every
         * test ended counts, the robot's misses to play again included, as « En bref » and the verdict count them.
         */
        fun partiel(): String? = if (fini) null else "partiel : ${joues + aRejouer} joué" + (if (joues + aRejouer > 1) "s" else "") + " sur $total"
    }

    private val FINS = setOf(Carnet.REUSSI, Carnet.ECHEC, Carnet.PLANTAGE)

    fun de(lines: List<Carnet.Ligne>, etapes: List<Etape>): Point {
        val ended = lines.filter { it.kind in FINS }.map { it.step }.toSet()
        // Only the last test begun can be in progress, and only while no end follows it. The v16 screen took the last
        // begun « of those never ended anywhere »: one left behind (Guide sur House) came back while 15 others played.
        val last = lines.indexOfLast { it.kind == Carnet.DEBUT }
        val enCours = if (last < 0) null else lines[last].step.takeIf { s -> lines.drop(last + 1).none { it.step == s && it.kind in FINS } }
        val ids = etapes.map { it.name }
        val again = Reprise.aRejouer(lines, ids)
        return Point(
            enCours = enCours,
            label = enCours?.let { s -> etapes.firstOrNull { it.name == s }?.label ?: s },
            numero = enCours?.let { ids.indexOf(it) + 1 } ?: 0,
            total = etapes.size,
            joues = ids.count { it in ended && it !in again },
            aRejouer = again.size,
            fini = lines.any { it.kind == Carnet.FINI },
            partieFinie = partieFinie(lines),
        )
    }

    /** « Partie k sur n finie » when the last part line is its end, nothing begun since and the run not over. */
    private fun partieFinie(lines: List<Carnet.Ligne>): String? {
        if (lines.any { it.kind == Carnet.FINI }) return null
        val i = lines.indexOfLast { it.kind == Carnet.PARTIE }
        if (i < 0 || lines.drop(i + 1).any { it.kind == Carnet.DEBUT }) return null
        val (k, n) = lines[i].text.removePrefix("fin ").split('/').takeIf { lines[i].text.startsWith("fin ") && it.size == 2 } ?: return null
        return "Partie $k sur $n finie"
    }
}
