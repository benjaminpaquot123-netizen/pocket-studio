package com.pocketstudio.bentest

import com.pocketstudio.app.journey.Journey
import com.pocketstudio.app.report.JsonText
import com.pocketstudio.model.allScenes
import com.pocketstudio.model.cellHasContent
import com.pocketstudio.model.liveColumns
import com.pocketstudio.model.songStepOf
import com.pocketstudio.model.EffectType
import java.io.File
import java.util.Locale
import kotlin.math.abs

/**
 * « Scénarios » : a few minutes of real use, by level (beginner, intermediate, pro), each scenario
 * with an oracle that reads one precise result: the engine's meters, the project in memory, the
 * project read back from the disk, the exported file. It stands in for a good part of a bench round:
 * the same gestures as a tester's seat, on the phone itself, with the true engine.
 *
 * Every scenario is a step of the run ([etapes]); the gestures are public, one by one, so that a
 * test can play them on the real screens.
 */
class Scenarios(
    private val j: Journey,
    private val sonde: Sonde,
    private val appli: Appli,
    private val carnet: Carnet,
    private val captures: File,
    private val ecran: () -> List<String> = { j.tagsMatching(Regex(".+")) },
    /** How long the beginner's new song is listened to, then the long listening for dropouts. */
    private val ecouteMs: Long = 20_000,
    private val decrochagesMs: Long = 30_000,
    /** How long the app may take to write a change on the disk (its saving is not immediate). */
    private val sauvegardeMs: Long = 20_000,
    /** How long the Live's ▶ may take to start the engine, or its second touch to stop it. */
    private val liveMs: Long = 10_000,
    /** How long the Live plays untouched (tour 9, C2: 30 s, it must not stop by itself). */
    private val liveEcouteMs: Long = 30_000,
    /** How long the song is listened to with its new effect. */
    private val effetEcouteMs: Long = 6_000,
    /** How long each style's new song is listened to, then the long playback, then the music with the studio behind another screen. */
    private val styleEcouteMs: Long = 10_000,
    private val longueMs: Long = 120_000,
    private val fondMs: Long = 8_000,
    /** Types [text] in the field tagged [tag] ([InAppDriver.saisir]); false: no such field (or not on the phone). */
    private val saisir: (String, String) -> Boolean = { _, _ -> false },
    /** Sets the slider tagged [tag] to a value ([InAppDriver.regler]); false: no such slider (or not on the phone). */
    private val regler: (String, Float) -> Boolean = { _, _ -> false },
    /** The pack played: [RAPIDE] (the first 31) or [COMPLET] (all of them). */
    private val paquet: String = COMPLET,
    /** The short listening of the full pack's scenarios (an effect, a tempo, a screen switched while playing). */
    private val courtMs: Long = 3_000,
    /** Scrolls the screen's lists back to their top ([InAppDriver.enHaut]): the Mix left scrolled down on the export settings. */
    private val enHaut: () -> Unit = {},
    /** The text of the node tagged [tag] ([InAppDriver.texte]); null: no such node (or not on the phone). */
    private val texte: (String) -> String? = { null },
    /** The font size (sp) of the node tagged [tag] ([InAppDriver.taillePolice]); null: no such node, no text. */
    private val taillePolice: (String) -> Float? = { null },
    /** Every text on screen, a node's place, a box ticked ([InAppDriver.textes], [InAppDriver.bornes], [InAppDriver.coche]). */
    private val textes: () -> List<String> = { emptyList() },
    private val bornes: (String) -> androidx.compose.ui.geometry.Rect? = { null },
    private val coche: (String) -> Boolean? = { null },
) {
    private val e = EssaiEclair(j, sonde, appli, carnet, captures, ecouteMs, ecran)
    private val t = ToutTester(j, sonde, appli, carnet, captures, ecouteMs, ecran)
    private val ts = ToutTester(j, sonde, appli, carnet, captures, styleEcouteMs, ecran)

    /** Tour 10's checks and new scenarios ([ScenariosTour10]); their delegated gestures come back to [travail]. */
    private val t10 = ScenariosTour10(
        j, sonde, carnet, ecran, texte,
        auStudio = { auStudio() }, auChoix = { e.allerAuChoix() }, jouer = { e.lancerLecture() }, arreter = { e.arreter() },
        retour = { appli.retour() }, orienter = { appli.orienter(it) },
        deleguer = { id, g -> (travail(Scenario(id, "", NIVEAU_MESURE, 0, geste = g)) ?: error("geste inconnu : $g"))() },
        textes = textes, bornes = bornes, coche = coche, saisir = saisir, projet = { appli.projet() },
        instantane = { appli.instantane() }, remettre = { appli.remettre(it) },
    )

    /** Each scenario's work (its gestures and its oracle), by its id. */
    private val travaux: Map<String, () -> String> = mapOf(
        DEBUTANT to { debutant() },
        ECRANS to { e.ecrans() },
        TEMPO to { tempo() },
        MUET to { muet() },
        ANNULER to { annulerRetablir() },
        PADS to { pads() },
        PROJET to { projet() },
        STRUCTURE to { structure() },
        DUPLIQUER to { dupliquer() },
        RENOMMER to { renommer() },
        SUPPRIMER to { supprimer() },
        SOLO to { solo() },
        REPRISE to { reprise() },
        ARRIERE_PLAN to { arrierePlan() },
        EFFETS to { effets() },
        EFFETS_PLUSIEURS to { effetsPlusieurs() },
        ANNULER_EFFET to { annulerEffet() },
        TEMPO_LECTURE to { tempoLecture() },
        ROTATION_LECTURE to { rotationLecture() },
        LIVE to { live() },
        EXPORT to { t.export("m4a") },
        EXPORT_WAV to { t.export("wav") },
        EXPORT_FLAC to { t.export("flac") },
        LATENCE to { t.latence() },
        DECROCHAGES to { decrochages() },
        LECTURE_LONGUE to { lectureLongue() },
        IMAGES to { t.images() },
        STYLE_TRANCE to { ts.style(STYLE_TRANCE, "trance") },
        STYLE_DUBSTEP to { ts.style(STYLE_DUBSTEP, "dubstep") },
        STYLE_DNB to { ts.style(STYLE_DNB, "dnb") },
        GUIDE to { t.guide("house") },
        P1_EXPORT_3X to { exportTroisFois() },
        P1_ANNULER_PAIRE to { annulerPaire() },
        P1_GRIS to { grisJamais() },
        P1_LUFS to { lufsDrop() },
        P1_COMPTEUR to { compteurArrete() },
        P1_NOMS_LIVE to { nomsLive() },
        P1_SONS to { enteteSons() },
        P1_PISTES to { pistesStructure() },
        P1_IMAGES to { t.images(P1_IMAGES) },
        P1_LATENCE to { t.latence(P1_LATENCE) },
        P2_AIDE to { aide() },
        P2_LIVE to { liveCompteur() },
        P2_STEMS to { stems() },
        V12_P1_MIX to { mixRetouche() },
        V12_P1_BOUCLE to { exportTrois(V12_P1_BOUCLE, null, "wav") },
        V12_P1_EXPORT_3X to { exportTrois(V12_P1_EXPORT_3X, "acid_techno", "m4a") },
        V12_P1_JOURNAL to { partieRetireeJournal() },
        V12_P1_ANNULER to { annulerRetablirPartie() },
        V12_P1_IMAGES to { t.images(V12_P1_IMAGES) },
        V12_P2_REGARDER to { tempoRegarder() },
        V12_P2_ALLER_RETOUR to { tempoAllerRetour() },
        V12_P2_MUET_SOLO to { muetSolo() },
        V12_P2_DUPLIQUER to { dupliquerDeux() },
        V12_P2_DOUBLE to { tempoDoubleMoitie() },
        V12_P2_WAV_FLAC to { exportWavFlac() },
    )

    /** The scenarios of [LISTE] without a work of their own (none: a test checks it). */
    internal fun sansTravail(): List<String> = TOUTES.filter { travail(it) == null }.map { it.id }

    fun etapes(): List<Etape> = liste(paquet).map { s ->
        etape(s.id, s.label, s.maxMs) { (travail(s) ?: error("scénario sans travail : ${s.id}"))() }
    }

    /** A scenario's work: its own ([travaux]), else the one its table line describes ([Scenario.geste]). */
    private fun travail(s: Scenario): (() -> String)? {
        t10.travail(s)?.let { return it }
        if (s.id.startsWith("v15_") && s.geste?.startsWith(ScenariosV15.PREFIXE) == true) {
            val recette = s.geste.removePrefix(ScenariosV15.PREFIXE)
            return { t10.jouerRecette(s.id, recette) }
        }
        if (s.id.startsWith("v16_") && s.geste?.startsWith(ScenariosV16.PREFIXE) == true) {
            val recette = s.geste.removePrefix(ScenariosV16.PREFIXE)
            return { t10.jouerRecette(s.id, recette) }
        }
        if (s.id.startsWith("v19_") && s.geste?.startsWith(ScenariosV19.PREFIXE) == true) {
            val recette = s.geste.removePrefix(ScenariosV19.PREFIXE)
            return { t10.jouerRecette(s.id, recette) }
        }
        if (s.id.startsWith("remix_") && s.geste?.startsWith(ScenariosRemix.PREFIXE) == true) {
            val recette = s.geste.removePrefix(ScenariosRemix.PREFIXE)
            return { t10.jouerRecette(s.id, recette) }
        }
        travaux[s.id]?.let { return it }
        val g = s.geste?.split(':') ?: return null
        val a = g.getOrNull(1).orEmpty()
        val id = s.id
        return when (g[0]) {
            "style" -> { { ts.style(id, a) } }
            "muet" -> a.toIntOrNull()?.let { ch -> { piste(id, ch) { bascule(id, "Muet", "sheet_mute", ch, { it.muets }, { it.muets }) } } }
            "solo" -> a.toIntOrNull()?.let { ch -> { piste(id, ch) { bascule(id, "Solo", "sheet_solo", ch, { it.solos }, { it.solos }) } } }
            "volume" -> a.toIntOrNull()?.let { ch -> { curseur(id, "Volume", "sheet_volume", ch, { it.volumes }, { it.volumes }) { v -> if (v > 0.6f) 0.4f else 0.9f } } }
            "pan" -> a.toIntOrNull()?.let { ch -> { curseur(id, "Panoramique", "sheet_pan", ch, { it.pans }, { it.pans }) { v -> if (v > 0f) -0.5f else 0.5f } } }
            "effet" -> { { effet(id, a) } }
            "tempo" -> { { tempoExtreme(id, haut = a != "bas", enJouant = a == "haut_lecture") } }
            "export" -> g.getOrNull(2)?.let { format -> { ts.style(id, a) + " ; " + t.export(format, id) } }
            "montee" -> { { montee(id, a) } }
            "partie" -> g.getOrNull(2)?.toIntOrNull()?.let { delta -> { partie(id, a, delta) } }
            "pad" -> a.toIntOrNull()?.let { i -> { toucherPad(id, i) } }
            "ecrans" -> ECRANS_LECTURE[a]?.let { tabs -> { lectureEcrans(id, tabs) } }
            "repetition" -> when (a) {
                "jouer" -> { { jouerArreter(id) } }
                "fond" -> { { fondReprise(id) } }
                "partie" -> { { changerPartie(id) } }
                "quitter" -> { { quitterEnJouant(id) } }
                else -> null
            }
            "guide" -> { { t.guide(a) } }
            "relance" -> { { relanceStyle(id, a) } }
            else -> null
        }
    }

    /**
     * A step that starts from the studio whatever the one before left ([remiseAZero]), and whose failure
     * leaves what the robot saw in the logbook.
     */
    private fun etape(name: String, label: String, maxMs: Long, work: () -> String) = Etape(name, label, maxMs) { deadline ->
        val text = try {
            carnet.add(Carnet.NOTE, name, "$PAQUET;$paquet")
            son(name)
            remiseAZero(name)
            work()
        } catch (t: Throwable) {
            e.noterEcran(name)
            indices(name)
            throw t
        }
        // A failure by a measure (a red threshold) or by the time: the same clues as when the robot gets lost.
        if (rouge(name) || System.currentTimeMillis() > deadline) indices(name)
        text
    }

    /**
     * The app died in [step] (noted as a crash by [Passage], the run picked up): its clues. Those the robot
     * took as the app died ([Robot]'s crash guard writes them under the same names) are kept, else the screen
     * as it is now.
     */
    fun apresPlantage(step: String) {
        val picture = File(captures, "echec-$step.jpg")
        val list = File(captures, "echec-$step-tags.txt")
        if (list.isFile) carnet.add(Carnet.NOTE, step, "$INDICE;capture=" + (if (picture.isFile) "captures/${picture.name}" else "") + ";tags=captures/${list.name}")
        else indices(step)
    }

    /** [step] has a red light since it last began. */
    private fun rouge(step: String): Boolean {
        val lines = carnet.lines()
        val from = lines.indexOfLast { it.step == step && it.kind == Carnet.DEBUT }.coerceAtLeast(0)
        return lines.drop(from).any { it.step == step && it.kind == Carnet.FEU && Feu.of(it.text.substringBefore(';')) == Feu.ROUGE }
    }

    /**
     * The phone's sound as the scenario begins (« Son : coupé / allumé » at the head of resume.md). A run with the
     * sound cut is a normal one: only the measures through the speaker are « non mesuré (son coupé) ».
     */
    private fun son(step: String) {
        val v = runCatching { appli.volume() }.getOrNull() ?: return
        carnet.add(Carnet.NOTE, step, "$SON;" + (if (v.coupe()) SON_COUPE else SON_ALLUME) + ";" + v.text())
    }

    /**
     * The clues of a failure, in the report's zip: a picture of the screen and every tag on it (the known
     * markers first), with where the robot was by Android ([Appli.studioDevant]); their paths in a note.
     */
    private fun indices(step: String) {
        val picture = File(captures, "echec-$step.jpg")
        val list = File(captures, "echec-$step-tags.txt")
        val shot = runCatching { captures.mkdirs(); appli.capture(picture) && picture.isFile }.getOrDefault(false)
        val written = runCatching {
            val all = ecran().distinct()
            val known = all.filter { it in EssaiEclair.REPERES }
            val devant = when (appli.studioDevant()) { true -> "oui"; false -> "non"; null -> "inconnu" }
            list.writeText(
                buildString {
                    appendLine("studio devant : $devant")
                    appendLine("repères : " + known.ifEmpty { listOf("aucun") }.joinToString(", "))
                    appendLine("tags à l'écran (${all.size}) :")
                    (known + (all - known.toSet())).forEach { appendLine(it) }
                },
            )
        }.isSuccess
        carnet.add(
            Carnet.NOTE, step,
            "$INDICE;capture=" + (if (shot) "captures/${picture.name}" else "") + ";tags=" + (if (written) "captures/${list.name}" else ""),
        )
    }

    private fun feu(step: String, f: Pair<Feu, String>) = carnet.add(Carnet.FEU, step, f.first.mot + ";" + f.second)

    /** A listening's light, and the red thresholds it passed (value read against threshold) for the clues. */
    private fun feuEcoute(step: String, b: Ecoute.Bilan) {
        feu(step, Feux.style(b))
        Feux.depasses(b).forEach { carnet.add(Carnet.NOTE, step, "${ToutTester.SEUIL};$it") }
    }

    /** The numbers a scenario leaves for scenarios.json (« bilan;k=v;… »). */
    private fun bilan(step: String, vararg fields: Pair<String, Any?>) =
        carnet.add(Carnet.MESURE, step, "bilan;" + fields.joinToString(";") { (k, v) -> "$k=${v ?: ""}" })

    private fun ecoute(step: String, b: Ecoute.Bilan) = bilan(
        step, "decrochages" to b.xruns, "pire_bloc" to fmt(b.cpuWorst), "plus_long_ecart" to fmt(b.gapWorst), "charge_moyenne" to fmt(b.cpuMean),
        "crete" to fmt(b.peakMax), "secondes" to b.reads / Ecoute.READS_PER_SECOND, "alertes" to b.alertes.size,
    )

    /**
     * Touches [tag] and waits for [done]; when nothing happened and [tag] is still there, the touch was lost (the phone
     * dropped it, report 0.22.1-3): one more touch, written in the notebook. Only for gestures that change the project
     * by exactly one step, so a second touch never doubles a touch that worked: [done] is read first.
     */
    private fun toucherJusqua(tag: String, quoi: String, rouvrir: (() -> Unit)? = null, done: () -> Boolean) {
        j.tap(tag)
        if (attendre(2_500, done)) return
        if (!j.exists(tag)) {
            // The touch closed the sheet with nothing done (report 0.22.1-6): written, the sheet opened again, one more touch.
            carnet.add(Carnet.NOTE, "", "$quoi : le toucher sur « $tag » n'a rien fait et le bouton a disparu, essai 2")
            if (rouvrir == null) return
            runCatching { rouvrir() }
            if (done() || !attendre(2_000) { j.exists(tag) }) return
        } else {
            carnet.add(Carnet.NOTE, "", "$quoi : le toucher sur « $tag » n'a rien fait, essai 2")
        }
        j.tap(tag)
    }

    /**
     * « Retirer » ([tag]: part_remove_N) asks first (CS-7): the touch, then its « Retirer la partie du morceau »
     * (part_remove_confirm_N), each tried once more when lost as [toucherJusqua] does. No question: the oracle after says the red.
     */
    private fun retirerConfirme(tag: String, quoi: String, rouvrir: () -> Unit, done: () -> Boolean) {
        val confirm = tag.replace("part_remove_", "part_remove_confirm_")
        toucherJusqua(tag, quoi, rouvrir) { done() || j.exists(confirm) }
        if (done() || !attendre(2_000) { j.exists(confirm) }) return
        toucherJusqua(confirm, quoi, done = done)
    }

    private fun attendre(ms: Long, ok: () -> Boolean): Boolean {
        val end = System.currentTimeMillis() + ms
        while (true) {
            if (ok()) return true
            if (System.currentTimeMillis() >= end) return false
            j.idle(250)
        }
    }

    /**
     * A sheet a failed scenario left open (the part's, the strip's) is closed before the next one:
     * the robot does not touch under another window, and one red must not make three.
     */
    private fun fermerFeuilles() {
        // « Insérer après la partie N » left open covers the whole studio (2026-11-22: 15 scenarios failed under it).
        if (j.tagsMatching(PICK).isNotEmpty()) runCatching { j.tap("texte:Annuler"); attendre(3_000) { j.tagsMatching(PICK).isEmpty() } }
        for (sheet in listOf("part_sheet", "strip_sheet")) {
            if (j.exists(sheet)) runCatching { j.tap("${sheet}_close"); j.awaitGone(sheet, 5_000) }
        }
        if (j.exists("tempo_sheet")) runCatching { j.tap("tempo_close"); j.awaitGone("tempo_sheet", 5_000) }
        if (j.exists(BARRE_NOM)) runCatching { j.tap("rename_project_cancel"); j.awaitGone(BARRE_NOM, 5_000) }
        runCatching { mixEnHaut() }
    }

    /**
     * The Mix left scrolled down on its export card hides every strip's « ⋯ » (report 0.22.1-5: three
     * « la feuille ne s'ouvre pas » under the export panel): written, then another tab and the Mix again,
     * which brings it back at the top.
     */
    private fun mixEnHaut() {
        // On the phone every node stays in the tree when scrolled away (a plain verticalScroll): no tag tells whether the
        // export card covers the strips, so the Mix is always brought back to its top.
        if (!j.exists("mixer")) return
        carnet.add(Carnet.NOTE, "", "retour en haut du Mix (la carte d'export peut couvrir les pistes)")
        j.tap("tab_Structure")
        j.idle(300)
        j.tap("tab_Mix")
        attendre(3_000) { j.tagsMatching(STRIP_MORE).isNotEmpty() }
    }

    /**
     * The studio's main screen in front before each scenario, whatever the one before left. The robot knows
     * where it is by the [Tracker] (the studio's activity resumed or not: [Appli.studioDevant]) and by the
     * screen's markers: BenStudio Test's own screen in front (a run started there, the phone's first run of
     * 2026-11-22: 9 scenarios waiting for a tab_Structure that was never opened), a sheet or the assistant
     * over the song, a full-screen view hiding the bar (Android's « retour »).
     */
    private fun remiseAZero(step: String) {
        repeat(ESSAIS_REMISE) { essai ->
            val tags = ecran()
            val devant = appli.studioDevant() ?: tags.any { !it.startsWith("bentest_") }
            if (!devant) {
                carnet.add(Carnet.NOTE, step, "remise à zéro : le studio n'est pas devant, il est rouvert")
                appli.ouvrirStudio()
                runCatching { j.awaitAny("intro", "welcome", "launch", "projects", "wizard", *EssaiEclair.STUDIO, timeoutMs = 30_000) }
                runCatching { j.awaitGone("intro", 60_000) }
            }
            runCatching { fermerFeuilles() }
            runCatching { e.fermerAssistant() }
            if (PRET.any { j.exists(it) }) return
            if (essai < ESSAIS_REMISE - 1) {
                carnet.add(Carnet.NOTE, step, "remise à zéro : ni barre ni accueil à l'écran, « retour »")
                appli.retour()
                j.idle(800)
            }
        }
        error("remise à zéro : l'écran principal ne revient pas après $ESSAIS_REMISE essais")
    }

    /** The open song with the Pro tabs, no sheet over it. */
    private fun auStudio() {
        fermerFeuilles()
        e.auStudioPro()
    }

    /**
     * Report 0.22.1-9: the phone's song had no part at all, so part [PARTIE]'s « ⋯ » was nowhere (« annuler_retablir »
     * failed on « part_menu_1 »). The parts a scenario on part [PARTIE] needs are first added with Structure's « + »
     * buttons, and said in the logbook.
     */
    private fun partiesPretes() {
        val avant = lu().parties
        if (avant > PARTIE) return
        j.tap("tab_Structure")
        while (lu().parties <= PARTIE) {
            // Pro shows the parts' list on an empty song, the timeline as soon as it has one part: the list again each time.
            if (!j.exists("song_add")) {
                j.tap("structure_parts")
                j.awaitGone("timeline_screen")
            }
            j.await("song_add")
            val n = lu().parties
            val tag = j.tagsMatching(AJOUT_PARTIE).minByOrNull { it.removePrefix("add_part_").toInt() } ?: "add_part_new_empty"
            j.tap(tag)
            check(attendre(5_000) { lu().parties > n }) { "le morceau n'a que $n partie(s) et « $tag » n'en ajoute pas" }
        }
        carnet.add(Carnet.NOTE, "", "le morceau n'avait que $avant partie(s) : ${lu().parties - avant} ajoutée(s) par Structure avant le geste")
    }

    private val AJOUT_PARTIE = Regex("add_part_\\d+")

    private fun lu(): ProjetVu = appli.projet() ?: error("le projet ouvert ne se lit pas")

    /** Waits until the project on the disk says [ok]; the last one read (null: no file). */
    private fun surDisque(ok: (ProjetVu.Disque) -> Boolean): ProjetVu.Disque? {
        var d: ProjetVu.Disque? = null
        attendre(sauvegardeMs) { d = appli.projet()?.disque; d?.let(ok) == true }
        return d
    }

    /** Beginner: a song by the assistant, ▶, and sound comes out (no silence, no NaN, it keeps playing). */
    fun debutant(): String {
        val text = t.style(DEBUTANT, STYLE)
        return "morceau $STYLE par l'assistant ; $text"
    }

    /**
     * Intermediate: the song is kept without a « save » button. Oracle: the project read back from
     * the disk has the open one's name and parts, « Mes projets » lists it, and « Continuer » comes
     * back to the same project.
     */
    fun projet(): String {
        auStudio()
        val p = lu()
        val d = surDisque { it.nom == p.nom && it.parties == p.parties }
        check(d != null) { "aucun fichier de projet sur le disque pour « ${p.nom} » après ${sauvegardeMs / 1000} s" }
        check(d.nom == p.nom && d.parties == p.parties) { "le disque n'a pas le morceau ouvert : « ${d.nom} », ${d.parties} parties (ouvert : « ${p.nom} », ${p.parties} parties)" }
        if (!j.exists("top_projects")) j.tap("tab_Structure")
        j.tap("top_projects")
        j.await("projects")
        val listed = runCatching { j.await("project_${p.id}", 5_000) }.isSuccess
        // The list is lazy: with more projects than the screen shows, a row out of sight has no node,
        // so its absence proves nothing. Red only when the whole list is on screen.
        val rows = j.tagsMatching(Regex("project_.+")).size
        val hidden = !listed && rows >= LISTE_PLEINE
        j.tap("projects_back")
        j.tap("launch_continue")
        j.awaitAny(*EssaiEclair.STUDIO, timeoutMs = 30_000)
        check(listed || hidden) { "« ${p.nom} » n'est pas dans Mes projets" }
        val back = lu()
        check(back.id == p.id && back.parties == p.parties) { "« Continuer » ne rouvre pas le même morceau : « ${back.nom} », ${back.parties} parties" }
        bilan(PROJET, "parties" to p.parties, "sur_disque" to true)
        val list = if (listed) "dans Mes projets" else "pas vu dans Mes projets (liste plus longue que l'écran, non vérifié)"
        return "« ${p.nom} » relu sur le disque (${d.parties} parties), $list, rouvert par « Continuer »"
    }

    /** Intermediate: Structure › a part's « ⋯ » › « Break 4 mesures ». Oracle: one part more in the song, and on the disk. */
    fun structure(): String {
        auStudio()
        partiesPretes()
        val before = lu().parties
        j.tap("tab_Structure")
        try {
            j.partIntent(PARTIE, "part_break_4")
        } finally {
            fermerFeuilles()
        }
        check(attendre(5_000) { lu().parties == before + 1 }) { "le break ne s'ajoute pas au morceau : ${lu().parties} parties (avant : $before)" }
        val d = surDisque { it.parties == before + 1 }
        check(d?.parties == before + 1) { "le break n'est pas enregistré : ${d?.parties ?: "aucun fichier"} parties sur le disque (attendu : ${before + 1})" }
        bilan(STRUCTURE, "parties_avant" to before, "parties_apres" to before + 1)
        return "break ajouté après la partie ${PARTIE + 1} : $before parties, puis ${before + 1}, enregistré"
    }

    /**
     * Pro: Mix › a strip's « ⋯ » › « Ajouter un effet » › Égaliseur. Oracle: one equaliser more on that
     * strip in the project, the same on the disk, and the song still sounds (no silence, no NaN).
     */
    fun effets(): String {
        auStudio()
        val before = lu().effets
        // The first strip with room for one more effect (the assistant's songs come with some).
        val ch = (0 until minOf(before.size, PISTES)).firstOrNull { before[it].size < ProjetVu.EFFETS_MAX }
            ?: return nonMesure(EFFETS, "aucune des $PISTES premières pistes n'a de place libre")
        fun n(p: List<List<String>>) = p.getOrNull(ch).orEmpty().count { it == EFFET }
        j.tap("tab_Mix")
        j.await("mixer")
        val chips = Regex("fx_chip_${ch}_\\d+")
        val added: Boolean
        val chip: Boolean
        try {
            ouvrirBandeau(ch)
            // The strip already shows the effects it came with: one chip more, not « a chip ».
            val shown = j.tagsMatching(chips).size
            try {
                ouvrirChoixEffets(ch, EFFETS)
            } catch (x: ChoixEffetsFerme) {
                return nonMesure(EFFETS, x.message.orEmpty())
            }
            toucherJusqua("fx_pick_${ch}_$EFFET", EFFET) { n(lu().effets) == n(before) + 1 }
            added = attendre(5_000) { n(lu().effets) == n(before) + 1 }
            chip = attendre(5_000) { j.tagsMatching(chips).size == shown + 1 }
            // The list closed, then the sheet: the studio as a user leaves it.
            runCatching { if (j.exists("fx_picker_$ch")) j.tap("fx_add_$ch") }
        } finally {
            fermerFeuilles()
        }
        check(added) { "l'effet ne s'ajoute pas à la piste ${ch + 1} : ${lu().effets.getOrNull(ch).orEmpty().ifEmpty { listOf("aucun") }.joinToString(", ")}" }
        check(chip) { "l'effet est dans le projet mais la piste ${ch + 1} ne le montre pas" }
        val d = surDisque { n(it.effets) == n(before) + 1 }
        check(d != null && n(d.effets) == n(before) + 1) { "l'effet n'est pas enregistré sur le disque (piste ${ch + 1})" }
        val by = e.lancerLecture()
        val b = t.ecouter(EFFETS, effetEcouteMs)
        e.arreter()
        ecoute(EFFETS, b)
        feuEcoute(EFFETS, b)
        val undone = retirer(ch, before[ch].sorted(), 1)
        check(!b.nonFinite) { "valeur invalide (NaN) dans le son avec l'effet" }
        check(b.secondes.any { it.peakDb > Ecoute.SILENCE_DB }) { "silence avec l'effet : ${b.text()}" }
        if (undone == null) return nonMesure(EFFETS, LAISSE)
        check(undone) { "l'effet reste sur la piste ${ch + 1} : « Annuler » ne l'a pas retiré (${lu().effets[ch].joinToString(", ")})" }
        return "égaliseur ajouté à la piste ${ch + 1}, enregistré ; lecture par $by : ${b.text()} ; retiré par « Annuler »"
    }

    /** Pro: the Live, its ▶, then its ▶ again. Oracle: the engine plays and sound comes out, then it stops. */
    fun live(): String {
        auStudio()
        e.arreter()
        j.tap("tab_Live")
        j.await("live_screen")
        j.tap("live_play")
        val started = attendre(liveMs) { sonde.lire().playing }
        var peak = 0f
        val heard = started && attendre(liveMs) { peak = maxOf(peak, sonde.lire().peak); peak > EssaiEclair.NIVEAU_MIN }
        val b = if (heard) t.ecouter(LIVE, liveEcouteMs) else null
        // Still playing when the robot comes back: only then is the stop the robot's own.
        val still = sonde.lire().playing
        if (still) runCatching { j.tap("live_play") }
        val stopped = attendre(liveMs) { !sonde.lire().playing }
        // Out of the Live whatever happened: the next scenario starts from the song.
        runCatching { j.tap("tab_Structure") }
        check(started) { "le Live ne démarre pas : ▶ touché, le moteur ne joue pas" }
        check(heard) { "le Live joue mais aucun son ne sort : crête ${fmt(peak)}" }
        checkNotNull(b)
        ecoute(LIVE, b)
        feuEcoute(LIVE, b)
        check(still && b.playing == b.reads) {
            "le Live s'arrête tout seul après ${b.playing / Ecoute.READS_PER_SECOND} s sur ${liveEcouteMs / 1000} : le moteur a cessé de jouer avant que le robot touche ▶ (${b.text()})"
        }
        check(stopped) { "le Live ne s'arrête pas : ▶ touché une seconde fois, le moteur joue encore" }
        check(!b.nonFinite) { "valeur invalide (NaN) dans le son du Live" }
        return "le Live joue ${liveEcouteMs / 1000} s sans s'arrêter (${b.text()}), puis le robot l'arrête"
    }

    /** The song played [decrochagesMs]: no dropout, the worst block and the longest gap inside the thresholds. */
    fun decrochages(): String = lecture(DECROCHAGES, decrochagesMs)

    /** The song played [longueMs] (2 min) without a stop: the same oracle as [decrochages], over a long time. */
    fun lectureLongue(): String = lecture(LECTURE_LONGUE, longueMs)

    private fun lecture(step: String, ms: Long): String {
        auStudio()
        // v21: a 12 s song listened to 2 min stops at its end, which is no fault: shorter than the listening, it plays
        // its part in a loop (« Boucler la partie »), put back after.
        val duree = lu().dureeS
        val court = duree > 0 && duree * 1000 < ms
        val boucle = court && j.exists(BOUCLE) && runCatching { j.tap(BOUCLE) }.isSuccess
        if (court) carnet.add(Carnet.NOTE, step, "le morceau dure ${fmt(duree)} s, moins que les ${ms / 1000} s d'écoute : " + if (boucle) "lecture en boucle (« Boucler la partie »)" else "pas de bouton « Boucler la partie »")
        val by: String
        val b: Ecoute.Bilan
        try {
            by = e.lancerLecture()
            b = t.ecouter(step, ms)
        } finally {
            e.arreter()
            if (boucle) runCatching { j.tap(BOUCLE) }
        }
        ecoute(step, b)
        feuEcoute(step, b)
        check(b.reads > 0) { "aucune mesure" }
        if (court && b.playing * 2 < b.reads) {
            return nonMesure(step, "le morceau ne dure que ${fmt(duree)} s, moins que les ${ms / 1000} s d'écoute, et la lecture s'est arrêtée à sa fin" + if (boucle) " malgré « Boucler la partie »" else " (pas de bouton « Boucler la partie »)")
        }
        check(b.playing * 2 >= b.reads) { "la lecture s'est arrêtée toute seule : ${b.text()}" }
        check(!b.nonFinite) { "valeur invalide (NaN) dans le son" }
        return "lecture par $by : ${b.text()}"
    }

    // --- The scenarios added on 2026-11-22 -------------------------------------------------------------

    // --- BenStudio Test v12, partie 1: each fix since v11 not yet seen by a tester -------------------------

    /**
     * v11 report: the Mix left scrolled down on its export card hid every strip. Oracle: the export card scrolled into
     * view (the strips gone off the screen), the Mix tab touched again, with no other tab between: strip 1's « ⋯ » is
     * on the screen again within [RETOUR_MS].
     */
    private fun mixRetouche(): String {
        val step = V12_P1_MIX
        auStudio()
        e.arreter()
        j.tap("tab_Mix")
        j.await("mixer")
        j.tap("export_what_Loop")
        j.idle(500)
        val cache = STRIP_0 !in ecran()
        if (!cache) return nonMesure(step, "le Mix tient à l'écran : la carte d'export ne cache pas les pistes ici")
        j.tap("tab_Mix")
        val revenu = attendre(RETOUR_MS) { STRIP_0 in ecran() }
        bilan(step, "pistes_cachees_avant" to cache, "pistes_revenues" to revenu)
        check(revenu) { "Mix retouché : les pistes restent sous la carte d'export (pas de « ⋯ » de la piste 1 à l'écran)" }
        return "carte d'export en vue, Mix retouché : les pistes reviennent en haut"
    }

    /**
     * Three exports of the loop in a row while the song plays, the export card's choice read back after each one.
     * Oracle: each export says « Loop » and the three files read back are one ([memesFichiers]). [style]: a new song
     * of that style first (null: the open song).
     */
    private fun exportTrois(step: String, style: String?, format: String): String {
        if (style != null) ts.style(step, style)
        val lus = ArrayList<Relecture.Relu>()
        val quois = ArrayList<String?>()
        try {
            repeat(3) { i ->
                e.lancerLecture()
                t.export(format, step)
                val r = t.dernier?.second ?: error("export ${i + 1} illisible")
                val v = appli.export()
                lus += r
                quois += v.quoi
                bilan(step, "quoi_${i + 1}" to v.quoi, "secondes_${i + 1}" to fmt(r.secondes), "attendu_${i + 1}" to v.seconds?.let(::fmt), "crete_${i + 1}" to fmt(r.creteDbtp))
            }
        } finally {
            runCatching { e.arreter() }
        }
        val dureeEcart = lus.maxOf { it.secondes } - lus.minOf { it.secondes }
        val creteEcart = lus.maxOf { it.creteDbtp } - lus.minOf { it.creteDbtp }
        bilan(step, "ecart_s" to fmt(dureeEcart), "ecart_db" to fmt(creteEcart))
        val ok = memesFichiers(lus)
        val boucle = quois.all { it == null || it == "Loop" }
        // Each export already wrote its own light: a GRIS « non mesuré » may not follow them, the unread choice is a note.
        if (quois.all { it == null }) carnet.add(Carnet.NOTE, step, "le choix de l'export (boucle ou morceau) ne se lit pas ici : seuls les fichiers sont comparés")
        feu(step, (if (ok && boucle) Feu.VERT else Feu.ROUGE) to listOfNotNull("trois exports différents".takeIf { !ok }, "pas la boucle".takeIf { !boucle }).joinToString(", "))
        check(boucle) { "l'export n'est pas resté sur « La partie en boucle » : ${quois.joinToString { it ?: "?" }}" }
        check(ok) { "trois exports en jouant, trois fichiers différents : durées ${lus.joinToString { fmt(it.secondes) }} s, crêtes ${lus.joinToString { fmt(it.creteDbtp) }} dBTP" }
        return "exporté 3 fois en jouant, la boucle à chaque fois : même durée (écart ${fmt(dureeEcart)} s), même crête (écart ${fmt(creteEcart)} dB)"
    }

    /**
     * v11: removing a part wrote nothing in the app's journal. Oracle: part [PARTIE] + 1 removed, a new line
     * « Partie N retirée (A parties → B) » in the journal with N, A and B the true ones; then « Annuler ».
     */
    private fun partieRetireeJournal(): String {
        val step = V12_P1_JOURNAL
        auStudio()
        partiesPretes()
        val before = lu().parties
        val avant = appli.journalFin(JOURNAL_LIGNES)
        val deja = RETIREE.findAll(avant).count()
        // The journal's last line before the gesture: a new line is one after it (the window of the last lines may have slid).
        val queue = avant.lines().lastOrNull { it.isNotBlank() }.orEmpty()
        val there = retirerPartie(step, before)
        if (!there) return nonMesure(step, "pas de « $RETIRER » dans la feuille de la partie ${PARTIE + 1}")
        val moins = attendre(5_000) { lu().parties == before - 1 }
        var m: MatchResult? = null
        var journal = ""
        if (moins) attendre(3_000) {
            journal = appli.journalFin(JOURNAL_LIGNES)
            val tous = RETIREE.findAll(journal).toList()
            val apres = if (queue.isEmpty()) -1 else journal.lastIndexOf(queue)
            m = if (apres >= 0) tous.lastOrNull { it.range.first > apres } else tous.takeIf { it.size > deja }?.last()
            m != null
        }
        val apresRetrait = lu().parties
        if (apresRetrait < before && annuler() != null) runCatching { toucherAnnuler(); attendre(5_000) { lu().parties == before } }
        check(moins) { "${lu().parties} parties après « Retirer » (avant : $before, attendu : ${before - 1})" }
        val g = m?.groupValues
        bilan(step, "ligne" to m?.value?.replace(';', ','), "parties_avant" to before, "parties_apres" to apresRetrait)
        if (m == null && journal.isEmpty()) return nonMesure(step, "le journal de l'appli ne se lit pas ici")
        check(g != null) { "pas de ligne « Partie ${PARTIE + 1} retirée » dans le journal après le geste" }
        val attendu = Triple(PARTIE + 1, before, before - 1)
        val vu = Triple(g[1].toInt(), g[2].toInt(), g[3].toInt())
        check(vu == attendu) { "le journal dit « ${m!!.value} » (attendu : Partie ${attendu.first} retirée (${attendu.second} parties → ${attendu.third}))" }
        return "« ${m!!.value} » dans le journal, puis remis par « Annuler »"
    }

    /** Structure › part [PARTIE]'s « ⋯ » › « Retirer »; false: no such button. */
    private fun retirerPartie(step: String, before: Int): Boolean {
        j.tap("tab_Structure")
        try {
            j.openPartSheet(PARTIE)
            if (!attendre(2_000) { j.exists(RETIRER) }) return false
            retirerConfirme(RETIRER, step, rouvrir = { j.openPartSheet(PARTIE) }) { lu().parties == before - 1 }
            return true
        } finally {
            fermerFeuilles()
        }
    }

    /**
     * v11: ↶/↷ after a part removed. Oracle: one part less, ↶ gives it back, ↷ takes it again (project and disk);
     * then ↶ to leave the song as it was.
     */
    private fun annulerRetablirPartie(): String {
        val step = V12_P1_ANNULER
        auStudio()
        partiesPretes()
        e.arreter()
        val before = lu().parties
        if (annuler() == null) return nonMesure(step, "pas de bouton « Annuler » dans la barre (réglage de l'appli)")
        if (!retirerPartie(step, before)) return nonMesure(step, "pas de « $RETIRER » dans la feuille de la partie ${PARTIE + 1}")
        check(attendre(5_000) { lu().parties == before - 1 }) { "${lu().parties} parties après « Retirer » (attendu : ${before - 1})" }
        toucherAnnuler()
        val rendu = attendre(5_000) { lu().parties == before }
        check(rendu) { "« Annuler » ne rend pas la partie : ${lu().parties} parties (attendu : $before)" }
        val retablir = runCatching { j.awaitEnabled("top_redo", "thumb_redo", timeoutMs = 5_000) }.getOrNull()
        check(retablir != null) { "« Rétablir » reste grisé après « Annuler »" }
        j.tap(retablir)
        val repris = attendre(5_000) { lu().parties == before - 1 }
        val apresRetablir = lu().parties
        val d = if (repris) surDisque { it.parties == before - 1 } else null
        if (lu().parties < before) runCatching { toucherAnnuler(); attendre(5_000) { lu().parties == before } }
        bilan(step, "parties_avant" to before, "apres_annuler" to before, "apres_retablir" to apresRetablir, "disque" to d?.parties)
        check(repris) { "« Rétablir » ne retire pas de nouveau la partie : ${lu().parties} parties (attendu : ${before - 1})" }
        check(d?.parties == before - 1) { "après « Rétablir », ${d?.parties ?: "aucun fichier"} parties sur le disque (attendu : ${before - 1})" }
        return "partie retirée ($before → ${before - 1}), rendue par ↶ ($before), reprise par ↷ (${before - 1}, enregistré), remise par ↶"
    }

    // --- BenStudio Test v12, partie 2: new zones, every level -------------------------------------------

    /** Curious: the tempo's sheet opened, looked at, closed. Oracle: the sheet shown then gone, the tempo unchanged (project, disk). */
    private fun tempoRegarder(): String {
        val step = V12_P2_REGARDER
        auStudio()
        val before = lu().tempo
        try {
            ouvrirTempo()
            j.idle(1_000)
        } finally {
            fermerFeuilles()
        }
        val ferme = attendre(3_000) { !j.exists("tempo_sheet") }
        val d = surDisque { abs(it.tempo - before) < 0.01 }
        bilan(step, "tempo_avant" to fmt(before), "tempo_apres" to fmt(lu().tempo), "disque" to d?.tempo?.let(::fmt))
        check(ferme) { "la feuille du tempo reste ouverte après « Fermer »" }
        check(abs(lu().tempo - before) < 0.01) { "regarder le tempo l'a changé : ${fmt(lu().tempo)} bpm (avant : ${fmt(before)})" }
        check(d != null) { "le tempo sur le disque n'est plus ${fmt(before)} bpm" }
        return "feuille du tempo ouverte puis fermée, tempo intact (${fmt(before)} bpm)"
    }

    /** Motivated beginner: « + » [FOIS_ALLER] times, then « − » as many. Oracle: up each time, then exactly back, on the disk too. */
    private fun tempoAllerRetour(): String {
        val step = V12_P2_ALLER_RETOUR
        auStudio()
        val before = lu().tempo
        var haut = before
        var montes = 0
        try {
            ouvrirTempo()
            repeat(FOIS_ALLER) {
                val t0 = lu().tempo
                toucherJusqua("tempo_plus", step) { lu().tempo > t0 + 0.01 }
                if (attendre(2_000) { lu().tempo > t0 + 0.01 }) montes++
            }
            haut = tempoPose()
            // As many « − » as the tempo went up, so a lost touch never leaves the song lower than it was.
            repeat(montes) {
                val t0 = lu().tempo
                toucherJusqua("tempo_minus", step) { lu().tempo < t0 - 0.01 }
                attendre(2_000) { lu().tempo < t0 - 0.01 }
            }
        } finally {
            fermerFeuilles()
        }
        val revenu = attendre(3_000) { abs(lu().tempo - before) < 0.01 }
        val d = if (revenu) surDisque { abs(it.tempo - before) < 0.01 } else null
        bilan(step, "tempo_avant" to fmt(before), "tempo_haut" to fmt(haut), "tempo_apres" to fmt(lu().tempo), "montees" to montes)
        check(montes == FOIS_ALLER) { "« + » touché $FOIS_ALLER fois, le tempo n'est monté que $montes fois (${fmt(before)} puis ${fmt(haut)} bpm)" }
        check(revenu) { "après autant de « − », le tempo est ${fmt(lu().tempo)} bpm (attendu : ${fmt(before)})" }
        check(d != null) { "le tempo revenu (${fmt(before)} bpm) n'est pas enregistré sur le disque" }
        return "tempo ${fmt(before)} → ${fmt(haut)} → ${fmt(lu().tempo)} bpm, enregistré"
    }

    /** Intermediate: strip 1 muted and strip 2 soloed together. Oracle: both on in the project and on the disk, then both off. */
    private fun muetSolo(): String {
        val step = V12_P2_MUET_SOLO
        auStudio()
        val p = lu()
        if (p.muets.size < 2) return nonMesure(step, "le morceau a moins de 2 pistes")
        val muet0 = p.muets[0]
        val solo1 = p.solos[1]
        var d: ProjetVu.Disque? = null
        val mis: Boolean
        val enleves: Boolean
        try {
            bandeau(0)
            toucherJusqua("sheet_mute_0", step) { lu().muets[0] != muet0 }
            fermerFeuilles()
            bandeau(1)
            toucherJusqua("sheet_solo_1", step) { lu().solos[1] != solo1 }
            mis = attendre(5_000) { lu().let { it.muets[0] != muet0 && it.solos[1] != solo1 } }
            if (mis) d = surDisque { it.muets.getOrNull(0) != muet0 && it.solos.getOrNull(1) != solo1 }
            // Only what is on is touched again, so a lost touch never turns a strip the wrong way.
            if (lu().solos[1] != solo1) toucherJusqua("sheet_solo_1", step) { lu().solos[1] == solo1 }
            fermerFeuilles()
            if (lu().muets[0] != muet0) { bandeau(0); toucherJusqua("sheet_mute_0", step) { lu().muets[0] == muet0 } }
            enleves = attendre(5_000) { lu().let { it.muets[0] == muet0 && it.solos[1] == solo1 } }
        } finally {
            fermerFeuilles()
        }
        bilan(step, "muet_1" to !muet0, "solo_2" to !solo1, "disque" to (d != null), "enleves" to enleves)
        check(mis) { "piste 1 en muet et piste 2 en solo : le projet a muet ${lu().muets.getOrNull(0)}, solo ${lu().solos.getOrNull(1)}" }
        check(d != null) { "le muet de la piste 1 et le solo de la piste 2 ne sont pas tous deux sur le disque" }
        check(enleves) { "le muet et le solo touchés de nouveau ne s'enlèvent pas tous les deux" }
        return "piste 1 en muet et piste 2 en solo ensemble, enregistrés, puis enlevés"
    }

    /** Confirmed: part [PARTIE] + 1 duplicated twice. Oracle: two parts more (project, disk), then « Annuler » twice gives the song back. */
    private fun dupliquerDeux(): String {
        val step = V12_P2_DUPLIQUER
        auStudio()
        partiesPretes()
        e.arreter()
        val before = lu().parties
        if (annuler() == null) return nonMesure(step, "pas de bouton « Annuler » dans la barre (réglage de l'appli)")
        j.tap("tab_Structure")
        val there: Boolean
        try {
            j.openPartSheet(PARTIE)
            there = attendre(2_000) { j.exists(DUPLIQUER_TAG) }
            if (there) toucherJusqua(DUPLIQUER_TAG, step, rouvrir = { j.openPartSheet(PARTIE) }) { lu().parties == before + 1 }
        } finally {
            fermerFeuilles()
        }
        if (!there) {
            repeat(2) { runCatching { val n = lu().parties; if (n > before) { toucherAnnuler(); attendre(5_000) { lu().parties < n } } } }
            return nonMesure(step, "pas de « $DUPLIQUER_TAG » dans la feuille de la partie ${PARTIE + 1}")
        }
        var deux = false
        var apres = before
        var d: ProjetVu.Disque? = null
        try {
            check(attendre(5_000) { lu().parties == before + 1 }) { "${lu().parties} parties après le premier « Dupliquer » (attendu : ${before + 1})" }
            try {
                j.openPartSheet(PARTIE)
                toucherJusqua(DUPLIQUER_TAG, step, rouvrir = { j.openPartSheet(PARTIE) }) { lu().parties == before + 2 }
            } finally {
                fermerFeuilles()
            }
            deux = attendre(5_000) { lu().parties == before + 2 }
            apres = lu().parties
            d = if (deux) surDisque { it.parties == before + 2 } else null
        } finally {
            // Whatever failed, the parts added are taken back for the next scenario.
            repeat(2) { runCatching { val n = lu().parties; if (n > before) { toucherAnnuler(); attendre(5_000) { lu().parties < n } } } }
        }
        val rendu = attendre(5_000) { lu().parties == before }
        bilan(step, "parties_avant" to before, "parties_apres" to apres, "disque" to d?.parties, "apres_annuler" to lu().parties)
        check(deux) { "${lu().parties} parties après deux « Dupliquer » (avant : $before, attendu : ${before + 2})" }
        check(d?.parties == before + 2) { "${d?.parties ?: "aucun fichier"} parties sur le disque (attendu : ${before + 2})" }
        check(rendu) { "deux « Annuler » ne rendent pas le morceau : ${lu().parties} parties (attendu : $before)" }
        return "$before parties, deux fois dupliquée (${before + 2}, enregistré), puis $before après deux « Annuler »"
    }

    /** Confirmed: the tempo ×2 then ÷2. Oracle: doubled, then exactly the tempo it had (project, disk). */
    private fun tempoDoubleMoitie(): String {
        val step = V12_P2_DOUBLE
        auStudio()
        val before = lu().tempo
        var double = before
        val monte: Boolean
        try {
            ouvrirTempo()
            if (!j.exists("tempo_double") || !j.exists("tempo_half")) return nonMesure(step, "pas de « ×2 » ou de « ÷2 » dans la feuille du tempo")
            if (!j.enabledHere("tempo_double")) return nonMesure(step, "« ×2 » grisé à ${fmt(before)} bpm (hors de la plage de l'appli)")
            toucherJusqua("tempo_double", step) { lu().tempo > before + 0.01 }
            monte = attendre(3_000) { lu().tempo > before + 0.01 }
            double = lu().tempo
            if (monte) {
                toucherJusqua("tempo_half", step) { lu().tempo < double - 0.01 }
                attendre(3_000) { lu().tempo < double - 0.01 }
            }
        } finally {
            fermerFeuilles()
        }
        val revenu = attendre(3_000) { abs(lu().tempo - before) < 0.01 }
        val d = if (revenu) surDisque { abs(it.tempo - before) < 0.01 } else null
        bilan(step, "tempo_avant" to fmt(before), "tempo_double" to fmt(double), "tempo_apres" to fmt(lu().tempo))
        check(monte) { "« ×2 » touché, le tempo reste ${fmt(lu().tempo)} bpm" }
        check(abs(double - before * 2) < 0.51) { "« ×2 » donne ${fmt(double)} bpm (attendu : ${fmt(before * 2)})" }
        check(revenu) { "×2 puis ÷2 donne ${fmt(lu().tempo)} bpm (attendu : ${fmt(before)})" }
        check(d != null) { "le tempo revenu (${fmt(before)} bpm) n'est pas enregistré sur le disque" }
        return "tempo ${fmt(before)} → ${fmt(double)} → ${fmt(lu().tempo)} bpm, enregistré"
    }

    /** Pro: the loop exported in WAV, then in FLAC. Oracle: the two files read back of one length (within [ECART_S] s). */
    private fun exportWavFlac(): String {
        val step = V12_P2_WAV_FLAC
        e.arreter()
        t.export("wav", step)
        val wav = t.dernier?.second ?: error("WAV illisible")
        t.export("flac", step)
        val flac = t.dernier?.second ?: error("FLAC illisible")
        val ecart = abs(wav.secondes - flac.secondes)
        bilan(step, "wav_s" to fmt(wav.secondes), "flac_s" to fmt(flac.secondes), "ecart_s" to fmt(ecart), "wav_crete" to fmt(wav.creteDbtp), "flac_crete" to fmt(flac.creteDbtp))
        check(ecart <= ECART_S) { "WAV ${fmt(wav.secondes)} s, FLAC ${fmt(flac.secondes)} s : pas la même longueur" }
        return "WAV ${fmt(wav.secondes)} s et FLAC ${fmt(flac.secondes)} s, même longueur (écart ${fmt(ecart)} s)"
    }

    // --- Partie 1 of BenStudio Test 0.23: each bug fixed since 0.22.1, replayed ---------------------------

    /**
     * Report 0.22.1: three exports in a row while the song plays gave three different files. Oracle: the same
     * acid techno song exported three times while playing, the three files read back within [ECART_S] s and [ECART_DB] dB.
     */
    private fun exportTroisFois(): String {
        val step = P1_EXPORT_3X
        ts.style(step, "acid_techno")
        val lus = ArrayList<Relecture.Relu>()
        try {
            repeat(3) {
                e.lancerLecture()
                t.export("m4a", step)
                lus += t.dernier?.second ?: error("export ${it + 1} illisible")
            }
        } finally {
            runCatching { e.arreter() }
        }
        val dureeEcart = lus.maxOf { it.secondes } - lus.minOf { it.secondes }
        val creteEcart = lus.maxOf { it.creteDbtp } - lus.minOf { it.creteDbtp }
        bilan(step, "ecart_s" to fmt(dureeEcart), "ecart_db" to fmt(creteEcart))
        val ok = memesFichiers(lus)
        feu(step, (if (ok) Feu.VERT else Feu.ROUGE) to if (ok) "" else "trois exports différents")
        check(ok) { "trois exports en jouant, trois fichiers différents : durées ${lus.joinToString { fmt(it.secondes) }} s, crêtes ${lus.joinToString { fmt(it.creteDbtp) }} dBTP" }
        return "acid techno exporté 3 fois en jouant : même durée (écart ${fmt(dureeEcart)} s), même crête (écart ${fmt(creteEcart)} dB)"
    }

    /** A change that ↶ can undo: a break after part [PARTIE]; false: the break did not come. */
    private fun unBreak(): Boolean {
        partiesPretes()
        val before = lu().parties
        if (!j.exists("part_sheet")) j.tap("tab_Structure")
        try {
            j.partIntent(PARTIE, "part_break_4")
        } finally {
            fermerFeuilles()
        }
        return attendre(5_000) { lu().parties == before + 1 }
    }

    /** Report 0.22.1: ↶ without its ↷ beside it. Oracle: wherever a ↶ is shown (top bar, thumb's bar), its ↷ is there too. */
    private fun annulerPaire(): String {
        val step = P1_ANNULER_PAIRE
        auStudio()
        // Read before the change: with no ↶ the break could not be taken back, the song would keep it.
        if (annuler() == null) return nonMesure(step, "pas de bouton « Annuler » dans la barre (réglage de l'appli)")
        check(unBreak()) { "le break ne s'ajoute pas au morceau" }
        val vus = UNDO.filter { j.exists(it) }
        check(vus.isNotEmpty()) { "« Annuler » disparaît après le changement" }
        val seuls = vus.filter { !j.exists(redo(it)) }
        bilan(step, "annuler" to vus.joinToString("+"), "sans_retablir" to seuls.joinToString("+"))
        toucherAnnuler()
        check(seuls.isEmpty()) { "« Annuler » sans « Rétablir » à côté : ${seuls.joinToString()}" }
        return "↶ et ↷ ensemble : ${vus.joinToString { "$it + ${redo(it)}" }}"
    }

    private fun redo(undo: String) = undo.replace("undo", "redo")

    /**
     * Report 0.22.1: the robot touched a greyed ↷. Oracle: after a change ↶ takes the
     * touch; after « Annuler » ↷ takes it, after « Rétablir » ↷ is greyed again; only active buttons are touched.
     */
    private fun grisJamais(): String {
        val step = P1_GRIS
        auStudio()
        e.arreter()
        check(unBreak()) { "le break ne s'ajoute pas au morceau" }
        val undo = UNDO.firstOrNull { j.enabledHere(it) } ?: run {
            return if (annuler() == null) nonMesure(step, "pas de bouton « Annuler » dans la barre (réglage de l'appli)")
            else error("« Annuler » reste grisé après un changement")
        }
        j.tap(undo)
        val redo = runCatching { j.awaitEnabled(redo(undo), timeoutMs = 5_000) }.getOrNull()
        check(redo != null) { "« Rétablir » reste grisé après « Annuler »" }
        j.tap(redo)
        val grise = attendre(5_000) { !j.enabledHere(redo) }
        bilan(step, "annuler" to undo, "retablir" to redo, "retablir_grise_apres" to grise)
        // « Rétablir » put the break back: undone, so the song is as it was for the next scenario.
        runCatching { toucherAnnuler() }
        check(grise) { "« Rétablir » reste actif alors qu'il n'y a plus rien à rétablir" }
        return "↶ et ↷ touchés seulement actifs ($undo, $redo) ; ↷ grisé après « Rétablir », pas touché"
    }

    /**
     * Report 0.22.1: « −9,0 LUFS intégrés » then « −10,6 LUFS au lieu de −9 » read as one song measured twice.
     * Oracle: when the target aims at the Drop, the « au lieu de » line starts with « Drop ».
     */
    private fun lufsDrop(): String {
        val step = P1_LUFS
        val text = t.export("m4a", step)
        val v = appli.export()
        val phrase = v.bilan.firstOrNull { "LUFS au lieu de" in it }
        bilan(step, "phrase" to phrase?.replace(';', ','), "cible_drop" to v.cibleDrop)
        if (v.cibleDrop == null) return nonMesure(step, "le bilan de l'export ne se lit pas ici")
        if (phrase == null) return nonMesure(step, "cible atteinte : pas de phrase « au lieu de » à lire ($text)")
        val oracle = phraseLufsJuste(phrase, v.cibleDrop)
        check(oracle) { "la phrase ne dit pas de quoi elle parle : « $phrase » (cible ${if (v.cibleDrop) "le Drop" else "le morceau"})" }
        return "« $phrase »"
    }

    /** Report 0.22.1: the Live's counter stopped read « – mesure ». Oracle: stopped, it says « Arrêté ». */
    private fun compteurArrete(): String {
        val step = P1_COMPTEUR
        auStudio()
        e.arreter()
        j.tap("tab_Live")
        j.await("live_screen")
        val lu = texte("live_counter")
        runCatching { j.tap("tab_Structure") }
        if (lu == null) return nonMesure(step, "le texte du compteur ne se lit pas ici")
        bilan(step, "compteur" to lu.replace(';', ','))
        check("Arrêté" in lu) { "le compteur à l'arrêt dit « $lu » au lieu de « Arrêté »" }
        return "compteur à l'arrêt : « $lu »"
    }

    /** Report 0.22.1: the Live's column names in two sizes. Oracle: every name drawn at one size (within [ECART_SP] sp). */
    private fun nomsLive(): String {
        val step = P1_NOMS_LIVE
        auStudio()
        j.tap("tab_Live")
        j.await("live_screen")
        val tailles = j.tagsMatching(Regex("live_col_name_.+")).mapNotNull { tag -> taillePolice(tag)?.let { tag to it } }
        runCatching { j.tap("tab_Structure") }
        if (tailles.size < 2) return nonMesure(step, "moins de deux noms de colonnes lus (${tailles.size})")
        bilan(step, "noms" to tailles.size, "min_sp" to fmt(tailles.minOf { it.second }.toDouble()), "max_sp" to fmt(tailles.maxOf { it.second }.toDouble()))
        check(memeTaille(tailles.map { it.second })) { "noms du Live en plusieurs tailles : ${tailles.joinToString { "${it.first.removePrefix("live_col_name_")} ${fmt(it.second.toDouble())} sp" }}" }
        return "${tailles.size} noms du Live, une seule taille (${fmt(tailles.first().second.toDouble())} sp)"
    }

    /** Report 0.22.1: the Sons screen kept the song's line over its own header. Oracle: on Sons, no project line. */
    private fun enteteSons(): String {
        val step = P1_SONS
        auStudio()
        j.tap("tab_Sons")
        val ligne = attendre(1_500) { j.exists("top_project_line") }
        runCatching { j.tap("tab_Structure") }
        bilan(step, "ligne_projet" to ligne)
        check(!ligne) { "la ligne du projet reste au-dessus de l'en-tête de Sons" }
        return "Sons : son propre en-tête, sans la ligne du projet"
    }

    /** Report 0.22.1: the timeline's automation lanes repeated the track's name. Oracle: no lane says a track's name again. */
    private fun pistesStructure(): String {
        val step = P1_PISTES
        auStudio()
        j.tap("tab_Structure")
        // Where the screen was (parts' list or timeline), given back at the end.
        val surParties = j.exists("part_menu_$PARTIE")
        runCatching { j.tap("structure_timeline") }
        val pistes = j.tagsMatching(Regex("timeline_name_.+")).mapNotNull { texte(it)?.trim() }.filter { it.isNotEmpty() }.toSet()
        val lignes = j.tagsMatching(Regex("timeline_lane_\\d+")).mapNotNull { texte(it)?.trim() }
        if (surParties) runCatching { j.tap("structure_parts") }
        if (pistes.isEmpty() || lignes.isEmpty()) return nonMesure(step, "ligne du temps sans pistes ou sans courbes lues ici (${pistes.size} pistes, ${lignes.size} courbes)")
        val doubles = lignes.filter { it in pistes }
        bilan(step, "pistes" to pistes.size, "courbes" to lignes.size, "doublons" to doubles.size)
        check(doubles.isEmpty()) { "courbes qui répètent le nom de la piste : ${doubles.joinToString()}" }
        return "${lignes.size} courbes, aucune ne répète le nom d'une piste"
    }

    /** Report 0.22.1: after a relaunch, a style's new song came out of another style. Oracle: studio relaunched, then the style's song plays (the style scenario's oracle). */
    private fun relanceStyle(step: String, style: String): String {
        auStudio()
        e.arreter()
        if (!appli.relancerStudio()) return nonMesure(step, "le studio ne se ferme et ne se rouvre pas d'ici")
        j.awaitAny("intro", "welcome", "launch", *EssaiEclair.STUDIO, timeoutMs = 60_000)
        j.awaitGone("intro", 60_000)
        return "studio relancé ; " + ts.style(step, style)
    }

    // --- Partie 2: zones the earlier packs did not cover, one at least per level ------------------------

    /** Curious: the help page opens from « Plus », then « retour » brings the studio back. */
    private fun aide(): String {
        val step = P2_AIDE
        auStudio()
        j.tap("tab_Plus")
        j.tap("tool_Aide")
        j.await("help_page")
        appli.retour()
        val back = attendre(10_000) { !j.exists("help_page") }
        bilan(step, "aide_fermee" to back)
        check(back) { "« retour » ne ferme pas la page d'aide" }
        runCatching { if (j.exists("plus_back")) j.tap("plus_back") }
        return "page d'aide ouverte depuis « Plus », refermée par « retour »"
    }

    /** Motivated beginner: the Live played, its counter moves off « Arrêté », then says it again once stopped. */
    private fun liveCompteur(): String {
        val step = P2_LIVE
        auStudio()
        e.arreter()
        j.tap("tab_Live")
        j.await("live_screen")
        j.tap("live_play")
        val joue = attendre(liveMs) { sonde.lire().playing }
        // The counter turns at the first beat: a moment after the engine starts.
        if (joue) attendre(2_000) { "Arrêté" !in (texte("live_counter") ?: "") }
        val enJeu = texte("live_counter")
        if (sonde.lire().playing) runCatching { j.tap("live_play") }
        val arrete = attendre(liveMs) { !sonde.lire().playing }
        val apres = if (arrete) attendre(2_000) { texte("live_counter")?.contains("Arrêté") != false }.let { texte("live_counter") } else null
        runCatching { j.tap("tab_Structure") }
        check(joue) { "le Live ne démarre pas : ▶ touché, le moteur ne joue pas" }
        check(arrete) { "le Live ne s'arrête pas" }
        if (enJeu == null || apres == null) return nonMesure(step, "le texte du compteur ne se lit pas ici")
        bilan(step, "en_jeu" to enJeu.replace(';', ','), "arrete" to apres.replace(';', ','))
        check("Arrêté" !in enJeu) { "le compteur dit « $enJeu » pendant que le Live joue" }
        check("Arrêté" in apres) { "le compteur dit « $apres » une fois le Live arrêté" }
        return "compteur « $enJeu » en jouant, « $apres » à l'arrêt"
    }

    /** Pro: the stems exported: one file per strip, all of one length (within [ECART_S] s). */
    private fun stems(): String {
        val step = P2_STEMS
        val started = System.currentTimeMillis()
        auStudio()
        e.arreter()
        j.tap("tab_Mix")
        j.await("mixer")
        // « Piste par piste » sits in the « Avancé » fold (closed unless stems or FLAC were chosen).
        if (!j.exists("export_what_Stems") && j.exists("export_advanced")) j.tap("export_advanced")
        if (!attendre(2_000) { j.exists("export_what_Stems") }) return nonMesure(step, "pas de choix « Pistes séparées » dans l'export ici")
        j.tap("export_what_Stems")
        j.tap("export_format_Wav")
        j.tap("export")
        fun mine(v: Appli.ExportVu) = v.files.filter { it.lastModified() >= started - 2_000 }
        var v = appli.export()
        val by = System.currentTimeMillis() + 15_000
        while (!v.running && mine(v).isEmpty()) {
            check(v.error == null) { "export : ${v.error}" }
            check(System.currentTimeMillis() < by) { "l'export n'a pas démarré 15 s après « Exporter »" }
            j.idle(250)
            v = appli.export()
        }
        while (v.running) {
            check(v.error == null) { "export : ${v.error}" }
            j.idle(250)
            v = appli.export()
        }
        runCatching { j.tap("export_what_Loop") }
        val files = mine(v)
        if (files.size < 2) return nonMesure(step, "${files.size} fichier lu après l'export des pistes")
        val lus = files.map { appli.relire(it) ?: error("piste « ${it.name} » illisible") }
        val ecart = lus.maxOf { it.secondes } - lus.minOf { it.secondes }
        bilan(step, "fichiers" to files.size, "ecart_s" to fmt(ecart))
        check(ecart <= ECART_S) { "pistes de longueurs différentes : ${lus.joinToString { fmt(it.secondes) }} s" }
        return "${files.size} pistes exportées, même longueur (écart ${fmt(ecart)} s)"
    }

    /** The parts' ▶ on the Structure, by the part each starts: « part_play_i », or « song_section_play_i » (grouped pieces). */
    private fun lecteurs(): Map<Int, String> = j.tagsMatching(LECTEUR).mapNotNull { t -> LECTEUR.matchEntire(t)?.let { it.groupValues[2].toInt() to t } }
        .toMap().toSortedMap()

    /** The project's tempo once it has stopped moving ([POSE_MS] unchanged, within 3 s): never a reading mid-change. */
    private fun tempoPose(): Double {
        var last = lu().tempo
        var since = System.currentTimeMillis()
        val end = since + 3_000
        while (System.currentTimeMillis() < end) {
            j.idle(100)
            val now = lu().tempo
            if (abs(now - last) > 0.001) { last = now; since = System.currentTimeMillis() } else if (System.currentTimeMillis() - since >= POSE_MS) break
        }
        return last
    }

    /** Neither passed nor failed: the phone cannot play this scenario ([why]); a grey light and the note the report reads. */
    private fun nonMesure(step: String, why: String): String {
        feu(step, Feu.GRIS to why)
        carnet.add(Carnet.NOTE, step, "${ToutTester.NON_MESURE};$why")
        return "non mesuré : $why"
    }

    private fun ouvrirTempo() {
        if (!j.exists("top_tempo")) j.tap("tab_Structure")
        j.tap("top_tempo")
        j.await("tempo_sheet")
    }

    /** Beginner: the tempo's « + », then « − ». Oracle: the project's tempo up, the same on the disk, then back down. */
    fun tempo(): String {
        auStudio()
        val before = lu().tempo
        var after = before
        val up: Boolean
        var d: ProjetVu.Disque? = null
        val down: Boolean
        try {
            ouvrirTempo()
            j.tap("tempo_plus")
            up = attendre(5_000) { lu().tempo > before }
            after = lu().tempo
            if (up) d = surDisque { it.tempo == after }
            j.tap("tempo_minus")
            down = attendre(5_000) { lu().tempo < after }
        } finally {
            fermerFeuilles()
        }
        check(up) { "le tempo ne change pas : ${fmt(before)} bpm après « + »" }
        check(d?.tempo == after) { "le tempo n'est pas enregistré : ${d?.tempo?.let(::fmt) ?: "aucun fichier"} bpm sur le disque (attendu : ${fmt(after)})" }
        check(down) { "« − » ne fait pas redescendre le tempo : ${fmt(lu().tempo)} bpm" }
        bilan(TEMPO, "tempo_avant" to fmt(before), "tempo_apres" to fmt(after))
        return "tempo ${fmt(before)} puis ${fmt(after)} bpm, enregistré, puis redescendu à ${fmt(lu().tempo)}"
    }

    /** Pro: the tempo raised by 5 while the song plays. Oracle: the project's tempo changed, the music never stops, no dropout. */
    fun tempoLecture(): String {
        auStudio()
        val before = lu().tempo
        val by = e.lancerLecture()
        val b: Ecoute.Bilan
        val changed: Boolean
        try {
            ouvrirTempo()
            repeat(PAS_TEMPO) { j.tap("tempo_plus") }
            changed = attendre(5_000) { lu().tempo >= before + PAS_TEMPO - 0.01 }
            b = t.ecouter(TEMPO_LECTURE, effetEcouteMs)
            repeat(PAS_TEMPO) { runCatching { j.tap("tempo_minus") } }
        } finally {
            fermerFeuilles()
            e.arreter()
        }
        ecoute(TEMPO_LECTURE, b)
        feuEcoute(TEMPO_LECTURE, b)
        check(changed) { "le tempo ne monte pas pendant la lecture : ${fmt(lu().tempo)} bpm (avant : ${fmt(before)})" }
        check(b.playing * 2 >= b.reads) { "la lecture s'arrête quand le tempo change : ${b.text()}" }
        check(!b.nonFinite) { "valeur invalide (NaN) dans le son" }
        return "tempo ${fmt(before)} puis ${fmt(before + PAS_TEMPO)} bpm en jouant (lecture par $by) : ${b.text()}"
    }

    /** A strip's sheet in the mixer. */
    private fun bandeau(ch: Int) {
        j.tap("tab_Mix")
        j.await("mixer")
        ouvrirBandeau(ch)
    }

    /**
     * Strip [ch]'s effect list (« Ajouter un effet ») open, three tries (v21: the touch opened the song's rename bar
     * instead, five effects failed on « fx_picker_0 introuvable »). The rename bar is cancelled and said in the
     * logbook, the strip's sheet reopened if it closed; still no list: [ChoixEffetsFerme], a reason, not the app's red.
     */
    private fun ouvrirChoixEffets(ch: Int, step: String) {
        var renommage = false
        repeat(3) { essai ->
            if (j.exists("fx_picker_$ch")) return
            if (j.exists(BARRE_NOM)) {
                renommage = true
                carnet.add(Carnet.NOTE, step, "la barre de renommage du morceau s'est ouverte à la place du choix d'effets : annulée, essai ${essai + 1}")
                runCatching { j.tap("rename_project_cancel"); j.awaitGone(BARRE_NOM, 3_000) }
            }
            if (!j.exists("strip_sheet")) runCatching { bandeau(ch) }
            runCatching { j.tap("fx_add_$ch") }
            if (attendre(3_000) { j.exists("fx_picker_$ch") }) return
        }
        if (j.exists(BARRE_NOM)) renommage = true
        throw ChoixEffetsFerme(
            if (renommage) "le choix d'effets de la piste ${ch + 1} ne s'ouvre pas : « Ajouter un effet » ouvre le renommage du morceau à la place (3 essais)"
            else "le choix d'effets de la piste ${ch + 1} ne s'ouvre pas après 3 essais sur « Ajouter un effet »",
        )
    }

    /** The effect list did not open: the robot could not reach it, said as « non mesuré » with the reason. */
    private class ChoixEffetsFerme(why: String) : IllegalStateException(why)

    /** The strip's « ⋯ », its list back at the top first, three tries (2026-11-22: 14 sheets never opened, the Mix scrolled down). */
    private fun ouvrirBandeau(ch: Int) {
        runCatching { mixEnHaut() }
        repeat(3) { essai ->
            runCatching { enHaut() }
            j.idle(300)
            runCatching { j.tap("strip_more_$ch") }
            if (attendre(3_000) { j.exists("strip_sheet") }) return
            carnet.add(Carnet.NOTE, "", "bandeau $ch : la feuille ne s'ouvre pas, essai ${essai + 2}")
        }
        j.tap("strip_more_$ch")
        j.await("strip_sheet")
    }

    /** A strip's « Muet » or « Solo » ([tag]) on, then off. Oracle: the project's flag, the same on the disk, then back. */
    private fun bascule(step: String, what: String, tag: String, ch: Int, of: (ProjetVu) -> List<Boolean>, ofDisk: (ProjetVu.Disque) -> List<Boolean>): String {
        auStudio()
        val before = of(lu()).getOrNull(ch) ?: error("pas de piste ${ch + 1} dans le projet")
        val on: Boolean
        var d: ProjetVu.Disque? = null
        val off: Boolean
        try {
            bandeau(ch)
            j.tap("${tag}_$ch")
            on = attendre(5_000) { of(lu()).getOrNull(ch) == !before }
            if (on) d = surDisque { ofDisk(it).getOrNull(ch) == !before }
            j.tap("${tag}_$ch")
            off = attendre(5_000) { of(lu()).getOrNull(ch) == before }
        } finally {
            fermerFeuilles()
        }
        check(on) { "« $what » touché, la piste ${ch + 1} ne change pas dans le projet" }
        check(d != null && ofDisk(d).getOrNull(ch) == !before) { "« $what » n'est pas enregistré sur le disque (piste ${ch + 1})" }
        check(off) { "« $what » touché une seconde fois, la piste ${ch + 1} ne revient pas" }
        bilan(step, "piste" to ch + 1)
        return "« $what » sur la piste ${ch + 1} : mis, enregistré, puis enlevé"
    }

    /** Beginner: the first strip muted, then not. */
    fun muet(): String = bascule(MUET, "Muet", "sheet_mute", 0, { it.muets }, { it.muets })

    /** Intermediate: the second strip soloed, then not. */
    fun solo(): String = bascule(SOLO, "Solo", "sheet_solo", 1, { it.solos }, { it.solos })

    /** Beginner: a break added, « Annuler », « Rétablir ». Oracle: the parts one more, back, one more again, on the disk. */
    fun annulerRetablir(): String {
        auStudio()
        partiesPretes()
        val before = lu().parties
        j.tap("tab_Structure")
        try {
            j.partIntent(PARTIE, "part_break_4")
        } finally {
            fermerFeuilles()
        }
        check(attendre(5_000) { lu().parties == before + 1 }) { "le break ne s'ajoute pas au morceau : ${lu().parties} parties (avant : $before)" }
        if (annuler() == null) return nonMesure(ANNULER, "pas de bouton « Annuler » dans la barre (réglage de l'appli)")
        toucherAnnuler()
        check(attendre(5_000) { lu().parties == before }) { "« Annuler » ne retire pas le break : ${lu().parties} parties (attendu : $before)" }
        // Report 0.22.1: in Pro ↷ is there greyed before « Annuler »: only a ↷ that takes the touch counts.
        val retablir = runCatching { j.awaitEnabled("top_redo", "thumb_redo", timeoutMs = 5_000) }.getOrNull()
        check(retablir != null) { "pas de « Rétablir » après « Annuler »" }
        j.tap(retablir)
        check(attendre(5_000) { lu().parties == before + 1 }) { "« Rétablir » ne remet pas le break : ${lu().parties} parties (attendu : ${before + 1})" }
        val d = surDisque { it.parties == before + 1 }
        check(d?.parties == before + 1) { "après « Rétablir », ${d?.parties ?: "aucun fichier"} parties sur le disque (attendu : ${before + 1})" }
        bilan(ANNULER, "parties" to before + 1)
        return "break ajouté ($before puis ${before + 1} parties), annulé ($before), rétabli (${before + 1}), enregistré"
    }

    /**
     * The « Annuler » button on screen: the top bar's, else the thumb's bar's (report 0.22.1: in the Mode simple with the
     * thumb's bar, ↶ is only there; on a narrow phone ↷ too). Null: neither.
     */
    private fun annuler(): String? = UNDO.firstOrNull { j.exists(it) }

    /** Touches the « Annuler » that takes a touch (report 0.22.1: a greyed one, in the top bar or the thumb's, is never touched). */
    private fun toucherAnnuler() {
        j.tap(runCatching { j.awaitEnabled(*UNDO, timeoutMs = 5_000) }.getOrNull() ?: error("« Annuler » reste grisé après le changement"))
    }

    private val UNDO = arrayOf("top_undo", "thumb_undo")

    /** « ⟳ Partie »: ▶ loops the part being edited while it is on. */
    private val BOUCLE = "top_loop_part"

    /** The song's rename bar (opened by a touch on the song's name). */
    private val BARRE_NOM = "rename_project_bar"

    /** How long a pad heard is listened to more for its peak. */
    private val PAD_ECOUTE_MS = 1_000L

    /** [types] added one by one to strip [ch] by its sheet's list: each one in the project before the next. */
    private fun ajouter(ch: Int, types: List<String>, step: String = "") {
        bandeau(ch)
        try {
            for (type in types) {
                val n = lu().effets.getOrNull(ch).orEmpty().size
                ouvrirChoixEffets(ch, step)
                val ok = runCatching { toucherJusqua("fx_pick_${ch}_$type", type) { lu().effets.getOrNull(ch).orEmpty().size == n + 1 } }
                    .map { attendre(5_000) { lu().effets.getOrNull(ch).orEmpty().size == n + 1 } }
                // Report 0.22.1-7: freq shift failed with no clue; the fx_/strip_ tags on the screen say where the sheet was.
                if (ok.getOrNull() != true && step.isNotEmpty()) carnet.add(Carnet.NOTE, step, "ecran;" + ecran().filter { it.startsWith("fx_") || it.startsWith("strip_") }.distinct().joinToString(",").replace(';', ','))
                ok.getOrThrow()
                check(ok.getOrNull() == true) {
                    "$type ne s'ajoute pas à la piste ${ch + 1} : ${lu().effets.getOrNull(ch).orEmpty().ifEmpty { listOf("aucun") }.joinToString(", ")}"
                }
            }
            runCatching { if (j.exists("fx_picker_$ch")) j.tap("fx_add_$ch") }
        } finally {
            fermerFeuilles()
        }
    }

    /**
     * Tidying after an effect scenario: « Annuler » touched up to [fois] times until strip [ch] has its effects
     * [was] again, in the project and on the disk. False when it does not: the strip is left dirty, and the next
     * scenarios would find no room (C10), so the scenario says it rather than pass in silence. Null: no « Annuler » in
     * the bar (the app's setting), so not measured rather than a false red.
     */
    private fun retirer(ch: Int, was: List<String>, fois: Int): Boolean? {
        fun clean(fx: List<List<String>>) = fx.getOrNull(ch).orEmpty().sorted() == was
        repeat(fois) {
            if (clean(lu().effets)) return@repeat
            if (annuler() == null) return null
            val n = lu().effets.getOrNull(ch).orEmpty().size
            toucherAnnuler()
            attendre(5_000) { lu().effets.getOrNull(ch).orEmpty().size < n }
        }
        return attendre(5_000) { clean(lu().effets) } && surDisque { clean(it.effets) }?.let { clean(it.effets) } == true
    }

    /** The first strip with room for [n] effects more (null: none among the first ones). */
    private fun place(n: Int): Int? {
        val fx = lu().effets
        return (0 until minOf(fx.size, PISTES_MAX)).firstOrNull { fx[it].size + n <= ProjetVu.EFFETS_MAX }
    }

    /** Pro: three effects on one strip. Oracle: the three in the project and on the disk, and the song still sounds (no NaN). */
    fun effetsPlusieurs(): String {
        auStudio()
        val ch = place(TROIS.size) ?: return nonMesure(EFFETS_PLUSIEURS, "aucune des $PISTES_MAX premières pistes n'a ${TROIS.size} places libres")
        val was = lu().effets[ch].sorted()
        val want = (was + TROIS).sorted()
        try {
            ajouter(ch, TROIS, EFFETS_PLUSIEURS)
        } catch (x: ChoixEffetsFerme) {
            return nonMesure(EFFETS_PLUSIEURS, x.message.orEmpty())
        }
        check(lu().effets[ch].sorted() == want) { "la piste ${ch + 1} a ${lu().effets[ch].joinToString(", ")} (attendu : ${want.joinToString(", ")})" }
        val d = surDisque { it.effets.getOrNull(ch).orEmpty().sorted() == want }
        check(d != null && d.effets.getOrNull(ch).orEmpty().sorted() == want) { "les trois effets ne sont pas enregistrés sur le disque (piste ${ch + 1})" }
        val by = e.lancerLecture()
        val b = t.ecouter(EFFETS_PLUSIEURS, effetEcouteMs)
        e.arreter()
        ecoute(EFFETS_PLUSIEURS, b)
        feuEcoute(EFFETS_PLUSIEURS, b)
        val undone = retirer(ch, was, TROIS.size)
        check(!b.nonFinite) { "valeur invalide (NaN) dans le son avec les trois effets" }
        check(b.secondes.any { it.peakDb > Ecoute.SILENCE_DB }) { "silence avec les trois effets : ${b.text()}" }
        if (undone == null) return nonMesure(EFFETS_PLUSIEURS, LAISSE)
        check(undone) { "les effets restent sur la piste ${ch + 1} : « Annuler » ne les a pas retirés (${lu().effets[ch].joinToString(", ")})" }
        return "${TROIS.joinToString(", ")} sur la piste ${ch + 1}, enregistrés ; lecture par $by : ${b.text()} ; retirés par « Annuler »"
    }

    /** Pro: an effect added, then « Annuler ». Oracle: the strip's effects back as they were, in the project and on the disk. */
    fun annulerEffet(): String {
        auStudio()
        val ch = place(1) ?: return nonMesure(ANNULER_EFFET, "aucune des $PISTES_MAX premières pistes n'a de place libre")
        val before = lu().effets[ch].sorted()
        try {
            ajouter(ch, listOf(EFFET_ANNULE), ANNULER_EFFET)
        } catch (x: ChoixEffetsFerme) {
            return nonMesure(ANNULER_EFFET, x.message.orEmpty())
        }
        if (annuler() == null) return nonMesure(ANNULER_EFFET, "pas de bouton « Annuler » dans la barre (réglage de l'appli)")
        toucherAnnuler()
        check(attendre(5_000) { lu().effets[ch].sorted() == before }) { "« Annuler » ne retire pas l'effet : ${lu().effets[ch].joinToString(", ")} sur la piste ${ch + 1}" }
        val d = surDisque { it.effets.getOrNull(ch).orEmpty().sorted() == before }
        check(d != null && d.effets.getOrNull(ch).orEmpty().sorted() == before) { "l'effet annulé reste sur le disque (piste ${ch + 1})" }
        return "$EFFET_ANNULE ajouté à la piste ${ch + 1} puis annulé, le disque aussi"
    }

    /** Beginner: a pad of the Live touched. Oracle: the engine plays and sound comes out. */
    fun pads(): String = toucherPad(PADS, null)

    /**
     * The Live's pad number [rang] (0: the first; null: the first one shown) among the cells that have something
     * to play, by the grid's own tags (`live_pad_<track>_<row>`), touched.
     */
    private fun toucherPad(step: String, rang: Int?): String {
        auStudio()
        e.arreter()
        val full = lu().pads
        j.tap("tab_Live")
        j.await("live_screen")
        attendre(2_000) { full.any { j.exists(it) } }
        val shown = full.filter { j.exists(it) }
        val pad = if (rang == null) shown.firstOrNull() else full.getOrNull(rang)?.takeIf { it in shown }
        if (pad == null) {
            runCatching { j.tap("tab_Structure") }
            val why = when {
                full.isEmpty() -> "aucune case du Live n'a de son dans ce morceau"
                rang == null || rang < full.size -> "les ${full.size} cases pleines du Live ne sont pas à l'écran"
                else -> "pas de pad ${rang + 1} : ce morceau a ${full.size} cases pleines dans le Live"
            }
            return nonMesure(step, why)
        }
        j.tap(pad)
        val started = attendre(liveMs) { sonde.lire().playing }
        var peak = 0f
        val heard = started && attendre(liveMs) { peak = maxOf(peak, sonde.lire().peak); peak > EssaiEclair.NIVEAU_MIN }
        // Heard: listened to a little longer, so the peak said is the pad's loudest, not the first read above the
        // threshold (report 0.22.1-3: « crête 0.00 » for a pad that sounds).
        if (heard) attendre(minOf(liveMs, PAD_ECOUTE_MS)) { peak = maxOf(peak, sonde.lire().peak); false }
        runCatching { if (j.exists("live_stop_all")) j.tap("live_stop_all") }
        runCatching { j.tap("tab_Structure") }
        e.arreter()
        check(started) { "pad $pad touché, le moteur ne joue pas" }
        val crete = String.format(Locale.ROOT, "%.3f", peak)
        check(heard) { "pad $pad touché, le moteur joue mais aucun son ne sort : crête $crete" }
        bilan(step, "crete" to crete)
        return "pad $pad : le son sort (crête $crete)"
    }

    private fun versProjets() {
        if (!j.exists("top_projects")) j.tap("tab_Structure")
        j.tap("top_projects")
        // Lot robot-oracles-1215 (D13): « Mes projets » may open on its « Nouveau projet » page (kept from a scenario
        // before): its ← shows the list. The list waited for as long as a phone with many songs takes to read them.
        j.awaitAny("projects", "new_project", timeoutMs = 20_000)
        if (!j.exists("projects") && j.exists("new_project_back")) j.tap("new_project_back")
        j.await("projects", 20_000)
    }

    private fun versStudio() {
        runCatching { j.awaitGone("project_name_field", 2_000) }
        if (j.exists("projects")) j.tap("projects_back")
        if (runCatching { j.await("launch", 5_000) }.isSuccess) j.tap("launch_continue")
        j.awaitAny(*EssaiEclair.STUDIO, timeoutMs = 30_000)
    }

    /** A project's « ⋯ », then its item [names] (an item without a tag: found by its words, French or English). */
    private fun menu(id: String, names: List<String>) {
        j.tap("project_menu_$id")
        var item: String? = null
        attendre(3_000) { item = names.map { InAppDriver.TEXTE + it }.firstOrNull { j.exists(it) }; item != null }
        j.tap(item ?: error("« ${names.first()} » n'est pas dans le menu du projet"))
    }

    /** The copy this run made (the only project besides the open one that the robot may rename or delete). */
    private var copie: String? = null

    /** Intermediate: « Mes projets » › the open song's « ⋯ » › « Dupliquer ». Oracle: one project more on the disk, with the same parts. */
    fun dupliquer(): String {
        auStudio()
        val p = lu()
        val before = appli.projets() ?: return nonMesure(DUPLIQUER, "la liste des projets ne se lit pas ici")
        versProjets()
        try {
            menu(p.id, listOf("Dupliquer", "Duplicate"))
            var added = emptyMap<String, ProjetVu.Disque>()
            attendre(sauvegardeMs) { added = appli.projets().orEmpty() - before.keys; added.isNotEmpty() }
            check(added.size == 1) { if (added.isEmpty()) "aucune copie sur le disque après ${sauvegardeMs / 1000} s" else "${added.size} projets nouveaux au lieu d'un" }
            val (id, d) = added.entries.first()
            copie = id
            check(d.parties == p.parties) { "la copie « ${d.nom} » a ${d.parties} parties (l'original : ${p.parties})" }
            bilan(DUPLIQUER, "parties" to d.parties)
            return "copie « ${d.nom} » de « ${p.nom} » sur le disque (${d.parties} parties)"
        } finally {
            versStudio()
        }
    }

    /** Intermediate: the robot's copy renamed. Oracle: its file on the disk has the new name. Never one of the user's projects. */
    fun renommer(): String {
        auStudio()
        val id = copie?.takeIf { it != lu().id } ?: return nonMesure(RENOMMER, "pas de copie faite par le robot à renommer (« Dupliquer » n'a pas abouti)")
        versProjets()
        try {
            menu(id, listOf("Renommer", "Rename"))
            j.await("project_name_field", 5_000)
            check(saisir("project_name_field", NOM_ROBOT)) { "le champ du nom ne prend pas le texte" }
            j.tap("project_rename_ok")
            var d: ProjetVu.Disque? = null
            check(attendre(sauvegardeMs) { d = appli.projets()?.get(id); d?.nom == NOM_ROBOT }) { "le nouveau nom n'est pas enregistré : « ${d?.nom ?: "?"} » sur le disque (attendu : « $NOM_ROBOT »)" }
            return "copie renommée « $NOM_ROBOT », relue sur le disque"
        } finally {
            versStudio()
        }
    }

    /**
     * Intermediate: the robot's copy deleted. Oracle: it leaves the disk's list. Only a project the robot made (this run's
     * copy, else one under its name): never one of the user's.
     */
    fun supprimer(): String {
        auStudio()
        val open = lu().id
        val all = appli.projets() ?: return nonMesure(SUPPRIMER, "la liste des projets ne se lit pas ici")
        val id = (copie?.takeIf { it in all } ?: all.entries.firstOrNull { it.value.nom == NOM_ROBOT }?.key)?.takeIf { it != open }
            ?: return nonMesure(SUPPRIMER, "aucun projet fait par le robot à supprimer (« Dupliquer » n'a pas abouti)")
        versProjets()
        try {
            j.tap("project_menu_$id")
            j.tap("project_delete_$id")
            check(attendre(sauvegardeMs) { appli.projets()?.containsKey(id) == false }) { "le projet supprimé est encore sur le disque après ${sauvegardeMs / 1000} s" }
            copie = null
            val undo = j.exists("project_deleted")
            return "copie du robot supprimée : plus dans Mes projets" + if (undo) ", « Annuler » proposé" else ""
        } finally {
            versStudio()
        }
    }

    /** Intermediate: the studio closed, then opened again. Oracle: « Continuer » brings back the same song, with its parts. */
    fun reprise(): String {
        auStudio()
        e.arreter()
        val p = lu()
        surDisque { it.parties == p.parties }
        if (!appli.relancerStudio()) return nonMesure(REPRISE, "le studio ne se ferme et ne se rouvre pas d'ici")
        // The studio is opened again by [Appli.relancerStudio]: its opening, then « Que veux-tu faire ? » or the song.
        j.awaitAny("intro", "welcome", "launch", *EssaiEclair.STUDIO, timeoutMs = 60_000)
        j.awaitGone("intro", 60_000)
        val how = if (j.exists("launch")) "« Continuer »" else "rouvert sur le morceau"
        e.auStudioPro()
        val back = lu()
        check(back.id == p.id && back.parties == p.parties) { "rouvert sur « ${back.nom} » (${back.parties} parties) au lieu de « ${p.nom} » (${p.parties} parties)" }
        return "studio fermé puis rouvert ($how) : « ${p.nom} », ${p.parties} parties"
    }

    /** Intermediate: the song plays, the studio goes behind another screen. Oracle: the music goes on in the background, then the studio comes back. */
    fun arrierePlan(): String {
        auStudio()
        val by = e.lancerLecture()
        var b: Ecoute.Bilan? = null
        val done = try {
            appli.arrierePlan { b = t.ecouter(ARRIERE_PLAN, fondMs) }
        } finally {
            if (appli.studioDevant() == false) attendre(15_000) { appli.studioDevant() != false }
        }
        val back = appli.studioDevant() != false
        e.arreter()
        if (!done) return nonMesure(ARRIERE_PLAN, "le studio ne passe pas derrière un autre écran ici")
        val heard = checkNotNull(b)
        ecoute(ARRIERE_PLAN, heard)
        feuEcoute(ARRIERE_PLAN, heard)
        check(heard.playing * 2 >= heard.reads) { "la musique s'arrête quand l'appli passe au fond : ${heard.text()}" }
        check(heard.secondes.any { it.peakDb > Ecoute.SILENCE_DB }) { "silence quand l'appli passe au fond : ${heard.text()}" }
        check(back) { "le studio ne revient pas devant" }
        return "au fond ${fondMs / 1000} s (lecture par $by) : ${heard.text()} ; studio revenu"
    }

    /** Pro: the phone turned while the song plays. Oracle: the studio comes back each time and the music never stops. */
    fun rotationLecture(): String {
        auStudio()
        val by = e.lancerLecture()
        val lying: Boolean
        val standing: Boolean
        val b: Ecoute.Bilan
        try {
            appli.orienter(true)
            j.idle(1_500)
            j.awaitAny(*EssaiEclair.STUDIO, timeoutMs = 30_000)
            lying = sonde.lire().playing
            appli.orienter(false)
            j.idle(1_500)
            j.awaitAny(*EssaiEclair.STUDIO, timeoutMs = 30_000)
            standing = sonde.lire().playing
            b = t.ecouter(ROTATION_LECTURE, minOf(liveEcouteMs, 4_000))
        } finally {
            appli.orienter(null)
            e.arreter()
        }
        ecoute(ROTATION_LECTURE, b)
        feuEcoute(ROTATION_LECTURE, b)
        check(lying) { "la musique s'arrête quand le téléphone se couche" }
        check(standing && b.playing * 2 >= b.reads) { "la musique s'arrête quand le téléphone se redresse : ${b.text()}" }
        return "couché puis debout en jouant (lecture par $by) : ${b.text()}"
    }

    // --- The full pack's tables (« Scénarios complets », 2026-11-22) ---------------------------------------

    /** A strip's scenario: « non mesuré » when the song has no strip [ch]. */
    private fun piste(step: String, ch: Int, work: () -> String): String {
        auStudio()
        if (lu().muets.getOrNull(ch) == null) return nonMesure(step, "le morceau n'a pas de piste ${ch + 1}")
        return work()
    }

    /**
     * A strip's slider ([tag]: volume or pan) moved to [cible], then put back. Oracle: the project's value moved
     * that way, the disk has the same value.
     */
    private fun curseur(step: String, what: String, tag: String, ch: Int, of: (ProjetVu) -> List<Float>, ofDisk: (ProjetVu.Disque) -> List<Float>, cible: (Float) -> Float): String {
        auStudio()
        val before = of(lu()).getOrNull(ch) ?: return nonMesure(step, "le morceau n'a pas de piste ${ch + 1}")
        val target = cible(before)
        val up = target > before
        var after = before
        var d: ProjetVu.Disque? = null
        val moved: Boolean
        try {
            bandeau(ch)
            if (!regler("${tag}_$ch", target)) return nonMesure(step, "le curseur « $what » de la piste ${ch + 1} ne se règle pas d'ici")
            moved = attendre(5_000) { of(lu()).getOrNull(ch)?.let { if (up) it > before + PAS_CURSEUR else it < before - PAS_CURSEUR } == true }
            after = of(lu()).getOrNull(ch) ?: before
            if (moved) d = surDisque { ofDisk(it).getOrNull(ch)?.let { v -> abs(v - after) < 0.001f } == true }
            regler("${tag}_$ch", before)
        } finally {
            fermerFeuilles()
        }
        check(moved) { "« $what » réglé à ${fmt(target)}, la piste ${ch + 1} reste à ${fmt(of(lu()).getOrNull(ch) ?: before)} dans le projet" }
        check(d?.let { ofDisk(it).getOrNull(ch) }?.let { abs(it - after) < 0.001f } == true) { "« $what » à ${fmt(after)} n'est pas enregistré sur le disque (piste ${ch + 1})" }
        bilan(step, "piste" to ch + 1, "avant" to fmt(before), "apres" to fmt(after))
        return "« $what » de la piste ${ch + 1} : ${fmt(before)} puis ${fmt(after)}, enregistré, puis remis"
    }

    /** Pro: one effect of each type on a strip. Oracle: the effect in the project and on the disk; the song still sounds (no NaN). */
    private fun effet(step: String, type: String): String {
        auStudio()
        val et = EffectType.entries.firstOrNull { it.name == type } ?: return nonMesure(step, "l'appli n'a pas d'effet $type")
        if (et.long) {
            val n = lu().effets.flatten().count { name -> EffectType.entries.firstOrNull { it.name == name }?.let { EffectType.samePool(it, et) } == true }
            if (n >= EffectType.longLimit(et)) return nonMesure(step, "déjà $n effets de ce genre dans le morceau (l'appli en permet ${EffectType.longLimit(et)})")
        }
        val ch = place(1) ?: return nonMesure(step, "aucune des $PISTES_MAX premières pistes n'a de place libre")
        val before = lu().effets[ch].sorted()
        val want = (before + type).sorted()
        try {
            ajouter(ch, listOf(type), step)
        } catch (x: ChoixEffetsFerme) {
            return nonMesure(step, x.message.orEmpty())
        }
        check(lu().effets[ch].sorted() == want) { "la piste ${ch + 1} a ${lu().effets[ch].joinToString(", ")} (attendu : ${want.joinToString(", ")})" }
        val d = surDisque { it.effets.getOrNull(ch).orEmpty().sorted() == want }
        check(d != null && d.effets.getOrNull(ch).orEmpty().sorted() == want) { "$type n'est pas enregistré sur le disque (piste ${ch + 1})" }
        val by = e.lancerLecture()
        val b = try { t.ecouter(step, courtMs) } finally { e.arreter() }
        ecoute(step, b)
        feuEcoute(step, b)
        val undone = retirer(ch, before, 1)
        check(!b.nonFinite) { "valeur invalide (NaN) dans le son avec $type" }
        check(b.secondes.any { it.peakDb > Ecoute.SILENCE_DB }) { "silence avec $type : ${b.text()}" }
        if (undone == null) return nonMesure(step, LAISSE)
        check(undone) { "l'effet reste sur la piste ${ch + 1} : « Annuler » ne l'a pas retiré (${lu().effets[ch].joinToString(", ")})" }
        return "$type sur la piste ${ch + 1}, enregistré ; lecture par $by : ${b.text()} ; retiré par « Annuler »"
    }

    /**
     * Pro: the tempo halved ([haut] false) or doubled [FOIS_TEMPO] times, the song playing or not. Oracle: the tempo moved
     * that way, on the disk, and the song plays with sound, no NaN. Then put back (tidying).
     */
    private fun tempoExtreme(step: String, haut: Boolean, enJouant: Boolean): String {
        auStudio()
        val tag = if (haut) "tempo_double" else "tempo_half"
        val back = if (haut) "tempo_half" else "tempo_double"
        val before = lu().tempo
        var by: String? = if (enJouant) e.lancerLecture() else null
        var after = before
        var d: ProjetVu.Disque? = null
        var effective = 0
        val moved: Boolean
        val b: Ecoute.Bilan
        try {
            ouvrirTempo()
            if (!j.exists(tag)) return nonMesure(step, "pas de bouton « ${if (haut) "×2" else "÷2"} » dans la feuille du tempo")
            // Greyed out from the start (the song's tempo already past the app's range once doubled or halved, e.g.
            // ×2 at 174 bpm): nothing can move, not a fault of the app (D7, phone v34).
            if (!j.enabledHere(tag)) return nonMesure(step, "« ${if (haut) "×2" else "÷2"} » grisé à ${fmt(before)} bpm (hors de la plage de l'appli)")
            // The touches that changed it (×2 is greyed out past the app's range): as many back to put it back.
            repeat(FOIS_TEMPO) {
                if (!j.enabledHere(tag)) return@repeat
                val t0 = lu().tempo
                runCatching { j.tap(tag) }
                if (attendre(2_000) { abs(lu().tempo - t0) > 0.01 }) effective++
            }
            moved = attendre(5_000) { if (haut) lu().tempo > before else lu().tempo < before }
            // The tempo read once it has settled, not mid-change (D7).
            after = tempoPose()
            if (moved) d = surDisque { abs(it.tempo - after) < 0.01 }
            fermerFeuilles()
            if (by == null) by = e.lancerLecture()
            b = t.ecouter(step, courtMs)
        } finally {
            fermerFeuilles()
            e.arreter()
            runCatching {
                ouvrirTempo()
                repeat(effective) { if (abs(lu().tempo - before) > 0.01) { val t0 = lu().tempo; j.tap(back); attendre(2_000) { abs(lu().tempo - t0) > 0.01 } } }
            }
            runCatching { fermerFeuilles() }
        }
        ecoute(step, b)
        feuEcoute(step, b)
        check(moved) { "le tempo ne ${if (haut) "monte" else "descend"} pas : ${fmt(lu().tempo)} bpm (avant : ${fmt(before)})" }
        check(d?.let { abs(it.tempo - after) < 0.01 } == true) { "le tempo ${fmt(after)} bpm n'est pas enregistré sur le disque" }
        check(b.playing * 2 >= b.reads) { "la lecture s'arrête à ${fmt(after)} bpm : ${b.text()}" }
        check(!b.nonFinite) { "valeur invalide (NaN) dans le son à ${fmt(after)} bpm" }
        check(b.secondes.any { it.peakDb > Ecoute.SILENCE_DB }) { "silence à ${fmt(after)} bpm : ${b.text()}" }
        bilan(step, "tempo_avant" to fmt(before), "tempo_apres" to fmt(after))
        return "tempo ${fmt(before)} puis ${fmt(after)} bpm, enregistré ; lecture par $by : ${b.text()}"
    }

    /**
     * Structure › a part's « ⋯ » › [tag] ([delta]: the parts it adds or takes), then « Annuler ». Oracle: the parts
     * [delta] more in the project and on the disk, then as before.
     */
    private fun partie(step: String, tag: String, delta: Int): String {
        auStudio()
        partiesPretes()
        val before = lu().parties
        j.tap("tab_Structure")
        val there: Boolean
        try {
            j.openPartSheet(PARTIE)
            there = attendre(2_000) { j.exists(tag) }
            if (there && tag.startsWith("part_insert")) j.tap(tag)
            else if (there && tag.startsWith("part_remove_")) retirerConfirme(tag, step, rouvrir = { j.openPartSheet(PARTIE) }) { lu().parties == before + delta }
            else if (there) toucherJusqua(tag, step, rouvrir = { j.openPartSheet(PARTIE) }) { lu().parties == before + delta }
            // « Insérer » asks which part to insert: the first one offered.
            if (there && tag.startsWith("part_insert") && attendre(3_000) { j.tagsMatching(PICK).isNotEmpty() }) j.tap(j.tagsMatching(PICK).first())
        } finally {
            fermerFeuilles()
        }
        if (!there) return nonMesure(step, "pas de « $tag » dans la feuille de la partie ${PARTIE + 1}")
        check(attendre(5_000) { lu().parties == before + delta }) { "${lu().parties} parties après le geste (avant : $before, attendu : ${before + delta})" }
        val d = surDisque { it.parties == before + delta }
        check(d?.parties == before + delta) { "${d?.parties ?: "aucun fichier"} parties sur le disque (attendu : ${before + delta})" }
        if (annuler() == null) return nonMesure(step, "pas de bouton « Annuler » dans la barre (réglage de l'appli)")
        toucherAnnuler()
        check(attendre(5_000) { lu().parties == before }) { "« Annuler » ne remet pas le morceau : ${lu().parties} parties (attendu : $before)" }
        bilan(step, "parties_avant" to before, "parties_apres" to before + delta)
        return "$before parties, puis ${before + delta}, enregistré, puis $before après « Annuler »"
    }

    /**
     * Structure › a part's « ⋯ » › [tag] (a « Montée » of N bars: part_buildup_N), then « Annuler ». Oracle: the song's
     * build-up curve gets its points in the project and on the disk, and one part more: the N bars of build-up are a
     * part of their own before the part (`buildUpWithRoom`, tour 12). « Annuler » takes the curve, and that part, back.
     */
    private fun montee(step: String, tag: String): String {
        auStudio()
        partiesPretes()
        val before = lu()
        j.tap("tab_Structure")
        val there: Boolean
        try {
            j.openPartSheet(PARTIE)
            there = attendre(2_000) { j.exists(tag) }
            if (there) j.tap(tag)
        } finally {
            fermerFeuilles()
        }
        if (!there) return nonMesure(step, "pas de « $tag » dans la feuille de la partie ${PARTIE + 1}")
        check(attendre(5_000) { lu().montee != before.montee }) { "pas de courbe de montée après le geste : ${lu().montee} points (avant : ${before.montee})" }
        val after = lu()
        val attendu = before.parties + partiesPourLaMontee(before)
        check(after.parties == attendu) { "${after.parties} parties après la montée (avant : ${before.parties}, attendu : $attendu) : une montée ajoute sa propre partie avant la partie ${PARTIE + 1}, et sa courbe" }
        val d = surDisque { it.montee == after.montee }
        check(d?.montee == after.montee) { "${d?.montee ?: "aucun fichier"} points de montée sur le disque (attendu : ${after.montee})" }
        if (annuler() == null) return nonMesure(step, "pas de bouton « Annuler » dans la barre (réglage de l'appli)")
        toucherAnnuler()
        check(attendre(5_000) { lu().montee == before.montee }) { "« Annuler » ne retire pas la montée : ${lu().montee} points (attendu : ${before.montee})" }
        check(attendre(5_000) { lu().parties == before.parties }) { "« Annuler » ne remet pas les parties : ${lu().parties} (attendu : ${before.parties})" }
        bilan(step, "montee_avant" to before.montee, "montee_apres" to after.montee, "parties" to before.parties)
        return "courbe de montée : ${before.montee} points, puis ${after.montee}, enregistrée, ${before.parties} parties puis ${after.parties}, puis ${before.montee} points et ${before.parties} parties après « Annuler »"
    }

    /**
     * The part a « Montée » adds before part [PARTIE] of [vu]: always 1 when there is a part before it and room for
     * one more (the app's `buildUpWithRoom`, tour 12: always the full N bars, a part of their own), else 0.
     */
    private fun partiesPourLaMontee(vu: ProjetVu): Int =
        if (PARTIE in 1 until vu.parties && vu.parties < com.pocketstudio.model.SongPart.MAX_PARTS) 1 else 0

    /** Intermediate: the screens [tabs] (tab, its marker) opened while the song plays. Oracle: the transport plays at each one, and sound comes out. */
    private fun lectureEcrans(step: String, tabs: List<Pair<String, String>>): String {
        auStudio()
        val by = e.lancerLecture()
        val stops = ArrayList<String>()
        val b: Ecoute.Bilan
        try {
            for ((tab, mark) in tabs) {
                j.tap(tab)
                j.await(mark)
                j.idle(500)
                if (!sonde.lire().playing) stops += tab.removePrefix("tab_")
            }
            b = t.ecouter(step, courtMs)
        } finally {
            runCatching { j.tap("tab_Structure") }
            e.arreter()
        }
        ecoute(step, b)
        feuEcoute(step, b)
        check(stops.isEmpty()) { "la musique s'arrête en ouvrant ${stops.distinct().joinToString(", ")}" }
        check(b.playing * 2 >= b.reads) { "la lecture s'arrête après les changements d'écran : ${b.text()}" }
        check(!b.nonFinite) { "valeur invalide (NaN) dans le son" }
        check(b.secondes.any { it.peakDb > Ecoute.SILENCE_DB }) { "silence après les changements d'écran : ${b.text()}" }
        return "${tabs.size} écran(s) ouverts en jouant (lecture par $by) : ${b.text()}"
    }

    /** Measure: ▶ then ■ [REPETITIONS] times. Oracle: each ▶ plays with sound, each ■ stops; then the song still sounds, no NaN. */
    private fun jouerArreter(step: String): String {
        auStudio()
        e.arreter()
        var departs = 0
        var arrets = 0
        repeat(REPETITIONS) {
            if (runCatching { e.lancerLecture() }.isFailure) departs++
            e.arreter()
            if (!attendre(5_000) { !sonde.lire().playing }) arrets++
        }
        val by = e.lancerLecture()
        val b = try { t.ecouter(step, courtMs) } finally { e.arreter() }
        ecoute(step, b)
        feuEcoute(step, b)
        bilan(step, "departs_rates" to departs, "arrets_rates" to arrets)
        check(departs == 0) { "$departs ▶ sur $REPETITIONS ne lancent pas le son" }
        check(arrets == 0) { "$arrets ■ sur $REPETITIONS n'arrêtent pas la lecture" }
        check(!b.nonFinite) { "valeur invalide (NaN) dans le son après $REPETITIONS départs" }
        return "$REPETITIONS fois ▶ puis ■ ; ensuite lecture par $by : ${b.text()}"
    }

    /** Measure: the studio behind another screen, then back, [FONDS] times while the song plays. Oracle: the music each time, the studio back each time. */
    private fun fondReprise(step: String): String {
        auStudio()
        val by = e.lancerLecture()
        var muettes = 0
        var absent = 0
        try {
            repeat(FONDS) {
                var b: Ecoute.Bilan? = null
                if (!appli.arrierePlan { b = t.ecouter(step, courtMs) }) return nonMesure(step, "le studio ne passe pas derrière un autre écran ici")
                if (appli.studioDevant() == false && !attendre(15_000) { appli.studioDevant() != false }) absent++
                val x = b
                if (x == null || x.playing * 2 < x.reads || x.secondes.none { it.peakDb > Ecoute.SILENCE_DB }) muettes++
                if (x != null) feuEcoute(step, x)
            }
        } finally {
            if (appli.studioDevant() == false) attendre(15_000) { appli.studioDevant() != false }
            e.arreter()
        }
        bilan(step, "fois" to FONDS, "sans_musique" to muettes, "studio_absent" to absent)
        check(muettes == 0) { "la musique s'arrête au fond $muettes fois sur $FONDS" }
        check(absent == 0) { "le studio ne revient pas devant $absent fois sur $FONDS" }
        return "$FONDS fois au fond puis devant (lecture par $by) : la musique joue, le studio revient"
    }

    /**
     * Measure (chef 2b): while the song plays, another part chosen [REPETITIONS] times by its ▶ on the Structure.
     * Oracle: no silence over 200 ms nor cut in the sound, the part chosen is the one the app plays (a part queued
     * while the song plays starts at the next part's edge), the song still plays.
     */
    private fun changerPartie(step: String): String {
        auStudio()
        val n = lu().parties
        if (n < 2) return nonMesure(step, "le morceau n'a qu'une partie")
        if (lecteurs().isEmpty()) {
            if (!j.exists("structure_parts")) j.tap("tab_Structure")
            // The parts' list, not the timeline: each part (or section of grouped pieces) has its ▶ there.
            if (lecteurs().isEmpty()) { j.tap("structure_parts"); j.awaitGone("timeline_screen") }
        }
        // The ▶ on screen, by the part they start: a part's own, or a section's (its first piece; D9, phone v34).
        // A list of folded sections may show one ▶ only (the rows below are not drawn yet): the first section unfolded
        // shows each of its pieces with its own ▶.
        if (lecteurs().size < 2) j.tagsMatching(SECTION_OUVRIR).firstOrNull()?.let { j.tap(it); j.idle(600) }
        val ids = lecteurs()
        if (ids.size < 2) return nonMesure(step, "moins de deux ▶ de partie dans la Structure (${ids.size})")
        val by = e.lancerLecture()
        val reads = ArrayList<Ecoute.Lu>()
        val cuts = ArrayList<String>()
        var missed = 0
        var known = false
        try {
            repeat(REPETITIONS) { k ->
                val (target, tag) = ids.entries.elementAt((k + 1) % ids.size).toPair()
                j.tap(tag)
                var seen = false
                val b = t.ecouter(step, courtMs) { reads += it; if (appli.partieJouee() == target) seen = true }
                cuts += Epreuves.coupures(b)
                val now = appli.partieJouee()
                if (now != null || seen) known = true
                if (!seen && now != null && !attendre(PARTIE_ATTENTE_MS) { appli.partieJouee() == target }) missed++
            }
        } finally {
            e.arreter()
        }
        val holes = Epreuves.trous(reads)
        bilan(step, "fois" to REPETITIONS, "parties" to n, "trous" to holes, "coupures" to cuts.size, "partie_absente" to if (known) missed else null)
        feu(step, (if (holes == 0 && cuts.isEmpty() && missed == 0) Feu.VERT else Feu.ROUGE) to "$holes trou(s), ${cuts.size} coupure(s), $missed partie(s) non jouée(s)")
        if (!known) carnet.add(Carnet.NOTE, step, "la partie jouée ne se lit pas ici : seul le son est jugé")
        check(holes == 0) { "$holes quart(s) de seconde muet(s) en changeant de partie" }
        check(cuts.isEmpty()) { "le son se coupe en changeant de partie : ${cuts.distinct().joinToString(", ")}" }
        check(missed == 0) { "$missed partie(s) choisie(s) sur $REPETITIONS ne jouent pas" }
        return "$REPETITIONS fois une autre partie sur $n (lecture par $by) : pas de trou, la partie choisie joue" +
            if (known) "" else " (partie jouée non lue ici)"
    }

    /**
     * Measure (chef 2c): « Mes projets » while the song plays, another project opened, then the first one again.
     * Oracle: no crash, the first song back, no sound after ■ (no ghost voice), its file as it was on the disk.
     */
    private fun quitterEnJouant(step: String): String {
        auStudio()
        val p = lu()
        val before = surDisque { it.nom == p.nom && it.parties == p.parties } ?: return nonMesure(step, "le projet ouvert n'est pas sur le disque")
        val known = listOfNotNull(copie) + appli.projets().orEmpty().keys
        if (known.none { it != p.id }) return nonMesure(step, "un seul projet sur le téléphone")
        var other = ""
        val by = e.lancerLecture()
        try {
            versProjets()
            // The list is lazy: only a row on screen has a node, so the other project is one the list shows.
            // P4b: read once the list shows one of them (an observable state), not the first frame drawn.
            fun visible() = j.tagsMatching(Regex("project_.+")).toSet().let { shown -> known.firstOrNull { it != p.id && "project_$it" in shown } }
            attendre(20_000) { visible() != null }
            other = visible() ?: error("aucun autre projet visible dans « Mes projets » (connus : $known, affichés : ${j.tagsMatching(Regex("project.*"))} ; liste : ${traceProjets()})")
            j.tap("project_$other")
            j.awaitAny(*EssaiEclair.STUDIO, timeoutMs = 30_000)
            check(attendre(10_000) { appli.projet()?.id == other }) { "« Mes projets » › $other n'ouvre pas ce projet" }
            versProjets()
            j.tap("project_${p.id}")
            j.awaitAny(*EssaiEclair.STUDIO, timeoutMs = 30_000)
            check(attendre(10_000) { appli.projet()?.id == p.id }) { "le premier projet ne revient pas (ouvert : ${appli.projet()?.id})" }
        } finally {
            e.arreter()
        }
        var ghost = false
        // The voices' release after ■ is not a ghost: listened from one second on.
        j.idle(1_000)
        attendre(FANTOME_MS) { val r = sonde.lire(); if (r.playing || Ecoute.db(if (r.peak.isFinite()) r.peak else 0f) > Ecoute.SILENCE_DB) ghost = true; false }
        val d = surDisque { it.nom == before.nom && it.parties == before.parties && it.effets == before.effets }
        val intact = d != null && d.nom == before.nom && d.parties == before.parties && d.effets == before.effets
        bilan(step, "autre" to other, "fantome" to ghost, "intact" to intact)
        feu(step, (if (!ghost && intact) Feu.VERT else Feu.ROUGE) to if (ghost) "du son après ■" else if (!intact) "le projet a changé sur le disque" else "revenu, silencieux, intact")
        check(!ghost) { "du son (ou la lecture) après ■, revenu de l'autre projet" }
        check(intact) { "« ${p.nom} » a changé sur le disque : ${d?.parties ?: "aucun fichier"} parties (avant : ${before.parties})" }
        return "lecture par $by, quitté pour un autre projet puis rouvert « ${p.nom} » : intact (${before.parties} parties), rien après ■"
    }

    /**
     * Lot RESTES: what « Mes projets »'s model held when the other project was not shown (the tablet run fails on
     * the CI only). Its list, its flags, how many operations its queue holds; never fails the step otherwise.
     */
    private fun traceProjets(): String = runCatching {
        val models = activites().mapNotNull { a ->
            val store = (a as? androidx.lifecycle.ViewModelStoreOwner)?.viewModelStore ?: return@mapNotNull null
            // The store's own table (its get() is internal): read, never a model made by this trace.
            store.javaClass.declaredFields.filter { Map::class.java.isAssignableFrom(it.type) }
                .flatMap { (it.apply { isAccessible = true }.get(store) as Map<*, *>).values }
                .firstNotNullOfOrNull { it as? com.pocketstudio.app.projects.ProjectsViewModel }
        }
        if (models.isEmpty()) return@runCatching "modèle introuvable (${activites().map { it.javaClass.simpleName }})"
        // STABLE-2 diag: the screen collects the list with collectAsStateWithLifecycle, which stops below STARTED;
        // the activities' states say whether the screen could not see the model's list (CI 898, 910: model right, screen late).
        val states = activites().joinToString(", ") { a ->
            "${a.javaClass.simpleName}@${System.identityHashCode(a)}=" +
                ((a as? androidx.lifecycle.LifecycleOwner)?.lifecycle?.currentState ?: "?")
        }
        "activités : [$states] ; " + models.joinToString(" | ") { vm ->
            val ui = vm.state.value
            fun champ(name: String) = runCatching {
                vm.javaClass.getDeclaredField(name).apply { isAccessible = true }.get(vm).toString()
            }.getOrElse { "?" }
            "modèle@${System.identityHashCode(vm)} projets=${ui.projects.map { "${it.id}:${it.name}" }}, loading=${ui.loading}, busy=${ui.busy}, " +
                "message=${ui.message}, file : opérations en attente ou en cours=${champ("running")}, " +
                "premier projet en attente=${champ("starterPending")}, opération en cours : nom non lisible"
        }
    }.getOrElse { "trace impossible (${it.javaClass.simpleName}: ${it.message})" }

    /** The app's activities: the test runner's monitor when there is one (Robolectric), else the app's thread. */
    private fun activites(): List<android.app.Activity> {
        runCatching {
            val reg = Class.forName("androidx.test.runner.lifecycle.ActivityLifecycleMonitorRegistry")
            val monitor = reg.getMethod("getInstance").invoke(null)
            val stage = Class.forName("androidx.test.runner.lifecycle.Stage")
            val found = stage.enumConstants!!.flatMap { st ->
                @Suppress("UNCHECKED_CAST")
                (monitor.javaClass.getMethod("getActivitiesInStage", stage).invoke(monitor, st) as Collection<android.app.Activity>)
            }
            if (found.isNotEmpty()) return found.distinct()
        }
        return runCatching {
            val at = Class.forName("android.app.ActivityThread")
            val thread = at.getMethod("currentActivityThread").invoke(null)
            val records = at.getDeclaredField("mActivities").apply { isAccessible = true }.get(thread) as Map<*, *>
            records.values.mapNotNull { r ->
                r?.javaClass?.getDeclaredField("activity")?.apply { isAccessible = true }?.get(r) as? android.app.Activity
            }
        }.getOrDefault(emptyList())
    }

    /** One scenario of the run: its step's name, what the report calls it, whose use it is. */
    data class Scenario(
        val id: String, val label: String, val niveau: String, val maxMs: Long,
        /** Its usual length on a phone (the run's estimate, under 20 min in all), and the precise result its oracle reads. */
        val estimeS: Int = 0, val oracle: String = "",
        /** A table line of the full pack (« style:techno », « muet:1 »…); null: one of the quick pack's own. */
        val geste: String? = null,
        /** The fix code a check replays (« REV-73 »): kept for the reports, never in the title. */
        val code: String = "",
    )

    companion object {
        const val DEBUTANT = "debutant"
        const val ECRANS = "ecrans"
        const val PROJET = "projet"
        const val STRUCTURE = "structure"
        const val EFFETS = "effets"
        const val LIVE = "live"

        /** The names « Tout tester » writes its export's and its latency's lights under. */
        const val EXPORT = "export_m4a"
        const val LATENCE = "latence"
        const val DECROCHAGES = "decrochages"

        // Added on 2026-11-22 (30 scenarios).
        const val TEMPO = "tempo"
        const val MUET = "muet"
        const val ANNULER = "annuler_retablir"
        const val PADS = "pads_live"
        const val DUPLIQUER = "dupliquer"
        const val RENOMMER = "renommer"
        const val SUPPRIMER = "supprimer"
        const val SOLO = "solo"
        const val REPRISE = "reprise_fermeture"
        const val ARRIERE_PLAN = "arriere_plan"
        const val EFFETS_PLUSIEURS = "effets_plusieurs"

        /** Why an effect scenario is not measured when it cannot take its effect off (no « Annuler » in the bar). */
        const val LAISSE = "pas de bouton « Annuler » dans la barre (réglage de l'appli) : l'effet reste sur la piste"
        const val ANNULER_EFFET = "annuler_effet"
        const val TEMPO_LECTURE = "tempo_lecture"
        const val ROTATION_LECTURE = "rotation_lecture"
        const val LECTURE_LONGUE = "lecture_longue"

        /** The names « Tout tester » writes these lights under. */
        const val EXPORT_WAV = "export_wav"
        const val EXPORT_FLAC = "export_flac"
        const val IMAGES = "images"
        const val STYLE_TRANCE = "style_trance"
        const val STYLE_DUBSTEP = "style_dubstep"
        const val STYLE_DNB = "style_dnb"
        const val GUIDE = "guide_house"

        /** The name the robot gives its copy: the only project, with this run's copy, it may delete. */
        const val NOM_ROBOT = "BenStudio Test (copie du robot)"

        /** The effects put together on one strip, and the one added then undone. */
        val TROIS = listOf("EQ", "COMPRESSOR", "FILTER")
        const val EFFET_ANNULE = "COMPRESSOR"
        const val PISTES_MAX = 8
        const val PAS_TEMPO = 5

        /** The whole run's estimated length at most (Benjamin, 2026-11-22: « le passage entier reste sous 20 min »). */
        const val DUREE_MAX_S = 20 * 60

        /**
         * The packs (Benjamin, 2026-11-22: 100 scenarios more, the whole run under 45 min, else a choice): the quick one
         * (the first 31, under [DUREE_MAX_S]) and the full one (all of them, under [DUREE_COMPLET_MAX_S] by estimate:
         * the estimates are about twice the phone's real time, 7 min 27 s for the quick pack's 19).
         */
        const val RAPIDE = "rapide"
        const val COMPLET = "complet"
        /** « Refaire les ratés »: the scenarios failed or not measured in the 2026-11-22 run (sound cut, Android Auto). */
        const val RATES = "rates"
        /** BenStudio Test v23 (0.22.23): the four scenarios that failed on Benjamin's phone. */
        val RATES_IDS = setOf("effet_widener", "effet_radio", "latence", "images")
        /** The 74 scenarios v23 passed: no program offers them any more (lot C2, D1). */
        val PASSES_V23 = setOf("annuler_retablir", "pads_live", "arriere_plan", "lecture_longue", "style_techno", "style_detroit", "style_acid_techno", "style_hard_techno", "style_industrial_techno", "style_retro_techno", "style_acidcore", "style_deep_house", "style_tech_house", "style_acid_house", "style_uk_garage", "style_jump_up", "style_minimal", "style_gabber", "style_afro_house", "style_speed_garage", "style_amapiano", "style_disco", "style_liquid_dnb", "style_neurofunk", "style_jungle", "style_riddim", "style_trap", "style_drill", "style_phonk", "style_boom_bap", "style_grime", "style_jersey_club", "style_lofi", "style_reggaeton", "style_afrobeats", "style_synthwave", "style_pop", "effet_compressor", "effet_saturation", "effet_chorus", "effet_filter", "effet_pump", "effet_flanger", "effet_phaser", "effet_gate", "effet_tremolo", "effet_bitcrusher", "effet_param_eq", "effet_robot", "effet_wah", "effet_vinyl", "effet_chopper", "effet_distortion", "effet_echo", "effet_ping_pong", "effet_reverb", "effet_auto_pan", "effet_ott", "effet_freq_shift", "effet_tape_stop", "effet_wobble", "effet_clipper", "effet_bass_exciter", "tempo_bas", "partie_retirer", "partie_dupliquer", "partie_montee", "pad_2", "pad_3", "pad_4", "pad_5", "pad_6", "pad_7", "pad_8")
        /** The 12 robot steps v23's second report saw green (chef 2026-12-08): « Tout tester » drops them too. */
        val VERTS_ROBOT_V23 = setOf(
            "v19_fix_lot_aide_2", "v19_fix_fix_er2", "v19_fix_n29", "v15_fix_cs_g2_dubstep", "v15_fix_cs_g2_zero", "v15_fix_cs_g1",
            "v15_fix_p_g12", "v15_fix_p_g15", "v15_fix_cs_9", "v15_fix_p_g7", "v15_fix_cs_7", "v16_fix_c1",
        )
        val PAQUETS = listOf(RAPIDE, COMPLET, RATES, PARTIE_1, PARTIE_2, RecetteRobot.PAQUET, ScenariosRemix.PAQUET)
        const val DUREE_COMPLET_MAX_S = 65 * 60
        private const val PAQUET = "paquet"

        /** A pack's scenarios. */
        /** The check titles that were notes for the robot's authors, said the way Benjamin sees them (R5). */
        private val CLAIRS = mapOf(
            "limiteur coupable dans Partager" to "le limiteur se coupe dans Partager",
            "le tampon revient après un style lourd" to "le son se remet d'aplomb après un style lourd",
            "Plus en Simple : ses seules tuiles" to "en mode Simple, « Plus » ne montre que ses tuiles",
            "titre et Défi du Live" to "le titre et le Défi du Pad Live",
            "Mes projets couché" to "« Mes projets » avec le téléphone couché",
            "longueur Moyen dans l'assistant" to "la longueur « Moyen » dans l'assistant",
            "le bouton ajuster de la chronologie répond" to "le bouton « ajuster » de la ligne du temps répond",
            "renommer une partie depuis la chronologie" to "renommer une partie depuis la ligne du temps",
            "jamais « tuto Facile »" to "le mot « tuto Facile » n'apparaît jamais",
            "pas de Hz ni dB en Simple" to "en mode Simple, ni Hz ni dB à l'écran",
            "aucun mot anglais" to "aucun mot anglais à l'écran",
        )

        /** [label] made clear when it was a note for the robot's authors (see [CLAIRS]). */
        fun clair(label: String): String = CLAIRS[label] ?: label

        /** A title shown to Benjamin: a short French sentence, capital first. */
        fun phrase(label: String): String = label.replaceFirstChar { it.uppercase() }

        fun liste(paquet: String): List<Scenario> = when (paquet) {
            RAPIDE -> LISTE.filter { it.geste == null }
            RATES -> LISTE.filter { it.id in RATES_IDS }
            PARTIE_1 -> PARTIE_1_LISTE
            PARTIE_2 -> PARTIE_2_LISTE
            TOUS -> TOUTES
            RecetteRobot.PAQUET -> RecetteRobot.LISTE
            ScenariosRemix.PAQUET -> ScenariosRemix.LISTE
            else -> LISTE
        }

        /** The pack the logbook's last scenarios were played in (none noted: the full list). */
        fun paquet(lines: List<Carnet.Ligne>): String {
            val ids = TOUTES.map { it.id }.toSet()
            return lines.lastOrNull { it.step in ids && it.kind == Carnet.NOTE && it.text.startsWith("$PAQUET;") }?.text?.substringAfter(';')?.takeIf { it in PAQUETS } ?: COMPLET
        }

        /** The slider's smallest move the oracle takes, the tempo's ×2 or ÷2 touches, the repetitions. */
        const val PAS_CURSEUR = 0.05f
        const val FOIS_TEMPO = 3

        /** How long the tempo must stay the same to be read as settled. */
        const val POSE_MS = 600L

        private val LECTEUR = Regex("^(part_play|song_section_play)_(\\d+)$")
        private val SECTION_OUVRIR = Regex("^song_section_open_\\d+$")
        const val REPETITIONS = 10
        const val FONDS = 5

        /** A part queued while the song plays starts at the next part's edge: this long at most (a long part at a slow tempo). */
        const val PARTIE_ATTENTE_MS = 12_000L

        /** After ■: this long listened for a ghost voice (sound or playing state). */
        const val FANTOME_MS = 2_000L

        /** The styles the quick pack has no scenario of (the assistant's, by its order), and its favourites among them. */
        val STYLES_NEUFS = listOf(
            "techno", "detroit", "acid_techno", "hard_techno", "industrial_techno", "retro_techno", "acidcore",
            "deep_house", "tech_house", "acid_house", "uk_garage", "jump_up",
            "minimal", "gabber", "afro_house", "speed_garage", "amapiano", "disco", "liquid_dnb", "neurofunk", "jungle", "riddim",
            "trap", "drill", "phonk", "boom_bap", "grime", "jersey_club", "lofi", "reggaeton", "afrobeats", "synthwave", "pop",
        )
        private const val FAVORIS_NEUFS = 12

        /** The exports of other styles: a new song of the style, then its file read back. */
        val EXPORTS_STYLES = listOf("techno" to "m4a", "lofi" to "wav", "trap" to "flac")

        /** The screens opened while the song plays: the tab and its marker. */
        val ECRANS_LECTURE = mapOf(
            "mix" to listOf("tab_Mix" to "mixer"),
            "live" to listOf("tab_Live" to "live_screen"),
            "va_et_vient" to List(5) { listOf("tab_Mix" to "mixer", "tab_Structure" to "structure_parts") }.flatten(),
        )

        private fun qui(niveau: String) = when (niveau) {
            NIVEAU_DEBUTANT -> "Débutant"
            NIVEAU_MOYEN -> "Moyen"
            NIVEAU_PRO -> "Pro"
            NIVEAU_CURIEUX -> "Curieux"
            NIVEAU_MOTIVE -> "Débutant motivé"
            NIVEAU_CONFIRME -> "Confirmé"
            else -> "Mesure"
        }

        /** The full pack's 100 scenarios, by tables. */
        private fun tables(): List<Scenario> = buildList {
            STYLES_NEUFS.forEachIndexed { i, st ->
                val niveau = when {
                    st in ToutTester.LOURDS -> NIVEAU_MESURE
                    i < FAVORIS_NEUFS -> NIVEAU_DEBUTANT
                    (i - FAVORIS_NEUFS) % 2 == 0 -> NIVEAU_MOYEN
                    else -> NIVEAU_MESURE
                }
                add(Scenario("style_$st", "${qui(niveau)} : un morceau ${st.replace('_', ' ')}", niveau, 360_000, 40, "le moteur joue, le son sort, les décrochages", "style:$st"))
            }
            for (ch in 1..3) add(Scenario("piste${ch + 1}_muet", "Débutant : couper la piste ${ch + 1} (Muet)", NIVEAU_DEBUTANT, 90_000, 10, "le « muet » de la piste dans le projet et sur le disque", "muet:$ch"))
            for (ch in listOf(0, 2, 3)) add(Scenario("piste${ch + 1}_solo", "Moyen : la piste ${ch + 1} en solo", NIVEAU_MOYEN, 90_000, 10, "le « solo » de la piste dans le projet et sur le disque", "solo:$ch"))
            for (ch in 0 until PISTES) add(Scenario("piste${ch + 1}_volume", "Débutant : le volume de la piste ${ch + 1}", NIVEAU_DEBUTANT, 90_000, 10, "le volume de la piste dans le projet et sur le disque", "volume:$ch"))
            for (ch in 0 until PISTES) add(Scenario("piste${ch + 1}_pan", "Moyen : le panoramique de la piste ${ch + 1}", NIVEAU_MOYEN, 90_000, 10, "le panoramique de la piste dans le projet et sur le disque", "pan:$ch"))
            for (type in EffectType.entries.filter { it != EffectType.NONE && it.name != EFFET }) {
                add(Scenario("effet_${type.name.lowercase(Locale.ROOT)}", "Pro : l'effet ${type.name.lowercase(Locale.ROOT).replace('_', ' ')} sur une piste", NIVEAU_PRO, 120_000, 14, "l'effet dans le projet et sur le disque ; le son sans NaN", "effet:${type.name}"))
            }
            add(Scenario("tempo_bas", "Pro : le tempo divisé par 2, trois fois", NIVEAU_PRO, 90_000, 15, "le tempo descendu, sur le disque ; la lecture avec du son", "tempo:bas"))
            add(Scenario("tempo_haut", "Pro : le tempo doublé, trois fois", NIVEAU_PRO, 90_000, 15, "le tempo monté, sur le disque ; la lecture avec du son", "tempo:haut"))
            add(Scenario("tempo_haut_lecture", "Pro : le tempo doublé en jouant", NIVEAU_PRO, 90_000, 15, "le tempo monté, sur le disque ; la lecture sans arrêt", "tempo:haut_lecture"))
            for ((st, format) in EXPORTS_STYLES) {
                add(Scenario("export_style_${st}_$format", "Moyen : un morceau $st exporté en ${format.uppercase(Locale.ROOT)}", NIVEAU_MOYEN, 600_000, 75, "le fichier relu : durée, crête, temps pris", "export:$st:$format"))
            }
            add(Scenario("partie_inserer", "Moyen : insérer une partie puis annuler", NIVEAU_MOYEN, 90_000, 12, "une partie de plus (projet, disque), puis comme avant", "partie:part_insert_$PARTIE:1"))
            add(Scenario("partie_retirer", "Moyen : retirer une partie puis annuler", NIVEAU_MOYEN, 90_000, 12, "une partie de moins (projet, disque), puis comme avant", "partie:part_remove_$PARTIE:-1"))
            add(Scenario("partie_dupliquer", "Moyen : dupliquer une partie puis annuler", NIVEAU_MOYEN, 90_000, 12, "une partie de plus (projet, disque), puis comme avant", "partie:part_duplicate_$PARTIE:1"))
            add(Scenario("partie_montee", "Pro : une montée avant une partie, puis annuler", NIVEAU_PRO, 90_000, 12, "une courbe de montée et une partie de plus (projet, disque), puis comme avant", "montee:part_buildup_4"))
            add(Scenario("partie_fin", "Pro : ajouter une fin, puis annuler", NIVEAU_PRO, 90_000, 12, "une partie de plus (projet, disque), puis comme avant", "partie:part_ending:1"))
            for (i in 1..7) add(Scenario("pad_${i + 1}", "Débutant : le pad ${i + 1} du Live", NIVEAU_DEBUTANT, 60_000, 8, "le moteur joue et la crête du son", "pad:$i"))
            add(Scenario("lecture_mix", "Moyen : ouvrir le Mix en jouant", NIVEAU_MOYEN, 90_000, 12, "le transport joue sur le Mix, le son sort", "ecrans:mix"))
            add(Scenario("lecture_live", "Moyen : ouvrir le Live en jouant", NIVEAU_MOYEN, 90_000, 12, "le transport joue sur le Live, le son sort", "ecrans:live"))
            add(Scenario("lecture_va_et_vient", "Moyen : passer 5 fois du Mix à la Structure en jouant", NIVEAU_MOYEN, 90_000, 20, "le transport joue à chaque écran, le son sort", "ecrans:va_et_vient"))
            add(Scenario("jouer_arreter_10", "Mesure : 10 fois jouer puis arrêter", NIVEAU_MESURE, 180_000, 40, "chaque départ avec du son, chaque arrêt ; ni NaN", "repetition:jouer"))
            add(Scenario("fond_reprise_5", "Mesure : 5 fois au fond puis devant, en jouant", NIVEAU_MESURE, 180_000, 45, "la musique au fond et le studio revenu, chaque fois", "repetition:fond"))
            add(Scenario("changer_partie_10", "Mesure : 10 fois changer de partie en jouant", NIVEAU_MESURE, 180_000, 50, "aucun silence de plus de 200 ms, la partie choisie jouée, pas de plantage", "repetition:partie"))
            add(Scenario("quitter_en_jouant", "Mesure : quitter en jouant, ouvrir un autre projet, revenir", NIVEAU_MESURE, 180_000, 60, "pas de plantage, pas de son fantôme après l'arrêt, projet intact sur le disque", "repetition:quitter"))
            for (st in ToutTester.GUIDE.drop(1)) add(Scenario("guide_$st", "Débutant : le Guide sur un morceau $st", NIVEAU_DEBUTANT, 480_000, 120, "« Tout est fait » à l'écran du Guide", "guide:$st"))
        }

        const val NIVEAU_DEBUTANT = "débutant"
        const val NIVEAU_MOYEN = "moyen"
        const val NIVEAU_PRO = "pro"
        const val NIVEAU_MESURE = "mesure"
        /** PLAN-NIVEAUX's five levels (the parties of BenStudio Test 0.23): curious, motivated beginner, confirmed. */
        const val NIVEAU_CURIEUX = "curieux"
        const val NIVEAU_MOTIVE = "débutant motivé"
        const val NIVEAU_CONFIRME = "confirmé"

        /** The parties of BenStudio Test 0.23: « partie 1 » replays every bug fixed since 0.22.1, « partie 2 » new zones, every level. */
        const val PARTIE_1 = "partie1"
        const val PARTIE_2 = "partie2"
        /** Every scenario ([TOUTES]): a retest may pick any of them; not a pack of its own on the screen. */
        const val TOUS = "tous"
        const val P1_EXPORT_3X = "p1_export_lecture_3x"
        const val P1_ANNULER_PAIRE = "p1_annuler_paire"
        const val P1_GRIS = "p1_gris_jamais"
        const val P1_LUFS = "p1_lufs_drop"
        const val P1_COMPTEUR = "p1_live_compteur_arrete"
        const val P1_NOMS_LIVE = "p1_live_noms_taille"
        const val P1_SONS = "p1_sons_entete"
        const val P1_PISTES = "p1_structure_pistes"
        const val P1_IMAGES = "p1_lumieres_images"
        const val P1_LATENCE = "p1_latence_chemin"
        const val P2_AIDE = "p2_aide_curieux"
        const val P2_LIVE = "p2_live_compteur"
        const val P2_STEMS = "p2_export_pistes"

        /** Three exports of one song are the same file within this length (s) and peak (dB); Live names one size within this (sp). */
        const val ECART_S = 0.05
        const val ECART_DB = 0.5
        const val ECART_SP = 0.5f

        /** The three exports read back are one file (same length, same peak). */
        internal fun memesFichiers(lus: List<Relecture.Relu>): Boolean = lus.size >= 2 &&
            lus.maxOf { it.secondes } - lus.minOf { it.secondes } <= ECART_S && lus.maxOf { it.creteDbtp } - lus.minOf { it.creteDbtp } <= ECART_DB

        /** The « au lieu de » line says what it measured: « Drop : … » when the target aims at the Drop, a plain one for the whole song. */
        internal fun phraseLufsJuste(phrase: String, cibleDrop: Boolean): Boolean = phrase.trimStart().startsWith("Drop") == cibleDrop

        /** Every size within [ECART_SP] of the others. */
        internal fun memeTaille(sizes: List<Float>): Boolean = sizes.isNotEmpty() && sizes.max() - sizes.min() <= ECART_SP

        val V11_PARTIE_1_LISTE: List<Scenario> = listOf(
            Scenario(P1_EXPORT_3X, "Exporter 3 fois en jouant, le même acid", NIVEAU_MOYEN, 600_000, 150, "les trois fichiers relus : même durée (±0,05 s), même crête (±0,5 dB)"),
            Scenario(P1_ANNULER_PAIRE, "↶ et ↷ ensemble, en haut et sous le pouce", NIVEAU_DEBUTANT, 90_000, 15, "chaque ↶ affiché a son ↷ à côté (barre du haut, barre du pouce)"),
            Scenario(P1_GRIS, "Un ↶/↷ grisé n'est jamais touché", NIVEAU_DEBUTANT, 90_000, 15, "↶ actif après un changement, ↷ actif après « Annuler », ↷ grisé après « Rétablir »"),
            Scenario(P1_LUFS, "La phrase LUFS dit « Drop »", NIVEAU_PRO, 300_000, 45, "la ligne « au lieu de » du bilan commence par « Drop » quand la cible vise le Drop"),
            Scenario(P1_COMPTEUR, "Le compteur du Live à l'arrêt", NIVEAU_DEBUTANT, 60_000, 10, "le texte du compteur contient « Arrêté »"),
            Scenario(P1_NOMS_LIVE, "Les noms du Live d'une seule taille", NIVEAU_MOYEN, 60_000, 10, "la taille de police de chaque nom de colonne, toutes égales (±0,5 sp)"),
            Scenario(P1_SONS, "L'en-tête de Sons", NIVEAU_MOYEN, 60_000, 8, "pas de ligne du projet sur l'écran Sons"),
            Scenario(P1_PISTES, "Les noms des courbes de la Structure", NIVEAU_PRO, 60_000, 10, "aucune courbe de la ligne du temps ne répète le nom d'une piste"),
            Scenario(P1_IMAGES, "Les lumières de lecture fluides", NIVEAU_MESURE, 120_000, 25, "images par seconde et images sautées pendant la lecture"),
            Scenario(P1_LATENCE, "Le chemin de la latence", NIVEAU_MESURE, 120_000, 20, "trois allers-retours haut-parleur → micro, leur médiane en ms"),
            Scenario("p1_style_relance_reggaeton", "Reggaeton après une relance", NIVEAU_MOYEN, 300_000, 60, "studio relancé, puis le morceau reggaeton joue (son, ni NaN)", "relance:reggaeton"),
            Scenario("p1_style_relance_lofi", "Lofi après une relance", NIVEAU_MOYEN, 300_000, 60, "studio relancé, puis le morceau lofi joue (son, ni NaN)", "relance:lofi"),
            Scenario("p1_export_m4a_grime", "Un morceau grime en M4A", NIVEAU_MOYEN, 600_000, 75, "le fichier relu : durée, crête, temps pris", "export:grime:m4a"),
            Scenario("p1_export_m4a_disco", "Un morceau disco en M4A", NIVEAU_MOYEN, 600_000, 75, "le fichier relu : durée, crête, temps pris", "export:disco:m4a"),
            Scenario("p1_export_m4a_uk_garage", "Un morceau uk garage en M4A", NIVEAU_MOYEN, 600_000, 75, "le fichier relu : durée, crête, temps pris", "export:uk_garage:m4a"),
            Scenario("p1_effet_freq_shift", "L'effet freq shift sur une piste", NIVEAU_PRO, 120_000, 14, "l'effet dans le projet et sur le disque ; le son sans NaN", "effet:FREQ_SHIFT"),
            Scenario("p1_partie_retirer", "Retirer une partie puis annuler", NIVEAU_MOYEN, 90_000, 12, "une partie de moins (projet, disque), puis comme avant", "partie:part_remove_$PARTIE:-1"),
        )
        val V11_PARTIE_2_LISTE: List<Scenario> = listOf(
            Scenario(P2_AIDE, "Curieux : ouvrir l'aide puis revenir", NIVEAU_CURIEUX, 60_000, 10, "la page d'aide à l'écran, puis fermée par « retour »"),
            Scenario(P2_LIVE, "Débutant motivé : jouer le Live et lire son compteur", NIVEAU_MOTIVE, 60_000, 12, "le compteur sans « Arrêté » en jouant, avec « Arrêté » à l'arrêt"),
            Scenario("p2_export_video_house", "Moyen : une vidéo 9:16 d'un morceau house", NIVEAU_MOYEN, 600_000, 90, "le MP4 relu : durée, crête, debout en 9:16", "export:house:video"),
            Scenario("p2_montee_confirme", "Confirmé : une montée avant le Drop, puis annuler", NIVEAU_CONFIRME, 90_000, 12, "une courbe de montée et une partie de plus (projet, disque), puis comme avant", "montee:part_buildup_4"),
            Scenario(P2_STEMS, "Pro : exporter les pistes séparées", NIVEAU_PRO, 600_000, 90, "un fichier par piste, tous de la même longueur (±0,05 s)"),
        )

        const val V12_P1_MIX = "v12_p1_mix_retouche"
        const val V12_P1_BOUCLE = "v12_p1_export_boucle_3x"
        const val V12_P1_EXPORT_3X = "v12_p1_export_lecture_3x"
        const val V12_P1_JOURNAL = "v12_p1_partie_retiree_journal"
        const val V12_P1_ANNULER = "v12_p1_annuler_retablir_partie"
        const val V12_P1_IMAGES = "v12_p1_lumieres_images"
        const val V12_P2_REGARDER = "v12_p2_tempo_regarder"
        const val V12_P2_ALLER_RETOUR = "v12_p2_tempo_aller_retour"
        const val V12_P2_MUET_SOLO = "v12_p2_muet_solo"
        const val V12_P2_DUPLIQUER = "v12_p2_dupliquer_deux"
        const val V12_P2_DOUBLE = "v12_p2_tempo_double_moitie"
        const val V12_P2_WAV_FLAC = "v12_p2_export_wav_flac"

        /** Strip 1's « ⋯ »: on the screen, the Mix shows its strips. How long the Mix touched again has to bring them back. */
        const val STRIP_0 = "strip_more_0"
        const val RETOUR_MS = 3_000L

        /** Part [PARTIE] + 1's « Retirer » and « Dupliquer »; the journal's lines read; « + » then « − » touched this many times. */
        val RETIRER get() = "part_remove_$PARTIE"
        val DUPLIQUER_TAG get() = "part_duplicate_$PARTIE"
        const val JOURNAL_LIGNES = 200
        const val FOIS_ALLER = 3

        /** The app's journal line for a part removed: « Partie N retirée (A parties → B) ». */
        val RETIREE = Regex("Partie (\\d+) retirée \\((\\d+) parties → (\\d+)\\)")

        /** BenStudio Test v12, partie 1: each fix since v11 not yet seen by a tester, and the three failures of report 0.22.1-7 measured better. */
        val PARTIE_1_LISTE: List<Scenario> = listOf(
            Scenario(V12_P1_MIX, "Retoucher Mix ramène les pistes en haut", NIVEAU_DEBUTANT, 60_000, 10, "carte d'export en vue, Mix retouché : le « ⋯ » de la piste 1 à l'écran en moins de 3 s"),
            Scenario(V12_P1_BOUCLE, "Exporter 3 fois en jouant, la boucle reste choisie", NIVEAU_MOYEN, 600_000, 120, "après chaque export, le choix lu est « Loop » ; les trois WAV relus identiques (±0,05 s, ±0,5 dB)"),
            Scenario(V12_P1_EXPORT_3X, "3 exports acid en jouant, mesurés un par un", NIVEAU_MOYEN, 600_000, 150, "pour chaque M4A : choix, durée, durée attendue, crête ; les trois identiques (±0,05 s, ±0,5 dB)"),
            Scenario(V12_P1_JOURNAL, "Retirer une partie l'écrit au journal", NIVEAU_MOYEN, 90_000, 12, "une ligne « Partie N retirée (A parties → B) » neuve au journal, N, A et B justes"),
            Scenario(V12_P1_ANNULER, "↶ puis ↷ après une partie retirée", NIVEAU_DEBUTANT, 90_000, 15, "parties : une de moins, ↶ la rend, ↷ la reprend (projet et disque)"),
            Scenario(V12_P1_IMAGES, "Les lumières de lecture, mieux mesurées", NIVEAU_MESURE, 120_000, 25, "images par seconde, images sautées, et si la lecture jouait encore"),
            Scenario("v12_p1_effet_freq_shift", "L'effet freq shift, avec l'écran en cas d'échec", NIVEAU_PRO, 120_000, 14, "l'effet dans le projet et sur le disque ; le son sans NaN ; sinon les repères fx_ à l'écran", "effet:FREQ_SHIFT"),
        )

        /** BenStudio Test v12, partie 2: new zones (none of v11's), one level each at least. */
        val PARTIE_2_LISTE: List<Scenario> = listOf(
            Scenario(V12_P2_REGARDER, "Curieux : regarder le tempo sans rien changer", NIVEAU_CURIEUX, 60_000, 8, "la feuille du tempo ouverte puis fermée ; le tempo identique (projet, disque)"),
            Scenario(V12_P2_ALLER_RETOUR, "Débutant motivé : tempo + 3 fois puis − 3 fois", NIVEAU_MOTIVE, 90_000, 15, "le tempo monte 3 fois, puis revient exactement (projet, disque)"),
            Scenario(V12_P2_MUET_SOLO, "Moyen : une piste en muet et une en solo", NIVEAU_MOYEN, 90_000, 15, "muet de la piste 1 et solo de la piste 2 ensemble (projet, disque), puis enlevés"),
            Scenario(V12_P2_DUPLIQUER, "Confirmé : dupliquer deux fois une partie", NIVEAU_CONFIRME, 90_000, 15, "deux parties de plus (projet, disque), puis comme avant après deux ↶"),
            Scenario(V12_P2_DOUBLE, "Confirmé : tempo ×2 puis ÷2", NIVEAU_CONFIRME, 90_000, 12, "le tempo double, puis exactement celui d'avant (projet, disque)"),
            Scenario(V12_P2_WAV_FLAC, "Pro : la boucle en WAV et en FLAC", NIVEAU_PRO, 600_000, 90, "les deux fichiers relus de la même longueur (±0,05 s)"),
        )

        /** The beginner's song (a common one: the heavy styles are « Tout tester »'s). */
        const val STYLE = "house"

        /** The part the break goes after (the second: its sheet has every intention). */
        const val PARTIE = 1

        /** The effect added (short, never refused for being « long »), and the strips tried for a free slot. */
        const val EFFET = "EQ"
        const val PISTES = 4

        /** Rows of « Mes projets » from which the list may run past the screen. */
        const val LISTE_PLEINE = 5

        val LISTE = listOf(
            Scenario(DEBUTANT, "Débutant : un morceau par l'assistant, et il joue", NIVEAU_DEBUTANT, 420_000, 90, "le moteur joue et le son sort (ni silence ni NaN)"),
            Scenario(ECRANS, "Débutant : les cinq écrans s'ouvrent", NIVEAU_DEBUTANT, 120_000, 30, "le repère de chaque écran à l'écran"),
            Scenario(TEMPO, "Débutant : changer le tempo", NIVEAU_DEBUTANT, 90_000, 15, "le tempo du projet et du disque"),
            Scenario(MUET, "Débutant : couper une piste (Muet)", NIVEAU_DEBUTANT, 90_000, 12, "le « muet » de la piste dans le projet et sur le disque"),
            Scenario(ANNULER, "Débutant : annuler puis rétablir", NIVEAU_DEBUTANT, 90_000, 15, "le nombre de parties après chaque geste, puis sur le disque"),
            Scenario(PADS, "Débutant : toucher un pad du Live", NIVEAU_DEBUTANT, 90_000, 15, "le moteur joue et la crête du son"),
            Scenario(PROJET, "Moyen : le morceau est enregistré et se rouvre", NIVEAU_MOYEN, 120_000, 20, "le projet relu sur le disque, rouvert par « Continuer »"),
            Scenario(STRUCTURE, "Moyen : ajouter un break à la structure", NIVEAU_MOYEN, 120_000, 15, "le nombre de parties du projet et du disque"),
            Scenario(DUPLIQUER, "Moyen : dupliquer le morceau", NIVEAU_MOYEN, 90_000, 15, "un projet de plus sur le disque, avec les mêmes parties"),
            Scenario(RENOMMER, "Moyen : renommer la copie", NIVEAU_MOYEN, 90_000, 15, "le nom de la copie sur le disque"),
            Scenario(SUPPRIMER, "Moyen : supprimer la copie", NIVEAU_MOYEN, 90_000, 12, "la copie absente de la liste du disque"),
            Scenario(SOLO, "Moyen : une piste en solo", NIVEAU_MOYEN, 90_000, 12, "le « solo » de la piste dans le projet et sur le disque"),
            Scenario(REPRISE, "Moyen : fermer le studio et le rouvrir", NIVEAU_MOYEN, 150_000, 20, "le même projet (id et parties) après la réouverture"),
            Scenario(ARRIERE_PLAN, "Moyen : la musique continue au fond", NIVEAU_MOYEN, 90_000, 20, "le transport joue et le son sort, studio derrière"),
            Scenario(EFFETS, "Pro : un effet sur une piste du mixeur", NIVEAU_PRO, 180_000, 25, "l'égaliseur dans le projet, sur le disque et sur la piste ; le son"),
            Scenario(EFFETS_PLUSIEURS, "Pro : trois effets sur une piste", NIVEAU_PRO, 180_000, 25, "les trois effets dans le projet et sur le disque ; le son"),
            Scenario(ANNULER_EFFET, "Pro : annuler un effet ajouté", NIVEAU_PRO, 120_000, 15, "les effets de la piste revenus, projet et disque"),
            Scenario(TEMPO_LECTURE, "Pro : changer le tempo en jouant", NIVEAU_PRO, 90_000, 15, "le tempo du projet ; la lecture sans arrêt ni décrochage"),
            Scenario(ROTATION_LECTURE, "Pro : tourner le téléphone en jouant", NIVEAU_PRO, 120_000, 15, "le transport joue couché puis debout"),
            Scenario(LIVE, "Pro : jouer puis arrêter le Live", NIVEAU_PRO, 120_000, 20, "le moteur joue, le son sort, puis il s'arrête"),
            Scenario(EXPORT, "Export M4A relu", NIVEAU_MOYEN, 600_000, 60, "le fichier relu : durée, crête, temps pris"),
            Scenario(EXPORT_WAV, "Export WAV relu", NIVEAU_MOYEN, 600_000, 45, "le fichier relu : durée, crête, temps pris"),
            Scenario(EXPORT_FLAC, "Export FLAC relu", NIVEAU_PRO, 600_000, 45, "le fichier relu : durée, crête, temps pris"),
            Scenario(LATENCE, "Latence aller-retour", NIVEAU_MESURE, 120_000, 30, "la latence mesurée au micro (médiane)"),
            Scenario(DECROCHAGES, "Décrochages audio (30 s de lecture)", NIVEAU_MESURE, 180_000, 40, "les décrochages, le pire bloc, le plus long écart"),
            Scenario(LECTURE_LONGUE, "Pro : une lecture de 2 minutes", NIVEAU_PRO, 240_000, 125, "les décrochages et l'arrêt sur 2 min"),
            Scenario(IMAGES, "Mémoire et images lentes", NIVEAU_MESURE, 240_000, 50, "la part d'images lentes par écran, la mémoire"),
            Scenario(STYLE_TRANCE, "Débutant : un morceau trance", NIVEAU_DEBUTANT, 360_000, 60, "le moteur joue, le son sort, les décrochages"),
            Scenario(STYLE_DUBSTEP, "Moyen : un morceau dubstep", NIVEAU_MOYEN, 360_000, 60, "le moteur joue, le son sort, les décrochages"),
            Scenario(STYLE_DNB, "Style lourd : drum and bass, décrochages", NIVEAU_MESURE, 360_000, 60, "les décrochages et le pire bloc d'un style lourd"),
            Scenario(GUIDE, "Débutant : le Guide jusqu'au bout", NIVEAU_DEBUTANT, 480_000, 150, "« Tout est fait » à l'écran du Guide"),
        ) + tables()

        /** Every scenario the bench knows: the full pack's, then the two parts of v11's and of v12's (their ids are their own). */
        val TOUTES: List<Scenario> get() = LISTE + V11_PARTIE_1_LISTE + V11_PARTIE_2_LISTE + PARTIE_1_LISTE + PARTIE_2_LISTE + ScenariosTour10.LISTE + ScenariosV15.LISTE + ScenariosV16.LISTE + ScenariosV19.LISTE + RecetteRobot.LISTE + ScenariosRemix.LISTE

        /** [LISTE] as steps without work (to read a logbook). */
        /** The screens a scenario starts from: the studio (its bar, or its rail lying down), the welcome, the projects. */
        /** « Insérer après la partie N »'s choices. */
        private val PICK = Regex("pick_scene_\\d+")
        private val STRIP_MORE = Regex("strip_more_\\d+")
        private val PRET = listOf(*EssaiEclair.STUDIO, "launch", "projects", "welcome")
        private const val ESSAIS_REMISE = 4
        private const val INDICE = "indice"
        private const val SON = "son"
        const val SON_COUPE = "coupé"
        const val SON_ALLUME = "allumé"

        private fun noms(of: List<Scenario>) = of.map { s -> Etape(s.id, s.label, s.maxMs) { "" } }

        /** A scenario the app died in, as the report says it, and when neither its trace nor Android's exit record could be read. */
        const val PLANTAGE = "plantage de l'appli"
        const val PLANTAGE_SANS_CAUSE = "cause non lue (ni trace ni rapport d'Android)"

        const val PASSE = "passé"
        const val ECHOUE = "échoué"
        const val NON_CONCLUANT = "non concluant"
        const val NON_MESURE = "non mesuré"
        const val PAS_JOUE = "pas joué"

        /** One scenario as the logbook has it. */
        data class Resultat(
            val scenario: Scenario, val feu: Feu?, val resultat: String, val detail: String, val secondes: Long?, val mesures: List<Pair<String, String>>,
            /** The failure's clues in the zip: the picture and the tag list (empty: not taken). */
            val indices: List<Pair<String, String>> = emptyList(),
            /** The thresholds a failure by measure passed, each as the value read against its threshold. */
            val seuils: List<String> = emptyList(),
        )

        /** Passed: green, or orange (it works, a number is to be watched); failed: red (the step failed, crashed, or a number is out). */
        fun resultats(lines: List<Carnet.Ligne>): List<Resultat> {
            val list = liste(paquet(lines))
            val feux = Rapport.feux(lines, noms(list))
            return list.map { s ->
                val from = lines.indexOfLast { it.step == s.id && it.kind == Carnet.DEBUT }.coerceAtLeast(0)
                val mine = lines.drop(from).filter { it.step == s.id }
                val begin = mine.firstOrNull { it.kind == Carnet.DEBUT }
                val end = mine.lastOrNull { it.kind == Carnet.REUSSI || it.kind == Carnet.ECHEC || it.kind == Carnet.PLANTAGE }
                val feu = feux[s.id]
                val why = mine.filter { it.kind == Carnet.FEU }.mapNotNull { l -> l.text.split(';', limit = 2).takeIf { Feu.of(it[0]) == feu }?.getOrNull(1)?.takeIf { it.isNotBlank() } }
                val mesures = mine.filter { it.kind == Carnet.MESURE }.flatMap { l -> champs(s.id, l.text) }
                // Nothing could be measured (the sound cut, too many failed measures): neither passed nor failed.
                val nonMesure = mine.lastOrNull { it.kind == Carnet.NOTE && it.text.startsWith("${ToutTester.NON_MESURE};") }
                    ?.text?.substringAfter(';')?.takeIf { feu == Feu.GRIS && end?.kind == Carnet.REUSSI }
                Resultat(
                    s, feu,
                    when (feu) {
                        null -> PAS_JOUE
                        Feu.VERT, Feu.ORANGE -> PASSE
                        Feu.GRIS -> if (nonMesure != null) NON_MESURE else NON_CONCLUANT
                        Feu.ROUGE -> ECHOUE
                    },
                    nonMesure ?: if (end?.kind == Carnet.PLANTAGE) "$PLANTAGE : " + end.text.takeUnless { it.isBlank() || it == Reprise.APPLI_TUEE }.orEmpty().ifBlank { PLANTAGE_SANS_CAUSE } else listOfNotNull(end?.text?.takeIf { it.isNotBlank() }, why.joinToString(", ").takeIf { it.isNotEmpty() && end?.kind == Carnet.REUSSI && feu != Feu.VERT }).joinToString(" ; "),
                    if (begin != null && end != null) (end.atMs - begin.atMs) / 1000 else null,
                    mesures + if (nonMesure != null) emptyList() else mediane(s.id, mine),
                    mine.filter { it.kind == Carnet.NOTE && it.text.startsWith("$INDICE;") }.lastOrNull()?.let { l -> l.text.removePrefix("$INDICE;").split(';').mapNotNull { f -> f.split('=', limit = 2).takeIf { it.size == 2 }?.let { it[0] to it[1] } } }.orEmpty(),
                    if (feu != Feu.ROUGE) emptyList() else mine.filter { it.kind == Carnet.NOTE && it.text.startsWith("${ToutTester.SEUIL};") }.map { it.text.substringAfter(';') }.distinct()
                        // A red without a threshold of its own (« fichier illisible »): its light's reason.
                        .ifEmpty { if (end?.kind == Carnet.REUSSI) why else emptyList() },
                )
            }
        }

        /** A scenario's own numbers: its « bilan » lines, and the export's reading of its file. */
        private fun champs(step: String, text: String): List<Pair<String, String>> {
            val keep = text.startsWith("bilan;") || (step.startsWith("export_") && text.startsWith("octets="))
            if (!keep) return emptyList()
            return text.removePrefix("bilan;").split(';').mapNotNull { f -> f.split('=', limit = 2).takeIf { it.size == 2 && it[1].isNotEmpty() }?.let { it[0] to it[1] } }
        }

        /** The latency's median (the step writes each measure as « ms=… »). */
        private fun mediane(step: String, mine: List<Carnet.Ligne>): List<Pair<String, String>> {
            if (step != LATENCE) return emptyList()
            val ms = mine.filter { it.kind == Carnet.MESURE }.mapNotNull { it.text.removePrefix("ms=").takeIf { v -> v != it.text }?.toDoubleOrNull() }.sorted()
            return if (ms.isEmpty()) emptyList() else listOf("latence_ms" to fmt(ms[ms.size / 2]), "mesures" to ms.size.toString())
        }

        /** « 7 passés, 1 échoué, 1 pas joué ». */
        fun verdict(lines: List<Carnet.Ligne>): String {
            val r = resultats(lines)
            fun n(what: String) = r.count { it.resultat == what }
            return buildList {
                add("${n(PASSE)} passé" + if (n(PASSE) > 1) "s" else "")
                add("${n(ECHOUE)} échoué" + if (n(ECHOUE) > 1) "s" else "")
                if (n(NON_CONCLUANT) > 0) add("${n(NON_CONCLUANT)} non concluant" + if (n(NON_CONCLUANT) > 1) "s" else "")
                if (n(NON_MESURE) > 0) add("${n(NON_MESURE)} non mesuré" + if (n(NON_MESURE) > 1) "s" else "")
                if (n(PAS_JOUE) > 0) add("${n(PAS_JOUE)} pas joué" + if (n(PAS_JOUE) > 1) "s" else "")
            }.joinToString(", ")
        }

        /** scenarios.json: the verdict, the run's length, and each scenario (level, result, light, numbers). */
        fun json(lines: List<Carnet.Ligne>, about: List<Pair<String, String>>): String {
            val r = resultats(lines)
            val items = r.map { x ->
                val numbers = x.mesures.map { (k, v) -> k to (v.toLongOrNull()?.toString() ?: v.toFloatOrNull()?.let { JsonText.number(it) } ?: JsonText.string(v)) }
                JsonText.obj(
                    "id" to JsonText.string(x.scenario.id), "nom" to JsonText.string(x.scenario.label), "niveau" to JsonText.string(x.scenario.niveau),
                    "resultat" to JsonText.string(x.resultat), "feu" to x.feu?.let { JsonText.string(it.mot) }, "secondes" to x.secondes?.toString(),
                    "detail" to JsonText.string(x.detail), "mesures" to JsonText.obj(*numbers.toTypedArray()),
                )
            }
            val levels = niveaux(r).map { n ->
                JsonText.obj("niveau" to JsonText.string(n.niveau), "passes" to n.passes.toString(), "non_mesures" to n.nonMesures.toString(), "scenarios" to n.scenarios.toString())
            }
            return JsonText.obj(
                *about.map { (k, v) -> k to JsonText.string(v) }.toTypedArray(),
                "passage" to JsonText.string("scenarios"), "verdict" to JsonText.string(verdict(lines)), "tout_passe" to r.all { it.resultat == PASSE }.toString(),
                "secondes" to duree(lines)?.toString(), "niveaux" to JsonText.array(levels), "scenarios" to JsonText.array(items),
            )
        }

        /** resume.md: the same in plain French, short enough to be read aloud. */
        fun resume(lines: List<Carnet.Ligne>, about: List<Pair<String, String>>): String = buildString {
            val r = resultats(lines)
            appendLine("# BenStudio Test : scénarios")
            appendLine()
            appendLine("Son : ${son(lines) ?: "inconnu"}")
            appendLine()
            about.forEach { (k, v) -> appendLine("- $k : $v") }
            appendLine()
            appendLine("**Verdict : ${verdict(lines)}**" + (duree(lines)?.let { " (passage de ${it / 60} min ${it % 60} s)" } ?: ""))
            appendLine()
            niveaux(r).forEach { n ->
                appendLine("- Niveau ${n.niveau} : ${n.passes} sur ${n.scenarios}" + if (n.nonMesures > 0) " (${n.nonMesures} non mesuré" + (if (n.nonMesures > 1) "s)" else ")") else "")
            }
            appendLine()
            appendLine("| Scénario | Niveau | Résultat | Durée | Ce qu'il a lu |")
            appendLine("|---|---|---|---|---|")
            for (x in r) {
                val mark = when (x.resultat) {
                    PASSE -> if (x.feu == Feu.ORANGE) "🟠 passé, à surveiller" else "✅ passé"
                    ECHOUE -> "❌ échoué"
                    NON_CONCLUANT -> "⚪ non concluant"
                    NON_MESURE -> if (x.detail.startsWith(ToutTester.SON_COUPE)) "⚪ non mesuré (son coupé)" else "⚪ non mesuré"
                    else -> "pas joué"
                }
                appendLine("| ${x.scenario.label} | ${x.scenario.niveau} | $mark | ${x.secondes?.let { "$it s" } ?: ""} | ${x.detail.replace("|", "/").replace("\n", " ")} |")
            }
            val numbers = r.filter { it.mesures.isNotEmpty() }
            if (numbers.isNotEmpty()) {
                appendLine()
                appendLine("## Mesures")
                numbers.forEach { x -> appendLine("- ${x.scenario.label} : " + x.mesures.joinToString(", ") { (k, v) -> "${k.replace('_', ' ')} $v" }) }
            }
            val clues = r.filter { it.indices.isNotEmpty() || it.seuils.isNotEmpty() }
            if (clues.isNotEmpty()) {
                appendLine()
                appendLine("## Indices")
                clues.forEach { x ->
                    val m = x.indices.toMap()
                    val seuil = if (x.seuils.isEmpty()) "" else "seuil dépassé : ${x.seuils.joinToString(" ; ")} ; "
                    appendLine("- ${x.scenario.label} : $seuil" + "capture ${m["capture"].orEmpty().ifEmpty { "pas prise" }}, tags ${m["tags"].orEmpty().ifEmpty { "pas écrits" }}")
                }
            }
        }

        /** A level's scenarios: passed, not measured (counted apart: neither passed nor failed), all. */
        private data class Niveau(val niveau: String, val passes: Int, val nonMesures: Int, val scenarios: Int)

        private fun niveaux(r: List<Resultat>): List<Niveau> =
            r.groupBy { it.scenario.niveau }.map { (level, of) -> Niveau(level, of.count { it.resultat == PASSE }, of.count { it.resultat == NON_MESURE }, of.size) }

        /** The phone's sound the last scenario began with: « coupé » or « allumé »; null: unknown. */
        fun son(lines: List<Carnet.Ligne>): String? {
            val ids = TOUTES.map { it.id }.toSet()
            return lines.lastOrNull { it.step in ids && it.kind == Carnet.NOTE && it.text.startsWith("$SON;") }?.text?.split(';')?.getOrNull(1)
        }

        /** From the first scenario's beginning to the last line of one. */
        private fun duree(lines: List<Carnet.Ligne>): Long? {
            val ids = TOUTES.map { it.id }.toSet()
            val mine = lines.filter { it.step in ids }
            val begin = mine.firstOrNull { it.kind == Carnet.DEBUT } ?: return null
            return (mine.last().atMs - begin.atMs) / 1000
        }

        fun fmt(v: Float) = if (v.isFinite()) String.format(Locale.ROOT, "%.2f", v) else ""
        fun fmt(v: Double) = String.format(Locale.ROOT, "%.2f", v)
    }
}

/**
 * The open project as a scenario's oracle reads it: in memory (what the screens show) and read back
 * from its file ([disque], null without a file). [effets]: each strip's effects, by name.
 */
data class ProjetVu(
    val id: String, val nom: String, val parties: Int, val effets: List<List<String>>, val disque: Disque?,
    /** The tempo (bpm), and each strip muted or soloed. */
    val tempo: Double = 0.0, val muets: List<Boolean> = emptyList(), val solos: List<Boolean> = emptyList(),
    /** Each strip's volume and pan. */
    val volumes: List<Float> = emptyList(), val pans: List<Float> = emptyList(),
    /** The points of the song's build-up curve ([montee]): a « Montée » draws them, it adds no part. */
    val montee: Int = 0,
    /** The Live cells with something to play, as the grid tags them (`live_pad_<track>_<row>`), row by row. */
    val pads: List<String> = emptyList(),
    /** The song's whole bars before each part, in song order (empty: not read; a « Montée » longer than that adds a part, P-G2). */
    val mesuresAvant: List<Int> = emptyList(),
    /** The song's length in seconds, played once from the start (0: not read). */
    val dureeS: Double = 0.0,
    /** Pad Live's set (its packs, pads and takes) as plain text, so a change to it shows (empty: not read). */
    val padLive: String = "",
) {
    data class Disque(
        val nom: String, val parties: Int, val effets: List<List<String>>,
        val tempo: Double = 0.0, val muets: List<Boolean> = emptyList(), val solos: List<Boolean> = emptyList(),
        val volumes: List<Float> = emptyList(), val pans: List<Float> = emptyList(),
        val montee: Int = 0,
    )

    companion object {
        /** A strip's effects at most (the model's own limit). */
        const val EFFETS_MAX = com.pocketstudio.model.Layers.MAX_INSERTS

        /** The points drawn on [p]'s song build-up curve (what `buildUpBefore` writes; 0: none). */
        fun montee(p: com.pocketstudio.model.Project): Int {
            val target = com.pocketstudio.model.AutoTarget.live(com.pocketstudio.model.AutoTarget.LIVE_BUILD_UP)
            return p.automation.firstOrNull { it.target == target }?.songValues?.count { it != null } ?: 0
        }

        /** The whole bars of [p]'s song before each of its parts (what `buildUpWithRoom` measures). */
        fun mesuresAvant(p: com.pocketstudio.model.Project): List<Int> =
            p.song.indices.map { p.songStepOf(it) / p.stepsPerBar.coerceAtLeast(1) }

        /** [p]'s song length in seconds: its steps (a quarter beat each) at its tempo. */
        fun duree(p: com.pocketstudio.model.Project): Double =
            if (p.tempoBpm <= 0) 0.0 else p.songStepOf(p.song.size) / 4.0 * 60.0 / p.tempoBpm

        /** [p]'s Live cells that have something to play, by the grid's tag, row by row then track by track. */
        fun pads(p: com.pocketstudio.model.Project): List<String> = with(com.pocketstudio.model.LiveSlots) {
            p.allScenes.indices.flatMap { scene ->
                p.liveColumns.filter { of(it) != null && p.cellHasContent(it, scene) }.map { "live_pad_${it}_$scene" }
            }
        }
    }
}
