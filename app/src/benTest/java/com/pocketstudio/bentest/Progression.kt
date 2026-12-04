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
        /** How many of [etapes] are ended (passed, failed or crashed): never played again. */
        val joues: Int,
        /** True once the run wrote its end. */
        val fini: Boolean,
    )

    private val FINS = setOf(Carnet.REUSSI, Carnet.ECHEC, Carnet.PLANTAGE)

    fun de(lines: List<Carnet.Ligne>, etapes: List<Etape>): Point {
        val ended = lines.filter { it.kind in FINS }.map { it.step }.toSet()
        val enCours = lines.lastOrNull { it.kind == Carnet.DEBUT && it.step !in ended }?.step
        val ids = etapes.map { it.name }
        return Point(
            enCours = enCours,
            label = enCours?.let { s -> etapes.firstOrNull { it.name == s }?.label ?: s },
            numero = enCours?.let { ids.indexOf(it) + 1 } ?: 0,
            total = etapes.size,
            joues = ids.count { it in ended },
            fini = lines.any { it.kind == Carnet.FINI },
        )
    }
}
