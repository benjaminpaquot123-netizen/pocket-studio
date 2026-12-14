package com.pocketstudio.bentest

import android.content.Context
import com.pocketstudio.app.report.Journal
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.engine.NativeSample
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.InputStreamReader
import java.text.SimpleDateFormat
import java.util.Base64
import java.util.Date
import java.util.Locale
import java.util.zip.GZIPInputStream
import kotlin.math.log10

/**
 * « Moteur seul » (docs/audits/ultra PLAN.md, step 3): three fixed songs ([MoteurSeulMorceaux], the same
 * .pslive files `scripts/bench/moteur-seul.sh` plays on Linux through ps_live) sent straight to the engine,
 * [SECONDES] each, no screen of the app opened. Each song: dropouts, worst block, mean load, peak, a non-finite
 * value, the round-trip latency (measured only) and the gaps the microphone heard; one report line per song.
 */
object MoteurSeul {
    const val SECONDES = 40
    const val LECTURE_MS = 250L
    const val RAPPORT = "moteur-seul/rapport.tsv"

    /** One line of a .pslive file (ps_live.cpp's format). */
    sealed class Ligne {
        /**
         * MS29-01: sound [id], one of the app's own: [genre] « flac » (a default sound, [cle] its sha256's first 16 hex
         * digits) or « kit » (built-in kit voice [cle]), cut or padded to [images] frames.
         */
        data class Son(val id: Int, val canaux: Int, val rate: Int, val genre: String, val cle: String, val images: Int) : Ligne() {
            /** Its name in the .pslive file and reference.tsv. */
            val fichier get() = "${genre}_${cle}_$images"
        }
        /** PAD, AUDIOCLIP or TRACKSAMPLE [index] gets sound [id] (0: none). */
        data class Pose(val genre: String, val index: Int, val id: Int) : Ligne()
        data class Instrument(val a: Int) : Ligne()
        object Stems : Ligne()
        data class Cmd(val type: Int, val value: Float, val a: Int, val b: Int) : Ligne()
        data class AttendreMs(val ms: Long) : Ligne()
        data class AttendreSwaps(val n: Int) : Ligne()
    }

    private val SAMPLE = Regex("""^SAMPLE (\d+) (\d+) (\d+) samples/(flac|kit)_([0-9a-f]{16}|\d+)_(\d+)\.f32$""")
    private val IGNOREES = setOf("PSCMD", "RATE", "META", "SONG", "SECTION")

    fun lire(texte: String): List<Ligne> = texte.lineSequence().mapNotNull { brut ->
        val l = brut.trim()
        if (l.isEmpty() || l.startsWith("#")) return@mapNotNull null
        val p = l.split(Regex("\\s+"))
        when (p[0]) {
            "SAMPLE" -> SAMPLE.matchEntire(l)?.groupValues?.let { g -> Ligne.Son(g[1].toInt(), g[2].toInt(), g[3].toInt(), g[4], g[5], g[6].toInt()) }
                ?: error("bad SAMPLE line: $l")
            "PAD", "AUDIOCLIP", "TRACKSAMPLE" -> Ligne.Pose(p[0], p[1].toInt(), p[2].toInt())
            "INSTRUMENT" -> Ligne.Instrument(p[1].toInt())
            "STEMS" -> Ligne.Stems
            "C" -> Ligne.Cmd(p[1].toInt(), p[2].toFloat(), p[3].toInt(), p[4].toInt())
            "WAIT" -> if (p[1] == "swaps") Ligne.AttendreSwaps(p[2].toInt()) else Ligne.AttendreMs(p[2].toLong())
            else -> if (p[0] in IGNOREES) null else error("unknown line: $l")
        }
    }.toList()

    /** The commands ps_live counts (everything but the waits): reference.tsv's « commands ». */
    fun commandes(lignes: List<Ligne>): Int = lignes.count { it !is Ligne.AttendreMs && it !is Ligne.AttendreSwaps }

    /** Song [nom]'s lines, from the embedded copy. */
    fun morceau(nom: String): List<Ligne> =
        InputStreamReader(GZIPInputStream(Base64.getDecoder().decode(MoteurSeulMorceaux.gz64(nom)).inputStream()), Charsets.UTF_8).use { lire(it.readText()) }

    /** What the songs need from the engine (the real one: [MoteurNatif]; tests: a fake). */
    interface Moteur {
        fun disponible(): Boolean
        fun demarrer(): Boolean
        /** MS29-01: sound [son]'s samples, interleaved, [Ligne.Son.images] frames (tests: silence). */
        suspend fun charger(son: Ligne.Son): FloatArray = FloatArray(son.images * son.canaux)
        /** Sound [id] made from [data] (kept until [liberer]). */
        fun son(id: Int, data: FloatArray, canaux: Int, rate: Int)
        fun poser(genre: String, index: Int, id: Int)
        fun instrument(a: Int)
        fun stems()
        /** False: the queue is full, send again a little later. */
        fun envoyer(type: Int, value: Float, a: Int, b: Int): Boolean
        fun swaps(): Int
        fun lire(): Sonde.Lecture
        fun arreter()
        fun liberer()
        /** Round-trip latency (ms), null when not measured. */
        fun latence(): Double?
        /** The engine's six cumulative callback time-share bins ([Ecoute.BINS]), null when it cannot say. */
        fun parts(): LongArray? = null
        /** The audio mode obtained ([modeDe]), null when the engine cannot say. */
        fun modeAudio(): String? = null
        /**
         * AUDIO-FULL: what the app asked of the output and what the phone gave, one `key=value` per line
         * ([sortieAudio] reads it). Slow (it tries other settings): never on the main thread. Null when unknown.
         */
        fun diagnosticAudio(): String? = null
        /**
         * MS28-05: the kick meter (lane 0 alone, over its hits): its linear peak since the last call (then zeroed), the
         * cumulative sum of squares and frame count. Null when the engine cannot say.
         */
        fun kick(): DoubleArray? = null
    }

    /** The audio mode in words: « AAudio exclusif, MMAP oui ». */
    fun modeDe(aaudio: Boolean, exclusif: Boolean, mmap: Boolean): String =
        (if (aaudio) "AAudio" else "OpenSL ES") + " " + (if (exclusif) "exclusif" else "partagé") + ", MMAP " + (if (mmap) "oui" else "non")

    /** MS28-03: a song plays to its end, at least [SECONDES] s, but never more than [PLAFOND] times that (a stuck swap). */
    const val PLAFOND = 3

    /** MS28-07: what each [Ecoute.BINS] band of the 99th percentile means, in words. */
    private val BANDES = listOf("sous 25 %", "entre 25 et 50 %", "entre 50 et 70 %", "entre 70 et 100 %", "entre 100 et 150 %", "de 150 % ou plus")


    /** One song's numbers; [trous] null: the microphone did not listen. */
    data class Resultat(
        val morceau: String, val commandes: Int, val xruns: Int, val pireBloc: Float, val charge: Float,
        val crete: Float, val nonFini: Boolean, val latenceMs: Double?, val trous: Int?, val secondes: Double,
        /** Callback load median and 99th percentile as [Ecoute.BINS] indexes, null when not measured. */
        val mediane: Int? = null, val p99: Int? = null,
        /** The stream's buffer (frames) at the song's start and end, 0 when not measured. */
        val tamponDepart: Int = 0, val tamponFin: Int = 0,
        /** MS28-05: the kick's level alone (peak and RMS over its hits, dB); -Infinity: no hit; null: the engine cannot say. */
        val kickCrete: Float? = null, val kickRms: Float? = null,
        val long: Boolean = false,
        /** The commands of the whole song (its reference), 0 when not known. */
        val total: Int = 0,
        /** The audio mode obtained, null: unknown. */
        val mode: String? = null,
    ) {
        val feuCoupures get() = Feux.decrochages(xruns)
        val feuPireBloc get() = Feux.blocVrai(pireBloc)
        val feuCharge get() = Feux.blocVrai(charge)
        val feuCrete get() = if (crete <= 1f) Feu.VERT else if (crete <= 1.122f) Feu.ORANGE else Feu.ROUGE
        val feuNonFini get() = if (nonFini) Feu.ROUGE else Feu.VERT
        val feuLatence get() = latenceMs?.let { Feux.latence(it) } ?: Feu.GRIS
        val feuTrous get() = trous?.let { Feux.decrochages(it) } ?: Feu.GRIS
        /** The song's light: the latency is measured only, it never makes the light. */
        val feu get() = Feu.pire(listOf(feuCoupures, feuPireBloc, feuCharge, feuCrete, feuNonFini, feuTrous))

        fun ligne(date: String, version: String): String = listOf(
            date, version, morceau, commandes, xruns, Feux.fmt(pireBloc * 100.0), Feux.fmt(charge * 100.0), Feux.fmt(Ecoute.db(crete).toDouble()),
            if (nonFini) 1 else 0, latenceMs?.let { Feux.fmt(it) } ?: "-", trous?.toString() ?: "-", Feux.fmt(secondes),
            mediane ?: "-", p99 ?: "-", tamponDepart, tamponFin, kickCrete?.let { Feux.fmt(it.toDouble()) } ?: "-",
            kickRms?.let { Feux.fmt(it.toDouble()) } ?: "-", if (long) "long" else "court", total, mode ?: "-",
        ).joinToString("\t")

        /** « OK » with no dropout, a 99th percentile of at most 50 % and the same buffer at the end; else « À REVOIR » and why. */
        fun verdict(): String {
            val pourquoi = buildList {
                // MS28-03: a song cut before its end is said first, with how far it went.
                if (total > 0 && commandes < total) add("morceau coupé à ${Math.round(commandes * 100.0 / total)} %")
                if (xruns > 0) add("$xruns coupure" + if (xruns > 1) "s" else "")
                when {
                    p99 == null -> add("charge non mesurée")
                    p99 > 1 -> add("charge 99 % ${BANDES[p99]}, il faut ≤ 50 %")
                }
                when {
                    tamponDepart <= 0 || tamponFin <= 0 -> add("tampon non mesuré")
                    tamponFin != tamponDepart -> add("tampon $tamponDepart → $tamponFin")
                }
            }
            return if (pourquoi.isEmpty()) "OK" else "À REVOIR (" + pourquoi.joinToString(", ") + ")"
        }

        companion object {
            const val ENTETE = "# date\tversion\tsong\tcommands\txruns\tworst_block_pct\tmean_load_pct\tpeak_db\tnon_finite\tlatency_ms\tmic_gaps\tseconds" +
                "\tload_median_bin\tload_p99_bin\tbuffer_start\tbuffer_end\tkick_peak_db\tkick_rms_db\tlength\ttotal_commands\taudio_mode"

            fun de(ligne: String): Pair<String, Resultat>? = runCatching {
                val c = ligne.split("\t")
                c[1] to Resultat(
                    c[2], c[3].toInt(), c[4].toInt(), c[5].toFloat() / 100f, c[6].toFloat() / 100f,
                    Math.pow(10.0, c[7].toDouble() / 20.0).toFloat(), c[8] == "1", c[9].toDoubleOrNull(), c[10].toIntOrNull(), c[11].toDouble(),
                    // Lines of the versions before stop at column 11: their new numbers read as not measured.
                    mediane = c.getOrNull(12)?.toIntOrNull()?.takeIf { it in Ecoute.BINS.indices }, p99 = c.getOrNull(13)?.toIntOrNull()?.takeIf { it in Ecoute.BINS.indices },
                    tamponDepart = c.getOrNull(14)?.toIntOrNull() ?: 0, tamponFin = c.getOrNull(15)?.toIntOrNull() ?: 0,
                    kickCrete = c.getOrNull(16)?.toFloatOrNull(), kickRms = c.getOrNull(17)?.toFloatOrNull(), long = c.getOrNull(18) == "long",
                    total = c.getOrNull(19)?.toIntOrNull() ?: 0, mode = c.getOrNull(20)?.takeIf { it.isNotBlank() && it != "-" },
                )
            }.getOrNull()
        }
    }

    /** The screen's state: [visible] while the run plays or its result shows. */
    data class Etat(
        val visible: Boolean = false, val enCours: Boolean = false, val morceau: String? = null, val numero: Int = 0, val total: Int = 0,
        val resultats: List<Resultat> = emptyList(), val avant: Map<String, Resultat> = emptyMap(),
        val versionAvant: String? = null, val version: String = "", val erreur: String? = null, val long: Boolean = false,
    )

    private val _etat = MutableStateFlow(Etat())
    val etat: StateFlow<Etat> = _etat.asStateFlow()
    private var job: Job? = null

    /** MS28-06: the long pass, started again from the « Moteur seul » screen with what [lancer] was last given. */
    private var relance: (() -> Unit)? = null

    fun relancerLong() { relance?.invoke() }

    /** « Moteur seul long » (DECISIONS 2026-12-09, the sound stop criterion): the three songs looped, 12 × 40 s each, 24 min. */
    val NOMS_LONG: List<String> = List(12) { MoteurSeulMorceaux.NOMS }.flatten()

    /** The button: the three songs ([long]: looped for 24 min), then the screen of lights. Main thread. */
    /** MS29-04: the report's version is the app's own versionName (and its short commit), never a number typed by hand. */
    fun version(versionName: String?, commit: String): String =
        listOf(versionName?.takeIf { it.isNotBlank() } ?: "?", commit.take(7)).filter { it.isNotBlank() }.joinToString(" ")

    /** MS29-06: the report starts with today's header; one started by an older version gets it in place of its own. */
    internal fun entete(rapport: File) {
        if (!rapport.exists()) { rapport.writeText(Resultat.ENTETE + "\n"); return }
        val lignes = rapport.readLines()
        if (lignes.firstOrNull() == Resultat.ENTETE) return
        val donnees = lignes.filter { it.isNotBlank() && !it.startsWith("#") }
        rapport.writeText((listOf(Resultat.ENTETE) + donnees).joinToString("\n", postfix = "\n"))
    }

    fun lancer(context: Context, scope: CoroutineScope, version: String, long: Boolean = false) {
        if (job?.isActive == true) return
        val app = context.applicationContext
        MoteurNatif.contexte = app
        relance = { lancer(app, scope, version, long = true) }
        val micro = MicroReel(app).takeIf { it.autorise() }
        job = scope.launch {
            passage(
                MoteurNatif, micro, File(app.filesDir, RAPPORT), File(app.cacheDir, "moteur-seul"), version,
                maintenant = { System.nanoTime() / 1_000_000 }, attendre = { delay(it) }, io = Dispatchers.IO,
                noms = if (long) NOMS_LONG else MoteurSeulMorceaux.NOMS,
            )
        }
    }

    fun fermer() {
        if (job?.isActive == true) return
        _etat.value = Etat()
    }

    /** The whole run (tests call it with a fake engine and clock). */
    suspend fun passage(
        moteur: Moteur, micro: Micro?, rapport: File, cache: File, version: String,
        maintenant: () -> Long, attendre: suspend (Long) -> Unit, io: CoroutineDispatcher,
        noms: List<String> = MoteurSeulMorceaux.NOMS, secondes: Int = SECONDES,
    ) {
        val (versionAvant, avant) = precedents(rapport, version)
        val long = noms.size > MoteurSeulMorceaux.NOMS.size
        _etat.value = Etat(visible = true, enCours = true, total = noms.size, version = version, versionAvant = versionAvant, avant = avant, long = long)
        Journal.action("Moteur seul : début (${noms.size} morceaux, version $version)")
        // AUDIO-FULL: a pass that stops early must not leave the diagnostic of an older pass.
        runCatching { audioDe(rapport).delete() }
        if (!moteur.disponible() || !moteur.demarrer()) {
            Journal.action("Moteur seul : fin, le moteur n'a pas démarré")
            _etat.value = _etat.value.copy(enCours = false, erreur = "Le moteur n'a pas démarré : rien n'a été joué.")
            return
        }
        val date = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.ROOT).format(Date())
        val faits = mutableListOf<Resultat>()
        try {
            noms.forEachIndexed { i, nom ->
                _etat.value = _etat.value.copy(morceau = nom, numero = i + 1)
                val r = jouer(nom, morceau(nom), moteur, micro, cache, maintenant, attendre, io, secondes).copy(long = long)
                faits += r
                runCatching {
                    rapport.parentFile?.mkdirs()
                    entete(rapport)
                    rapport.appendText(r.ligne(date, version) + "\n")
                }
                _etat.value = _etat.value.copy(resultats = faits.toList())
            }
            // AUDIO-FULL: after the songs (their measures are done), the stream still running: why MMAP or not.
            val audio = try {
                withContext(io) { moteur.diagnosticAudio() }
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                null
            }
            runCatching {
                val f = audioDe(rapport)
                if (audio.isNullOrBlank()) f.delete() else { f.parentFile?.mkdirs(); f.writeText(audio) }
            }
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            _etat.value = _etat.value.copy(erreur = "Le passage s'est arrêté : ${e.javaClass.simpleName}.")
        } finally {
            runCatching { moteur.arreter() }
            runCatching { moteur.liberer() }
            runCatching { Journal.action("Moteur seul : fin (${faits.size}/${noms.size} morceaux" + (_etat.value.erreur?.let { ", $it" } ?: "") + ")") }
            _etat.value = _etat.value.copy(enCours = false, morceau = null)
        }
    }

    /** The version before this one in [rapport] (else this version's run before) and its last line per song. */
    fun precedents(rapport: File, version: String): Pair<String?, Map<String, Resultat>> {
        val lignes = runCatching { rapport.readLines() }.getOrDefault(emptyList()).filterNot { it.startsWith("#") }.mapNotNull { Resultat.de(it) }
        if (lignes.isEmpty()) return null to emptyMap()
        val autre = lignes.lastOrNull { it.first != version }?.first
        val choisie = autre ?: version
        return choisie to lignes.filter { it.first == choisie }.associate { it.second.morceau to it.second }
    }

    /** One song: its lines sent as ps_live sends them, [secondes] in all, the engine read every [LECTURE_MS]. */
    suspend fun jouer(
        nom: String, lignes: List<Ligne>, moteur: Moteur, micro: Micro?, cache: File,
        maintenant: () -> Long, attendre: suspend (Long) -> Unit, io: CoroutineDispatcher, secondes: Int = SECONDES,
    ): Resultat = coroutineScopeOf { scope ->
        // The sounds are read before the clock starts: decoding them never eats into the song's time.
        val charges = lignes.filterIsInstance<Ligne.Son>().associate { it.id to moteur.charger(it) }
        val depart = maintenant()
        val fin = depart + secondes * 1000L
        // MS28-03: the song goes to its last command (as its reference counts them); only a stuck swap stops it here.
        val limite = depart + secondes * 1000L * PLAFOND
        val guet = micro?.let { cache.mkdirs(); Guet(it.rate, cache, nom, maxExtraits = 0) }
        val ecoute = if (micro != null && guet != null) scope.async(io) { runCatching { micro.ecouter(secondes * 1000L) { x, n -> guet.ajouter(x, n) } } } else null
        val lus = mutableListOf<Sonde.Lecture>()
        val parts0 = runCatching { moteur.parts() }.getOrNull()
        // Taking the meter now zeroes its peak: what it gives at the end is this song's alone.
        val kick0 = runCatching { moteur.kick() }.getOrNull()
        val debut = moteur.lire()
        val avant = debut.xruns
        // The engine's non-finite flag sticks for the whole process: only a flag that turns on during this
        // song counts. Already on at its start (an earlier song or screen), nothing can be said: it stays on.
        val nonFiniAvant = debut.nonFinite
        var prochaine = maintenant() + LECTURE_MS
        val swaps0 = moteur.swaps()
        var envoyees = 0

        suspend fun patienter(jusqua: Long) {
            while (true) {
                val t = maintenant()
                if (t >= prochaine) { lus += moteur.lire(); prochaine += LECTURE_MS; continue }
                if (t >= jusqua) return
                attendre(minOf(jusqua, prochaine) - t)
            }
        }

        var cible = maintenant()
        for (l in lignes) {
            if (maintenant() >= limite) break
            when (l) {
                is Ligne.Son -> moteur.son(l.id, charges.getValue(l.id), l.canaux, l.rate)
                is Ligne.Pose -> moteur.poser(l.genre, l.index, l.id)
                is Ligne.Instrument -> moteur.instrument(l.a)
                Ligne.Stems -> moteur.stems()
                is Ligne.Cmd -> {
                    var partie = moteur.envoyer(l.type, l.value, l.a, l.b)
                    while (!partie && maintenant() < limite) {
                        patienter(maintenant() + 2)
                        partie = moteur.envoyer(l.type, l.value, l.a, l.b)
                    }
                    if (!partie) break
                }
                is Ligne.AttendreMs -> { cible = maxOf(cible, maintenant()) + l.ms; patienter(minOf(cible, limite)) }
                is Ligne.AttendreSwaps -> while (moteur.swaps() - swaps0 < l.n && maintenant() < limite) patienter(maintenant() + 20)
            }
            if (l !is Ligne.AttendreMs && l !is Ligne.AttendreSwaps) envoyees++
            if (envoyees % 64 == 0 && maintenant() >= prochaine) patienter(maintenant())
        }
        patienter(fin)
        val parts1 = runCatching { moteur.parts() }.getOrNull()
        val kick1 = runCatching { moteur.kick() }.getOrNull()
        runCatching { moteur.arreter() }
        val ecouteOk = ecoute?.await()?.isSuccess == true
        guet?.finir()
        val latence = runCatching { withContext(io) { moteur.latence() } }.getOrNull()
        val jouees = lus.ifEmpty { listOf(moteur.lire()) }
        Resultat(
            morceau = nom, commandes = envoyees,
            xruns = (jouees.maxOf { it.xruns } - avant).coerceAtLeast(0),
            pireBloc = jouees.maxOf { maxOf(it.cpuWorst, it.cpu) },
            charge = jouees.map { it.cpu }.average().toFloat(),
            crete = jouees.maxOf { it.peak }, nonFini = nonFiniAvant || jouees.any { it.nonFinite },
            latenceMs = latence, trous = if (ecouteOk) guet?.anomalies?.count { it.kind == "trou" } else null,
            secondes = lus.size * LECTURE_MS / 1000.0,
            mediane = centile(parts0, parts1, 0.5), p99 = centile(parts0, parts1, 0.99),
            tamponDepart = debut.buffer, tamponFin = jouees.last().buffer,
            total = commandes(lignes), mode = runCatching { moteur.modeAudio() }.getOrNull(),
        ).let { r -> niveauKick(kick0, kick1)?.let { (c, rms) -> r.copy(kickCrete = c, kickRms = rms) } ?: r }
    }

    /** MS28-05: the kick's peak and RMS (dB) between two meter reads; -Infinity both when it never hit; null when unknown. */
    fun niveauKick(avant: DoubleArray?, apres: DoubleArray?): Pair<Float, Float>? {
        if (avant == null || apres == null || avant.size < 3 || apres.size < 3) return null
        val images = apres[2] - avant[2]
        val somme = apres[1] - avant[1]
        if (images <= 0.0 || somme <= 0.0 || apres[0] <= 0.0) return Float.NEGATIVE_INFINITY to Float.NEGATIVE_INFINITY
        return (20 * log10(apres[0])).toFloat() to (10 * log10(somme / images)).toFloat()
    }

    /** The [Ecoute.BINS] index holding the [q] quantile of the callbacks counted between [avant] and [apres]; null when none. */
    fun centile(avant: LongArray?, apres: LongArray?, q: Double): Int? {
        if (avant == null || apres == null || apres.size < Ecoute.BINS.size || avant.size < Ecoute.BINS.size) return null
        val d = Ecoute.BINS.indices.map { (apres[it] - avant[it]).coerceAtLeast(0) }
        val total = d.sum()
        if (total <= 0) return null
        var cumul = 0L
        d.forEachIndexed { i, n -> cumul += n; if (cumul >= q * total) return i }
        return d.lastIndex
    }

    private val AUDIO = Regex("audio|oboe|mmap", RegexOption.IGNORE_CASE)

    /** v32: the audio lines of the app's own log, the last [max] of them. */
    fun journalAudio(lignes: Sequence<String>, max: Int = 200): List<String> =
        lignes.map { it.trim() }.filter { it.isNotEmpty() && AUDIO.containsMatchIn(it) }.toList().takeLast(max)

    /** v32: the log lines as diagnostic `key=value` lines ([sortieAudio] reads them back). */
    fun lignesJournal(journal: List<String>): List<String> =
        listOf("log.count=${journal.size}") + journal.mapIndexed { i, l -> "log.${i + 1}=$l" }

    /** AUDIO-FULL: where a pass leaves the engine's audio diagnostic, next to its lines. */
    fun audioDe(rapport: File) = File(rapport.parentFile, "audio.txt")

    /** AUDIO-FULL: the « Sortie audio » section of the report, from the engine's `key=value` diagnostic. */
    fun sortieAudio(diagnostic: String): String? {
        val brut = diagnostic.lines().map { it.trim() }.filter { it.isNotEmpty() && it.contains('=') }
        if (brut.isEmpty()) return null
        val v = brut.associate { it.substringBefore('=') to it.substringAfter('=') }
        fun oui(cle: String) = v[cle] == "1"
        fun partage(x: String?) = when (x) { "exclusive" -> "exclusif"; "shared" -> "partagé"; else -> "inconnu" }
        fun reglage(p: String) = listOfNotNull(
            when (v["$p.api"]) { "opensles" -> "OpenSL ES"; else -> "AAudio" } + " " + partage(v["$p.sharing"]),
            if (v["$p.perf"] == "lowlatency") "basse latence" else "sans basse latence",
            v["$p.rate"]?.let { "$it Hz" }, v["$p.format"], v["$p.channels"]?.let { "$it canaux" },
        ).joinToString(", ")
        val sorties = mapOf(
            "2" to "haut-parleur", "3" to "casque filaire", "4" to "casque filaire", "8" to "Bluetooth", "11" to "USB",
            "22" to "USB", "26" to "Bluetooth",
        )
        val type = v["device.type"]
        val sortie = sorties[type] ?: type?.let { "type $it" } ?: "inconnue"
        val essais = brut.filter { it.startsWith("probe.") }.map { it.substringBefore('=').removePrefix("probe.") to it.substringAfter('=').split(',') }
            .filter { it.second.size >= 5 }
        val mmap = oui("got.mmap")
        val exclusif = v["got.sharing"] == "exclusive"
        val regle = type?.let { v["policy.$it"] }
        val prop = v["prop.aaudio.mmap_policy"]
        val constructeur = "C'est un réglage du constructeur : l'appli ne peut pas le forcer."
        val cause = when {
            mmap && exclusif -> null
            mmap -> "MMAP obtenu, exclusif refusé : le téléphone ne donne pas l'exclusif sur cette sortie, ou une autre appli le tient."
            regle == "1" -> "le téléphone interdit le MMAP sur cette sortie ($sortie). $constructeur"
            regle == "2" || regle == "3" -> "le téléphone autorise le MMAP sur cette sortie mais ne l'a pas donné avec nos réglages. " +
                (essais.firstOrNull { it.second[0] == "1" }?.let { "Le réglage « ${it.first} » l'obtient." } ?: "Aucun des réglages essayés ne l'obtient.")
            // A setting that obtains MMAP is a fact: it wins over what a property says.
            essais.any { it.second[0] == "1" } -> "nos réglages n'obtiennent pas le MMAP. Le réglage « ${essais.first { it.second[0] == "1" }.first} » l'obtient."
            // Before Android 16 the rule is one system property. Only an explicit 1 (never) is read as
            // forbidden: unset, the audio HAL may still supply its own rule.
            prop == "1" && v.keys.none { it.startsWith("policy.") } ->
                "le téléphone interdit le MMAP (aaudio.mmap_policy = 1). $constructeur"
            else -> "inconnue : le téléphone ne dit pas sa règle MMAP pour cette sortie ($sortie)."
        }
        // v32: a trial with 13 fields also says what it asked and the system's own result code.
        fun complet(e: List<String>) = e.size >= 13
        fun code(e: List<String>) = "${e[7]} (${e[8]})"
        fun demande(e: List<String>) = listOf(
            partage(e[9]), e[10], if (e[11] == "auto") "fréquence du téléphone" else "${e[11]} Hz",
            if (e[12] == "obligatoire") "MMAP obligatoire" else "MMAP au choix",
        ).joinToString(", ")
        val journal = brut.filter { it.startsWith("log.") && !it.startsWith("log.count=") }.map { it.substringAfter('=') }
        val autorisees = sorties.entries.filter { (t, _) -> v["policy.$t"] == "2" || v["policy.$t"] == "3" }.map { it.value }.distinct()
        fun ouiNon(b: Boolean) = if (b) "oui" else "non"
        return buildString {
            appendLine("## Sortie audio")
            appendLine()
            appendLine("Demandé : ${reglage("ask")}.")
            appendLine(
                "Obtenu : ${reglage("got")}, MMAP ${ouiNon(mmap)}" + (v["got.burst"]?.let { ", bloc $it" } ?: "") +
                    (v["got.buffer"]?.let { ", tampon $it" } ?: "") + ".",
            )
            appendLine(if (cause == null) "Rien n'est refusé : MMAP et exclusif obtenus." else "Cause : $cause")
            if (v["got.perf"] != "lowlatency") appendLine("Chemin rapide (FAST) refusé : le téléphone a donné une sortie ordinaire, plus lente.")
            if (!mmap && autorisees.isNotEmpty()) appendLine("Sorties où le téléphone autorise le MMAP : ${autorisees.joinToString(", ")}.")
            if (v.keys.any { it.startsWith("java.") }) {
                appendLine(
                    "Téléphone : fréquence native ${v["java.rate"] ?: "?"} Hz, bloc natif ${v["java.burst"] ?: "?"}, " +
                        "basse latence annoncée ${ouiNon(oui("java.low_latency"))}, audio pro annoncé ${ouiNon(oui("java.pro"))}.",
                )
            }
            if (essais.isNotEmpty()) {
                appendLine()
                appendLine("Réglages essayés (flux ouverts puis refermés, rien n'est joué) :")
                appendLine()
                val plus = essais.any { complet(it.second) }
                appendLine("| Réglage | MMAP | Mode | Basse latence | Bloc | Fréquence |" + if (plus) " Demandé | Format obtenu | Code système |" else "")
                appendLine("|---|---|---|---|---|---|" + if (plus) "---|---|---|" else "")
                for ((nom, e) in essais) {
                    val refuse = e[1] == "failed"
                    val fin = when {
                        !plus -> ""
                        !complet(e) -> " - | - | - |"
                        else -> " ${demande(e)} | ${if (refuse) "-" else "${e[5]} (matériel ${e[6]})"} | ${code(e)} |"
                    }
                    if (refuse) appendLine("| $nom | refusé | - | - | - | - |$fin")
                    else appendLine("| $nom | ${ouiNon(e[0] == "1")} | ${partage(e[1])} | ${ouiNon(e[2] == "lowlatency")} | ${e[3]} | ${e[4]} |$fin")
                }
                appendLine()
                for ((nom, e) in essais.filter { complet(it.second) && it.second[12] == "obligatoire" }) {
                    appendLine(
                        if (e[1] == "failed" && e[7] == "0") "MMAP obligatoire : l'appli ne peut pas imposer le MMAP sur ce téléphone pour « $nom » (essai non joué)."
                        else if (e[0] == "1") "MMAP obligatoire : le système accepte « $nom » (${partage(e[1])}), code ${code(e)}."
                        else "MMAP obligatoire : le système refuse « $nom », code ${code(e)}.",
                    )
                }
                val obtenus = essais.filter { it.second[0] == "1" }
                val (exclusifs, partages) = obtenus.partition { it.second[1] == "exclusive" }
                if (exclusifs.isNotEmpty()) appendLine("Essais qui obtiennent MMAP exclusif : ${exclusifs.joinToString(", ") { it.first }}.")
                if (partages.isNotEmpty()) appendLine("Essais qui obtiennent le MMAP sans l'exclusif : ${partages.joinToString(", ") { it.first }}.")
                if (obtenus.isEmpty()) appendLine("Aucun essai n'obtient le MMAP.")
            }
            if (v.containsKey("log.count")) {
                appendLine()
                if (journal.isEmpty()) appendLine("Journal audio de l'appli pendant les essais : aucune ligne.")
                else {
                    appendLine("Journal audio de l'appli pendant les essais (${journal.size} lignes) :")
                    appendLine()
                    appendLine("```")
                    journal.forEach { appendLine(it) }
                    appendLine("```")
                }
            }
            appendLine()
            appendLine("Détail brut :")
            appendLine()
            appendLine("```")
            brut.filterNot { it.startsWith("probe.") || it.startsWith("log.") }.forEach { appendLine(it) }
            appendLine("```")
        }
    }

    /**
     * MS-01: the head of the shared report (« Générer le rapport »): one verdict line per song of the last pass, then
     * its table. Null when [tsv] holds no line.
     */
    fun markdown(tsv: String, audio: String? = null): String? {
        val lignes = tsv.lines().filter { it.isNotBlank() && !it.startsWith("#") }
        val lus = lignes.mapNotNull { l -> Resultat.de(l)?.let { Triple(l.substringBefore("\t"), it.first, it.second) } }
        if (lus.isEmpty()) return null
        val (date, version, _) = lus.last()
        val dernier = lus.filter { it.first == date && it.second == version }.map { it.third }
        val parMorceau = dernier.groupBy { it.morceau }
        val non = "non mesuré"
        return buildString {
            appendLine("# Moteur seul")
            appendLine()
            appendLine("Dernier passage : $date, version $version" + (if (dernier.any { it.long }) ", long (${dernier.size} × $SECONDES s)" else "") + ".")
            appendLine()
            for ((nom, rs) in parMorceau) {
                // The long run plays each song several times: its dropouts add up, its worst 99th percentile counts,
                // its buffer goes from the first start to the last end.
                val tout = rs.first().copy(
                    xruns = rs.sumOf { it.xruns }, p99 = if (rs.any { it.p99 == null }) null else rs.maxOf { it.p99 ?: 0 },
                    tamponDepart = rs.first().tamponDepart, tamponFin = if (rs.any { it.tamponFin <= 0 }) 0 else rs.last().tamponFin,
                    // MS28-03: the shortest play of the song says how far it was cut.
                    commandes = rs.minByOrNull { if (it.total > 0) it.commandes.toDouble() / it.total else 1.0 }!!.commandes,
                    total = rs.minByOrNull { if (it.total > 0) it.commandes.toDouble() / it.total else 1.0 }!!.total,
                )
                appendLine("- $nom : ${tout.verdict()}")
            }
            appendLine()
            if (dernier.any { it.long }) appendLine("Total des coupures : ${dernier.sumOf { it.xruns }}.").also { appendLine() }
            appendLine("Kick : crête et RMS du kick seul, mesurées sur ses coups.")
            appendLine()
            appendLine("| Morceau | Coupures | Charge médiane | Charge 99 % | Pire bloc | Tampon départ → fin | Kick | Mode audio | Feu |")
            appendLine("|---|---|---|---|---|---|---|---|---|")
            for (r in dernier) {
                val tampon = if (r.tamponDepart > 0 && r.tamponFin > 0) "${r.tamponDepart} → ${r.tamponFin}" else non
                val kick = r.kickCrete?.let { c ->
                    if (c.isInfinite()) "aucun coup" else "${Feux.fmt(c.toDouble())} dB / ${r.kickRms?.takeIf { it.isFinite() }?.let { Feux.fmt(it.toDouble()) } ?: "-"} dB"
                } ?: non
                appendLine(
                    "| ${r.morceau} | ${r.xruns} | ${r.mediane?.let { Ecoute.BINS[it] } ?: non} | ${r.p99?.let { Ecoute.BINS[it] } ?: non} | " +
                        "${Ecoute.pct(r.pireBloc)} | $tampon | $kick | ${r.mode ?: "inconnu"} | ${r.verdict()} |",
                )
            }
            appendLine()
            appendLine("Toutes les lignes, toutes versions : moteur-seul.tsv.")
            audio?.let { a -> runCatching { sortieAudio(a) }.getOrNull() }?.let { appendLine(); append(it) }
        }
    }

    private suspend fun <T> coroutineScopeOf(block: suspend (CoroutineScope) -> T): T = kotlinx.coroutines.coroutineScope { block(this) }
}

/** The phone's engine: the commands straight into its queue, the sounds made here. Main thread. */
object MoteurNatif : MoteurSeul.Moteur {
    private val sons = HashMap<Int, NativeSample>()
    private val post by lazy { NativeEngine::class.java.getDeclaredMethod("nativePost", Int::class.java, Float::class.java, Int::class.java, Int::class.java).apply { isAccessible = true } }
    private val instr by lazy { NativeEngine::class.java.getDeclaredMethod("nativeSetInstrument", Long::class.java, Int::class.java).apply { isAccessible = true } }

    override fun disponible() = NativeEngine.isAvailable
    /** The two private entries found (else nothing would reach the engine) and the stream started. */
    override fun demarrer() = runCatching { post; instr; NativeEngine.setKickMeter(true); NativeEngine.start() }.getOrDefault(false)

    private val kickLu = DoubleArray(3)

    override fun kick(): DoubleArray? = runCatching {
        if (!NativeEngine.isAvailable) return null
        NativeEngine.kickMeter(kickLu)
        kickLu.copyOf()
    }.getOrNull()

    /** Set by [MoteurSeul.lancer]: where the app's sounds are read from. */
    @Volatile var contexte: Context? = null

    override suspend fun charger(son: MoteurSeul.Ligne.Son): FloatArray {
        val ctx = contexte ?: error("no context")
        val brut = when (son.genre) {
            "flac" -> withContext(Dispatchers.IO) { MoteurSeulSons.defaut(ctx, son.cle, son.canaux) }
            else -> MoteurSeulSons.kit(son.cle.toInt())
        }
        return MoteurSeulSons.ajuste(brut, son.images, son.canaux)
    }

    override fun son(id: Int, data: FloatArray, canaux: Int, rate: Int) {
        NativeSample.create(data, canaux, rate)?.let { sons.put(id, it)?.close() }
    }

    override fun poser(genre: String, index: Int, id: Int) {
        val s = sons[id]
        when (genre) {
            "PAD" -> NativeEngine.setPadSample(index, s)
            "AUDIOCLIP" -> NativeEngine.setAudioClip(index, s)
            else -> NativeEngine.setTrackSample(index, s)
        }
    }

    override fun instrument(a: Int) {
        instr.invoke(NativeEngine, 0L, a)
    }

    override fun stems() = NativeEngine.setStems(null)

    override fun envoyer(type: Int, value: Float, a: Int, b: Int): Boolean =
        post.invoke(NativeEngine, type, value, a, b) as Boolean

    override fun swaps() = NativeEngine.sceneSwaps()

    /** MS28-04: the stream as the phone opened it (read only, the engine is not touched). */
    override fun modeAudio(): String? = runCatching {
        if (!NativeEngine.isAvailable) return null
        val s = NativeEngine.streamInfo()
        MoteurSeul.modeDe(s.aaudio, s.exclusive, s.mmap)
    }.getOrNull()
    /** AUDIO-FULL: the native diagnostic (engine library, JniBridge.cpp), plus what only Java can read. */
    private external fun nativeAudioDiagnostic(probe: Boolean): String?

    /** v32: the app's own audio log lines since [debut] (an app may read its own lines, no permission). */
    private fun journalDepuis(debut: String): List<String> = runCatching {
        val p = ProcessBuilder("logcat", "-d", "-v", "threadtime", "--pid=" + android.os.Process.myPid(), "-T", debut)
            .redirectErrorStream(true).start()
        // A stalled logcat must not hold the pass: killed after 3 s, the read then ends.
        val garde = java.util.Timer(true).apply { schedule(object : java.util.TimerTask() { override fun run() { p.destroyForcibly() } }, 3000) }
        try {
            p.inputStream.bufferedReader().useLines { MoteurSeul.journalAudio(it) }
        } finally {
            garde.cancel()
            p.destroy()
        }
    }.getOrDefault(emptyList())

    override fun diagnosticAudio(): String? = runCatching {
        if (!NativeEngine.isAvailable) return null
        val debut = java.text.SimpleDateFormat("MM-dd HH:mm:ss.SSS", java.util.Locale.US).format(java.util.Date())
        val seul = nativeAudioDiagnostic(true) ?: return null
        val natif = seul.trimEnd() + "\n" + MoteurSeul.lignesJournal(journalDepuis(debut)).joinToString("\n")
        val ctx = contexte ?: return natif
        val am = ctx.getSystemService(Context.AUDIO_SERVICE) as android.media.AudioManager
        val id = natif.lineSequence().firstOrNull { it.startsWith("got.device=") }?.substringAfter('=')?.toIntOrNull()
        val sorties = runCatching { am.getDevices(android.media.AudioManager.GET_DEVICES_OUTPUTS).toList() }.getOrDefault(emptyList())
        // The stream's device when it names one; else the speaker when nothing else is plugged in.
        val type = sorties.firstOrNull { it.id == id }?.type
            ?: sorties.map { it.type }.filter { it in listOf(3, 4, 8, 11, 22, 26) }.firstOrNull()
            ?: sorties.map { it.type }.firstOrNull { it == 2 }
        buildString {
            append(natif.trimEnd())
            appendLine()
            type?.let { appendLine("device.type=$it") }
            appendLine("device.all=" + sorties.joinToString(",") { it.type.toString() })
            am.getProperty(android.media.AudioManager.PROPERTY_OUTPUT_SAMPLE_RATE)?.let { appendLine("java.rate=$it") }
            am.getProperty(android.media.AudioManager.PROPERTY_OUTPUT_FRAMES_PER_BUFFER)?.let { appendLine("java.burst=$it") }
            val pm = ctx.packageManager
            appendLine("java.low_latency=" + (if (pm.hasSystemFeature("android.hardware.audio.low_latency")) 1 else 0))
            appendLine("java.pro=" + (if (pm.hasSystemFeature("android.hardware.audio.pro")) 1 else 0))
            append("java.model=" + android.os.Build.MANUFACTURER + " " + android.os.Build.MODEL + ", Android " + android.os.Build.VERSION.RELEASE)
        }
    }.getOrNull()

    private val sante = FloatArray(NativeEngine.HEALTH)
    private var vuA = 0L

    /**
     * The engine's own meters, never NativeSonde's: no screen fills the app's health journal here, and the
     * app's Metrics peak can be stale. The peak is the stream's own (loudest since the last read). The worst
     * block and gap come from the health meters; if the app's health poll also runs, it takes part of their
     * window, so its fresh samples are folded in too (the max of both readers covers every callback).
     */
    override fun lire(): Sonde.Lecture {
        if (!NativeEngine.isAvailable) return Sonde.Lecture(0, 0f, 0f, false, false, false)
        val s = NativeEngine.streamInfo()
        val ok = runCatching { NativeEngine.healthMeters(sante) }.isSuccess
        val app = runCatching { com.pocketstudio.app.report.HealthMonitor.samples.snapshot().filter { it.atMs > vuA } }.getOrDefault(emptyList())
        app.maxOfOrNull { it.atMs }?.let { vuA = it }
        return Sonde.Lecture(
            s.xruns, NativeEngine.cpuLoadNow(), s.peak, s.nonFinite, s.running, playing = NativeEngine.currentStep() >= 0,
            cpuWorst = maxOf(if (ok) sante[4] else 0f, app.maxOfOrNull { it.cpuWorst } ?: 0f),
            gapWorst = maxOf(if (ok) sante[5] else 0f, app.maxOfOrNull { it.gapWorst } ?: 0f),
            burst = s.framesPerBurst, buffer = s.bufferSize, rate = s.sampleRate,
        )
    }

    override fun arreter() {
        NativeEngine.stopTransport()
        NativeEngine.setPlaying(false)
    }

    override fun liberer() {
        runCatching { NativeEngine.setKickMeter(false) }
        sons.values.forEach { runCatching { it.close() } }
        sons.clear()
    }

    private val probes = DoubleArray(NativeEngine.PROBES)

    /** The callback load bins only (cumulative, a read zeroes nothing); the probes' worst block is left to the robot. */
    override fun parts(): LongArray? = runCatching {
        if (!NativeEngine.isAvailable) return null
        NativeEngine.callbackProbes(probes)
        LongArray(Ecoute.BINS.size) { probes[it].toLong() }
    }.getOrNull()

    override fun latence(): Double? {
        if (NativeEngine.startLatencyTest() != com.pocketstudio.engine.LatencyStart.Ok) return null
        var attendu = 0
        while (NativeEngine.latencyState() != com.pocketstudio.engine.LatencyState.Done && attendu < 4_000) {
            Thread.sleep(50)
            attendu += 50
        }
        val r = NativeEngine.latencyResult()
        return r.latencyMs.takeIf { r.valid }
    }
}
