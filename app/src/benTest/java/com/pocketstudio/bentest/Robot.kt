package com.pocketstudio.bentest

import android.app.Activity
import android.app.Application
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.os.Build
import android.os.Bundle
import android.os.SystemClock
import android.view.KeyEvent
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.view.inspector.WindowInspector
import androidx.activity.ComponentActivity
import androidx.activity.findViewTreeOnBackPressedDispatcherOwner
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.ViewRootForTest
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getAllSemanticsNodes
import androidx.compose.ui.semantics.getOrNull
import androidx.lifecycle.ViewModelProvider
import com.pocketstudio.app.AppInfo
import com.pocketstudio.app.BuildConfig
import com.pocketstudio.app.MainActivity
import com.pocketstudio.app.export.WavExporter
import com.pocketstudio.app.journey.Journey
import com.pocketstudio.app.journey.JourneyDriver
import com.pocketstudio.app.report.CrashReporter
import com.pocketstudio.app.report.JournalJson
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.app.rhythm.ProjectOpening
import com.pocketstudio.app.settings.SettingsStore
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.EffectType
import com.pocketstudio.model.Project
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.LinkedBlockingQueue
import java.util.concurrent.TimeUnit
import kotlin.concurrent.thread

/**
 * BenStudio Test's robot in the app's process: it runs the essai éclair on a thread of its own
 * (the screens are reached through [InAppDriver]), writes everything in the logbook, and hands the
 * report to Benjamin, who sends it himself.
 */
object Robot {
    data class Etat(
        val running: Boolean = false,
        /** This run asks Benjamin timed questions: he must stay near the phone ([Paquets.Besoin.PRESENCE]). */
        val presence: Boolean = false,
        /** The step being done, as Benjamin reads it. */
        val step: String? = null,
        /** A question waiting for Benjamin's answer. */
        val question: String? = null,
        /** The run stopped in this step (the app died): it is noted when the run goes on. */
        val interrompu: String? = null,
        /** « 6 réussies, 1 ratée… » once the run is over (« 34 verts, 2 oranges, 1 rouge » for « Tout tester »). */
        val verdict: String? = null,
        /** The run of the logbook: [ECLAIR] or [TOUT]. */
        val passage: String = ECLAIR,
        val message: String? = null,
        /** « Écoute au micro »: the 2 s extracts of the microphone the report holds (said before it is sent). */
        val extraits: Int = 0,
        /** « Test [numero] sur [total] » while the robot works (0 when no run is counted). */
        val numero: Int = 0,
        val total: Int = 0,
        /** « Partie 2 sur 8 finie » between two parts of a long run (V3). */
        val partieFinie: String? = null,
        /** Tests of the run already played (kept across updates, V1). */
        val joues: Int = 0,
        /** Tests failed by the robot, played again when the run goes on (v18). */
        val aRejouer: Int = 0,
        /** Lot BENTEST-NEUF: the pack the robot plays (or played last), null for another run. */
        val paquet: Int? = null,
    ) {
        /** The home's count: « 83 tests déjà joués », or « 12 déjà faits, 3 à rejouer » when some are to play again (v18). */
        val accueil: String
            get() = if (aRejouer > 0) Progression.Point(enCours = null, label = null, numero = 0, total = 0, joues = joues, fini = false, aRejouer = aRejouer).accueil()
            else "$joues test" + (if (joues > 1) "s" else "") + " déjà joué" + (if (joues > 1) "s" else "")
    }

    /** A long run (« Contrôler puis découvrir », « Tout tester ») is played in parts of this many tests (V3). */
    const val PARTIE = 30

    /** The time the way back to the studio has after a failure (v18, W3). */
    private const val REMISE_MS = 60_000L

    /** The essai éclair (T0) and « Tout tester » (T1, niveau 1). */
    const val ECLAIR = "eclair"
    const val TOUT = "tout"

    /** « Questions à l'oreille » (T3, niveau 3). */
    const val OREILLE = "oreille"

    /** « Écoute au micro » (T1b). */
    const val MICRO = "micro"

    /** « Scénarios »: a few minutes of real use by level, each with its oracle. */
    const val SCENARIOS = "scenarios"

    /** « Tests guidés » (lot A2): an output changed, the battery saver; Benjamin does the gesture, never at night. */
    const val GUIDES = "guides"

    /** Lot BENTEST-NEUF: one of the packs of the home ([PaquetsListe]); the only run the home starts. */
    const val PAQUET = "paquet"

    /** A pack is played in one go: more than any pack, so a test cut by the app's death is played again once ([Passage.partie]). */
    private const val D_UN_TRAIT = 1_000

    private val _etat = MutableStateFlow(Etat())
    val etat: StateFlow<Etat> = _etat
    private val answers = LinkedBlockingQueue<Boolean>()

    fun dir(context: Context) = File(context.filesDir, "bentest")
    /** Robot R1 (D2): opened at this version; a logbook of another version is kept apart ([Carnet.AVANT]). */
    fun carnet(context: Context) = Carnet.ouvrir(dir(context), BenTestVersion.NOM)
    /** The reprise totale's checklist answers (lot C): « Tout recommencer » never empties it. Each answer says its version (R1). */
    fun recette(context: Context) = Recette.Carnet(File(dir(context), "recette.tsv"), BenTestVersion.NOM)
    private fun captures(context: Context) = File(dir(context), "captures")

    /** « Écoute au micro »: the 2 s extracts around an anomaly (nothing else of the microphone is kept). */
    private fun sons(context: Context) = File(dir(context), "sons")
    private fun nExtraits(context: Context) = sons(context).listFiles()?.size ?: 0

    /** Which run the logbook holds (kept beside it: a run picked up after a crash is the same one). */
    private fun passageFile(context: Context) = File(dir(context), "passage.txt")
    private fun menuFile(context: Context) = File(dir(context), "menu.txt")
    /** « Scénarios »: the pack chosen (rapides: the first 31; complets: all of them). */
    private fun paquetFile(context: Context) = File(dir(context), "paquet.txt")
    fun paquet(context: Context): String = runCatching { paquetFile(context).readText().trim() }.getOrNull()?.takeIf { it in Scenarios.PAQUETS } ?: Scenarios.RAPIDE

    fun passage(context: Context): String = runCatching { passageFile(context).readText().trim() }.getOrNull()?.takeIf { it == TOUT || it == ECLAIR || it == OREILLE || it == MICRO || it == SCENARIOS || it == GUIDES || it == PAQUET } ?: ECLAIR

    /** Lot BENTEST-NEUF: the packs' answers, the robot's and Benjamin's, on the disk after each one. */
    fun reponsesPaquets(context: Context) = Recette.Carnet(File(dir(context), "paquets.tsv"), BenTestVersion.NOM)
    /** What the robot could not judge and Benjamin can: asked by hand, with the robot's reason. */
    fun aLaMain(context: Context) = Recette.Carnet(File(dir(context), "a-la-main.tsv"), BenTestVersion.NOM)
    private fun numeroFile(context: Context) = File(dir(context), "paquet-numero.txt")
    fun numeroPaquet(context: Context): Int? = runCatching { numeroFile(context).readText().trim().toInt() }.getOrNull()

    /** The packs' answers and the checks left to Benjamin (id to the robot's reason), as the home shows them. */
    data class Reponses(val notes: Map<String, Recette.Note> = emptyMap(), val aLaMain: Map<String, String> = emptyMap())

    private val _reponses = MutableStateFlow(Reponses())
    val reponses: StateFlow<Reponses> = _reponses

    /** Reads the robot's logbook into the packs' answers (never over one already there), then shows them. */
    @Synchronized
    fun synchroniser(context: Context) {
        val notes = reponsesPaquets(context)
        val main = aLaMain(context)
        if (passage(context) == PAQUET) runCatching {
            Paquets.reporter(carnet(context).lines(), retest(context).orEmpty().toList(), notes, main)
        }
        runCatching { _reponses.value = Reponses(notes.lire(), main.lire().mapValues { it.value.texte }) }
    }

    /** Benjamin's answer to a check, on the disk at once. */
    @Synchronized
    fun repondre(context: Context, id: String, reponse: Recette.Reponse, texte: String = "") {
        runCatching { reponsesPaquets(context).noter(id, reponse, texte) }
        // The answer on screen stays even if the disk failed.
        _reponses.update { it.copy(notes = it.notes + (id to Recette.Note(reponse, texte, BenTestVersion.NOM))) }
    }

    /** « Refaire ce paquet »: its answers are forgotten, the other packs' stay. */
    @Synchronized
    fun refaire(context: Context, paquet: PaquetsListe.Paquet) {
        if (_etat.value.running) return
        synchroniser(context)
        val notes = reponsesPaquets(context)
        val main = aLaMain(context)
        runCatching { paquet.ids.forEach { if (it in notes.lire()) notes.effacer(it); if (it in main.lire()) main.effacer(it) } }
        listOf(captures(context), sons(context)).flatMap { it.listFiles()?.toList().orEmpty() }
            .forEach { if (Paquets.proprietaire(it) in paquet.ids) it.delete() }
        runCatching { carnet(context).add(Carnet.REFAIT, "paquet", paquet.ids.joinToString(" ")) }
        // The logbook's run is over with: read again, it would give the old answers back.
        if (passage(context) == PAQUET) runCatching { carnet(context).nouveauPassage(BenTestVersion.NOM); Retest.ecrireChoix(retestFile(context), emptySet()) }
        runCatching { _reponses.value = Reponses(notes.lire(), main.lire().mapValues { it.value.texte }) }
    }

    /**
     * Plays [ids] of pack [numero]. The same pack stopped on the way goes on where it was (a test cut by the app's
     * death is played again once, then noted); else a new run begins with what has no answer yet.
     */
    fun jouer(app: Application, numero: Int, ids: List<String>) {
        if (_etat.value.running || ids.isEmpty()) return
        synchroniser(app)
        val lines = carnet(app).lines()
        val memes = passage(app) == PAQUET && numeroPaquet(app) == numero && retest(app).orEmpty().containsAll(ids)
        if (memes && lines.any { it.kind == Carnet.DEBUT } && lines.none { it.kind == Carnet.FINI }) return start(app)
        runCatching { dir(app).mkdirs(); numeroFile(app).writeText(numero.toString()) }
        start(app, PAQUET, retest = ids.toSet())
    }

    private class ArretDemande : RuntimeException()

    @Volatile
    private var arret = false

    /** The pack and the checks that wait for the microphone's permission (kept here: the screen may be made again meanwhile). */
    @Volatile
    var microEnAttente: Pair<Int, List<String>>? = null

    /** « Arrêter après ce contrôle »: the run stops before the next one; the pack goes on from there later. */
    fun arreter() { arret = true }

    /** « Retester les corrections »: the ids chosen (the file exists only for such a run), and the last « Tout tester » kept (ids and lights). */
    private fun retestFile(context: Context) = File(dir(context), "retest.txt")
    private fun derniereFile(context: Context) = File(dir(context), "derniere.tsv")
    fun retest(context: Context): Set<String>? = Retest.lireChoix(retestFile(context))

    /** The checklist: every « Tout tester » step (id, label), its last light, ticked by default when red or not conclusive. */
    data class Candidat(val id: String, val label: String, val feu: Feu?, val coche: Boolean, val groupe: String = Retest.groupe(id))

    fun candidats(context: Context): List<Candidat> {
        val all = Retest.proposees(etapes(context, TOUT, retest = false))
        // No run kept by this version: the last saved logbook (any run, any version), else the last report's.
        val last = Retest.lire(derniereFile(context)).ifEmpty { Retest.repli(carnet(context).lines(), rapports(context), all) }
        return candidatsDe(all, last)
    }

    /** [all] with their [last] lights: red, not conclusive and never played new tests ticked. */
    internal fun candidatsDe(all: List<Etape>, last: Map<String, Feu?>): List<Candidat> {
        val ticked = Retest.parDefaut(last, all, Retest.NOUVEAUX)
        return all.map { Candidat(it.name, it.label, last[it.name], it.name in ticked) }
    }

    /** The report zips written by [writeReport] (one kept at a time). */
    private fun rapports(context: Context): List<File> =
        File(context.cacheDir, "exports").listFiles { f -> f.name.startsWith("rapport-benstudio-test-") && f.name.endsWith(".zip") }?.toList().orEmpty()

    /** The steps' names and labels (the work is only done by a run). */
    internal fun etapes(context: Context, passage: String = passage(context), retest: Boolean = true): List<Etape> {
        val j = Journey(InAppDriver(LooperMainThread()))
        fun offre(which: String): List<Etape> = when (which) {
            // The checklist and a retest offer every scenario too.
            TOUT -> ToutTester(j, NativeSonde, NoAppli, carnet(context), captures(context)).etapes().let { tout ->
                // Lot BENTEST-V19: the v19 checks are « Tout tester »'s first steps.
                val scen = Scenarios(j, NativeSonde, NoAppli, carnet(context), captures(context), paquet = Scenarios.TOUS).etapes()
                    // The checklist (retest = false) still offers the Remix steps, and steps chosen by hand are played
                    // as chosen; only the plain whole run gets the Remix guard (as in [start]).
                    .let { if (retest && retest(context) == null) ChansonsRemix.garde(it, ChansonsRemix.noms(context)) else it }
                val v19 = Retest.v19EnTete(tout, scen)
                // Lot BOUTONS-V37: the same steps as [start]'s run (the Remix, the tutorials, the recette controls too),
                // so the two home buttons count what is really played.
                RecetteRobot.avecRecettes(if (!retest || retest(context) != null) Retest.avecScenarios(v19, scen) else v19, scen)
            }
            OREILLE -> QuestionsOreille(Pose(EssaiEclair(j, NativeSonde, NoAppli, carnet(context), captures(context)), j), NativeSonde, NoAppli, carnet(context), captures(context)).etapes()
            MICRO -> EcouteMicro(Pose(EssaiEclair(j, NativeSonde, NoAppli, carnet(context), captures(context)), j), MicroReel(context), HautParleurReel(context), carnet(context), sons(context), ailleurs = { SortieSon.lire(context) }).etapes()
            SCENARIOS -> Scenarios(j, NativeSonde, NoAppli, carnet(context), captures(context), paquet = paquet(context)).etapes()
            GUIDES -> Epreuves(j, NativeSonde, NoAppli, carnet(context), captures(context)).guides()
            PAQUET -> listOf(TOUT, GUIDES, MICRO, OREILLE).flatMap(::offre)
            else -> EssaiEclair(j, NativeSonde, NoAppli, carnet(context), captures(context)).etapes()
        }
        val all = offre(passage)
        return subset(all, passage, if (retest) retest(context) else null, vertsAvant(context))
    }

    /**
     * [all] without the scenarios and robot steps v23 passed, nor the steps green before this version ([verts], lot
     * MENU-TEST-1215 M2: only the known misses and the new cases are played), reduced to the retest's [chosen] steps
     * (only for « Tout tester »). The opening is always kept: the steps after it need the studio open.
     */
    internal fun subset(all: List<Etape>, passage: String, chosen: Set<String>?, verts: Set<String> = emptySet()): List<Etape> {
        // Lot BENTEST-NEUF: a pack plays its own checks, whatever an older version said of them.
        if (passage == PAQUET) return Paquets.etapes(all, chosen.orEmpty())
        val offered = all.filter {
            it.name !in Scenarios.PASSES_V23 && it.name !in Scenarios.VERTS_ROBOT_V23 && (it.name !in verts || it.name in Retest.PREALABLES)
        }
        return if (passage == TOUT && chosen != null) Retest.choisir(offered, chosen) else offered
    }

    /** Lot MENU-TEST-1215 (M2): the ids green before this version, kept through the wipe, one per line. */
    const val VERTS_AVANT = "verts-avant.txt"
    /** What the robot keeps through the wipe: the settings to give back after an interrupted run (music volume, [MicroReel]; feedback bubble). */
    private val GARDES = setOf("volume.txt", "bulle.txt", VERTS_AVANT)

    internal fun vertsAvant(dir: File): Set<String> = runCatching {
        File(dir, VERTS_AVANT).takeIf { it.isFile }?.readLines(Charsets.UTF_8)?.map { it.trim() }?.filter { it.isNotEmpty() }?.toSet()
    }.getOrNull().orEmpty()

    fun vertsAvant(context: Context): Set<String> = vertsAvant(dir(context))

    /**
     * Lot MENU-TEST-1215 (M3): at the first start of version [numero], once (a mark file), the old reports and results
     * are wiped: [dir] (but [GARDES]), the report zips of [exports] and the files [ailleurs] (« Moteur seul »'s report). Before that, the ids they say green are added
     * to [VERTS_AVANT] (M2): each step's last result counts, from the oldest source to the newest. True when it wiped.
     */
    internal fun nettoyerUneFois(dir: File, exports: File, numero: Int = BenTestVersion.NUMERO, ailleurs: List<File> = emptyList()): Boolean {
        val marque = File(dir, "nettoye-$numero.txt")
        if (marque.isFile) return false
        val rapports = exports.listFiles { f -> f.name.startsWith("rapport-benstudio-test-") && f.name.endsWith(".zip") }?.sortedBy { it.lastModified() }.orEmpty()
        val feux = mutableMapOf<String, Feu>()
        fun garder(lines: List<Carnet.Ligne>) {
            // Run by run (each opens with its mark): one run's lights never colour another's.
            val runs = mutableListOf(mutableListOf<Carnet.Ligne>())
            for (l in lines) {
                if (l.kind == Carnet.PASSAGE) runs.add(mutableListOf())
                runs.last().add(l)
            }
            for (run in runs) {
                val steps = run.map { it.step }.filter { it.isNotEmpty() }.distinct().map { Etape(it, it, 0) { "" } }
                Rapport.feux(run, steps).forEach { (id, f) -> if (f != null) feux[id] = f }
            }
        }
        runCatching {
            for (zip in rapports) runCatching {
                java.util.zip.ZipFile(zip).use { z -> z.getEntry("carnet.tsv")?.let { e -> z.getInputStream(e).use { garder(Carnet.lire(it.readBytes().toString(Charsets.UTF_8))) } } }
            }
            // Oldest first: the old versions' logbook, then the last « Tout tester » merged, then this logbook.
            File(dir, Carnet.AVANT).takeIf { it.isFile }?.let { garder(Carnet.lire(it.readText(Charsets.UTF_8))) }
            Retest.lire(File(dir, "derniere.tsv")).forEach { (id, f) -> if (f != null) feux[id] = f }
            File(dir, "carnet.tsv").takeIf { it.isFile }?.let { garder(Carnet.lire(it.readText(Charsets.UTF_8))) }
        }
        val verts = vertsAvant(dir) - feux.filterValues { it != Feu.VERT }.keys + feux.filterValues { it == Feu.VERT }.keys
        // Each part on its own: a file that will not go never stops the mark (the wipe is never redone at every start).
        runCatching { dir.listFiles()?.filter { it.name !in GARDES }?.forEach { f -> runCatching { f.deleteRecursively() } } }
        (rapports + ailleurs).forEach { f -> runCatching { f.delete() } }
        runCatching { dir.mkdirs(); File(dir, VERTS_AVANT).writeText(verts.sorted().joinToString("\n"), Charsets.UTF_8) }
        runCatching { marque.writeText(numero.toString(), Charsets.UTF_8) }
        return true
    }

    /** The one-time wipe of [nettoyerUneFois] on this phone (BenTestActivity's start). */
    fun nettoyerUneFois(context: Context): Boolean = if (_etat.value.running) false else nettoyerUneFois(dir(context), File(context.cacheDir, "exports"), ailleurs = listOf(File(context.filesDir, MoteurSeul.RAPPORT)))

    private fun verdict(lines: List<Carnet.Ligne>, steps: List<Etape>, passage: String): String =
        when (passage) {
            TOUT, MICRO, GUIDES, PAQUET -> Rapport.bilanFeux(lines, steps).verdict()
            OREILLE -> QuestionsOreille.verdict(lines)
            SCENARIOS -> Scenarios.verdict(lines)
            else -> Rapport.bilan(lines, steps).verdict()
        }

    /** What the screen shows when it opens: a run over, or one the app died in. */
    fun look(context: Context) {
        if (_etat.value.running) return
        synchroniser(context)
        val c = carnet(context)
        val lines = c.lines()
        val passage = passage(context)
        val steps = etapes(context, passage)
        val point = Progression.de(lines, steps)
        val etat = etatDe(point, lines, steps, passage, nExtraits(context)).copy(paquet = if (passage == PAQUET) numeroPaquet(context) else null)
        val marque = runCatching { menuFile(context).readText().trim().toInt() }.getOrNull()
        _etat.value = if (resteAuMenu(marque, c.toutes().size)) auMenu(etat) else etat
    }

    /**
     * The test a run stopped in, as the home names it: the last test begun and never ended (V4), or, the app killed
     * between two tests (V17-2), the next one to play. Null with nothing begun, a part over or the run over.
     */
    internal fun interrompu(point: Progression.Point, lines: List<Carnet.Ligne>, steps: List<Etape>): String? {
        if (point.fini || point.partieFinie != null) return null
        point.label?.let { return it }
        if (lines.none { it.kind == Carnet.DEBUT }) return null
        val ended = lines.filter { it.kind == Carnet.REUSSI || it.kind == Carnet.ECHEC || it.kind == Carnet.PLANTAGE }.map { it.step }.toSet()
        val again = Reprise.aRejouer(lines, steps.map { it.name })
        return (steps.firstOrNull { it.name !in ended || it.name in again } ?: steps.lastOrNull())?.label
    }

    /** The home's state from the logbook: a run over, a part over, or a run stopped in a test. */
    private fun etatDe(point: Progression.Point, lines: List<Carnet.Ligne>, steps: List<Etape>, passage: String, extraits: Int) = Etat(
        interrompu = interrompu(point, lines, steps),
        verdict = if (point.fini) verdict(lines, steps, passage) else null,
        passage = passage,
        extraits = extraits,
        partieFinie = point.partieFinie,
        joues = point.joues,
        aRejouer = point.aRejouer,
    )

    /** v18 (W2): the feedback bubble and its menu out of the way, so no touch lands under them. */
    private fun ecarterPastille(app: Application, main: MainThread) {
        runCatching {
            main.run {
                if (com.pocketstudio.app.settings.SettingsStore.state.value.retoursMode) com.pocketstudio.app.settings.SettingsStore.update(app) { it.copy(retoursMode = false) }
                com.pocketstudio.app.retours.Retours.exportOpen.value = false
            }
        }
    }

    /** v18 (W4): Android's reason for the app's last death since [since] (ms), or that none was read. */
    private fun derniereSortie(app: Application, since: Long): String = runCatching {
        val am = app.getSystemService(android.app.ActivityManager::class.java)
        am.getHistoricalProcessExitReasons(app.packageName, 0, 5).firstOrNull { it.timestamp >= since }
            ?.let { Reprise.raisonSortie(it.reason, it.status, it.description) }
    }.getOrNull() ?: Reprise.APPLI_TUEE

    /** Starts (or picks up, [passage] null) the essai éclair or « Tout tester ». */
    fun start(app: Application, passage: String? = null, retest: Set<String>? = null, paquet: String? = null) {
        if (_etat.value.running) return
        if (passage != null) runCatching {
            dir(app).mkdirs()
            // Robot R1 (D2): a button of the menu begins a new run; a pick-up ([passage] null) stays in the same one.
            // Before the files that name the run: the app dead in between never reads the old run's end as the new one's.
            carnet(app).nouveauPassage(BenTestVersion.NOM)
            passageFile(app).writeText(passage)
            if (paquet != null) paquetFile(app).writeText(paquet)
            if (retest != null) Retest.ecrireChoix(retestFile(app), retest) else retestFile(app).delete()
        }
        val which = passage(app)
        val numero = if (which == PAQUET) numeroPaquet(app) else null
        arret = false
        val presence = numero != null && retest(app).orEmpty().any { Paquets.besoin(it) == Paquets.Besoin.PRESENCE }
        _etat.value = Etat(running = true, presence = presence, passage = which, paquet = numero)
        val tracker = Tracker.install(app)
        tracker.keepScreenOn = true
        val sorties = Sorties(carnet(app), ramener = { bringStudioBack(app, tracker) })
        tracker.sorties = sorties
        Robot.sorties = sorties
        thread(name = "BenStudio Test robot") {
            val main = LooperMainThread()
            val driver = InAppDriver(main)
            // v37.6: every touch goes through the finger that brings a control out of nested lists first.
            val doigt: JourneyDriver = Portee(driver, main)
            val c = carnet(app)
            driver.note = { c.add(Carnet.NOTE, "robot", it) }
            // Lot C2, D2: the app in the background pauses the robot (the relaunch alarm too), then the step goes on.
            driver.attente = {
                sorties.attendre(debut = { Garde.etape(null) }).also { w ->
                    if (w > 0) sorties.etape?.let { Garde.etape(it, (driver.deadlineMs + w - System.currentTimeMillis()).coerceAtLeast(1_000)) }
                }
            }
            val appli = AppliReelle(app, main, tracker)
            val shots = captures(app).apply { mkdirs() }
            fun offre(quoi: String): List<Etape> = when (quoi) {
                TOUT -> ToutTester(Journey(doigt), NativeSonde, appli, c, shots, ecran = driver::ecran).etapes().let { tout ->
                    // The v19 checks run first (lot BENTEST-V19); a retest may have chosen scenarios: they run in the same list.
                    val scen = Scenarios(Journey(doigt), NativeSonde, appli, c, shots, ecran = driver::ecran, saisir = driver::saisir, regler = driver::regler, paquet = Scenarios.TOUS, enHaut = driver::enHaut, texte = driver::texte, taillePolice = driver::taillePolice, textes = driver::textes, bornes = driver::bornes, coche = driver::coche).etapes()
                        .let { if (retest(app) == null) ChansonsRemix.garde(it, ChansonsRemix.noms(app)) else it }
                    val v19 = Retest.v19EnTete(tout, scen)
                    // Lot H3 (G3): the recette's recipes are played too, after the rest.
                    RecetteRobot.avecRecettes(if (retest(app) == null) v19 else Retest.avecScenarios(v19, scen), scen)
                }
                OREILLE -> {
                    val essai = EssaiEclair(Journey(doigt), NativeSonde, appli, c, shots, ecran = driver::ecran)
                    QuestionsOreille(Pose(essai, Journey(doigt)), NativeSonde, appli, c, shots).etapes()
                }
                MICRO -> {
                    val essai = EssaiEclair(Journey(doigt), NativeSonde, appli, c, shots, ecran = driver::ecran)
                    EcouteMicro(Pose(essai, Journey(doigt)), MicroReel(app), HautParleurReel(app), c, sons(app), ailleurs = appli::sonAilleurs).etapes()
                }
                SCENARIOS -> Scenarios(Journey(doigt), NativeSonde, appli, c, shots, ecran = driver::ecran, saisir = driver::saisir, regler = driver::regler, paquet = paquet(app), enHaut = driver::enHaut, texte = driver::texte, taillePolice = driver::taillePolice, textes = driver::textes, bornes = driver::bornes, coche = driver::coche).etapes()
                GUIDES -> Epreuves(Journey(doigt), NativeSonde, appli, c, shots, ecran = driver::ecran).guides()
                PAQUET -> listOf(TOUT, GUIDES, MICRO, OREILLE).flatMap(::offre)
                else -> EssaiEclair(Journey(doigt), NativeSonde, appli, c, shots, ecran = driver::ecran).etapes()
            }
            val all = offre(which)
            val steps = subset(all, which, retest(app))
            // A scenario the app died in: its clues (the ones taken as it died, else the screen now).
            val clues = if (which == SCENARIOS || which == PAQUET) Scenarios(Journey(doigt), NativeSonde, appli, c, shots, ecran = driver::ecran, saisir = driver::saisir, regler = driver::regler, paquet = paquet(app), enHaut = driver::enHaut, texte = driver::texte, taillePolice = driver::taillePolice, textes = driver::textes, bornes = driver::bornes, coche = driver::coche) else null
            // v18 (W2, W3): before each test the feedback bubble is put away, and after a failure the robot goes back to the studio.
            val remise = Remise(
                Journey(doigt), appli, c, EssaiEclair(Journey(doigt), NativeSonde, appli, c, shots, ecran = driver::ecran),
                couvert = { driver.sousUneFenetre(Remise.ANCRES) },
            )
            // The bubble as Benjamin left it, kept on file so a run picked up after a crash still gives it back.
            val bulleFile = File(dir(app), "bulle.txt")
            if (!bulleFile.isFile) runCatching { bulleFile.parentFile?.mkdirs(); bulleFile.writeText(SettingsStore.state.value.retoursMode.toString()) }
            val bulle = runCatching { bulleFile.readText().trim() == "true" }.getOrDefault(false)
            val passage = Passage(
                c, steps, crashText = { CrashReporter.pendingCrash() }, onCrash = { clues?.apresPlantage(it) }, compteur = true, partie = when (which) { TOUT -> PARTIE; PAQUET -> D_UN_TRAIT; else -> 0 },
                avant = { e, rate ->
                    ecarterPastille(app, main)
                    // The way back to the studio has its own time (the test's is armed after it); v19 (FIX-PADLIVE): before
                    // every test, a screen opened late is closed even after a success.
                    Garde.etape(e.name, REMISE_MS)
                    driver.deadlineMs = System.currentTimeMillis() + REMISE_MS
                    // v37.6 (D4): what the screen shows is read before the clean-up closes it: why the last mark was
                    // missing, and a tutorial that came back after a scenario had quit it.
                    val vus = runCatching { driver.ecran() }.getOrDefault(emptyList())
                    if (rate) Reprise.pourquoiDernier(c.lines(), vus)?.let { (step, txt) -> c.add(Carnet.NOTE, step, txt) }
                    if (which == SCENARIOS && paquet(app) == ScenariosRemix.PAQUET && Reprise.tutoRevenu(c.lines(), vus)) c.add(Carnet.NOTE, e.name, Reprise.TUTO_REVENU)
                    remise.avantEtape(e.name, rate, c.lines())
                },
                raisonPlantage = { since -> derniereSortie(app, since) },
            )
            Garde.installer(app, shots)
            val debut = c.lines().size
            runCatching {
                passage.run { e ->
                    if (which == PAQUET) synchroniser(app)
                    if (arret) throw ArretDemande()
                    Garde.etape(e.name, e.maxMs)
                    driver.deadlineMs = System.currentTimeMillis() + e.maxMs
                    sorties.etape = e.name
                    _etat.update { it.copy(step = e.label, numero = passage.numero(e), total = passage.total) }
                }
            }.onFailure { if (it !is ArretDemande) c.add(Carnet.NOTE, "robot", "arrêt : $it") }
            if (which == PAQUET) synchroniser(app)
            // Lot H, H2: the recette's controls the robot judged get its answer (green OK, red not OK).
            if (which == TOUT || which == SCENARIOS) runCatching { RecetteRobot.reporter(c.lines().drop(debut), recette(app)) }
            if (bulle) runCatching { main.run { SettingsStore.update(app) { it.copy(retoursMode = true) } } }
            if (passage.finished()) bulleFile.delete()
            Garde.etape(null)
            sorties.etape = null
            tracker.sorties = null
            tracker.keepScreenOn = false
            appli.orienter(null)
            if (which == TOUT || which == SCENARIOS) runCatching {
                // The last « Tout tester » or scenarios kept for the next retest: a run only replaces the steps it ran.
                val f = derniereFile(app)
                Retest.ecrire(f, Retest.fusion(Retest.lire(f), Rapport.feux(c.lines(), passage.etapes)))
            }
            val lines = c.lines()
            _etat.value = etatDe(Progression.de(lines, passage.etapes), lines, passage.etapes, which, nExtraits(app)).copy(paquet = numero)
            bringBack(app)
        }
    }

    /** Benjamin's answer to the question on screen. */
    fun answer(yes: Boolean) {
        answers.offer(yes)
        _etat.update { it.copy(question = null) }
    }

    /** Forgets the last run (its logbook, its pictures). */
    fun reset(context: Context) {
        if (_etat.value.running) return
        carnet(context).clear()
        passageFile(context).delete()
        menuFile(context).delete()
        paquetFile(context).delete()
        retestFile(context).delete()
        captures(context).deleteRecursively()
        sons(context).deleteRecursively()
        listOf(reponsesPaquets(context).file, aLaMain(context).file, numeroFile(context)).forEach { it.delete() }
        _reponses.value = Reponses()
        _etat.value = Etat()
    }

    internal fun ask(app: Application, question: String, maxMs: Long): Boolean? {
        answers.clear()
        _etat.update { it.copy(question = question) }
        // Our own screen over the studio: the studio stopping is wanted, not an exit.
        sorties?.voulue = true
        bringBack(app)
        return answers.poll(maxMs, TimeUnit.MILLISECONDS).also {
            sorties?.voulue = false
            _etat.update { s -> s.copy(question = null) }
        }
    }

    @Volatile
    private var sorties: Sorties? = null

    /** Lot H1: the home's state once « Retour au menu » is touched. */
    internal fun auMenu(e: Etat): Etat = e.copy(verdict = null, partieFinie = null, interrompu = null)

    /** Lot H1: the home stays the menu while the logbook has [lignes] lines, as at the touch ([marque]). */
    internal fun resteAuMenu(marque: Int?, lignes: Int): Boolean = marque != null && marque == lignes

    /**
     * Lot H1 (« Retour au menu »): the home again, in one touch; the logbook, the reports and the checklist's answers
     * stay. The logbook's length is kept so the screen opened again is still the menu, until a new run writes in it.
     */
    fun retourMenu(context: Context) {
        if (_etat.value.running) return
        runCatching { dir(context).mkdirs(); menuFile(context).writeText(carnet(context).toutes().size.toString()) }
        _etat.update { auMenu(it) }
    }

    /** Tests only: the robot's state as a run would leave it (C2-D6). */
    internal fun etatEssai(e: Etat) {
        _etat.value = e
    }

    /** The robot itself takes the studio out of the front (a scenario's background, its closing): not an exit to note. */
    internal fun sortieVoulue(on: Boolean) {
        sorties?.voulue = on
    }

    /** BenStudio Test's own screen over the studio (the studio in the background, the app still in front for Android). */
    internal fun robotDevant(app: Application) = bringBack(app)

    /** The studio in front again after [robotDevant]. */
    internal fun studioDevant(app: Application, tracker: Tracker) = bringStudioBack(app, tracker)

    /** The studio back in front after the app left (another app opened): the task to the front, else its launcher activity reordered to front. */
    private fun bringStudioBack(app: Application, tracker: Tracker) {
        val moved = runCatching {
            val am = app.getSystemService(android.app.ActivityManager::class.java)
            val id = tracker.studio?.taskId ?: error("no studio")
            am.moveTaskToFront(id, 0)
        }.isSuccess
        if (!moved) bringBack(app)
    }

    private fun bringBack(app: Application) {
        runCatching { app.startActivity(Intent(app, BenTestActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)) }
    }

    /** The app's version and commit, the device. */
    fun about(context: Context): List<Pair<String, String>> {
        val id = context.resources.getIdentifier("bentest_commit", "string", context.packageName)
        return listOf(
            "Version" to "${AppInfo.versionName} (${BuildConfig.VERSION_CODE})",
            "Commit" to (if (id != 0) context.getString(id) else "?"),
            "Appareil" to "${Build.MANUFACTURER} ${Build.MODEL}",
            "Android" to "${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})",
            "Date" to SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.ROOT).format(Date()),
        )
    }

    /** What the report would hold, said before it is sent; null when no pack is green. */
    data class Annonce(val texte: String, val detail: String, val extraits: Int)

    fun annonce(context: Context): Annonce? {
        // Unreadable answers are an error to say, never « no green pack » ([synchroniser] keeps quiet about them).
        reponsesPaquets(context).lire()
        synchroniser(context)
        val notes = _reponses.value.notes
        val verts = Paquets.verts(notes)
        val texte = Paquets.annonce(verts) ?: return null
        return Annonce(texte, Paquets.avancement(verts.flatMap { it.ids }, notes).detail(), images(context, verts).count { it.extension == "wav" })
    }

    /** « Envoyer »: the zip written, then Android's share menu (nothing leaves by itself). False with no green pack. */
    fun share(context: Context): Boolean {
        val zip = writeReport(context) ?: return false
        // V17-3: the share menu over the robot's screen during a run is not an exit of the app.
        sorties?.envoi()
        return WavExporter.share(context, listOf(zip.zip), "Envoyer le rapport", subject = "BenStudio Test : rapport ${AppInfo.versionName}")
    }

    /** The pictures and the 2 s extracts of the checks of [verts], nothing of another pack. */
    private fun images(context: Context, verts: List<PaquetsListe.Paquet>): List<File> {
        val ids = verts.flatMap { it.ids }.toSet()
        return listOf(captures(context), sons(context)).flatMap { d -> d.listFiles()?.sortedBy { it.name }.orEmpty() }
            .filter { Paquets.proprietaire(it) in ids }
    }

    /**
     * Lot BENTEST-NEUF (Benjamin, 2026-12-29: « quand on clique en bas sur générer rapport il prend uniquement les
     * vert »): the green packs with all their answers, ❌ and « passé » included, their lines of the logbook, their
     * pictures. Nothing of an unfinished pack; null (and no file) when no pack is green.
     */
    fun writeReport(context: Context): RapportZip.Ecrit? {
        synchroniser(context)
        val notes = _reponses.value.notes
        val verts = Paquets.verts(notes)
        if (verts.isEmpty()) return null
        val ids = verts.flatMap { it.ids }.toSet()
        val about = about(context)
        val lines = Paquets.derniersEssais(runCatching { carnet(context).toutes() }.getOrDefault(emptyList()), ids)
        val titres = runCatching { etapesPaquets(context).associate { it.name to it.label } }.getOrDefault(emptyMap())
        val texts = buildList {
            // Always sendable: a part that cannot be written says so, the others go.
            fun part(name: String, text: () -> String?) = runCatching(text).fold({ t -> t?.let { add(name to it) } }, { add(name to "illisible : $it") })
            part("rapport.md") { Paquets.rapport(verts, notes, about, runCatching { Rapport.journalDAvant(lines) }.getOrDefault("")) { id -> Paquets.controle(id)?.geste ?: titres[id] ?: id } }
            part("reponses.tsv") {
                "paquet\tcontrole\treponse\tremarque\tversion\n" + verts.joinToString("") { p ->
                    p.ids.joinToString("") { id -> notes.getValue(id).let { n -> "${p.numero}\t$id\t${n.reponse.code}\t${n.texte}\t${n.version ?: "?"}\n" } }
                }
            }
            part("mesures.json") { Rapport.json(lines, about) }
            part("carnet.tsv") { lines.joinToString("") { l -> listOf(l.atMs.toString(), l.kind, l.step, l.text.replace('\t', ' ').replace('\n', ' ')).joinToString("\t") + "\n" } }
        }
        val pictures = images(context, verts).map { (if (it.extension == "wav") "sons/" else "captures/") + it.name to it }
        val out = File(File(context.cacheDir, "exports"), "rapport-benstudio-test-" + SimpleDateFormat("yyyyMMdd-HHmmss", Locale.ROOT).format(Date()) + ".zip")
        out.parentFile?.listFiles { f -> f.name.startsWith("rapport-benstudio-test-") }?.forEach { it.delete() }
        return RapportZip.write(out, texts, pictures)
    }

    /** Every robot step a pack may hold, for its label. */
    internal fun etapesPaquets(context: Context): List<Etape> =
        (etapes(context, TOUT, retest = false) + listOf(GUIDES, MICRO, OREILLE).flatMap { etapes(context, it, retest = false) }).distinctBy { it.name }
}

/** The engine's numbers (read only, from any thread: the app's own screens read them the same way). */
object NativeSonde : Sonde {
    /** The app's own health readings already taken (every 250 ms, they hold the true worst block and gap): read from there, never from the engine's meters again (a second reader would steal their window). */
    private var lastAt = 0L

    override fun lire(): Sonde.Lecture {
        if (!NativeEngine.isAvailable) return Sonde.Lecture(0, 0f, 0f, false, false, false)
        val s = NativeEngine.streamInfo()
        // The transport as the engine has it (its step is -1 when stopped), not as the screen shows it.
        // The peak is the loudest since the last read, and the app's own screens read it too (Metrics keeps theirs).
        val peak = maxOf(s.peak, com.pocketstudio.app.Metrics.streamInfo.value.peak)
        // The short-term level and the live gain (T1's fade alert): the loudness meters' own fields (reading
        // them also takes their « peak since the last reading », which only the Mix's meter shows).
        val loud = FloatArray(NativeEngine.LOUDNESS)
        val ok = runCatching { NativeEngine.loudnessMeters(loud) }.isSuccess
        val lufs = if (ok) loud[NativeEngine.LOUDNESS_SHORT_TERM].takeIf { it > NativeEngine.LOUDNESS_NONE + 1f } ?: Float.NaN else Float.NaN
        val drive = if (ok) loud[NativeEngine.LOUDNESS_DRIVE] else Float.NaN
        val lane = runCatching { com.pocketstudio.app.report.HealthMonitor.probe?.invoke()?.masterLane }.getOrNull()
        val fresh = com.pocketstudio.app.report.HealthMonitor.samples.snapshot().filter { it.atMs > lastAt }
        fresh.maxOfOrNull { it.atMs }?.let { lastAt = it }
        runCatching { sonder(s) }
        return Sonde.Lecture(
            s.xruns, NativeEngine.cpuLoadNow(), peak, s.nonFinite, s.running, playing = NativeEngine.currentStep() >= 0, lufs = lufs, drive = drive, lane = lane,
            cpuWorst = fresh.maxOfOrNull { it.cpuWorst } ?: 0f, gapWorst = fresh.maxOfOrNull { it.gapWorst } ?: 0f,
            burst = s.framesPerBurst, buffer = s.bufferSize, rate = s.sampleRate,
        )
    }

    /** Lot sondes (S4, S5): the phone's state and the output's kind, given by the real app (null: unknown). */
    @Volatile
    var telephone: (() -> Ecoute.Telephone?)? = null

    @Volatile
    var sortie: ((Int) -> String)? = null

    private var lastProbe = 0L
    private var lastPhoneAt = 0L
    private var phone: Ecoute.Telephone? = null
    private var cpuOn = false
    private val probes = DoubleArray(NativeEngine.PROBES)

    /** Lot sondes (S1 to S5): the engine's probes, at most 4 times a second; the phone's state at most once a second (the thermal headroom is NaN when asked more often). */
    @Synchronized
    private fun sonder(s: com.pocketstudio.engine.StreamInfo) {
        val now = Ecoute.Registre.maintenant()
        if (!Ecoute.Registre.aLire(now, lastProbe)) return
        lastProbe = now
        if (!cpuOn) {
            NativeEngine.setCpuProbe(true)
            cpuOn = true
        }
        NativeEngine.callbackProbes(probes)
        if (lastPhoneAt <= 0L || now - lastPhoneAt >= 1_000L) {
            lastPhoneAt = now
            phone = runCatching { telephone?.invoke() }.getOrNull()
        }
        val b = Ecoute.BINS.size
        Ecoute.Registre.noter(
            Ecoute.Sondage(
                ms = now,
                parts = (0 until b).map { probes[it].toLong() },
                pire = probes[b].toFloat(),
                pireCpu = probes[b + 1].toFloat(),
                framesMin = probes[b + 2].toInt(),
                framesMax = probes[b + 3].toInt(),
                flux = Ecoute.Flux(
                    exclusif = s.exclusive, mmap = s.mmap, bloc = s.framesPerBurst, tampon = s.bufferSize,
                    tamponDepart = s.startBufferSize, tamponMax = s.maxBufferSize, frequence = s.sampleRate,
                    sortie = runCatching { sortie?.invoke(s.deviceId) }.getOrNull() ?: "inconnue",
                    reouvertures = s.restarts, xruns = s.xruns,
                ),
                telephone = phone,
            ),
        )
    }
}

/** Only to read the steps' names. */
private object NoAppli : Appli {
    override fun ouvrirStudio() = Unit
    override fun export() = Appli.ExportVu(false, emptyList(), null)
    override fun capture(file: File) = false
    override fun demander(question: String, maxMs: Long): Boolean? = null
}

/** The app's activities as they come and go: the studio's, and its screen kept on while the robot works (its touches are not a finger's). */
internal class Tracker : Application.ActivityLifecycleCallbacks {
    @Volatile
    var studio: Activity? = null

    @Volatile
    var keepScreenOn = false
        set(value) {
            field = value
            studio?.let { a -> a.runOnUiThread { keep(a) } }
        }

    private fun keep(a: Activity) {
        if (keepScreenOn) a.window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON) else a.window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
    }

    /** The run's watch on the app leaving the front. */
    @Volatile
    var sorties: Sorties? = null

    /** Whether the studio's activity is resumed (in front), as Android says it: where the robot is. */
    @Volatile
    var devant = false

    override fun onActivityResumed(activity: Activity) {
        if (activity is MainActivity) {
            studio = activity
            devant = true
            Banniere.attacher(activity)
            Pastille.attacher(activity)
            sorties?.retour()
            keep(activity)
        } else if (activity is BenTestActivity) {
            // D3 (v23): the user came back through the test's icon while the studio is away: bring the studio back.
            sorties?.devantBanc()
        }
    }

    override fun onActivityDestroyed(activity: Activity) {
        if (studio === activity) studio = null
    }

    override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) = Unit
    override fun onActivityStarted(activity: Activity) = Unit
    override fun onActivityPaused(activity: Activity) {
        if (activity === studio) devant = false
    }
    override fun onActivityStopped(activity: Activity) {
        if (activity !is MainActivity) return
        val on = activity.getSystemService(android.os.PowerManager::class.java)?.isInteractive ?: true
        // v16-11: a newer studio already resumed over this one (the app's own screen): the app never left.
        val remplace = studio != null && studio !== activity
        sorties?.arret(ecranAllume = on, rotation = activity.isChangingConfigurations, remplace = remplace)
    }
    override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) = Unit

    companion object {
        @Volatile
        private var installed: Tracker? = null

        fun install(app: Application): Tracker = installed ?: synchronized(this) {
            installed ?: Tracker().also {
                app.registerActivityLifecycleCallbacks(it)
                installed = it
            }
        }
    }
}

/** The phone's « retour » key, pressed for the robot (main thread). */
internal object RetourTelephone {
    /**
     * Presses it; true when something took it. [windows]: the app's windows, oldest first. A window over the studio
     * (a dialog, a menu) gets the key itself, as on the phone, where it closes as its own Back says; with none, the
     * studio's own handlers (a full-screen view, the Live's pads), only when one is there, since with none the
     * system's « retour » would close the studio itself.
     */
    fun appuyer(studio: ComponentActivity?, windows: List<View>): Boolean {
        // Back goes to the focused window: never a non-focusable one (a hint, a toast-like popup) nor a system one.
        val dessus = windows.lastOrNull { w ->
            val lp = w.layoutParams as? WindowManager.LayoutParams
            w !== studio?.window?.decorView && w.isAttachedToWindow && w.isShown && lp != null &&
                lp.type < WindowManager.LayoutParams.FIRST_SYSTEM_WINDOW && lp.flags and WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE == 0
        }
        if (dessus != null) {
            // A dialog (ComponentDialog) by its own Back handlers: with predictive back on (Android 16+), its key
            // handling no longer calls onBackPressed. A popup has none: it takes the key itself.
            dessus.findViewTreeOnBackPressedDispatcherOwner()?.onBackPressedDispatcher?.let { it.onBackPressed(); return true }
            val t = SystemClock.uptimeMillis()
            dessus.dispatchKeyEvent(KeyEvent(t, t, KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_BACK, 0))
            dessus.dispatchKeyEvent(KeyEvent(t, SystemClock.uptimeMillis(), KeyEvent.ACTION_UP, KeyEvent.KEYCODE_BACK, 0))
            return true
        }
        val d = studio?.onBackPressedDispatcher ?: return false
        if (!d.hasEnabledCallbacks()) return false
        d.onBackPressed()
        return true
    }
}

/** [Appli] on the phone. */
private class AppliReelle(private val app: Application, private val main: MainThread, private val tracker: Tracker) : Appli {
    init {
        // Lot sondes: the probes read the phone and the output through the real app; each listen's line goes in the robot's logbook.
        NativeSonde.telephone = ::telephone
        NativeSonde.sortie = ::sortie
        Ecoute.Registre.publier = { Robot.carnet(app).add(Carnet.MESURE, "", it.ligne()) }
    }

    private fun telephone(): Ecoute.Telephone {
        val battery = runCatching { app.registerReceiver(null, android.content.IntentFilter(Intent.ACTION_BATTERY_CHANGED)) }.getOrNull()
        val level = battery?.getIntExtra(android.os.BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = battery?.getIntExtra(android.os.BatteryManager.EXTRA_SCALE, -1) ?: -1
        val plugged = battery?.getIntExtra(android.os.BatteryManager.EXTRA_PLUGGED, -1) ?: -1
        return Ecoute.Telephone(
            chaleur = chaleur(),
            batteriePct = if (level >= 0 && scale > 0) level * 100 / scale else null,
            enCharge = if (plugged >= 0) plugged != 0 else null,
            economie = economieEnergie(),
        )
    }

    /** The output device's kind from its id. */
    private fun sortie(id: Int): String = runCatching {
        val d = app.getSystemService(android.media.AudioManager::class.java).getDevices(android.media.AudioManager.GET_DEVICES_OUTPUTS).firstOrNull { it.id == id }
        when (d?.type) {
            null -> "inconnue"
            android.media.AudioDeviceInfo.TYPE_BUILTIN_SPEAKER, android.media.AudioDeviceInfo.TYPE_BUILTIN_EARPIECE -> "haut-parleur"
            android.media.AudioDeviceInfo.TYPE_WIRED_HEADPHONES, android.media.AudioDeviceInfo.TYPE_WIRED_HEADSET,
            android.media.AudioDeviceInfo.TYPE_USB_HEADSET, android.media.AudioDeviceInfo.TYPE_USB_DEVICE -> "fil"
            android.media.AudioDeviceInfo.TYPE_BLUETOOTH_A2DP, android.media.AudioDeviceInfo.TYPE_BLUETOOTH_SCO,
            android.media.AudioDeviceInfo.TYPE_BLE_HEADSET, android.media.AudioDeviceInfo.TYPE_BLE_SPEAKER -> "Bluetooth"
            else -> "autre (${d.type})"
        }
    }.getOrDefault("inconnue")
    override fun ouvrirStudio() {
        // REORDER_TO_FRONT: the studio's activity over BenStudio Test's own screen in the same task (2026-11-22: after
        // Benjamin left the app and came back, NEW_TASK alone brought the task back with the robot's screen on top).
        app.startActivity(Intent(app, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_REORDER_TO_FRONT))
    }

    override fun export(): Appli.ExportVu = main.run {
        val a = tracker.studio as? ComponentActivity ?: return@run Appli.ExportVu(true, emptyList(), null)
        val e = ViewModelProvider(a)[RhythmViewModel::class.java].export.value
        Appli.ExportVu(e.running, e.files, e.error, e.seconds, e.bilan?.lines().orEmpty(), e.bilan?.let { b -> !b.wholeSong && (b.loudLufs ?: -200.0) > -100.0 }, e.what.name)
    }

    override fun studioDevant(): Boolean = tracker.devant

    /** Android's « retour » ([RetourTelephone]). */
    override fun retour() {
        main.run { RetourTelephone.appuyer(tracker.studio as? ComponentActivity, WindowInspector.getGlobalWindowViews()) }
    }

    // The app's session state, not the engine (no part index in the probe): an engine hook is for an app lot.
    override fun partieJouee(): Int? = main.run {
        val a = tracker.studio as? ComponentActivity ?: return@run null
        ViewModelProvider(a)[RhythmViewModel::class.java].sessionUi.value.shownSongIndex.takeIf { it >= 0 }
    }

    override fun capture(file: File): Boolean = main.run { Captures.windows(WindowInspector.getGlobalWindowViews(), file) }

    override fun demander(question: String, maxMs: Long): Boolean? = Robot.ask(app, question, maxMs)

    override fun projet(): ProjetVu? {
        val (id, p) = main.run {
            val a = tracker.studio as? ComponentActivity ?: return@run null
            val vm = ViewModelProvider(a)[RhythmViewModel::class.java]
            vm.projectId to vm.project.value
        } ?: return null
        // Read off the main thread, by the app's own store: what a restart would find.
        val disk = runCatching { ProjectOpening.projectStore(app).load(id) }.getOrNull()
        return ProjetVu(
            id, p.name, p.song.size, effets(p), disk?.let(::disque),
            tempo = p.tempoBpm, muets = p.mixer.channels.map { it.mute }, solos = p.mixer.channels.map { it.solo },
            volumes = p.mixer.channels.map { it.volume }, pans = p.mixer.channels.map { it.pan }, montee = ProjetVu.montee(p), pads = ProjetVu.pads(p),
            mesuresAvant = ProjetVu.mesuresAvant(p), dureeS = ProjetVu.duree(p), padLive = p.padLive.toString(),
        )
    }

    override fun instantane(): Any? = main.run {
        val a = tracker.studio as? ComponentActivity ?: return@run null
        ViewModelProvider(a)[RhythmViewModel::class.java].project.value
    }

    override fun remettre(projet: Any): Boolean = main.run {
        val a = tracker.studio as? ComponentActivity ?: return@run null
        val p = projet as? Project ?: return@run null
        ViewModelProvider(a)[RhythmViewModel::class.java].session.edit { p }
        true
    } == true

    private fun effets(of: Project) = of.mixer.channels.map { ch -> ch.inserts.filter { it.effect != EffectType.NONE }.map { it.effect.name } }

    private fun disque(p: Project) = ProjetVu.Disque(
        p.name, p.song.size, effets(p), p.tempoBpm, p.mixer.channels.map { it.mute }, p.mixer.channels.map { it.solo },
        p.mixer.channels.map { it.volume }, p.mixer.channels.map { it.pan }, ProjetVu.montee(p),
    )

    override fun projets(): Map<String, ProjetVu.Disque>? = runCatching {
        val store = ProjectOpening.projectStore(app)
        store.list().mapNotNull { id -> runCatching { store.load(id) }.getOrNull()?.let { id to disque(it) } }.toMap()
    }.getOrNull()

    override fun projetLive(): Boolean? = main.run {
        val a = tracker.studio as? ComponentActivity ?: return@run null
        ViewModelProvider(a)[RhythmViewModel::class.java].project.value.padLive.home
    }

    override fun projetId(): String? = main.run {
        val a = tracker.studio as? ComponentActivity ?: return@run null
        ViewModelProvider(a)[RhythmViewModel::class.java].projectId
    }

    override fun chansons(): Set<String>? = runCatching {
        com.pocketstudio.app.projects.projectCatalog(app).list().filter { !it.padLive && !it.unreadable }.map { it.id }.toSet()
    }.getOrNull()

    /** By the list's own model, as « Mes projets › Nouveau » does (its name, its mode, the list refreshed), without opening it. */
    override fun creerChanson(): String? {
        val made = java.util.concurrent.atomic.AtomicReference<String?>(null)
        val asked = main.run {
            val a = tracker.studio as? ComponentActivity ?: return@run false
            ViewModelProvider(a)[com.pocketstudio.app.projects.ProjectsViewModel::class.java]
                .create(com.pocketstudio.app.ui.PROJECT_STARTERS.first().second()) { id -> made.set(id) }
            true
        }
        if (asked != true) return null
        attendre(15_000) { made.get() != null }
        return made.get()
    }

    /** Waits (on the robot's thread) until [ok], at most [ms]. */
    private fun attendre(ms: Long, ok: () -> Boolean): Boolean {
        val end = System.currentTimeMillis() + ms
        while (!ok()) {
            if (System.currentTimeMillis() > end) return false
            Thread.sleep(100)
        }
        return true
    }

    override fun arrierePlan(pendant: () -> Unit): Boolean {
        Robot.sortieVoulue(true)
        try {
            Robot.robotDevant(app)
            if (!attendre(10_000) { !tracker.devant }) return false
            pendant()
        } finally {
            Robot.studioDevant(app, tracker)
            attendre(15_000) { tracker.devant }
            Robot.sortieVoulue(false)
        }
        return true
    }

    override fun relancerStudio(): Boolean {
        Robot.sortieVoulue(true)
        try {
            // BenStudio Test in front first: the studio is opened again by an app on screen (Android lets it).
            Robot.robotDevant(app)
            if (!attendre(10_000) { !tracker.devant }) return false
            main.run { tracker.studio?.finish() }
            if (!attendre(15_000) { tracker.studio == null }) return false
            ouvrirStudio()
            return attendre(30_000) { tracker.devant }
        } finally {
            Robot.sortieVoulue(false)
        }
    }

    override fun prendreSon(duck: Boolean, pendant: () -> Unit): Boolean {
        val audio = app.getSystemService(android.media.AudioManager::class.java) ?: return false
        val attrs = android.media.AudioAttributes.Builder()
            .setUsage(if (duck) android.media.AudioAttributes.USAGE_NOTIFICATION else android.media.AudioAttributes.USAGE_VOICE_COMMUNICATION)
            .setContentType(android.media.AudioAttributes.CONTENT_TYPE_SPEECH)
            .build()
        val gain = if (duck) android.media.AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK else android.media.AudioManager.AUDIOFOCUS_GAIN_TRANSIENT
        val request = android.media.AudioFocusRequest.Builder(gain).setAudioAttributes(attrs).setOnAudioFocusChangeListener { }.build()
        val granted = audio.requestAudioFocus(request) == android.media.AudioManager.AUDIOFOCUS_REQUEST_GRANTED
        try {
            pendant()
        } finally {
            audio.abandonAudioFocusRequest(request)
        }
        return granted
    }

    override fun rafraichissementHz(): Float? = runCatching { main.run { tracker.studio?.display?.refreshRate } }.getOrNull()

    override fun economieEnergie(): Boolean? = runCatching { app.getSystemService(android.os.PowerManager::class.java)?.isPowerSaveMode }.getOrNull()

    // Niveau 3: the question is a banner over the studio itself (the studio stays in front, the music goes on).
    override fun poser(question: Question, maxMs: Long): Reponse {
        return Banniere.poser(question, maxMs)
    }

    override fun materiel(): Materiel = runCatching {
        val audio = app.getSystemService(android.media.AudioManager::class.java)
        val wired = setOf(
            android.media.AudioDeviceInfo.TYPE_WIRED_HEADPHONES, android.media.AudioDeviceInfo.TYPE_WIRED_HEADSET,
            android.media.AudioDeviceInfo.TYPE_USB_HEADSET,
        )
        val bluetooth = setOf(
            android.media.AudioDeviceInfo.TYPE_BLUETOOTH_A2DP, android.media.AudioDeviceInfo.TYPE_BLE_HEADSET,
            android.media.AudioDeviceInfo.TYPE_BLE_SPEAKER,
        )
        val sorties = audio.getDevices(android.media.AudioManager.GET_DEVICES_OUTPUTS)
        Materiel(casqueFilaire = sorties.any { it.type in wired }, bluetooth = sorties.any { it.type in bluetooth })
    }.getOrDefault(Materiel(casqueFilaire = false, bluetooth = false))

    /** Lane 0 of the drums is the kick. */
    override fun panKick(): Float? = main.run {
        val a = tracker.studio as? ComponentActivity ?: return@run null
        ViewModelProvider(a)[RhythmViewModel::class.java].project.value.drums.lanes.firstOrNull()?.pan
    }

    override fun journalFin(lignes: Int): String = com.pocketstudio.app.report.AppLog.dump(lignes)

    override fun video(): Appli.VideoVu = main.run {
        val a = tracker.studio as? ComponentActivity ?: return@run Appli.VideoVu(true, null, null)
        val vm = ViewModelProvider(a)[com.pocketstudio.app.export.video.VideoExportViewModel::class.java]
        val v = vm.state.value
        Appli.VideoVu(v.running, v.file, v.error, vm.choice.value.seconds)
    }

    override fun relire(file: File): Relecture.Relu? = Relecture.lire(app, file, File(app.cacheDir, "bentest-relu"))

    override fun chaleur(): Appli.Chaleur? = runCatching {
        val battery = app.registerReceiver(null, android.content.IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val tenths = battery?.getIntExtra(android.os.BatteryManager.EXTRA_TEMPERATURE, Int.MIN_VALUE) ?: Int.MIN_VALUE
        val power = app.getSystemService(android.os.PowerManager::class.java)
        Appli.Chaleur(
            batterieC = if (tenths == Int.MIN_VALUE) null else tenths / 10f,
            statut = power?.currentThermalStatus,
            marge = if (Build.VERSION.SDK_INT >= 30) power?.getThermalHeadroom(10) else null,
        )
    }.getOrNull()

    @Volatile
    private var latencyFailure = ""

    override fun latence(): Double? {
        val start = NativeEngine.startLatencyTest()
        if (start != com.pocketstudio.engine.LatencyStart.Ok) {
            latencyFailure = "départ $start"
            return null
        }
        var waited = 0
        while (NativeEngine.latencyState() != com.pocketstudio.engine.LatencyState.Done && waited < 4_000) {
            Thread.sleep(50)
            waited += 50
        }
        val r = NativeEngine.latencyResult()
        if (!r.valid) latencyFailure = "${r.failure}, niveau ${r.inputPeak}"
        return r.latencyMs.takeIf { r.valid }
    }

    override fun latenceEchec(): String = latencyFailure

    override fun latenceMode(): String = runCatching {
        val s = NativeEngine.streamInfo()
        val out = listOfNotNull(
            "${s.framesPerBurst} x ${if (s.framesPerBurst > 0) s.bufferSize / s.framesPerBurst else 0} échantillons",
            if (s.exclusive) "exclusive" else "partagée",
            if (s.mmap) "MMAP" else null,
            s.outputLatencyMs.takeIf { it > 0 }?.let { "estimée ${String.format(java.util.Locale.ROOT, "%.2f", it)} ms" },
        )
        "micro ${NativeEngine.inputDescription()} ; sortie ${out.joinToString(", ")}"
    }.getOrDefault("")

    override fun microAutorise(): Boolean? = runCatching {
        app.checkSelfPermission(android.Manifest.permission.RECORD_AUDIO) == android.content.pm.PackageManager.PERMISSION_GRANTED
    }.getOrNull()

    override fun sonAilleurs(): String? = SortieSon.lire(app)

    override fun volume(): Appli.Volume? = runCatching {
        val audio = app.getSystemService(android.media.AudioManager::class.java) ?: return@runCatching null
        val music = android.media.AudioManager.STREAM_MUSIC
        Appli.Volume(
            audio.getStreamVolume(music), audio.getStreamMaxVolume(music),
            silencieux = audio.ringerMode == android.media.AudioManager.RINGER_MODE_SILENT, muet = audio.isStreamMute(music),
        )
    }.getOrNull()

    override fun memoireMo(): Int? = runCatching {
        val info = android.os.Debug.MemoryInfo()
        android.os.Debug.getMemoryInfo(info)
        info.totalPss / 1024
    }.getOrNull()

    private val frames = java.util.concurrent.atomic.AtomicInteger()
    private val slowFrames = java.util.concurrent.atomic.AtomicInteger()
    private var frameListener: android.view.Window.OnFrameMetricsAvailableListener? = null
    private val frameThread by lazy { android.os.HandlerThread("BenStudio Test images").apply { start() } }

    override fun imagesDebut() = main.run {
        val a = tracker.studio ?: return@run
        frames.set(0)
        slowFrames.set(0)
        val l = android.view.Window.OnFrameMetricsAvailableListener { _, metrics, _ ->
            // Android vitals' slow frame: over 16 ms to draw.
            if (metrics.getMetric(android.view.FrameMetrics.FIRST_DRAW_FRAME) == 1L) return@OnFrameMetricsAvailableListener
            frames.incrementAndGet()
            if (metrics.getMetric(android.view.FrameMetrics.TOTAL_DURATION) > SLOW_FRAME_NS) slowFrames.incrementAndGet()
        }
        frameListener = l
        a.window.addOnFrameMetricsAvailableListener(l, android.os.Handler(frameThread.looper))
    }

    override fun imagesFin(): Pair<Int, Int>? = main.run {
        val l = frameListener ?: return@run null
        frameListener = null
        runCatching { tracker.studio?.window?.removeOnFrameMetricsAvailableListener(l) }
        frames.get() to slowFrames.get()
    }

    override fun orienter(couche: Boolean?) = main.run {
        tracker.studio?.requestedOrientation = when (couche) {
            true -> android.content.pm.ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
            false -> android.content.pm.ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
            null -> android.content.pm.ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        }
        Unit
    }

    override fun ecranAllume(): Boolean = app.getSystemService(android.os.PowerManager::class.java)?.isInteractive ?: true

    /** The app's own « Écran toujours allumé pendant la lecture » (on by default) before the robot turned it off. */
    @Volatile
    private var appKeptOn: Boolean? = null

    override fun garderEcran(on: Boolean) {
        // The app keeps the screen on while music plays: its setting off too, and back as it was.
        if (!on) {
            if (appKeptOn == null) appKeptOn = com.pocketstudio.app.settings.SettingsStore.state.value.keepScreenOn
            main.run { com.pocketstudio.app.settings.SettingsStore.update(app) { it.copy(keepScreenOn = false) } }
        } else {
            appKeptOn?.let { was -> main.run { com.pocketstudio.app.settings.SettingsStore.update(app) { it.copy(keepScreenOn = was) } } }
            appKeptOn = null
        }
        tracker.keepScreenOn = on
    }

    override fun arreterLecture() = main.run {
        val a = tracker.studio as? ComponentActivity ?: return@run
        ViewModelProvider(a)[RhythmViewModel::class.java].stop()
    }

    private companion object {
        const val SLOW_FRAME_NS = 16_700_000L
    }
}

/** A picture of the app's windows as they are on screen, half size, in JPEG. */
object Captures {
    fun windows(views: List<View>, file: File, scale: Float = 0.5f): Boolean = runCatching {
        val shown = views.filter { it.isAttachedToWindow && it.isShown && it.width > 0 && it.height > 0 }
        val base = shown.maxByOrNull { it.width.toLong() * it.height } ?: return false
        val origin = IntArray(2).also { base.getLocationOnScreen(it) }
        val bitmap = Bitmap.createBitmap((base.width * scale).toInt().coerceAtLeast(1), (base.height * scale).toInt().coerceAtLeast(1), Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.scale(scale, scale)
        // The windows in their order (the activity first, its dialogs and sheets over it).
        for (v in shown) {
            val at = IntArray(2).also { v.getLocationOnScreen(it) }
            canvas.save()
            canvas.translate((at[0] - origin[0]).toFloat(), (at[1] - origin[1]).toFloat())
            v.draw(canvas)
            canvas.restore()
        }
        file.parentFile?.mkdirs()
        file.outputStream().use { bitmap.compress(Bitmap.CompressFormat.JPEG, 70, it) }
        bitmap.recycle()
        file.length() > 0
    }.getOrDefault(false)
}

/** [Preparateur] on the phone: the essai éclair's own moves, the song made by the assistant and played. */
internal class Pose(private val essai: EssaiEclair, private val j: Journey) : Preparateur {
    override fun ouverture() { essai.ouverture() }

    override fun morceau(style: String) {
        essai.versCreer(style)
        j.createNow()
        j.await("guide_card_start.ready", 300_000)
        essai.lancerLecture()
        closeGuide()
    }

    override fun rejouer() {
        essai.auStudioPro()
        essai.lancerLecture()
        closeGuide()
    }

    override fun arreter() = essai.arreter()

    override fun ouvrirPads() {
        essai.auStudioPro()
        j.tap("tab_Live")
        j.await("live_screen")
    }

    override fun ouvrirBatterie(): String {
        essai.auStudioPro()
        j.tap("tab_Sons")
        runCatching { j.tap("sons_Rythme") }
        j.await("pad_0")
        return "pad_0"
    }

    override fun batterieOuverte(): Boolean = j.exists("pad_0")

    /** The Guide's panel over the song would hide what the question is about. */
    private fun closeGuide() {
        if (j.exists("guide_panel")) runCatching { j.tap("guide_bar") }
    }
}

/**
 * v37.6 (lot REMIX-FABLE-V376, D4/D5): the robot's finger over [InAppDriver]. Two things a finger does that the
 * driver alone did not: it brings a control into view through nested lists from the outside in (the Découpe's own
 * page holds the list of pieces: scrolled from the inside out against a clipped list, the page went too far and the
 * control left by the top), and it does not press what no finger could reach (a control clipped to nothing was
 * pressed at the window's corner, and the step went on as if touched).
 */
internal class Portee(
    private val d: InAppDriver,
    private val main: MainThread,
    private val windows: () -> List<View> = { WindowInspector.getGlobalWindowViews() },
) : JourneyDriver by d {
    /** Each list that holds [tag], from the outermost in, one move at a time, until nothing is left to move. */
    override fun scrollTo(tag: String) {
        // A text is found by the driver's own reading; its lists are not nested.
        if (tag.startsWith("texte:")) return d.scrollTo(tag)
        var from = 0
        repeat(PASSES) {
            val before = main.run { place(tag) } ?: return
            val moved = main.run { step(tag, from) }
            if (moved < 0) return
            // A list at its end moves nothing: the next one in has its turn; after a move, all are asked again.
            from = if (still(tag) == before) moved + 1 else 0
        }
    }

    /** No press on what is clipped to nothing: a finger could not reach it. */
    override fun click(tag: String) {
        reachable(tag)
        d.click(tag)
    }

    override fun longClick(tag: String) {
        reachable(tag)
        d.longClick(tag)
    }

    private fun reachable(tag: String) {
        val b = d.bornes(tag) ?: return
        if (b.width <= 0f || b.height <= 0f) {
            val why = "« $tag » est hors de l'écran (rogné par le bord d'une liste : un doigt ne l'atteindrait pas)"
            runCatching { d.note(why) }
            throw IllegalStateException(why)
        }
    }

    private fun node(tag: String): SemanticsNode? {
        val found = ArrayList<SemanticsNode>()
        fun visit(v: View) {
            if (v is ViewRootForTest) found += v.semanticsOwner.getAllSemanticsNodes(mergingEnabled = true).filter { it.config.getOrNull(SemanticsProperties.TestTag) == tag }
            if (v is ViewGroup) for (i in 0 until v.childCount) visit(v.getChildAt(i))
        }
        windows().filter { it.isAttachedToWindow && it.isShown }.forEach(::visit)
        return found.lastOrNull()
    }

    /** Where [tag] is, whole (its bounds are clipped while a list hides it), null: not on screen. */
    private fun place(tag: String): Rect? = node(tag)?.let { Rect(it.positionInRoot, Size(it.size.width.toFloat(), it.size.height.toFloat())) }

    /** One move: the outermost list that does not show [tag] whole scrolls by what it lacks. Lists before [from] are left alone. Gives the list moved, -1: nothing to move. */
    private fun step(tag: String, from: Int): Int {
        val node = node(tag) ?: return -1
        val target = Rect(node.positionInRoot, Size(node.size.width.toFloat(), node.size.height.toFloat()))
        val lists = generateSequence(node.parent) { it.parent }.filter { it.config.contains(SemanticsActions.ScrollBy) }.toList().asReversed()
        for ((i, list) in lists.withIndex()) {
            if (i < from) continue
            val view = list.boundsInRoot
            // A list clipped to nothing by the one around it says nothing of where it shows: the outer one moves first.
            if (view.width <= 0f || view.height <= 0f) continue
            val dx = InAppDriver.delta(target.left, target.right, view.left, view.right)
            val dy = InAppDriver.delta(target.top, target.bottom, view.top, view.bottom)
            if (dx == 0f && dy == 0f) continue
            val rx = list.config.getOrNull(SemanticsProperties.HorizontalScrollAxisRange)?.reverseScrolling == true
            val ry = list.config.getOrNull(SemanticsProperties.VerticalScrollAxisRange)?.reverseScrolling == true
            list.config.getOrNull(SemanticsActions.ScrollBy)?.action?.invoke(if (rx) -dx else dx, if (ry) -dy else dy)
            return i
        }
        return -1
    }

    /** Waits for the move to end (the lists glide): where [tag] is once it no longer moves. */
    private fun still(tag: String): Rect? {
        var last: Rect? = null
        var same = 0
        repeat(120) {
            main.pause(InAppDriver.FRAME_MS)
            val now = main.run { place(tag) }
            if (now != null && now == last) {
                if (++same >= InAppDriver.STILL_READS) return now
            } else {
                same = 0
            }
            last = now
        }
        return last
    }

    private companion object {
        /** Moves at most for one control: two nested lists ask for two or three. */
        const val PASSES = 8
    }
}
