package com.pocketstudio.bentest

import java.util.Locale

/** A step's light (docs/PLAN-TEST-APK.md, « Les feux »); [GRIS]: not conclusive (neither green nor red). */
enum class Feu(val mot: String) {
    VERT("vert"), ORANGE("orange"), ROUGE("rouge"), GRIS("non concluant");

    companion object {
        fun of(mot: String): Feu? = entries.firstOrNull { it.mot == mot }
        /** The worst of [feux] (red over orange over not conclusive over green); green when none. */
        fun pire(feux: Iterable<Feu>): Feu = feux.maxByOrNull { listOf(VERT, GRIS, ORANGE, ROUGE).indexOf(it) } ?: VERT
    }
}

/** The plan's thresholds (starting values, set again after the first full run). */
object Feux {
    /** V26-03: what the logbook calls a recipe cut by the CPU guard (its own line, never « raté »). */
    const val GARDE = "coupé par la garde"

    /** « « geste » : pire bloc vrai 92 % [écran : …] »: a recipe stopped by a delegated light that only says the CPU. */
    private val COUPURE = Regex("^« [^»]+ » : ([^\\[]*)")

    /** V26-03: [text] is the CPU guard's cut (worst block or longest gap only); a dropout, a NaN or an alert stays the app's red. */
    fun coupeParGarde(text: String): Boolean {
        val dit = COUPURE.find(text.trim())?.groupValues?.get(1) ?: return false
        return cpuSeul(dit)
    }

    /** [why] (« geste » : prefix and [écran…] suffix allowed) only says the worst block or the longest gap. */
    fun cpuSeul(why: String): Boolean {
        val dit = why.trim().replaceFirst(Regex("^« [^»]+ » : "), "").substringBefore('[')
        // ", " only: the gap is written with a decimal comma (« 3,2 blocs »).
        val parts = dit.split(Regex(",\\s+")).map { it.trim() }.filter { it.isNotEmpty() }
        return parts.isNotEmpty() && parts.all { p ->
            // Over 150 % the worst block is the app's red (style's own threshold), never the guard's.
            p.startsWith("plus long écart") || Regex("^pire bloc vrai ([0-9]+)").find(p)?.groupValues?.get(1)?.toIntOrNull()?.let { it <= 150 } == true
        }
    }

    /** V26-03: a red or orange light [text] (« mot;why ») that is the guard's cut, written grey with [GARDE]; else null. */
    fun garde(text: String): String? {
        val mot = text.substringBefore(';')
        val why = text.substringAfter(';', "")
        if (mot != Feu.ROUGE.mot && mot != Feu.ORANGE.mot || !coupeParGarde(why)) return null
        return "${Feu.GRIS.mot};$GARDE : $why"
    }

    /**
     * V26-03b: [why] only says the load, a true worst block in [blocVrai]'s orange band (70-150 %): information on the
     * gesture's line, never a failure of the recipe that delegated it (a gap, an alert or a dropout is another cause).
     */
    fun chargeSeule(why: String): Boolean {
        val parts = why.trim().substringBefore('[').split(Regex(",\\s+")).map { it.trim() }.filter { it.isNotEmpty() }
        return parts.isNotEmpty() && parts.all { p ->
            Regex("^pire bloc vrai ([0-9]+) %$").find(p)?.groupValues?.get(1)?.toIntOrNull()?.let { blocVrai(it / 100f) == Feu.ORANGE } == true
        }
    }

    fun decrochages(n: Int): Feu = when {
        n <= 0 -> Feu.VERT
        n <= 2 -> Feu.ORANGE
        else -> Feu.ROUGE
    }

    fun latence(ms: Double): Feu = when {
        ms <= 50.0 -> Feu.VERT
        ms <= LATENCE_MAX -> Feu.ORANGE
        else -> Feu.ROUGE
    }

    fun imagesLentes(part: Double): Feu = when {
        part < 0.05 -> Feu.VERT
        part <= 0.15 -> Feu.ORANGE
        else -> Feu.ROUGE
    }

    /**
     * An export: read back ([relu]), its length within 0.1 s of the app's ([ecartS]), its true peak
     * under −1 dBTP, its time ([prisS]) at most twice the time planned ([prevuS]).
     */
    fun export(relu: Boolean, ecartS: Double?, creteDbtp: Double?, prisS: Double, prevuS: Double): Pair<Feu, String> {
        if (!relu) return Feu.ROUGE to "fichier illisible"
        val why = listOfNotNull(
            ecartS?.takeIf { it > 0.1 }?.let { "durée à ${fmt(it)} s de celle prévue" },
            creteDbtp?.takeIf { it >= -1.0 }?.let { "crête ${fmt(it)} dBTP" },
            prisS.takeIf { it > 2 * prevuS }?.let { "${fmt(it)} s, plus de 2 fois les ${fmt(prevuS)} s prévues" },
        )
        return (if (why.isEmpty()) Feu.VERT else Feu.ORANGE) to why.joinToString(", ")
    }

    /** The true worst block (render time over the callback's sound): red over 150 %, orange from 70 % (2026-11-22: the phone's run read 100-130 % blocks with no dropout heard). */
    fun blocVrai(w: Float): Feu = when {
        w > 1.5f -> Feu.ROUGE
        w >= 0.7f -> Feu.ORANGE
        else -> Feu.VERT
    }

    /**
     * The longest wait between two callbacks, in callbacks: orange over 2 (2026-11-22: 2.3 blocks on nearly every song, even
     * at low load); over 4 it is red only with a dropout counted (tour 9, C3: the gap is divided by the block before it, so a
     * long wait the buffer absorbed is not a sound heard).
     */
    fun ecart(g: Float, xruns: Int = 0): Feu = when {
        g > 4f && xruns > 0 -> Feu.ROUGE
        g > 2f -> Feu.ORANGE
        else -> Feu.VERT
    }

    /**
     * A song played live: red for any dropout, a true worst block over 150 %, a gap over 4 blocks with a dropout, a NaN; orange
     * for a true worst block from 70 % or a gap over 2 blocks (over 4 without a dropout), an alert. The smoothed load is information only. The reason says what is not green.
     */
    fun style(b: Ecoute.Bilan): Pair<Feu, String> {
        val parts = ArrayList<Pair<Feu, String>>()
        if (b.xruns > 0) parts += Feu.ROUGE to "${b.xruns} décrochage(s)"
        blocVrai(b.cpuWorst).takeIf { it != Feu.VERT }?.let { parts += it to "pire bloc vrai ${Ecoute.pct(b.cpuWorst)}" }
        ecart(b.gapWorst, b.xruns).takeIf { it != Feu.VERT }?.let { parts += it to b.ecartTexte() }
        if (b.nonFinite) parts += Feu.ROUGE to "valeur invalide (NaN)"
        if (b.alertes.isNotEmpty()) parts += Feu.ORANGE to b.alertes.joinToString(", ") { it.kind.lowercase(Locale.ROOT) + " à ${it.second} s" }
        return Feu.pire(parts.map { it.first }) to parts.joinToString(", ") { it.second }
    }

    /** The red thresholds a listening passed, each as the value read against its threshold (resume.md's « Indices »). */
    fun depasses(b: Ecoute.Bilan): List<String> = listOfNotNull(
        b.xruns.takeIf { it > 0 }?.let { "$it décrochage(s) lu(s) contre 0 permis" },
        b.cpuWorst.takeIf { blocVrai(it) == Feu.ROUGE }?.let { "pire bloc vrai ${Ecoute.pct(it)} lu contre 150 % au plus" },
        b.takeIf { ecart(it.gapWorst, it.xruns) == Feu.ROUGE }?.let { "${it.ecartTexte()} lu contre 4 blocs au plus" },
        "valeur invalide (NaN) lue contre aucune permise".takeIf { b.nonFinite },
    )

    /** The latency's red threshold passed, null when it is not. */
    fun depasseLatence(ms: Double): String? =
        if (latence(ms) == Feu.ROUGE) "latence ${String.format(Locale.ROOT, "%.2f", ms)} ms lue contre ${LATENCE_MAX.toInt()} ms au plus" else null

    private const val LATENCE_MAX = 70.0

    fun fmt(v: Double) = String.format(Locale.ROOT, "%.1f", v)
}
