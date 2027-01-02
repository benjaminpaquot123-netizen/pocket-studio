package com.pocketstudio.app.rhythm

import android.content.Context
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.app.report.AppLog
import com.pocketstudio.model.PendingTakes
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectStore
import com.pocketstudio.model.TakeJournalStore
import com.pocketstudio.model.everySoundFile
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.model.partSteps
import com.pocketstudio.model.passageBase
import com.pocketstudio.model.takesNotIn
import com.pocketstudio.model.versionSampleFiles
import com.pocketstudio.model.withKeptTake
import com.pocketstudio.model.withPadsTrack
import com.pocketstudio.model.withPassage
import com.pocketstudio.model.withTake
import com.pocketstudio.model.withWaitingTake
import com.pocketstudio.model.withoutSounds
import com.pocketstudio.model.writeJournal
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

/** A project read from disk: what the screens open on, and what to tell the user (null: nothing). */
class OpenedProject(
    val id: String, val project: Project, val notice: String? = null, val rescued: Boolean = false,
    /** The install's first project was made and written just now (audit ultra round 2, n° 14: [CurrentProject.rememberStarter]). */
    val starterMade: Boolean = false,
    /** False when the project could not be read nor moved aside (REV-L680): its folder is never written then. */
    val writable: Boolean = true,
)

/**
 * Reading the project to open, with what waited for it (takes finished while the app closed, a
 * Live take cut short). Blocking file work: the app runs it off the main thread ([prepare]) before
 * the screens are made; the screen's ViewModel then only [take]s the result.
 */
class ProjectOpener(private val id: String, private val store: ProjectStore, private val journals: TakeJournalStore) {
    private var notice: String? = null
    private var starterMade = false
    private var writable = true

    fun open(): OpenedProject = loadOrCreate().let { OpenedProject(id, it, notice, starterMade = starterMade, writable = writable) }

    private fun loadOrCreate(): Project {
        if (CurrentProject.isNone(id)) return RhythmViewModel.starterProject()
        try {
            val loaded = store.load(id)
            if (loaded != null) return withWaitingLiveTake(withWaitingTakes(loaded))
            // C18-fichiers-14: no file, but its copy is there (a restore that had no room yet): never the first song written over it.
            fromCopy(damaged = false)?.let { return it }
            // Audit ultra round 1, n° 22 (seats A c, C e, F d): the project the home offers (« Continuer Mon premier
            // rythme ») is on the phone from its first opening: « Mes projets » lists it, and opening another one
            // (Pad Live's « Live ») never loses it. Not written (a full phone): the session saves it at its first change.
            return RhythmViewModel.starterProject().also { starter ->
                runCatching { store.save(id, starter.sanitized()) }.onFailure { AppLog.add("Premier projet non écrit : ${it.message}") }
                    .onSuccess { starterMade = true }
            }
        } catch (e: Exception) {
            AppLog.add("Projet illisible : ${e.message} / ${e.cause?.message}")
            fromCopy(damaged = true)?.let { return it }
            // Never let the first autosave overwrite files we could not read: move them aside.
            val aside = File(store.folder(id).parentFile, "$id${com.pocketstudio.model.ProjectCatalog.UNREADABLE}${System.currentTimeMillis()}")
            val moved = store.folder(id).renameTo(aside)
            notice = if (moved) {
                tr("Le morceau n'a pas pu être relu. Il est mis de côté (%s) et un nouveau morceau commence.", aside.name)
            } else {
                // Not moved aside: not written over either (like the favourites' file).
                writable = false
                tr("Le morceau n'a pas pu être relu ; un nouveau morceau commence.") + " " +
                    tr("L'ancien reste tel quel : ce que tu fais ici ne sera pas enregistré, commence un morceau dans « Mes projets » pour le garder.")
            }
        }
        return RhythmViewModel.starterProject()
    }

    /**
     * C18-fichiers-35: the song from its compact copy ([ProjectStore.loadMirror]) when its own files cannot be read: what
     * waited for it goes on too, and the user is told. The [damaged] files stay beside (not [damaged]: there is no file
     * at all). Null: no whole copy.
     */
    private fun fromCopy(damaged: Boolean): Project? {
        var lost = 0
        val read = store.loadMirror(id) { lost = it.size } ?: return null
        val takes = read.takesNotIn(store.folder(id))
        // S-n4-3: a sound only a version kept aside names is missing like the others.
        val kept = read.versionSampleFiles.filterNot { it in takes || java.io.File(store.folder(id), "samples/$it").isFile }.toSet()
        val sounds = lost + kept.size
        lost = sounds + takes.size
        val copy = read.withoutSounds(takes + kept)
        AppLog.add("Projet repris de sa copie, sons absents : $lost")
        // Not written (a full phone, the damaged files not kept beside yet): the session saves it at its first change.
        if (store.keepUnreadable(id)) runCatching { store.save(id, copy) }.onFailure { AppLog.add("Copie non écrite : ${it.message}") }
        else AppLog.add("Fichiers abîmés pas gardés à côté : copie pas écrite")
        val name = com.pocketstudio.model.DefaultNames.shown(copy.name)
        // S-76-2: what is missing, all of it and nothing more.
        val back = listOfNotNull(
            if (damaged) tr("« %s » était abîmé : il est revenu, repris de sa dernière sauvegarde.", name) else tr("« %s » est revenu dans tes morceaux.", name),
            if (sounds > 0) ProjectOpening.soundsGoneNotice(sounds) else null,
            if (takes.isNotEmpty()) ProjectOpening.takesGoneNotice(takes.size) else null,
        ).joinToString(" ")
        val opened = withWaitingLiveTake(withWaitingTakes(copy))
        notice = listOfNotNull(back, notice).joinToString(" ")
        return opened
    }

    /**
     * Takes finished while the app was closing ([TakeVault]) put on their tracks, saved with the
     * project, then forgotten. The project as loaded when that fails (they wait for next time).
     */
    private fun withWaitingTakes(loaded: Project): Project {
        val folder = store.folder(id)
        val takes = runCatching { PendingTakes.read(folder) }.getOrElse { emptyList() }
        if (takes.isEmpty()) return loaded
        return try {
            // AIL-37: the takes the new ones push out of those kept (a take finished in the open app names it the same way).
            val forgotten = mutableListOf<com.pocketstudio.model.AudioClip>()
            // N-02-2: whether the last one written plays on its track, or waits in « Prises ».
            var plays = true
            val p = takes.fold(loaded) { p, t ->
                val next = if (p.holdsSoundOf(folder, t)) p else if (t.punch != null) p.withWaitingPassage(folder, t) else p.withWaitingTake(t)
                val kept = next.takesKept().map { it.file }.toSet()
                forgotten += p.takesKept().filter { it.file !in kept }
                if (next != p) plays = next.audioTracks.map { it.clip?.file } != p.audioTracks.map { it.clip?.file }
                next
            }.sanitized()
            if (p != loaded) store.save(id, p)
            PendingTakes.clear(folder, takes)
            if (p != loaded) {
                AppLog.add("Prise récupérée : ${takes.size}")
                notice = if (plays) tr("Ta dernière prise a été gardée : elle est sur sa piste audio.")
                else tr("Ta dernière prise a été gardée : elle est dans « Prises » de sa piste audio.")
                if (forgotten.isNotEmpty()) {
                    AppLog.add("Prise : les plus anciennes (${forgotten.joinToString { it.file }}) quittent les prises gardées")
                    notice += forgotten.joinToString("") { " " + tr("Huit prises gardées : la plus ancienne (« %s ») est oubliée.", com.pocketstudio.model.DefaultNames.shownSample(it.name)) }
                }
            }
            p
        } catch (e: Exception) {
            AppLog.add("Prise en attente : ${e.message}")
            loaded
        }
    }

    private fun Project.takesKept() = audioTracks.flatMap { t -> listOfNotNull(t.clip) + t.otherTakes }

    /**
     * S-02-3: the waiting [take] is on its track already, its sound made louder in the app meanwhile (« Normaliser »
     * writes another file; the save that named the take had failed, its note stayed). Its very sound is compared, at
     * another volume: a take that only has its name or its length is another one.
     */
    private fun Project.holdsSoundOf(folder: java.io.File, take: com.pocketstudio.model.PendingTake): Boolean {
        val track = audioTracks.firstOrNull { it.id == take.track } ?: return false
        val clips = listOfNotNull(track.clip) + track.otherTakes
        // A passage joined to its voice before the app closed is told by the joined sound.
        val sound = if (take.punch == null) take.file else take.spliced ?: return false
        if (clips.any { it.file == sound }) return false  // (there as it is: the usual way says so)
        val samples = java.io.File(folder, "samples")
        val size = java.io.File(samples, sound).length()
        val alike = clips.filter { (take.punch != null || (it.name == take.name && it.song == take.song)) && java.io.File(samples, it.file).length() == size }
        if (size == 0L || alike.isEmpty()) return false
        return try {
            val sung = com.pocketstudio.app.audio.FloatWav.read(java.io.File(samples, sound))
            alike.any { sameSound(sung, com.pocketstudio.app.audio.FloatWav.read(java.io.File(samples, it.file))) }
        } catch (e: Throwable) {
            // Out of memory included: kept twice rather than not at all.
            AppLog.add("Prise en attente : son pas comparé (${e.message ?: e.javaClass.simpleName})")
            false
        }
    }

    /**
     * The passage [take] put into its voice, as the screen does it (C18-remix-196: the voice stays
     * whole); already there when the app closed just after: nothing. Kept on its own in « Prises »
     * when its voice cannot be read.
     */
    private fun Project.withWaitingPassage(folder: java.io.File, take: com.pocketstudio.model.PendingTake): Project {
        val punch = take.punch ?: return this
        if (take.spliced != null && audioTracks.any { t -> (listOfNotNull(t.clip) + t.otherTakes).any { it.file == take.spliced } }) return this
        val voice = passageBase(take) ?: return withTake(take)
        val samples = java.io.File(folder, "samples")
        return try {
            val passage = com.pocketstudio.app.audio.AudioEdits.passage(
                com.pocketstudio.app.audio.FloatWav.read(java.io.File(samples, voice.file)), punch,
                com.pocketstudio.app.audio.FloatWav.read(java.io.File(samples, take.file)), take.start, take.bpm,
            ) ?: return withKeptTake(take)
            // N-02-4: the sound an opening cut short had joined is written again in its place, unless a song names it
            // (this one, or as it was before the session); the note first, so that the file always has one.
            val named = everySoundFile() + store.loadOpening(id)?.everySoundFile().orEmpty()
            val file = take.spliced?.takeIf { it !in named } ?: "${java.util.UUID.randomUUID().toString().take(12)}.wav"
            PendingTakes.write(folder, take.copy(spliced = file))
            com.pocketstudio.app.audio.FloatWav.write(java.io.File(samples, file), passage.pcm)
            withPassage(take, voice, file, passage.pcm.seconds, passage.leadSeconds)
        } catch (e: Throwable) {
            // Out of memory included: the opening goes on, the voice whole and the passage beside it.
            AppLog.add("Prise en attente : passage gardé à part (${e.message})")
            withKeptTake(take)
        }
    }

    /**
     * A Live take the app could not finish (closed or killed while it recorded) written into the
     * song as it was played up to there, saved, then forgotten; the project as loaded when it is
     * another project's, already in the song ([Project.liveTake]: a journal left by a kill after
     * its take was saved) or that fails (an unreadable journal is dropped).
     */
    private fun withWaitingLiveTake(loaded: Project): Project {
        // After the writes of the screen that closed (the writer keeps their order).
        val journal = journals.read(id) ?: return loaded
        if (journal.projectId != id) return loaded  // another project's: when it opens
        val taken = loaded.writeJournal(journal, id)
        val padsSaid = mutableListOf<String>()
        val written = if (taken.parts == 0) taken
        else taken.copy(project = withJournalPads(taken.project, journal, if (journal.append) loaded.song.sumOf { loaded.partSteps(it) } else 0) { padsSaid += it })
        return try {
            if (written.parts > 0) store.save(id, written.project)
            // Only once the song holding it is on disk (a kill before: written at the next opening).
            journals.drop(id, journal.takeId.ifEmpty { null })
            if (written.parts > 0) {
                AppLog.add("Prise Live récupérée : ${written.parts} parties")
                // After what was said of the waiting takes (AIL-37), never in its place.
                notice = (listOfNotNull(
                    notice,
                    com.pocketstudio.model.i18n.trCount(written.parts, "Ta prise Live a été gardée : elle est dans le morceau (1 partie).", "Ta prise Live a été gardée : elle est dans le morceau (%d parties)."),
                ) + padsSaid).joinToString(" ")
                written.project
            } else {
                if (written.already) AppLog.add("Prise Live déjà dans le morceau : journal effacé")
                loaded
            }
        } catch (e: Exception) {
            AppLog.add("Prise Live en attente : ${e.message}")
            loaded
        }
    }

    /**
     * C18-live-04: [p] with the live pads of the take of [journal], bounced as ■ Fin does it, on their track
     * from song step [songStart]; as it is when they cannot be written ([say] tells it: never in silence), and which track they are on (S-81-6).
     */
    private fun withJournalPads(p: Project, journal: com.pocketstudio.model.TakeJournal, songStart: Int, say: (String) -> Unit): Project {
        val pads = journal.pads?.takeIf { it.spans.isNotEmpty() } ?: return p
        if (p.audioTracks.size >= com.pocketstudio.model.AudioTrack.MAX) {
            say(tr("Les pistes audio sont toutes prises : les pads live de cette prise n'ont pas été gardés."))
            return p
        }
        return try {
            val samples = java.io.File(store.folder(id), "samples")
            val clips = pads.clipList()
            var tooBig = 0
            val sounds = padSoundsOf(pads.pads, clips, full = { tooBig++ }) { com.pocketstudio.app.audio.FloatWav.read(java.io.File(samples, it)) }
            if (sounds.isEmpty()) throw java.io.IOException(if (tooBig > 0) "no memory for the sounds of the pads" else "sounds of the pads not found")
            // One pad among others that cannot be read: the rest is kept, and this is said.
            val missing = pads.pads.distinct().count { clips.getOrNull(it) != null } - sounds.size - tooBig
            if (missing > 0) say(com.pocketstudio.model.i18n.trCount(missing, "Il manque un pad dans ta prise : son fichier est illisible.", "Il manque %d pads dans ta prise : leurs fichiers sont illisibles."))
            // S-n10-5: its file is sound, the phone had no room for it.
            if (tooBig > 0) say(com.pocketstudio.model.i18n.trCount(tooBig, "Il manque un pad dans ta prise : pas assez de mémoire pour le charger.", "Il manque %d pads dans ta prise : pas assez de mémoire pour les charger."))
            // Null: nothing to hear (a pad struck on the take's very end).
            val pcm = com.pocketstudio.app.audio.PadBounce.render(pads.spans.map { it.span() }, clips, sounds, pads.start, pads.end, pads.bpm) ?: return p
            val file = "${java.util.UUID.randomUUID().toString().take(12)}.wav"
            com.pocketstudio.app.audio.FloatWav.write(java.io.File(samples, file), pcm)
            val written = p.withPadsTrack(file, pcm.seconds, songStart, pads) ?: return p
            written.audioTracks.firstOrNull { it.clip?.file == file }?.let { say(tr("Les pads live de ta prise sont sur la piste audio « %s ».", it.name)) }
            written
        } catch (e: Throwable) {
            // Out of memory included: the take itself is kept.
            AppLog.add("Prise Live : pads non écrits (${e.message ?: e.javaClass.simpleName})")
            say(tr("Les pads live de cette prise n'ont pas pu être écrits."))
            p
        }
    }
}

/** Whether [b] is [a] at another volume, and nothing else (a silence is no sound: never). */
internal fun sameSound(a: com.pocketstudio.app.audio.Pcm, b: com.pocketstudio.app.audio.Pcm): Boolean {
    if (a.data.size != b.data.size || a.channels != b.channels || a.sampleRate != b.sampleRate) return false
    val loud = com.pocketstudio.app.audio.AudioEdits.peak(a)
    val other = com.pocketstudio.app.audio.AudioEdits.peak(b)
    if (loud < 1e-4f || other < 1e-4f) return false
    val gain = other / loud
    return a.data.indices.all { kotlin.math.abs(b.data[it] - gain * a.data[it]) <= 1e-3f * other }
}

/**
 * The sounds of [pads] ([clips] by pad) as the engine plays them (Pad Live B2: pitch, reverse, attack); one that cannot
 * be read is left out, one the memory has no room for too ([full] tells its pad). Blocking.
 */
internal fun padSoundsOf(pads: List<Int>, clips: List<com.pocketstudio.model.LiveClip?>, full: (Int) -> Unit = {}, read: (String) -> com.pocketstudio.app.audio.Pcm): Map<Int, com.pocketstudio.app.audio.Pcm> =
    pads.distinct().mapNotNull { pad ->
        clips.getOrNull(pad)?.let { c -> runCatching { pad to com.pocketstudio.app.padlive.PadSound.shaped(read(c.file), c) }.onFailure { if (it is OutOfMemoryError) full(pad) }.getOrNull() }
    }.toMap()

/**
 * The project read before the screens exist (audit 14/15/16: reading it in the ViewModel's
 * constructor held the main thread up to 6 s), and the rescue from a project that crashes the app
 * as it opens: a mark is written before each opening and taken away once the screens have run a
 * moment ([settled]); found twice in a row, the app opens on no project (« Mes projets ») and says
 * why, the project itself untouched.
 */
object ProjectOpening {
    private const val PREFS = "opening"
    private const val KEY_ID = "id"
    private const val KEY_TRIES = "tries"
    private const val KEY_SET_UP = "backup_checked"
    /** Openings of the same project that never settled before the rescue. */
    const val RESCUE_AFTER = 2
    /** How long the saves and takes of a screen just closed are waited for (their own cap). */
    const val WAIT_MS = 10_000L

    @Volatile private var prepared: OpenedProject? = null

    /**
     * Reads the current project (off the main thread), after the last saves and takes of a screen
     * just closed; kept for the next [take]. Returns it too.
     */
    suspend fun prepare(context: Context): OpenedProject {
        val app = context.applicationContext
        val leaving = Leaving.watch(app)
        val opened = withContext(Dispatchers.IO) {
            // Waited for off the main thread (CI 242, ForegroundSoundTest): on the main dispatcher these waits' clock is the
            // main looper's, which a test (Robolectric, a paused looper) or a stalled frame may never move: the opening
            // stayed at « début » for good after a save of the test before. Here they wait on real time, at most WAIT_MS.
            if (!TakeVault.app.awaitIdle(WAIT_MS)) AppLog.add("Ouverture : une prise s'écrit encore")
            if (!ClosingSaves.awaitIdle(WAIT_MS)) AppLog.add("Ouverture : une sauvegarde s'écrit encore")
            val restored = restoreFromBackupOnce(app)
            val id = CurrentProject.get(app)
            if (!CurrentProject.isNone(id) && (leaving?.marking { markOpening(app, id) } ?: markOpening(app, id)) > RESCUE_AFTER) {
                AppLog.add("Ouverture sautée : le projet a fermé l'appli deux fois")
                clearMark(app)
                CurrentProject.set(app, CurrentProject.NONE)
                val name = runCatching { projectStore(app).load(id)?.name }.getOrNull()
                    ?.let { com.pocketstudio.model.DefaultNames.shown(it) } ?: id
                OpenedProject(
                    CurrentProject.NONE, RhythmViewModel.starterProject(),
                    tr("BenStudio s'est fermé deux fois en ouvrant « %s ». Le morceau est gardé tel quel : rouvre-le depuis Mes projets, ou commence un morceau vide.", name),
                    rescued = true,
                )
            } else {
                ProjectOpener(id, projectStore(app), LiveTakeJournals.of(app)).open().also { o ->
                    // Audit ultra round 2 (n° 14): the first project as written, to know later whether anyone used it.
                    if (o.starterMade) runCatching { projectStore(app).load(o.id) }.getOrNull()?.let { com.pocketstudio.app.projects.CurrentProject.rememberStarter(app, o.id, it) }
                }.let { o ->
                    // Audit ultra §5 bis: a phone set up again says once that its projects came back without their sounds.
                    // C18-fichiers-14: beside what the song itself has to say.
                    if (restored > 0) OpenedProject(o.id, o.project, listOfNotNull(restoredNotice(restored), o.notice).joinToString(" "), o.rescued, writable = o.writable) else o
                }
            }
        }
        prepared = opened
        return opened
    }

    /** The project [prepare]d for [id], once (null: read it now). */
    fun take(id: String): OpenedProject? {
        val p = prepared ?: return null
        prepared = null
        return p.takeIf { it.id == id }
    }

    /** A project prepared that no screen took (the activity gone first) is forgotten. */
    fun forget(p: OpenedProject?) {
        if (p != null && prepared === p) prepared = null
    }

    /** The screens have run a moment on the project opened: no crash at its opening. */
    fun settled(context: Context) = clearMark(context.applicationContext)

    /**
     * C18-parcours-14: the app put behind while a song is still read (« Ouverture du projet… », none of its screens there
     * yet for [SettledOnceShown]) did not crash: that opening alone is not counted. The ones before it, that closed by
     * themselves, still are.
     */
    private class Leaving(private val app: android.app.Application) : android.app.Application.ActivityLifecycleCallbacks {
        private var marked = false
        private var left = false

        /** The mark written by [mark], and taken back at once when the app was left before it. */
        fun marking(mark: () -> Int): Int = synchronized(LOCK) {
            mark().also { marked = true; if (left) takeBack() }
        }

        override fun onActivityStopped(activity: android.app.Activity) {
            if (activity.isChangingConfigurations) return
            synchronized(LOCK) {
                if (current !== this) return
                left = true
                if (marked) takeBack()
            }
        }

        private fun takeBack() {
            end()
            val prefs = app.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            val tries = prefs.getInt(KEY_TRIES, 0) - 1
            // Synchronous: the app may be swiped away right after.
            if (tries > 0) prefs.edit().putInt(KEY_TRIES, tries).commit() else clearMark(app)
        }

        override fun onActivityCreated(activity: android.app.Activity, state: android.os.Bundle?) = Unit
        override fun onActivityStarted(activity: android.app.Activity) = Unit
        override fun onActivityResumed(activity: android.app.Activity) = Unit
        override fun onActivityPaused(activity: android.app.Activity) = Unit
        override fun onActivitySaveInstanceState(activity: android.app.Activity, state: android.os.Bundle) = Unit
        override fun onActivityDestroyed(activity: android.app.Activity) = Unit

        companion object {
            private val LOCK = Any()
            private var current: Leaving? = null

            /** The opening that starts now, in place of the one before. */
            fun watch(context: Context): Leaving? = synchronized(LOCK) {
                end()
                (context as? android.app.Application)?.let { app -> Leaving(app).also { current = it; app.registerActivityLifecycleCallbacks(it) } }
            }

            /** Nothing left to take back: the song's screens ran, or it was left. */
            fun end() = synchronized(LOCK) {
                current?.let { it.app.unregisterActivityLifecycleCallbacks(it) }
                current = null
            }
        }
    }

    /**
     * The screens ran on the project opened: a moment, or until its user leaves them (C18-parcours-14: the app put
     * behind before that moment did not crash either; twice so and the song was taken for one that closes the app).
     */
    @androidx.compose.runtime.Composable
    fun SettledOnceShown(key: Any) {
        val context = androidx.compose.ui.platform.LocalContext.current
        val life = androidx.lifecycle.compose.LocalLifecycleOwner.current
        androidx.compose.runtime.LaunchedEffect(key) {
            androidx.compose.runtime.withFrameNanos { }
            kotlinx.coroutines.delay(3000)
            settled(context)
        }
        androidx.compose.runtime.DisposableEffect(key, life) {
            val leaving = androidx.lifecycle.LifecycleEventObserver { _, e -> if (e == androidx.lifecycle.Lifecycle.Event.ON_STOP) settled(context) }
            life.lifecycle.addObserver(leaving)
            onDispose { life.lifecycle.removeObserver(leaving) }
        }
    }

    /** Notes one more opening of [id]; returns how many in a row never settled, this one included. */
    internal fun markOpening(context: Context, id: String): Int {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val tries = if (prefs.getString(KEY_ID, null) == id) prefs.getInt(KEY_TRIES, 0) + 1 else 1
        // Synchronous: a crash right after must find it.
        prefs.edit().putString(KEY_ID, id).putInt(KEY_TRIES, tries).commit()
        return tries
    }

    private fun clearMark(context: Context) {
        Leaving.end()
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().remove(KEY_ID).remove(KEY_TRIES).commit()
    }

    fun projectStore(context: Context) = ProjectStore(File(context.filesDir, "projects"), backup = com.pocketstudio.app.projects.backupMirrors(context))

    /**
     * Once per install (this mark is never backed up): the projects Android's cloud backup brought
     * back as compact copies alone (a phone set up again) are written back, without their sounds.
     */
    /** What a phone set up again says once, at its first opening ([restoreFromBackupOnce] brought [n] projects back). */
    fun restoredNotice(n: Int): String =
        tr("Morceaux retrouvés dans la sauvegarde du téléphone : %d. Leurs sons n'y étaient pas : choisis-les à nouveau sur les pads et les pistes.", n)

    /** A song back from its copy: [n] of the sounds it names are not on the phone any more. */
    fun soundsGoneNotice(n: Int): String = com.pocketstudio.model.i18n.trCount(
        n, "Un son manque : il n'est plus sur le téléphone. Choisis-le à nouveau.", "%d sons manquent : ils ne sont plus sur le téléphone. Choisis-les à nouveau.",
    )

    /** A song back from its copy with everything that plays: only [n] of its older takes are not on the phone any more. */
    fun takesGoneNotice(n: Int): String = com.pocketstudio.model.i18n.trCount(
        n, "Une ancienne prise manque : son fichier n'est plus sur le téléphone.", "%d anciennes prises manquent : leurs fichiers ne sont plus sur le téléphone.",
    )

    /**
     * Returns how many projects came back (0: none, or already done on this install). C18-fichiers-14: one that could not
     * be written (a full phone) is tried again at the next opening; the mark waits for the last of them.
     */
    private fun restoreFromBackupOnce(app: Context): Int {
        val prefs = app.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        if (prefs.getBoolean(KEY_SET_UP, false)) return 0
        val catalog = com.pocketstudio.app.projects.projectCatalog(app)
        var waiting = 0
        val n = runCatching { catalog.restoreFromBackup { waiting++ } }.getOrElse { waiting++; 0 }
        // An app updated from a version without the copies: every project gets one now.
        runCatching { catalog.mirrorMissing() }
        if (n > 0) AppLog.add("Projets retrouvés dans la sauvegarde Android : $n")
        if (waiting == 0) prefs.edit().putBoolean(KEY_SET_UP, true).commit()
        else AppLog.add("Projets de la sauvegarde Android pas encore écrits : $waiting")
        return n
    }
}
