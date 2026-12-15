package com.pocketstudio.bentest

import java.util.Locale
import kotlin.math.log10

/**
 * What the robot hears of a song played live (docs/PLAN-TEST-APK.md, niveau 1): the engine read 4
 * times a second ([Lu]), folded into seconds, and the alerts of the live bench (docs/son/BANC.md,
 * « Écoute en direct ») as far as a phone's readings show them:
 * - SILENCE: two seconds in a row under −50 dBFS while the transport runs, the song's curve (the
 *   master's lane) not planning it;
 * - FONDU: the short-term level 6 dB under the best of the 10 s before while the live gain fell by
 *   more than 3 dB, the song's curve not planning it (a quieter part at a steady gain is the music);
 * - SAUT: a quarter second 12 dB over everything within a second around it, louder than −12 dBFS
 *   (the bench's click reads the samples; a phone only has each quarter second's peak: an isolated
 *   pop, not a small click inside the music).
 */
object Ecoute {
    /** One reading. [lufs]: short-term (3 s) loudness; [drive]: the live loudness gain (dB); [lane]: the master's song curve (0..1), null without one. */
    data class Lu(
        val ms: Long,
        val xruns: Int,
        val cpu: Float,
        val peak: Float,
        val nonFinite: Boolean = false,
        val playing: Boolean = true,
        val lufs: Float = Float.NaN,
        val drive: Float = Float.NaN,
        val lane: Float? = null,
        val cpuWorst: Float = 0f,
        val gapWorst: Float = 0f,
        /** One block's duration (ms) and the output buffer (in blocks) as the stream has them; 0: unknown. */
        val blocMs: Float = 0f,
        val tamponBlocs: Float = 0f,
    )

    /** One second: its peak (dBFS), its last short-term level and live gain, its curve (the lowest), whether it all played. */
    data class Seconde(val peakDb: Float, val lufs: Float, val drive: Float, val lane: Float?, val playing: Boolean)

    data class Alerte(val kind: String, val second: Int, val detail: String) {
        fun text() = "$kind à ${second} s ($detail)"
    }

    data class Bilan(
        val reads: Int,
        val playing: Int,
        val xruns: Int,
        val cpuMean: Float,
        val cpuMax: Float,
        val peakMax: Float,
        /** The true worst block (over 1: a callback alone missed its turn) and the longest gap between two callbacks (in callbacks); 0: unknown. */
        val cpuWorst: Float = 0f,
        val gapWorst: Float = 0f,
        val nonFinite: Boolean,
        /** The stream's block (ms) and buffer (blocks) while listening; 0: unknown. */
        val blocMs: Float = 0f,
        val tamponBlocs: Float = 0f,
        val secondes: List<Seconde>,
        val alertes: List<Alerte>,
        /** Lot sondes (S1 to S6): the engine's probes over this listen; null when the robot read none. */
        val sondes: Sondes? = null,
    ) {
        /** The loudest short-term level heard (LUFS), null when the engine gave none. */
        fun lufsMax(): Float? = secondes.map { it.lufs }.filter { it.isFinite() }.maxOrNull()

        /** « pire bloc vrai 80 %, plus long écart 1,2 blocs »: empty when the engine does not say. */
        fun blocs(): String = if (cpuWorst <= 0f && gapWorst <= 0f) "" else
            "pire bloc vrai ${pct(cpuWorst)}, ${ecartTexte()}"

        /**
         * Tour 9, C3: « plus long écart 4,3 blocs (≈ 22,9 ms ; tampon 2 blocs de 5,3 ms) », the gap read in ms beside the
         * output buffer when the stream says its block; « plus long écart 4,3 blocs » otherwise.
         */
        fun ecartTexte(): String {
            val head = "plus long écart ${un(gapWorst)} blocs"
            if (blocMs <= 0f) return head
            val buffer = if (tamponBlocs > 0f) " ; tampon ${String.format(Locale.ROOT, "%.0f", tamponBlocs)} blocs de ${un(blocMs)} ms" else ""
            return "$head (≈ ${un(gapWorst * blocMs)} ms$buffer)"
        }

        fun text() = "${reads / READS_PER_SECOND} s (en lecture ${playing / READS_PER_SECOND} s), $xruns décrochage(s), charge moyenne ${pct(cpuMean)} (lissée, pour info ; pire ${pct(cpuMax)}), " +
            (blocs().takeIf { it.isNotEmpty() }?.let { "$it, " } ?: "") +
            (lufsMax()?.let { "niveau ${String.format(Locale.ROOT, "%.1f", it)} LUFS, " } ?: "") +
            "alertes : ${if (alertes.isEmpty()) "aucune" else alertes.joinToString(" ; ") { it.text() }}"

        /** The level of each second (dBFS, one decimal), for the report's numbers. */
        fun niveaux(): String = secondes.joinToString(",") { String.format(Locale.ROOT, "%.1f", it.peakDb) }
    }

    const val READS_PER_SECOND = 4
    const val SILENCE_DB = -50f
    const val FONDU_DB = 6f
    const val FONDU_GAIN_DB = 3f
    const val FONDU_WINDOW_S = 10
    const val SAUT_DB = 12f
    const val SAUT_MIN = 0.25f
    /** A curve under this (−20 dB) plans a quiet second. */
    const val LANE_QUIET = 0.1f

    fun db(v: Float): Float = if (v <= 1e-6f) -120f else 20f * log10(v)

    fun secondes(reads: List<Lu>): List<Seconde> = reads.chunked(READS_PER_SECOND).filter { it.size == READS_PER_SECOND }.map { sec ->
        Seconde(
            peakDb = db(sec.maxOf { if (it.peak.isFinite()) it.peak else 0f }),
            lufs = sec.last().lufs,
            drive = sec.last().drive,
            lane = sec.mapNotNull { it.lane }.minOrNull(),
            playing = sec.all { it.playing },
        )
    }

    fun alertes(reads: List<Lu>): List<Alerte> {
        val out = ArrayList<Alerte>()
        val s = secondes(reads)
        fun planned(sec: Seconde) = sec.lane != null && sec.lane < LANE_QUIET
        // SILENCE: two seconds in a row, once per hole.
        var hole = false
        for (i in 1 until s.size) {
            val quiet = { k: Int -> s[k].playing && s[k].peakDb < SILENCE_DB && !planned(s[k]) }
            if (quiet(i) && quiet(i - 1)) {
                if (!hole) out += Alerte("SILENCE", i - 1, "${String.format(Locale.ROOT, "%.0f", s[i].peakDb)} dBFS")
                hole = true
            } else if (!quiet(i)) {
                hole = false
            }
        }
        // FONDU: the short-term level 6 dB under the best of the 10 s before, the live gain 3 dB lower, the curve steady.
        var fading = false
        for (i in 1 until s.size) {
            val now = s[i]
            val before = s.subList(maxOf(0, i - FONDU_WINDOW_S), i)
            val best = before.map { it.lufs }.filter { it.isFinite() }.maxOrNull()
            val bestDrive = before.map { it.drive }.filter { it.isFinite() }.maxOrNull()
            val laneBefore = before.mapNotNull { it.lane }.maxOrNull()
            val low = now.playing && best != null && now.lufs.isFinite() && now.lufs < best - FONDU_DB
            val gainFell = bestDrive != null && now.drive.isFinite() && now.drive < bestDrive - FONDU_GAIN_DB
            val curveSteady = now.lane == null || laneBefore == null || laneBefore <= 0f || db(now.lane / laneBefore) > -FONDU_GAIN_DB
            if (low && gainFell && curveSteady) {
                if (!fading) out += Alerte("FONDU", i, String.format(Locale.ROOT, "%.1f LUFS sous %.1f, gain %+.1f dB", now.lufs, best, now.drive - bestDrive!!))
                fading = true
            } else if (!low) {
                fading = false
            }
        }
        // SAUT: a quarter second 12 dB over everything within a second around it.
        for (k in reads.indices) {
            val p = reads[k].peak
            if (!reads[k].playing || !p.isFinite() || p < SAUT_MIN) continue
            val around = (maxOf(0, k - READS_PER_SECOND)..minOf(reads.size - 1, k + READS_PER_SECOND)).filter { it != k }.map { reads[it].peak }.filter { it.isFinite() }
            if (around.size < READS_PER_SECOND) continue
            val loudest = around.max()
            if (db(p) - db(loudest) >= SAUT_DB) out += Alerte("SAUT", k / READS_PER_SECOND, String.format(Locale.ROOT, "%.1f dBFS, %.0f dB au-dessus", db(p), db(p) - db(loudest)))
        }
        return out.sortedBy { it.second }
    }

    /** [xrunsBefore]: the engine's count when the song started (the dropouts are the ones heard since). */
    fun bilan(reads: List<Lu>, xrunsBefore: Int): Bilan = Bilan(
        reads = reads.size,
        playing = reads.count { it.playing },
        xruns = ((reads.lastOrNull()?.xruns ?: xrunsBefore) - xrunsBefore).coerceAtLeast(0),
        cpuMean = if (reads.isEmpty()) 0f else reads.map { it.cpu }.average().toFloat(),
        cpuMax = reads.maxOfOrNull { it.cpu } ?: 0f,
        peakMax = reads.maxOfOrNull { if (it.peak.isFinite()) it.peak else 0f } ?: 0f,
        cpuWorst = reads.maxOfOrNull { it.cpuWorst } ?: 0f,
        gapWorst = reads.maxOfOrNull { it.gapWorst } ?: 0f,
        nonFinite = reads.any { it.nonFinite },
        blocMs = reads.lastOrNull { it.blocMs > 0f }?.blocMs ?: 0f,
        tamponBlocs = reads.lastOrNull { it.tamponBlocs > 0f }?.tamponBlocs ?: 0f,
        secondes = secondes(reads),
        alertes = alertes(reads),
        sondes = sondes(reads),
    )

    /** Lot sondes, S6: the probes' lines are only indicative (contract v27); they never turn a light red. */
    const val INDICATIF_V27 = "indicatif (sondes)"
    private const val LOURD_MAX = 0.01f

    /** S4: the output stream as the robot read it. */
    data class Flux(
        val exclusif: Boolean,
        val mmap: Boolean,
        val bloc: Int,
        val tampon: Int,
        val tamponDepart: Int,
        val tamponMax: Int,
        val frequence: Int,
        val sortie: String,
        val reouvertures: Int,
        val xruns: Int,
    ) {
        fun text() = listOf(
            if (exclusif) "exclusif" else "partagé",
            if (mmap) "MMAP" else "sans MMAP",
            "bloc $bloc",
            "tampon $tampon (départ $tamponDepart, plus grand lu $tamponMax)",
            "$frequence Hz",
            "sortie $sortie",
            "réouvertures $reouvertures",
        ).joinToString(", ")
    }

    /** S5: the phone's state (null: unknown). */
    data class Telephone(val chaleur: Appli.Chaleur?, val batteriePct: Int?, val enCharge: Boolean?, val economie: Boolean?) {
        fun text() = listOfNotNull(
            chaleur?.text(),
            batteriePct?.let { "batterie $it %" },
            enCharge?.let { "en charge " + if (it) "oui" else "non" },
            economie?.let { "économie d'énergie " + if (it) "oui" else "non" },
        ).joinToString(", ").ifEmpty { "inconnu" }
    }

    /** One reading of the probes: the cumulated time-share bins (S1), the window's worst block and its CPU time (S2), its block sizes (S3). */
    data class Sondage(
        val ms: Long,
        val parts: List<Long>,
        val pire: Float,
        val pireCpu: Float,
        val framesMin: Int,
        val framesMax: Int,
        val flux: Flux,
        val telephone: Telephone?,
    )

    /** A listen's probes: [debut] is the reading before it, [fin] its last one. */
    data class Sondes(
        val parts: List<Long>,
        val pire: Float,
        val pireCpu: Float,
        val framesMin: Int,
        val framesMax: Int,
        val debut: Sondage,
        val fin: Sondage,
    ) {
        /** The share of blocks at 50 % of their time or more. */
        fun lourds(): Float = parts.sum().let { all -> if (all <= 0L) 0f else parts.drop(2).sum().toFloat() / all }

        fun orange(): String? = lourds().takeIf { it > LOURD_MAX }?.let {
            String.format(Locale.ROOT, "%s : %.1f %% des blocs à 50 %% de leur temps ou plus (au plus 1 %%)", INDICATIF_V27, it * 100)
        }

        /** The buffer grew while no dropout was counted: the dropout count is wrong. */
        fun compteFaux(): Boolean = fin.flux.tamponMax > debut.flux.tamponMax && fin.flux.xruns - debut.flux.xruns <= 0

        fun reouverture(): Boolean = fin.flux.reouvertures > debut.flux.reouvertures

        fun lignes(): List<String> = buildList {
            val all = parts.sum().coerceAtLeast(1L)
            add("Part de temps des blocs : " + BINS.indices.joinToString(", ") { i ->
                "${BINS[i]} ${parts.getOrElse(i) { 0L }} (${pct(parts.getOrElse(i) { 0L }.toFloat() / all)})"
            })
            add("Pire bloc ${pct(pire)}" + (if (pireCpu >= 0f) ", temps processeur ${pct(pireCpu)}" else "") + ", blocs de $framesMin à $framesMax trames")
            orange()?.let { add(it) }
            add("Flux au début : ${debut.flux.text()}")
            add("Flux à la fin : ${fin.flux.text()}")
            add("Téléphone au début : ${debut.telephone?.text() ?: "inconnu"}")
            add("Téléphone à la fin : ${fin.telephone?.text() ?: "inconnu"}")
            if (compteFaux()) add("Compte faux : le tampon a grandi pendant l'écoute (${debut.flux.tamponMax} → ${fin.flux.tamponMax}) sans coupure comptée")
            if (reouverture()) add("Flux rouvert pendant l'écoute : coupures non jugées")
        }

        /** The logbook's line (one per listen), its text without « ; ». */
        fun ligne(): String = String.format(Locale.ROOT, "%s;lourds=%.4f;compteFaux=%d;reouverture=%d;texte=", SONDES, lourds(), if (compteFaux()) 1 else 0, if (reouverture()) 1 else 0) +
            lignes().joinToString(" | ").replace(';', ',')
    }

    const val SONDES = "sondes"
    val BINS = listOf("< 25 %", "< 50 %", "< 70 %", "< 100 %", "< 150 %", "≥ 150 %")

    /**
     * The robot's probe readings (at most 4 a second), kept for the listens' bilans; [publier] writes each listen's line
     * in the logbook (set by the real app, null in tests).
     */
    object Registre {
        private const val MAX = 4 * 60 * 30
        private val notes = ArrayList<Sondage>()

        @Volatile
        var publier: ((Sondes) -> Unit)? = null

        /** The clock the listens stamp their reads with; the robot's readings must use the same one. */
        fun maintenant(): Long = System.currentTimeMillis()

        fun noter(s: Sondage) = synchronized(notes) {
            notes += s
            if (notes.size > MAX) notes.subList(0, notes.size - MAX).clear()
        }

        fun oublier() = synchronized(notes) { notes.clear() }

        /** Whether to read the probes now: never more than 4 times a second. */
        fun aLire(now: Long, last: Long): Boolean = last <= 0L || now - last >= 250L

        fun prises(): List<Sondage> = synchronized(notes) { notes.toList() }
    }

    /** The listen's probes: from the last reading before its first read to its last read's. */
    private fun sondes(reads: List<Lu>): Sondes? {
        if (reads.isEmpty()) return null
        val all = Registre.prises()
        val debut = all.lastOrNull { it.ms < reads.first().ms - 100 } ?: return null
        val fin = all.lastOrNull { it.ms <= reads.last().ms && it.ms > debut.ms } ?: return null
        val window = all.filter { it.ms > debut.ms && it.ms <= fin.ms }
        val worst = window.maxByOrNull { it.pire } ?: fin
        val s = Sondes(
            parts = fin.parts.indices.map { (fin.parts[it] - debut.parts.getOrElse(it) { 0L }).coerceAtLeast(0L) },
            pire = worst.pire,
            pireCpu = worst.pireCpu,
            framesMin = window.filter { it.framesMin > 0 }.minOfOrNull { it.framesMin } ?: 0,
            framesMax = window.maxOfOrNull { it.framesMax } ?: 0,
            debut = debut,
            fin = fin,
        )
        Registre.publier?.let { p -> runCatching { p(s) } }
        return s
    }

    fun fmt(v: Float) = String.format(Locale.ROOT, "%.2f", v)
    /** One decimal, French comma. */
    fun un(v: Float) = String.format(Locale.ROOT, "%.1f", v).replace('.', ',')
    fun pct(v: Float) = String.format(Locale.ROOT, "%.0f %%", v * 100)
}
