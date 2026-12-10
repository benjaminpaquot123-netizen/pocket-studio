package com.pocketstudio.bentest

import android.content.Context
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
        data class Son(val id: Int, val canaux: Int, val rate: Int, val images: Int, val graine: Int) : Ligne()
        /** PAD, AUDIOCLIP or TRACKSAMPLE [index] gets sound [id] (0: none). */
        data class Pose(val genre: String, val index: Int, val id: Int) : Ligne()
        data class Instrument(val a: Int) : Ligne()
        object Stems : Ligne()
        data class Cmd(val type: Int, val value: Float, val a: Int, val b: Int) : Ligne()
        data class AttendreMs(val ms: Long) : Ligne()
        data class AttendreSwaps(val n: Int) : Ligne()
    }

    private val SAMPLE = Regex("""^SAMPLE (\d+) (\d+) (\d+) samples/syn_(\d+)_(\d+)\.f32$""")
    private val IGNOREES = setOf("PSCMD", "RATE", "META", "SONG", "SECTION")

    fun lire(texte: String): List<Ligne> = texte.lineSequence().mapNotNull { brut ->
        val l = brut.trim()
        if (l.isEmpty() || l.startsWith("#")) return@mapNotNull null
        val p = l.split(Regex("\\s+"))
        when (p[0]) {
            "SAMPLE" -> SAMPLE.matchEntire(l)?.groupValues?.let { g -> Ligne.Son(g[1].toInt(), g[2].toInt(), g[3].toInt(), g[5].toInt(), g[4].toInt()) }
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
    }

    /** One song's numbers; [trous] null: the microphone did not listen. */
    data class Resultat(
        val morceau: String, val commandes: Int, val xruns: Int, val pireBloc: Float, val charge: Float,
        val crete: Float, val nonFini: Boolean, val latenceMs: Double?, val trous: Int?, val secondes: Double,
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
        ).joinToString("\t")

        companion object {
            const val ENTETE = "# date\tversion\tsong\tcommands\txruns\tworst_block_pct\tmean_load_pct\tpeak_db\tnon_finite\tlatency_ms\tmic_gaps\tseconds"

            fun de(ligne: String): Pair<String, Resultat>? = runCatching {
                val c = ligne.split("\t")
                c[1] to Resultat(
                    c[2], c[3].toInt(), c[4].toInt(), c[5].toFloat() / 100f, c[6].toFloat() / 100f,
                    Math.pow(10.0, c[7].toDouble() / 20.0).toFloat(), c[8] == "1", c[9].toDoubleOrNull(), c[10].toIntOrNull(), c[11].toDouble(),
                )
            }.getOrNull()
        }
    }

    /** The screen's state: [visible] while the run plays or its result shows. */
    data class Etat(
        val visible: Boolean = false, val enCours: Boolean = false, val morceau: String? = null, val numero: Int = 0, val total: Int = 0,
        val resultats: List<Resultat> = emptyList(), val avant: Map<String, Resultat> = emptyMap(),
        val versionAvant: String? = null, val version: String = "", val erreur: String? = null,
    )

    private val _etat = MutableStateFlow(Etat())
    val etat: StateFlow<Etat> = _etat.asStateFlow()
    private var job: Job? = null

    /** The button: the three songs, then the screen of lights. Main thread. */
    fun lancer(context: Context, scope: CoroutineScope, version: String) {
        if (job?.isActive == true) return
        val app = context.applicationContext
        val micro = MicroReel(app).takeIf { it.autorise() }
        job = scope.launch {
            passage(
                MoteurNatif, micro, File(app.filesDir, RAPPORT), File(app.cacheDir, "moteur-seul"), version,
                maintenant = { System.nanoTime() / 1_000_000 }, attendre = { delay(it) }, io = Dispatchers.IO,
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
        _etat.value = Etat(visible = true, enCours = true, total = noms.size, version = version, versionAvant = versionAvant, avant = avant)
        if (!moteur.disponible() || !moteur.demarrer()) {
            _etat.value = _etat.value.copy(enCours = false, erreur = "Le moteur n'a pas démarré : rien n'a été joué.")
            return
        }
        val date = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.ROOT).format(Date())
        val faits = mutableListOf<Resultat>()
        try {
            noms.forEachIndexed { i, nom ->
                _etat.value = _etat.value.copy(morceau = nom, numero = i + 1)
                val r = jouer(nom, morceau(nom), moteur, micro, cache, maintenant, attendre, io, secondes)
                faits += r
                runCatching {
                    rapport.parentFile?.mkdirs()
                    if (!rapport.exists()) rapport.writeText(Resultat.ENTETE + "\n")
                    rapport.appendText(r.ligne(date, version) + "\n")
                }
                _etat.value = _etat.value.copy(resultats = faits.toList())
            }
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            _etat.value = _etat.value.copy(erreur = "Le passage s'est arrêté : ${e.javaClass.simpleName}.")
        } finally {
            runCatching { moteur.arreter() }
            runCatching { moteur.liberer() }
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
        val fin = maintenant() + secondes * 1000L
        val guet = micro?.let { cache.mkdirs(); Guet(it.rate, cache, nom, maxExtraits = 0) }
        val ecoute = if (micro != null && guet != null) scope.async(io) { runCatching { micro.ecouter(secondes * 1000L) { x, n -> guet.ajouter(x, n) } } } else null
        val lus = mutableListOf<Sonde.Lecture>()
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
            if (maintenant() >= fin) break
            when (l) {
                is Ligne.Son -> moteur.son(l.id, MoteurSeulSons.synth(l.graine, l.images, l.canaux), l.canaux, l.rate)
                is Ligne.Pose -> moteur.poser(l.genre, l.index, l.id)
                is Ligne.Instrument -> moteur.instrument(l.a)
                Ligne.Stems -> moteur.stems()
                is Ligne.Cmd -> {
                    var partie = moteur.envoyer(l.type, l.value, l.a, l.b)
                    while (!partie && maintenant() < fin) {
                        patienter(maintenant() + 2)
                        partie = moteur.envoyer(l.type, l.value, l.a, l.b)
                    }
                    if (!partie) break
                }
                is Ligne.AttendreMs -> { cible = maxOf(cible, maintenant()) + l.ms; patienter(minOf(cible, fin)) }
                is Ligne.AttendreSwaps -> while (moteur.swaps() - swaps0 < l.n && maintenant() < fin) patienter(maintenant() + 20)
            }
            if (l !is Ligne.AttendreMs && l !is Ligne.AttendreSwaps) envoyees++
            if (envoyees % 64 == 0 && maintenant() >= prochaine) patienter(maintenant())
        }
        patienter(fin)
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
        )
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
    override fun demarrer() = runCatching { post; instr; NativeEngine.start() }.getOrDefault(false)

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
        sons.values.forEach { runCatching { it.close() } }
        sons.clear()
    }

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
