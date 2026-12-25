package com.pocketstudio.bentest

import com.pocketstudio.app.journey.Journey
import com.pocketstudio.model.StarterWizard
import java.io.File
import java.util.Locale

/** The sound engine's numbers, as the robot reads them (NativeEngine on the phone, made up in the tests). */
interface Sonde {
    /** [playing]: the transport runs (the engine's own word, not the screen's). */
    data class Lecture(
        val xruns: Int, val cpu: Float, val peak: Float, val nonFinite: Boolean, val running: Boolean, val playing: Boolean = false,
        /** T1: the master's short-term loudness (LUFS), the live loudness gain (dB), the song's curve on the master (0..1, null: none). */
        val lufs: Float = Float.NaN, val drive: Float = Float.NaN, val lane: Float? = null,
        /** The slowest callback (render time over its sound's duration, not smoothed) and the longest wait between two callbacks (in callbacks) since the reading before; 0: unknown. */
        val cpuWorst: Float = 0f, val gapWorst: Float = 0f,
        /** Tour 9, C3: the stream's block (frames), output buffer (frames) and rate (Hz), to read a gap in ms; 0: unknown. */
        val burst: Int = 0, val buffer: Int = 0, val rate: Int = 0,
    )

    fun lire(): Lecture
}

/** What the robot needs of the app besides its screens. */
interface Appli {
    /** Opens the studio (the real app's screen) in front. */
    fun ouvrirStudio()

    /** The export as the app shows it: running, its files, its error. */
    fun export(): ExportVu

    /** A picture of every window of the app, written in [file] (JPEG); false when it could not be taken. */
    fun capture(file: File): Boolean

    /** BenStudio Test's screen in front with [question]; waits (at most [maxMs]) for the answer, null without one. */
    fun demander(question: String, maxMs: Long): Boolean?

    /** The open project, in memory and read back from its file (« Scénarios »); null when it cannot be read. */
    fun projet(): ProjetVu? = null

    /** The open project itself, to put back with [remettre] (lot H3, G5); null when not possible here. */
    fun instantane(): Any? = null

    /** Puts back a project [instantane] gave, as one step « Annuler » takes back; false when not possible here. */
    fun remettre(projet: Any): Boolean = false

    /** Android's « retour » on the studio (a full-screen view, the Live's pads, a dialog close by it). Default: nothing. */
    fun retour() = Unit

    /** Whether the studio's activity is the one in front (Tracker's resumed state); null when unknown. */
    fun studioDevant(): Boolean? = null

    /** Every project on the disk (« Mes projets »): its id to what its file holds; null when it cannot be read here. */
    fun projets(): Map<String, ProjetVu.Disque>? = null

    /** Whether the open project is Pad Live's own (« Continuer » then reopens Pad Live, never the studio); null when unknown. */
    fun projetLive(): Boolean? = null

    /** The open project's id (cheap: nothing read from the disk); null when unknown. */
    fun projetId(): String? = null

    /** The songs « Mes projets » lists (never Pad Live's project, never an unreadable one); null when it cannot be read here. */
    fun chansons(): Set<String>? = null

    /** A new song on the disk (not opened), as « Mes projets › Nouveau » makes one; its id, null when not possible here. */
    fun creerChanson(): String? = null

    /** The song's part the app plays (its index); null when unknown here or not playing. */
    fun partieJouee(): Int? = null

    /**
     * The studio behind another screen (BenStudio Test's own, as when the user leaves for another app) while
     * [pendant] runs, then in front again. False: not possible here (nothing run).
     */
    fun arrierePlan(pendant: () -> Unit): Boolean = false

    /** The studio closed (its screen finished, the process kept), then opened again as from the phone's icon. False: not possible here. */
    fun relancerStudio(): Boolean = false

    /**
     * Another app's sound takes the audio focus while [pendant] runs, then gives it back: a notification that may
     * lower ours ([duck]) or a call that takes it. False: not possible here (nothing run).
     */
    fun prendreSon(duck: Boolean, pendant: () -> Unit): Boolean = false

    /** The studio's screen refresh rate (Hz); null when unknown. */
    fun rafraichissementHz(): Float? = null

    /** Whether the phone's battery saver is on; null when unknown. */
    fun economieEnergie(): Boolean? = null

    /** The media volume ([niveau] out of [max]), the music stream muted ([muet]), the phone silent ([silencieux]). */
    data class Volume(val niveau: Int, val max: Int, val silencieux: Boolean = false, val muet: Boolean = false) {
        /** No sound out of the speaker to measure with: the volume at 0 or under [MIN] of its course, the stream muted, the phone silent. */
        fun coupe(): Boolean = muet || silencieux || niveau <= 0 || (max > 0 && niveau.toDouble() / max < MIN)

        companion object {
            /** Under a fifth of the course, the sweep or the latency's click is lost in the room. */
            const val MIN = 0.2
        }

        fun text() = "volume média $niveau sur $max" + (if (muet) ", coupé" else "") + (if (silencieux) ", mode silencieux" else "")
    }

    /** [seconds]: the length the app measured on its file (null: none). */
    data class ExportVu(
        val running: Boolean, val files: List<File>, val error: String?, val seconds: Double? = null,
        /** The export's summary lines under « Exporter » (level, file, target), and whether its target is the whole song's (false: the Drop's). */
        val bilan: List<String> = emptyList(), /** The target aims at the Drop and its loudness was measured (the bilan then says « Drop : »); null: no bilan. */
        val cibleDrop: Boolean? = null,
        /** What the export card will render: « Loop » or « Song » (null: not known). */
        val quoi: String? = null,
    )

    // T1 (« Tout tester »): what the robot reads of the phone and the app besides the screens. The defaults: nothing known.

    /** The video export (« Vidéo pour les réseaux »): running, its file, its error. */
    fun video(): VideoVu = VideoVu(false, null, null)

    /** [file] read back as a player reads it; null: unreadable. */
    fun relire(file: File): Relecture.Relu? = null

    /** The phone's heat: battery temperature, thermal status, headroom. */
    fun chaleur(): Chaleur? = null

    /** One round-trip latency measure (ms), null: failed (its reason in [latenceEchec]). */
    fun latence(): Double? = null

    /** What the last failed [latence] said. */
    fun latenceEchec(): String = ""

    /** The path the last [latence] went through: the microphone's mode and the speaker's buffer and estimate. */
    fun latenceMode(): String = ""

    /** Whether the app may record from the microphone (RECORD_AUDIO); null: unknown. */
    fun microAutorise(): Boolean? = null

    /** Why the phone's speaker cannot be measured now ([SortieSon.raison]: the car, a headset), null when it plays. */
    fun sonAilleurs(): String? = null

    /** The phone's media volume (STREAM_MUSIC) and its silent mode, read before a measure through the speaker; null: unknown. */
    fun volume(): Volume? = null

    /**
     * D13: the phone's sleep delay (Settings.System.SCREEN_OFF_TIMEOUT, ms); null: unknown. The default reads the
     * running app's own setting, so the phone's robot has it without its own override.
     */
    fun veilleMs(): Long? = Veille.lire()

    /** The app's memory (PSS, MB). */
    fun memoireMo(): Int? = null

    /** Starts counting the studio's frames; [imagesFin]: drawn, slow (over 16.7 ms). */
    fun imagesDebut() = Unit
    fun imagesFin(): Pair<Int, Int>? = null

    /** The studio turned (true: lying, false: standing, null: as the phone wants). */
    fun orienter(couche: Boolean?) = Unit

    /** The screen is on. */
    fun ecranAllume(): Boolean = true

    /** The studio's screen kept on (the robot's touches are not a finger's) or left to go off by itself. */
    fun garderEcran(on: Boolean) = Unit

    /** Stops what plays, without a touch (the screen may be off). */
    fun arreterLecture() = Unit

    // Niveau 3 (« Questions à l'oreille »).

    /** The wired headset and the Bluetooth headset or speaker connected right now. Default: neither (the questions that need one are skipped). */
    fun materiel(): Materiel = Materiel(casqueFilaire = false, bluetooth = false)

    /** [question] in the floating banner over the studio, waiting at most [maxMs]. Default: BenStudio Test's own screen, yes or no. */
    fun poser(question: Question, maxMs: Long): Reponse = when (demander(question.texte, maxMs)) {
        true -> Reponse(Verdict.OUI)
        false -> Reponse(Verdict.NON)
        null -> Reponse(Verdict.SANS_REPONSE)
    }

    /** The kick's pan in the project (lane 0 of the drums; -1 left … 1 right), null: unreadable. */
    fun panKick(): Float? = null

    /** The last [lignes] lines of the app's journal. */
    fun journalFin(lignes: Int): String = ""

    data class VideoVu(val running: Boolean, val file: File?, val error: String?, val seconds: Int? = null)

    /** [batterieC]: °C; [statut]: PowerManager's thermal status (0 none … 6 shutdown); [marge]: thermal headroom (1 = throttling). */
    data class Chaleur(val batterieC: Float?, val statut: Int?, val marge: Float?) {
        fun text(): String = listOfNotNull(
            batterieC?.let { String.format(Locale.ROOT, "batterie %.1f °C", it) },
            statut?.let { "bridage " + (STATUTS.getOrNull(it) ?: "$it") },
            marge?.takeIf { it.isFinite() }?.let { String.format(Locale.ROOT, "marge %.2f", it) },
        ).joinToString(", ").ifEmpty { "chaleur inconnue" }

        fun mesure(): String = "batterie=${batterieC ?: ""};statut=${statut ?: ""};marge=${marge?.takeIf { it.isFinite() } ?: ""}"

        companion object {
            val STATUTS = listOf("aucun", "léger", "modéré", "fort", "critique", "urgence", "arrêt")
        }
    }
}

/**
 * The « essai éclair » (docs/PLAN-TEST-APK.md, T0): five minutes that prove the robot works on
 * Benjamin's phone before the rest is built. Three styles made by the assistant and played, one
 * export, five screens visited (a picture of each), one question. Each step is short, has its
 * longest time, and says what it saw in a few words.
 *
 * Each step starts from whatever is on screen (Benjamin's first run, 2026-11-11: a first launch, the
 * welcome over the studio, the Mode simple): the welcome is answered, a song is made from « Que
 * veux-tu faire ? » as a Pro project (the same path in both modes), the Pro tabs are asked for
 * before they are touched, and the question is only asked once a song was heard by the engine.
 * A step that fails writes what was on screen ([ecran]) in the logbook.
 */
class EssaiEclair(
    private val j: Journey,
    private val sonde: Sonde,
    private val appli: Appli,
    private val carnet: Carnet,
    private val captures: File,
    private val ecouteMs: Long = 30_000,
    /** The tags on screen, the top window's first (the robot's driver knows the windows; any driver's tags otherwise). */
    private val ecran: () -> List<String> = { j.tagsMatching(Regex(".+")) },
    /** How long ▶ may take to start the transport, and the sound to come out once it runs. */
    private val demarrageMs: Long = 10_000,
) {
    /** D25: the media volume in the logbook, at the start, at each change and at the end. */
    internal val volume = SuiviVolume(carnet) { appli.volume() }

    fun etapes(): List<Etape> = listOf(
        etape("ouverture", "Ouverture du studio", 120_000) { ouverture() },
    ) + STYLES.map { s -> etape("style_$s", "Style ${StarterWizard.style(s)?.name ?: s}", 360_000) { style(s) } } + listOf(
        etape("export", "Export M4A", 300_000) { export() },
        etape("ecrans", "Cinq écrans", 120_000) { ecrans() },
        etape("question", "Une question", 600_000) { question() },
    )

    /** A step whose failure leaves what the robot saw in the logbook. */
    private fun etape(name: String, label: String, maxMs: Long, work: () -> String) = Etape(name, label, maxMs) {
        try {
            volume.relever(name)
            work()
        } catch (t: Throwable) {
            noterEcran(name)
            throw t
        }
    }

    /** « à l'écran : … »: at most [TAGS_MAX] tags, the known screens' first, numbered ones folded (pad_3 → pad_*). */
    fun noterEcran(step: String) {
        runCatching {
            val all = ecran().map { it.replace(Regex("\\d+"), "*") }.distinct()
            val known = all.filter { it in REPERES }
            val shown = (known + (all - known.toSet())).take(TAGS_MAX)
            carnet.add(Carnet.NOTE, step, "à l'écran : " + (if (shown.isEmpty()) "rien" else shown.joinToString(", ")) + (if (all.size > shown.size) " (+${all.size - shown.size})" else ""))
        }.onFailure { carnet.add(Carnet.NOTE, step, "à l'écran : illisible (${it.message?.take(80)})") }
    }

    /**
     * The studio in front, past the opening and what it holds back: at a first launch the welcome
     * only shows once the opening is over (the studio is already there underneath), « Plus tard ».
     */
    fun ouverture(): String {
        appli.ouvrirStudio()
        // The studio's own screen first: the robot starts from BenStudio Test's, where nothing of it is.
        j.awaitAny("intro", "welcome", "launch", *STUDIO, timeoutMs = 60_000)
        j.awaitGone("intro", 60_000)
        // The welcome and « Que veux-tu faire ? » come a moment after the opening leaves.
        val first = runCatching { j.awaitAny("welcome", "launch", timeoutMs = APRES_OUVERTURE_MS) }.getOrNull()
        return when (first) {
            "welcome" -> {
                plusTard()
                j.awaitAny(*STUDIO, timeoutMs = 30_000)
                "premier lancement (« Plus tard »), studio ouvert en ${mode()}"
            }
            "launch" -> "accueil « Que veux-tu faire ? »"
            else -> {
                j.awaitAny(*STUDIO, timeoutMs = 30_000)
                "studio ouvert en ${mode()}"
            }
        }
    }

    /**
     * « Que veux-tu faire ? » › Nouveau morceau › the assistant › Pro › [style] › Créer maintenant, then
     * the song played (the engine says it plays and sound comes out) [ecouteMs], measured 4 times a second.
     */
    fun style(style: String): String {
        versCreer(style)
        j.createNow()
        j.await("guide_card_start.ready", 300_000)
        val by = lancerLecture()
        val m = mesurer("style_$style", ecouteMs)
        arreter()
        if (j.exists("guide_panel")) runCatching { j.tap("guide_bar") }
        check(m.reads > 0) { "aucune mesure" }
        check(!m.nonFinite) { "valeur invalide (NaN) dans le son" }
        check(m.loudSeconds > 0) { "silence : ${m.text()}" }
        check(m.playing * 2 >= m.reads) { "la lecture s'est arrêtée toute seule : ${m.text()}" }
        return "lecture par $by : ${m.text()}"
    }

    /** From whatever is on screen to the assistant's « Créer maintenant » for [style], as a Pro project. */
    fun versCreer(style: String) {
        allerAuChoix()
        j.newSongInAssistant(simple = false)
        j.chooseStyle(style, StarterWizard.style(style)?.family ?: error("unknown style $style"))
    }

    /**
     * ▶, then the proof that it plays: the engine's transport runs and its output level is not zero.
     * « Écouter le drop » of the Guide's card first, else the song's ▶. Returns the tag that started it.
     */
    fun lancerLecture(): String {
        val touched = ArrayList<String>()
        volume.relever()
        if (!sonde.lire().playing) {
            for (tag in PLAY) {
                if (!j.exists(tag)) continue
                j.tap(tag)
                touched += tag
                if (attendre(demarrageMs) { sonde.lire().playing }) break
            }
        }
        val r = sonde.lire()
        check(r.playing) { "la lecture ne démarre pas (touché : ${touched.ifEmpty { listOf("rien") }.joinToString(", ")} ; moteur ${if (r.running) "en marche" else "arrêté"})" }
        var peak = 0f
        check(attendre(demarrageMs) { peak = maxOf(peak, sonde.lire().peak); peak > NIVEAU_MIN }) { "lecture lancée (${touched.lastOrNull() ?: "déjà"}) mais aucun son ne sort : crête ${fmt(peak.toDouble())}" }
        return touched.lastOrNull() ?: "déjà en lecture"
    }

    private fun attendre(ms: Long, ok: () -> Boolean): Boolean {
        val end = System.currentTimeMillis() + ms
        while (!ok()) {
            if (System.currentTimeMillis() >= end) return false
            j.idle(100)
        }
        return true
    }

    /** Mix › Exporter › « La scène » en M4A: the file there, read back by its size. */
    fun export(): String {
        val started = System.currentTimeMillis()
        auStudioPro()
        j.tap("tab_Mix")
        j.await("mixer")
        j.tap("export_what_Loop")
        j.tap("export_format_M4a")
        j.tap("export")
        var e = appli.export()
        // The touch is proven by the export starting (or its file there), not waited for until the step's end.
        val startBy = System.currentTimeMillis() + 15_000
        while (!e.running && e.files.none { it.extension == "m4a" && it.lastModified() >= started - 2_000 }) {
            check(e.error == null) { "export : ${e.error}" }
            check(System.currentTimeMillis() < startBy) { "l'export n'a pas démarré 15 s après « Exporter »" }
            j.idle(250)
            e = appli.export()
        }
        while (e.running || e.files.none { it.extension == "m4a" && it.lastModified() >= started - 2_000 }) {
            check(e.error == null) { "export : ${e.error}" }
            j.idle(250)
            e = appli.export()
        }
        val file = e.files.filter { it.extension == "m4a" }.maxBy { it.lastModified() }
        check(file.length() > 10_000) { "fichier trop petit : ${file.length()} octets" }
        val took = (System.currentTimeMillis() - started) / 1000.0
        carnet.add(Carnet.MESURE, "export", "m4a;octets=${file.length()};secondes=${fmt(took)}")
        return "M4A de ${file.length() / 1024} Ko en ${fmt(took)} s"
    }

    /** Structure, Sons, Mix, Live, Mes projets: each one opened, recognised, pictured. */
    fun ecrans(): String {
        auStudioPro()
        val seen = ArrayList<String>()
        for ((name, open, mark) in SCREENS) {
            // Mes projets opens from the top bar, which some spaces (Live) leave out: from Structure then.
            if (!j.exists(open)) j.tap("tab_Structure")
            j.tap(open)
            if (mark.endsWith("_")) {
                val end = System.currentTimeMillis() + 15_000
                while (j.tagsMatching(Regex(Regex.escape(mark) + ".+")).isEmpty()) {
                    check(System.currentTimeMillis() < end) { "$name : écran pas reconnu" }
                    j.idle(100)
                }
            } else {
                j.await(mark)
            }
            j.idle(600)
            val shot = File(captures, "ecran-${seen.size + 1}-$name.jpg")
            if (!appli.capture(shot)) carnet.add(Carnet.NOTE, "ecrans", "$name : pas de capture")
            seen += name
        }
        // Back to the song (« ← », then « Continuer »).
        j.tap("projects_back")
        j.tap("launch_continue")
        return "vus : ${seen.joinToString(", ")}"
    }

    fun question(): String {
        // Only once the engine played a song: with none, « non » would say nothing of the phone's sound.
        val answer = try {
            val heard = carnet.lines().count { it.kind == Carnet.REUSSI && it.step.startsWith("style_") }
            check(heard > 0) { "pas posée : aucun morceau n'a joué" }
            appli.demander(QUESTION, 600_000)
        } finally {
            volume.fin("question")
        }
        carnet.add(Carnet.NOTE, "question", "$QUESTION ${answer?.let { if (it) "oui" else "non" } ?: "pas de réponse"}")
        check(answer != null) { "pas de réponse" }
        check(answer) { "Benjamin n'a pas entendu la musique" }
        return "oui, la musique sortait du téléphone"
    }

    /** The first launch's welcome: « Plus tard » (the starter beat, the mode it suggests). */
    private fun plusTard() {
        // Below the fold on the phone (2026-11-12): scrolled to by the touch, which is then proven by the welcome
        // leaving; one more touch when it stays (a list still moving takes a touch as « stop »).
        j.tap("welcome_later")
        if (runCatching { j.awaitGone("welcome", 5_000) }.isFailure) {
            carnet.add(Carnet.NOTE, "robot", "« Plus tard » touché, la bienvenue reste : nouveau toucher")
            j.tap("welcome_later")
            j.awaitGone("welcome")
        }
    }

    /** The assistant left open (a style that failed) covers the studio: closed first (« ✕ », « Quitter » when asked). */
    internal fun fermerAssistant() {
        if (j.exists("wizard")) {
            j.tap("wizard_close")
            if (runCatching { j.await("wizard_close_confirm", 2_000) }.isSuccess) j.tap("wizard_close_confirm")
            j.awaitGone("wizard")
        }
        // « Nouveau morceau », under the assistant, covers the studio too: « ← ».
        if (j.exists("new_project")) {
            j.tap("new_project_back")
            j.awaitGone("new_project")
        }
    }

    internal fun mode() = if (j.exists("tab_simple_Morceau")) "Mode simple" else "Pro"

    /** From anywhere (the welcome, the studio in either mode, Mes projets) to « Que veux-tu faire ? » (Mes projets › ←). */
    internal fun allerAuChoix() {
        if (j.exists("welcome")) plusTard()
        fermerAssistant()
        if (j.exists("launch")) return
        if (!j.exists("projects")) {
            if (j.exists("guide_panel")) runCatching { j.tap("guide_bar") }
            // Mes projets opens from the top bar, which some spaces (Live) leave out: from the song's then.
            if (!j.exists("top_projects")) j.tap(if (j.exists("tab_simple_Morceau")) "tab_simple_Morceau" else "tab_Structure")
            j.tap("top_projects")
            j.await("projects")
        }
        j.tap("projects_back")
        j.await("launch")
    }

    /** The last song the studio showed: the one opened again after Pad Live took its place. */
    private var dernierMorceau: String? = null

    /** Pad Live in front: closed by its own « ← » (else the phone's « retour »), which leads home. */
    private fun fermerPadLive() {
        if (!j.exists("padlive")) return
        if (j.exists("padlive_back")) runCatching { j.tap("padlive_back", 2_000) }.onFailure { appli.retour() } else appli.retour()
        j.awaitGone("padlive", 5_000)
        j.awaitAny("launch", "projects", *STUDIO, timeoutMs = 10_000)
    }

    /** From home or « Mes projets », with Pad Live's project open: a song opened from the list (made when there is none). */
    private fun ouvrirMorceau() {
        var ids = appli.chansons() ?: error("le projet ouvert est celui du Pad Live et la liste des morceaux ne se lit pas ici")
        var cree = false
        if (ids.isEmpty()) {
            ids = setOf(appli.creerChanson() ?: error("le projet ouvert est celui du Pad Live et aucun morceau ne peut être créé"))
            cree = true
        }
        if (!j.exists("projects")) {
            j.tap("launch_projects")
            j.await("projects")
        }
        fun visible() = ids.filter { j.exists("project_$it") }.let { v -> v.firstOrNull { it == dernierMorceau } ?: v.firstOrNull() }
        if (!attendre(20_000) { visible() != null } && !cree) {
            // Songs there but none on the screen (a long list, Pad Live's project on top): a new one comes first.
            ids = setOf(appli.creerChanson() ?: error("aucun morceau visible dans « Mes projets » et aucun ne peut être créé"))
            cree = true
            attendre(20_000) { visible() != null }
        }
        val id = visible() ?: error("le morceau à rouvrir n'apparaît pas dans « Mes projets »")
        j.tap("project_$id")
        carnet.add(Carnet.NOTE, "robot", "le projet ouvert était celui du Pad Live : " + (if (cree) "un morceau est créé et ouvert" else "un morceau est rouvert") + " pour retrouver le studio")
        j.awaitAny(*STUDIO, "padlive", "wizard", "new_project", timeoutMs = 30_000)
        fermerAssistant()
    }

    /** From anywhere to the open song with the Pro tabs (the top bar's mode chip › Pro when the app is in the Mode simple). */
    internal fun auStudioPro() {
        if (j.exists("welcome")) plusTard()
        fermerAssistant()
        fermerPadLive()
        // v20: once Pad Live was opened its « Live » project is the open one, and « Continuer » reopens Pad Live (by
        // design): the studio then only comes by opening a song from « Mes projets ».
        if ((j.exists("launch") || j.exists("projects")) && appli.projetLive() == true) {
            ouvrirMorceau()
        } else {
            if (j.exists("projects") && !j.exists("launch")) {
                j.tap("projects_back")
                j.await("launch")
            }
            if (j.exists("launch")) j.continueLastProject()
        }
        j.awaitAny(*STUDIO, "padlive", timeoutMs = 30_000)
        if (j.exists("padlive")) {
            fermerPadLive()
            ouvrirMorceau()
            j.awaitAny(*STUDIO, timeoutMs = 30_000)
        }
        if (appli.projetLive() == false) appli.projetId()?.let { dernierMorceau = it }
        if (j.exists("guide_panel")) runCatching { j.tap("guide_bar") }
        if (!j.exists("tab_Mix")) {
            j.tap("top_mode")
            j.tap("mode_card_pro")
            j.awaitGone("mode_switch")
            j.await("tab_Mix")
        }
    }

    /** ■ on what plays (the thumb bar's or the top bar's « le morceau »). */
    internal fun arreter() {
        volume.relever()
        if (!sonde.lire().playing) return
        runCatching { j.tap(if (j.exists("thumb_play")) "thumb_play" else "top_song") }
        attendre(5_000) { !sonde.lire().playing }
    }

    /** [playing]: the readings the transport ran in. */
    data class Mesure(val reads: Int, val xruns: Int, val cpuMax: Float, val cpuMean: Float, val peakMax: Float, val loudSeconds: Int, val nonFinite: Boolean, val playing: Int = 0) {
        fun text() = "${reads / 4} s (en lecture ${playing / 4} s), $xruns décrochage(s), charge moyenne ${pct(cpuMean)} (pire ${pct(cpuMax)}), crête ${fmt(peakMax.toDouble())}"
    }

    /** [ms] of sound read 4 times a second, each read in the logbook. */
    fun mesurer(step: String, ms: Long): Mesure {
        val first = sonde.lire()
        var reads = 0
        var cpuMax = 0f
        var cpuSum = 0f
        var peakMax = 0f
        var nonFinite = false
        var loud = 0
        var playing = 0
        var secondPeak = 0f
        var last = first
        val end = System.currentTimeMillis() + ms
        while (System.currentTimeMillis() < end) {
            j.idle(250)
            val r = sonde.lire()
            reads++
            cpuMax = maxOf(cpuMax, r.cpu)
            cpuSum += r.cpu
            peakMax = maxOf(peakMax, r.peak)
            secondPeak = maxOf(secondPeak, r.peak)
            nonFinite = nonFinite || r.nonFinite
            if (r.playing) playing++
            if (reads % 4 == 0) {
                volume.relever(step)
                if (secondPeak > 0.01f) loud++
                secondPeak = 0f
            }
            carnet.add(Carnet.MESURE, step, "xruns=${r.xruns};cpu=${fmt(r.cpu.toDouble())};peak=${fmt(r.peak.toDouble())};running=${r.running};playing=${r.playing}")
            last = r
        }
        return Mesure(reads, last.xruns - first.xruns, cpuMax, if (reads == 0) 0f else cpuSum / reads, peakMax, loud, nonFinite, playing)
    }

    companion object {
        /** Three of the heavy and the common: jump up (the heaviest), house, techno. */
        val STYLES = listOf("jump_up", "house", "techno")

        /** Tags that say the studio is there (the bottom bar or the side rail). */
        val STUDIO = arrayOf("space_bar", "space_rail")

        /** name, the tag that opens it, the tag that says it is there (ending in _: a prefix). */
        val SCREENS = listOf(
            Triple("structure", "tab_Structure", "structure_parts"),
            Triple("sons", "tab_Sons", "track_"),
            Triple("mix", "tab_Mix", "mixer"),
            Triple("live", "tab_Live", "live_screen"),
            Triple("projets", "top_projects", "projects"),
        )

        /** What starts the song, in the order tried: the Guide's « Écouter le drop », the thumb bar's ▶, the top bar's « le morceau ». */
        val PLAY = listOf("guide_option_drop", "thumb_play", "top_song")

        /** An output peak above this is sound (-60 dBFS). */
        const val NIVEAU_MIN = 0.001f

        /** How long the welcome or « Que veux-tu faire ? » may take to show once the opening is gone. */
        const val APRES_OUVERTURE_MS = 3_000L

        /** A failed step's note: at most this many tags. */
        const val TAGS_MAX = 20

        /** The tags that name a screen, said first in a failed step's note. */
        val REPERES = setOf(
            "intro", "welcome", "launch", "projects", "wizard", "mode_switch", "guide_panel", "space_bar", "space_rail",
            "tab_Structure", "tab_Mix", "tab_simple_Morceau", "tab_simple_Mix", "top_projects", "top_mode", "thumb_play", "top_song",
            "mixer", "simple_mix", "share_sheet",
        )

        const val QUESTION = "Pendant l'essai, as-tu entendu la musique sortir du téléphone ?"

        fun fmt(v: Double) = String.format(Locale.ROOT, "%.2f", v)
        fun pct(v: Float) = String.format(Locale.ROOT, "%.0f %%", v * 100)
    }
}

/**
 * D25: the phone's media volume in the logbook, « volume;<quoi>;<niveau>/<max>[;coupé][;silencieux][;avant=<niveau>/<max>] »
 * ([Carnet.NOTE]): at the start ([DEPART]), at each change Benjamin or the phone made ([CHANGE]), the robot's own for its
 * microphone listenings ([ROBOT_REGLE], [ROBOT_REMIS], [HautParleurReel]) and at the end ([FIN]). The last level is
 * shared by every [SuiviVolume] on the same logbook, so the robot's own change is never read as Benjamin's.
 */
class SuiviVolume(private val carnet: Carnet, private val lire: () -> Appli.Volume?) {
    /** The volume read: written when it is the first, or when it is not the last one written. */
    fun relever(step: String = STEP) {
        val v = runCatching { lire() }.getOrNull() ?: return
        synchronized(DERNIERS) {
            when (dernier()) {
                null -> ecrire(step, DEPART, v)
                niveau(v) -> Unit
                else -> ecrire(step, CHANGE, v)
            }
        }
    }

    /** The volume at the end of a run (the next read starts again with [DEPART]). */
    fun fin(step: String = STEP) {
        val v = runCatching { lire() }.getOrNull() ?: return
        synchronized(DERNIERS) { ecrire(step, FIN, v) }
    }

    /** The robot's own change ([ROBOT_REGLE], [ROBOT_REMIS]), [avant]: the volume it changed. */
    fun robot(quoi: String, v: Appli.Volume, avant: Appli.Volume? = null) = synchronized(DERNIERS) { ecrire(STEP, quoi, v, avant) }

    private fun cle() = carnet.file.absolutePath

    /**
     * The last level written in this logbook: kept in memory, read back from the logbook when unknown or when the
     * logbook is another one (its first line changed: « Recommencer » deleted it, a new run started it).
     */
    private fun dernier(): String? {
        val known = DERNIERS[cle()]
        if (known != null && known.second == premiere()) return known.first.takeIf { it.isNotEmpty() }
        val last = carnet.lines().lastOrNull { it.kind == Carnet.NOTE && it.text.startsWith("$PREFIXE;") }?.text?.split(";")
        val level = if (last == null || last.getOrNull(1) == FIN) "" else last.getOrNull(2).orEmpty()
        DERNIERS[cle()] = level to premiere()
        return level.takeIf { it.isNotEmpty() }
    }

    /** The logbook's first line (its start time): which logbook it is. */
    private fun premiere(): String = runCatching { carnet.file.bufferedReader(Charsets.UTF_8).use { it.readLine() } }.getOrNull().orEmpty()

    private fun ecrire(step: String, quoi: String, v: Appli.Volume, avant: Appli.Volume? = null) {
        carnet.add(
            Carnet.NOTE, step,
            "$PREFIXE;$quoi;${niveau(v)}" + (if (v.muet) ";coupé" else "") + (if (v.silencieux) ";silencieux" else "") + (avant?.let { ";avant=${niveau(it)}" } ?: ""),
        )
        DERNIERS[cle()] = (if (quoi == FIN) "" else niveau(v)) to premiere()
    }

    companion object {
        const val PREFIXE = "volume"
        const val STEP = "volume"
        const val DEPART = "depart"
        const val CHANGE = "change"
        const val ROBOT_REGLE = "robot_regle"
        const val ROBOT_REMIS = "robot_remis"
        const val FIN = "fin"

        fun niveau(v: Appli.Volume) = "${v.niveau}/${v.max}"

        /** Per logbook file: the last level written ("" none) and the logbook's first line then (another: a new logbook). */
        private val DERNIERS = HashMap<String, Pair<String, String>>()
    }
}

/** D13: the phone's sleep delay, read from the running app (no context needed); null when unknown (the JVM tests). */
internal object Veille {
    fun lire(): Long? = runCatching {
        val app = Class.forName("android.app.ActivityThread").getMethod("currentApplication").invoke(null) as? android.content.Context
        app?.let { android.provider.Settings.System.getLong(it.contentResolver, android.provider.Settings.System.SCREEN_OFF_TIMEOUT, -1L) }
    }.getOrNull()?.takeIf { it > 0 }

    /** « 30 s », « 10 min », « 1.5 min ». */
    fun duree(ms: Long): String = when {
        ms < 60_000 -> "${ms / 1000} s"
        ms % 60_000 == 0L -> "${ms / 60_000} min"
        else -> String.format(Locale.ROOT, "%.1f min", ms / 60_000.0)
    }
}
