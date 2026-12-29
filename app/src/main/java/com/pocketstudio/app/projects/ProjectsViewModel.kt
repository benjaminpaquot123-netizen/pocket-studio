package com.pocketstudio.app.projects

import com.pocketstudio.app.settings.ProjectModes

import com.pocketstudio.model.i18n.tr
import android.app.Application
import android.os.Looper
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.pocketstudio.app.report.AppLog
import com.pocketstudio.app.report.isStorageFull
import com.pocketstudio.model.Project
import com.pocketstudio.model.asNewProject
import com.pocketstudio.model.ProjectCatalog
import com.pocketstudio.model.ProjectInfo
import com.pocketstudio.model.takeWhole
import com.pocketstudio.model.TrashedProject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.isActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.withContext
import java.io.File
import java.util.concurrent.atomic.AtomicInteger

data class ProjectsUi(
    val projects: List<ProjectInfo> = emptyList(),
    val loading: Boolean = true,
    /** Trash entry of the project just deleted (for "Annuler"), with its name. */
    val deleted: Pair<String, String>? = null,
    val message: String? = null,
    /** [message] is good news (a project imported), not an error. */
    val messageOk: Boolean = false,
    /** The project [message] asks to touch (a copy, an import): the message goes when that project does (T17-102). */
    val messageAbout: String? = null,
    /** [deleted] was the open project: the screen says which one is open now, and « Annuler » opens it again (T17-93). */
    val deletedWasOpen: Boolean = false,
    /** The open project deleted then brought back: the screen opens it, once ([ProjectsViewModel.dismissDeleted] ends it). */
    val reopen: String? = null,
    /** Deleted projects, kept [ProjectCatalog.TRASH_DAYS] days. */
    val trash: List<TrashedProject> = emptyList(),
    /** A change to the list is under way (a deletion, a restore, an import…): the others wait, their buttons off. */
    val busy: Boolean = false,
)

/**
 * The project browser: lists, creates, duplicates, renames and deletes projects. Opening one is
 * done by the screen (it saves the open project, records the choice in [CurrentProject] and
 * rebuilds the screens on it).
 */
class ProjectsViewModel(app: Application) : AndroidViewModel(app) {
    private val catalog = projectCatalog(app)

    /**
     * The catalog's operations run one at a time, in the order asked: a restore tapped while the
     * trash is being emptied waits for it (and finds nothing left), never renames a folder that is
     * half deleted. One queue read by one worker: a lock taken by each operation's own coroutine
     * kept the one-at-a-time but not the order (CI 43137620831: the list asked right after the
     * first work took the catalog first, said « loaded », and the unused first project was still there).
     */
    private val operations = Channel<suspend () -> Unit>(Channel.UNLIMITED)
    private val worker = viewModelScope.launch(Dispatchers.IO) { work(operations) }

    /**
     * T10-PROJETS, defect 1 (p5, CI 46648384687: « Chargement de la liste… » for 2 minutes, no app thread at work):
     * opening another project clears this model before the activity is rebuilt, and a screen still drawn on it asks it
     * for the list. Its worker had ended with [viewModelScope]: the request waited forever. Once cleared, the queue is
     * read on here, in the same order, by a worker of its own (no reference outlives this model and its last screen).
     */
    private val afterClear = kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.SupervisorJob() + Dispatchers.IO)

    override fun onCleared() {
        // After the first worker's last operation (cancelled, it may still be in blocking catalog work): one at a time.
        afterClear.launch { worker.join(); work(operations) }
    }

    private suspend fun work(queue: Channel<suspend () -> Unit>) = kotlinx.coroutines.coroutineScope {
        for (operation in queue) {
            // p5 (CI 398, 403, 410: « Chargement de la liste… » for good, no thread at work): one operation ended by a
            // cancellation of its own while this worker lives stopped the only worker, and every later look at the list
            // waited forever. The worker ends only with its scope; any other end of one operation lets the next run.
            try {
                operation()
            } catch (e: kotlinx.coroutines.CancellationException) {
                if (!isActive) throw e
                AppLog.add("Opération sur les projets interrompue : ${e.message}")
                _state.update { it.copy(loading = starterPending.get()) }
            }
        }
    }
    private val running = AtomicInteger(0)

    /** Tests: runs inside each operation, before it touches the catalog. */
    internal var beforeOperationForTest: suspend (String) -> Unit = {}

    /**
     * Tests: this model as one made a moment ago, its list not read yet (« loading », nothing listed). Since the list is
     * read when the model is made (P4b), a hook set afterwards held nothing; the next read, held by
     * [beforeOperationForTest], ends it. Queued, after the operations asked before (one already running cannot read the
     * list over it), not held by the hook itself.
     */
    internal fun listNotReadYetForTest() {
        operations.trySend { _state.update { it.copy(projects = emptyList(), trash = emptyList(), loading = true) } }
    }

    private val _state = MutableStateFlow(ProjectsUi())
    /**
     * Told on the main thread, whoever listens. The lists are read on the worker's thread, and a listener with no thread
     * of its own (a screen under the Compose test rule: its effects run unconfined) was told right there, while the main
     * thread was drawing the page: « Mes projets » stayed on the songs of before, for good (LISTE-1, t17_59 red one run
     * in eight). On a phone the screens already listen on the main thread: nothing changes there.
     */
    @OptIn(kotlinx.coroutines.ExperimentalForInheritanceCoroutinesApi::class)
    val state: StateFlow<ProjectsUi> = object : StateFlow<ProjectsUi> by _state {
        override suspend fun collect(collector: kotlinx.coroutines.flow.FlowCollector<ProjectsUi>): Nothing =
            _state.collect { ui ->
                if (Looper.myLooper() == Looper.getMainLooper()) collector.emit(ui)
                else withContext(Dispatchers.Main.immediate) { collector.emit(ui) }
            }
    }

    /** The unused first project may still go (see [takeUnusedStarter]): not listed, the list « loading ». */
    private val starterPending = java.util.concurrent.atomic.AtomicBoolean(false)

    init {
        io(tr("Liste des morceaux"), counts = false) {
            catalog.purgeTrash(ProjectCatalog.TRASH_DAYS * 24 * 3600 * 1000)
            // Folders of a creation, import or copy the app was killed in (sounds, no project): lost room.
            val orphans = runCatching { catalog.cleanOrphans(keep = setOf(CurrentProject.get(app))) }.getOrDefault(0)
            if (orphans > 0) AppLog.add("Dossiers de projet inachevés effacés : $orphans")
            forgetGoneJournals()
            // The open project deleted from the list: trashed now that another one is open.
            CurrentProject.takeDeleteLater(app)?.let { id -> catalog.info(id)?.let { trash(it, wasOpen = true) } }
            // P4b (CI 46707717312, tablet: 20 s of « Chargement de la liste… », then no other project in the list): the
            // clean-up below waits up to 2 x 10 s for the closing saves and the takes; it waits outside the queue, so
            // the list asked meanwhile is read at once. Until it is done, the first project it may take away is never
            // listed and the list stays « loading » (a list shown carries no wait).
            if (CurrentProject.pendingStarter(app) != null) {
                starterPending.set(true)
                // Its own scope, as the queue's after-clear worker: opening another project meanwhile does not drop it.
                afterClear.launch { takeUnusedStarter() }
            }
            // P4b (ProjectSwitchLoopTest, round 13: « Chargement de la liste… » for good): a screen drawn on a model
            // cleared right after its creation (another project opened, the activity rebuilt twice) never asks it for
            // the list. Read here too, the list is shown whatever the screen asks; its refresh reads it again.
            refreshNow()
        }
    }

    /**
     * Audit ultra round 2 (n° 14): the install's first project, left unused for another one at once, goes for good
     * (never a project the person did not make in their list); once its screen's last save is written. Relecture
     * tour 2: after the takes being written too (a take of the first project lands in its folder).
     */
    private suspend fun takeUnusedStarter() {
        val app = getApplication<Application>()
        // Never left « loading » for good: a wait that fails is a wait that did not end (the project is kept).
        val idle = try {
            com.pocketstudio.app.rhythm.ClosingSaves.awaitIdle(CLOSING_WAIT_MS) && com.pocketstudio.app.rhythm.TakeVault.app.awaitIdle(CLOSING_WAIT_MS)
        } catch (e: Exception) {
            if (e is kotlinx.coroutines.CancellationException) starterPending.set(false)
            if (e is kotlinx.coroutines.CancellationException) throw e
            false
        }
        io(tr("Liste des morceaux"), counts = false) {
            try {
                if (CurrentProject.pendingStarter(app)?.let { it in keptStarters(app) } == true) {
                    // Lot F07, DIALOG-47: the home said it « Sauvegardé »: a project like the others, never trashed.
                    CurrentProject.takeUnusedStarter(app, load = { null })
                    forgetKeptStarter(app)
                } else if (idle) {
                    val store = com.pocketstudio.app.rhythm.ProjectOpening.projectStore(app)
                    CurrentProject.takeUnusedStarter(
                        app, load = { id -> store.load(id) }, folder = { id -> store.folder(id) },
                        journaled = { id -> com.pocketstudio.app.rhythm.LiveTakeJournals.of(app).file(id).exists() },
                    )?.let { id ->
                        // REV-229 (m1): to the trash, never gone for good at once (a comparison wrong one day leaves a way back).
                        runCatching { catalog.delete(id) }.onSuccess {
                            AppLog.add("Premier projet inutilisé mis à la corbeille")
                            // T17-54: said, once (this clean-up runs once): a song gone from the list with no word looked lost.
                            say(tr("Le premier rythme de l'appli, jamais touché, est dans la corbeille (30 jours)."), ok = true)
                        }
                        forgetGoneJournals()
                    }
                }
            } finally {
                starterPending.set(false)
            }
            refreshNow()
        }
    }

    fun refresh() = io(tr("Liste des morceaux"), counts = false) { refreshNow() }

    /**
     * Lot F07, DIALOG-47 (« Mes projets » without the song the home showed « Sauvegardé »): the project shown on the
     * home's « Continuer » is kept, even the install's first one left as it was made (see [takeUnusedStarter]).
     */
    fun keepStarter(id: String) {
        // Every project the home showed, not only the last: another one shown before the starter's check (up to 2 × 10 s
        // later) must not hide it. Cleared once the starter is settled.
        val prefs = getApplication<Application>().getSharedPreferences(KEPT_PREFS, android.content.Context.MODE_PRIVATE)
        val kept = prefs.getStringSet(KEPT_STARTER, emptySet()).orEmpty()
        if (id !in kept) prefs.edit().putStringSet(KEPT_STARTER, kept + id).apply()
    }

    private fun keptStarters(app: Application): Set<String> =
        app.getSharedPreferences(KEPT_PREFS, android.content.Context.MODE_PRIVATE).getStringSet(KEPT_STARTER, emptySet()).orEmpty()

    private fun forgetKeptStarter(app: Application) {
        app.getSharedPreferences(KEPT_PREFS, android.content.Context.MODE_PRIVATE).edit().remove(KEPT_STARTER).commit()
    }

    /** Live take journals and Simple/Pro records of projects gone for good (deleted, purged from the trash): never written anywhere. */
    private fun forgetGoneJournals() {
        val app = getApplication<Application>()
        com.pocketstudio.app.rhythm.LiveTakeJournals.of(app).dropMissing(catalog.knownIds() + CurrentProject.get(app))
        ProjectModes.dropMissing(app) { catalog.knownIds() + CurrentProject.get(app) }
    }

    /**
     * Creates [project] (a blank or a demo) named after the next free number unless it has a name; returns its id.
     * [failed] (main thread) gets the reason when it could not (a full phone): said on the screen by default.
     */
    fun create(project: Project, replacing: String? = null, failed: (String) -> Unit = ::sayOnScreen, then: (String) -> Unit) = modeOfNew().let { simple -> io(tr("Nouveau morceau"), failed) {
        // [replacing]: a project about to go to the trash; its name is free again (no « Mon projet 1 » / « 2 » seesaw).
        // P-g12: the name typed in « Nom du morceau » first (never twice the same name in the list).
        val typed = NewProjectName.take()
        val named = when {
            typed != null -> project.copy(name = catalog.freeName(typed, ignoring = replacing))
            project.name.isBlank() || project.name == Project().name -> project.copy(name = catalog.nextName(ignoring = replacing))
            // C18-parcours-08: a second « Remix » is « Remix 2 », as a second example is.
            else -> project.copy(name = catalog.freeName(project.name, ignoring = replacing))
        }
        val id = catalog.create(named.started(ownDrums = project.name == REMIX || project.guide.start.isNotEmpty()))
        ProjectModes.set(getApplication(), id, simple)
        refreshNow()
        withContext(Dispatchers.Main) { then(id) }
    } }

    /** Pad Live's own « Live » is being made (its card touched twice makes one). */
    internal var padLiveMaking = false

    /** C18-parcours-03: over any screen, since the line of « Mes projets » is seen by nobody who creates from elsewhere. */
    fun sayOnScreen(message: String) = android.widget.Toast.makeText(getApplication(), message, android.widget.Toast.LENGTH_LONG).show()

    /**
     * The mode the new project is made in (Simple or Pro, just chosen by the user): read when the
     * creation is asked, before the screens that asked for it close (and show the open project's).
     */
    private fun modeOfNew(): Boolean = com.pocketstudio.app.settings.SettingsStore.state.value.simpleMode

    /** A new project with its own sounds ([sounds]: file name in its samples folder → audio). */
    fun create(project: Project, sounds: Map<String, com.pocketstudio.app.audio.Pcm>, failed: (String) -> Unit = ::sayOnScreen, then: (String) -> Unit) = modeOfNew().let { simple -> io(tr("Nouveau morceau"), failed) {
        // Never the same name as a song already there (a second « Rétro techno » is « Rétro techno 2 »):
        // the new song is plainly another project, the first one still in the list.
        val typed = NewProjectName.take()
        val named = when {
            typed != null -> project.copy(name = catalog.freeName(typed))
            project.name.isBlank() -> project.copy(name = catalog.nextName())
            else -> project.copy(name = catalog.freeName(project.name))
        }
        val id = catalog.create(named.started(ownDrums = true)) { dir ->
            dir.mkdirs()
            sounds.forEach { (name, pcm) -> com.pocketstudio.app.audio.FloatWav.write(java.io.File(dir, name), pcm) }
        }
        ProjectModes.set(getApplication(), id, simple)
        refreshNow()
        withContext(Dispatchers.Main) { then(id) }
    } }

    /**
     * [saveFirst]: saves the open project first (when [info] is it); false (not saved: a full
     * phone) stops here, rather than copying the older version on disk without a word.
     */
    fun duplicate(info: ProjectInfo, saveFirst: suspend () -> Boolean = { true }) = io(tr("Copie du morceau")) {
        if (!saved(saveFirst)) return@io
        // Saved in French, shown translated (DefaultNames).
        val name = catalog.copyName(info.name)
        val copy = catalog.duplicate(info.id, name)
        ProjectModes.copy(getApplication(), info.id, copy)
        // C18-tuto-09: a tutorial under way goes on in the copy, at the same step.
        val tutos = com.pocketstudio.app.tuto.PrefsTutoStore(getApplication())
        tutos.load(info.id)?.let { tutos.save(copy, it) }
        // V1-010: said by its name, as the copy of before the session is; the list shows its card.
        _state.update { it.copy(message = tr("Copie faite : « %s ». Touche-la pour l'ouvrir.", com.pocketstudio.model.DefaultNames.shown(name)), messageOk = true, messageAbout = copy) }
        refreshNow()
    }

    /** C18-fichiers-20: the song [id], just made for an assistant left meanwhile, leaves without a trace. */
    fun discardNew(id: String) = io(tr("Suppression"), counts = false) {
        catalog.deleteForever(catalog.delete(id))
        forgetGoneJournals()
        AppLog.add("Morceau de l'assistant quitté : pas gardé")
        refreshNow()
    }

    fun rename(id: String, name: String) = io(tr("Renommage")) {
        val clean = name.trim()
        if (clean.isNotEmpty()) catalog.rename(id, clean)
        refreshNow()
    }

    /** Deletes a trashed project for good (« Supprimer définitivement »): its room comes back now. */
    fun deleteForever(item: TrashedProject) = io(tr("Suppression")) {
        catalog.deleteForever(item.entry)
        forgetGoneJournals()
        AppLog.add("Projet supprimé définitivement : « ${item.name} »")
        if (_state.value.deleted?.first == item.entry) _state.update { it.copy(deleted = null, deletedWasOpen = false) }
        refreshNow()
    }

    /** « Vider la corbeille »: every trashed project deleted for good. */
    fun emptyTrash() = io(tr("Suppression")) {
        val n = catalog.emptyTrash()
        forgetGoneJournals()
        AppLog.add("Corbeille vidée : $n projet(s)")
        _state.update { it.copy(deleted = null, deletedWasOpen = false) }
        refreshNow()
    }

    fun delete(info: ProjectInfo) = trash(info, wasOpen = false)

    /** [wasOpen]: the project that was open (the next one is open by now, [CurrentProject.deleteLater]). */
    private fun trash(info: ProjectInfo, wasOpen: Boolean) = io(tr("Suppression")) {
        // The last saves of the screen just closed on it (another project opened) first: a save
        // after the move would bring its folder back, in the list and in the trash at once.
        // Still writing after that (a stuck write): nothing moves, the user tries again.
        if (!com.pocketstudio.app.rhythm.ClosingSaves.awaitIdle(CLOSING_WAIT_MS) || !com.pocketstudio.app.rhythm.TakeVault.app.awaitIdle(CLOSING_WAIT_MS)) {
            throw java.io.IOException(tr("une sauvegarde est encore en cours, réessaie dans un instant"))
        }
        // A blank project nobody touched is deleted outright: no trash entry, no « Annuler » for nothing.
        if (untouched(info.id)) {
            val entry = catalog.delete(info.id)
            catalog.deleteForever(entry)
            forgetGoneJournals()
            AppLog.add("Projet vide supprimé : « ${info.name} »")
            forgetMessageAbout(info.id)
            refreshNow()
            return@io
        }
        val entry = catalog.delete(info.id)
        AppLog.add("Projet mis à la corbeille : « ${info.name} »")
        _state.update { it.copy(deleted = entry to com.pocketstudio.model.DefaultNames.shown(info.name), deletedWasOpen = wasOpen, reopen = null) }
        forgetMessageAbout(info.id)
        refreshNow()
    }

    /** T17-102: « Copie faite… Touche-la pour l'ouvrir » goes with the copy (or the import) it is about. */
    private fun forgetMessageAbout(id: String) {
        _state.update { if (it.messageAbout == id) it.copy(message = null, messageOk = false, messageAbout = null) else it }
    }

    /** [then] (main thread) gets whether project [id], as saved, is a blank one nobody edited. */
    fun checkUntouched(id: String, then: (Boolean) -> Unit) = io(tr("Liste des morceaux"), counts = false) {
        val untouched = untouched(id)
        withContext(Dispatchers.Main) { then(untouched) }
    }

    /** Blank and never edited, without a Live take in progress (its journal lives outside the project). */
    private fun untouched(id: String): Boolean =
        (catalog.isUntouched(id) || blankBeforeTheNewKick(id)) && !com.pocketstudio.app.rhythm.LiveTakeJournals.of(getApplication()).file(id).exists()

    /**
     * LOT-KICK-CORRIGE-4: a blank song saved before the new kick (its master leveled, nothing else: no kick voice, no
     * music bus) is blank too, so thrown away rather than trashed.
     */
    private fun blankBeforeTheNewKick(id: String): Boolean {
        val p = runCatching { catalog.store.load(id) }.getOrNull() ?: return false
        // A name the user typed is an edit (FIX-L34; ProjectCatalog.isUntouched gets the same rule in lot RESTES-C).
        if (!(p.name.isBlank() || p.name == Project().name || APP_NAME.matches(p.name))) return false
        val old = Project(name = "").started(ownDrums = true).sanitized()
        if (p.copy(name = "") != old) return false
        return java.io.File(catalog.store.folder(id), com.pocketstudio.model.ProjectCatalog.SAMPLES).let { !it.exists() || it.list().isNullOrEmpty() }
    }

    /** A line under the buttons of « Mes projets ». */
    fun say(message: String, ok: Boolean = false) {
        _state.update { it.copy(message = message, messageOk = ok, messageAbout = null) }
    }

    /** The project and its sounds as a .zip in the export folder; [then] gets the file (to share it). [saveFirst]: see [duplicate]. */
    fun exportZip(info: ProjectInfo, saveFirst: suspend () -> Boolean = { true }, then: (SavedZip) -> Unit) = exportZip(info.id, info.name, saveFirst, then = then)

    /** A project's .zip as [exportZip] made it: the [file] to give to Android's share menu, and whether its copy is in Documents › BenStudio ([kept]), and what the song names that is not in it, said ([lacks]: nothing when whole). */
    data class SavedZip(val file: File, val kept: Boolean, val lacks: List<String> = emptyList())

    /**
     * [exportZip] by the project's [id] and [name] (audit ultra round 3, n° 13: from « Prêt à partager ? », the open project).
     * T5-ZIP (recette tel-03): the .zip is also copied to Documents › BenStudio, where « Mes fichiers » lists it (it only
     * lived an hour in the app's own cache: nothing to find again). Here, on the one path every « Sauvegarder le morceau
     * en .zip » takes, so that no call site forgets it.
     */
    fun exportZip(id: String, name: String, saveFirst: suspend () -> Boolean = { true }, failed: (String) -> Unit = {}, then: (SavedZip) -> Unit) = io(tr("Sauvegarder le morceau en .zip"), failed) {
        if (!saved(saveFirst)) return@io
        val app = getApplication<Application>()
        // Dated like the audio exports (old ones cleaned): a share still reading an earlier export is never overwritten.
        val file = com.pocketstudio.app.export.WavExporter.newFile(app, com.pocketstudio.model.DefaultNames.shown(name).ifBlank { "morceau" })
            .let { File(it.parentFile, it.name.removeSuffix(".wav") + ".pocketstudio.zip") }
        val missing = file.written { catalog.exportZip(id, it) }
        val songMissing = catalog.songMissing(id)
        AppLog.add("Projet exporté : ${file.length() / 1024} Ko, sons absents : $missing, chanson absente : $songMissing")
        // C18-fichiers-05, C18-parcours-05: also said by the sender, where the .zip was asked for.
        val lacks = listOfNotNull(
            if (missing > 0) tr("Sons du morceau absents de l'appareil : %d. Le .zip part sans eux.", missing) else null,
            if (songMissing) noSongInZip() else null,
        )
        if (lacks.isNotEmpty()) say(lacks.joinToString(" "))
        val kept = com.pocketstudio.app.export.WavExporter.copyToDocuments(app, file, "application/zip")
        AppLog.add("Projet exporté : copie dans Documents › BenStudio : $kept")
        withContext(Dispatchers.Main) { then(SavedZip(file, kept, lacks)) }
    }

    /** C18-fichiers-30: [write] into this file; begun and failed (a full phone), it gives its room back. */
    private inline fun <T> File.written(write: (java.io.OutputStream) -> T): T = try {
        outputStream().use(write)
    } catch (e: Throwable) {
        delete()
        throw e
    }

    /** A remix whose separated song is on no side of the .zip (C18-fichiers-05 when it leaves, 06 when it arrives). */
    private fun noSongInZip() = tr("La chanson du remix n'est pas dans le .zip : il faudra la séparer à nouveau.")

    /**
     * A project the app cannot read, its folder as it is (files and sounds, nothing decoded) as a
     * .zip in the export folder; [then] gets the file (to send it, to have it repaired).
     */
    fun exportRaw(info: ProjectInfo, then: (File) -> Unit) = io(tr("Sauvegarder le morceau en .zip")) {
        val app = getApplication<Application>()
        val file = com.pocketstudio.app.export.WavExporter.newFile(app, "morceau-illisible")
            .let { File(it.parentFile, it.name.removeSuffix(".wav") + ".zip") }
        file.written { catalog.exportRawZip(info.id, it) }
        AppLog.add("Projet illisible envoyé tel quel : ${file.length() / 1024} Ko")
        withContext(Dispatchers.Main) { then(file) }
    }

    /**
     * « La version d'avant la séance » of [info] as a new project in the list (« … (avant la
     * séance) »), its sounds copied: the project itself is not touched.
     */
    fun restoreOpening(info: ProjectInfo) = io(tr("Copie du morceau")) {
        // C18-fichiers-28: a project that cannot be read has no name of its own any more: its older version's.
        val song = if (info.unreadable) catalog.store.loadOpening(info.id)?.name ?: info.name else info.name
        val copy = catalog.restoreOpening(info.id, ProjectCatalog.beforeSessionName(song))
        ProjectModes.copy(getApplication(), info.id, copy)
        // C18-tuto-09: its tutorial too, without the ticks of what that older version does not hold.
        val tutos = com.pocketstudio.app.tuto.PrefsTutoStore(getApplication())
        val older = catalog.store.load(copy)
        if (older != null) tutos.load(info.id)?.let { t ->
            tutos.save(copy, com.pocketstudio.model.tuto.TutoPlay.heldBy(t, runCatching { catalog.store.load(info.id) }.getOrNull(), older))
        }
        // The name it was given: numbered when there was already one (AIL-33).
        val name = older?.name ?: ProjectCatalog.beforeSessionName(song)
        AppLog.add("Version d'avant la séance copiée")
        _state.update { it.copy(message = tr("Copie faite : « %s ». Touche-la pour l'ouvrir.", com.pocketstudio.model.DefaultNames.shown(name)), messageOk = true, messageAbout = copy) }
        refreshNow()
    }

    /** A project .zip (from this app) becomes a new project in the list. */
    fun importZip(uri: android.net.Uri) = io(tr("Import du morceau")) {
        val app = getApplication<Application>()
        val stream = app.contentResolver.openInputStream(uri) ?: throw java.io.IOException(tr("fichier introuvable"))
        val imported = stream.use { catalog.importZip(it) }
        AppLog.add("Projet importé, sons absents : ${imported.missingSounds}, chanson absente : ${imported.songMissing}")
        val name = catalog.info(imported.id)?.name?.let { com.pocketstudio.model.DefaultNames.shown(it) }
        val soundsWhole = imported.missingSounds == 0
        // Imported all the same: a sound missing from the .zip no longer refuses the whole project.
        val message = if (soundsWhole) tr("Morceau importé : « %s ». Touche-le pour l'ouvrir.", name) else tr("Morceau importé : « %s ». Sons absents du .zip, laissés de côté : %d.", name, imported.missingSounds)
        val said = if (imported.songMissing) message + " " + noSongInZip() else message
        _state.update { it.copy(message = said, messageOk = soundsWhole && !imported.songMissing, messageAbout = imported.id) }
        refreshNow()
    }

    fun undoDelete() {
        val (entry, _) = _state.value.deleted ?: return
        io(tr("Restauration")) {
            val id = catalog.restore(entry)
            _state.update { it.copy(deleted = null, reopen = if (it.deletedWasOpen) id else null, deletedWasOpen = false) }
            refreshNow()
        }
    }

    /** Brings a project back from the trash ("Corbeille" list). */
    fun restore(item: TrashedProject) = io(tr("Restauration")) {
        val back = catalog.restore(item.entry)
        AppLog.add("Projet restauré : « ${item.name} »")
        // V1-102: said, and its card shown (the list stayed on the trash, the song back out of sight above).
        _state.update { it.copy(message = tr("« %s » est revenu dans tes morceaux.", com.pocketstudio.model.DefaultNames.shown(item.name)), messageOk = true, messageAbout = back) }
        if (_state.value.deleted?.first == item.entry) _state.update { it.copy(deleted = null, deletedWasOpen = false) }
        refreshNow()
    }

    fun dismissDeleted() {
        _state.update { it.copy(deleted = null, deletedWasOpen = false, reopen = null) }
    }

    fun dismissMessage() {
        _state.update { it.copy(message = null, messageOk = false, messageAbout = null) }
    }

    /** Runs [saveFirst]; false: says the open project could not be saved (and the caller stops). */
    private suspend fun saved(saveFirst: suspend () -> Boolean): Boolean {
        if (withContext(Dispatchers.Main) { saveFirst() }) return true
        AppLog.add("Projet ouvert non sauvegardé : copie ou envoi refusé")
        say(tr("Le morceau n'a pas pu être sauvegardé (appareil plein ?) : libère de la place (la corbeille peut se vider), puis réessaie."))
        return false
    }

    private fun refreshNow() {
        // p5 (CI 398, 403: « Chargement de la liste… » for good): the lists read first, then one atomic change. A
        // write of the whole state read before the lists were (as every `_state.value = _state.value.copy` here was)
        // undoes what another thread wrote meanwhile.
        val pending = starterPending.get()
        val starter = if (pending) CurrentProject.pendingStarter(getApplication()) else null
        val projects = repaired(catalog.list()).filter { it.id != starter }
        val trash = catalog.trashed()
        sayRepaired()
        _state.update { it.copy(projects = projects, trash = trash, loading = pending) }
        NewProjectName.suggested = catalog.nextName()
    }

    /**
     * C18-fichiers-35: the songs of [listed] nothing can read, brought back from their copy and said by their name (the
     * open one is its opening's to repair). [listed] as it is when there is none, or no copy.
     */
    private fun repaired(listed: List<ProjectInfo>): List<ProjectInfo> {
        val open = CurrentProject.get(getApplication())
        // C18T-76B, point 6 of N10: the songs that only lack older takes, and how many.
        val takesOnly = HashMap<String, Int>()
        val back = listed.filter { it.unreadable && it.id != open }
            .mapNotNull { info -> catalog.repairFromCopy(info.id) { n -> takesOnly[info.id] = n }?.let { info.id to it } }
        if (back.isEmpty()) return listed
        AppLog.add("Morceaux repris de leur copie : ${back.size}")
        val names = back.map { (_, song) ->
            tr("« %s » était abîmé : il est revenu, repris de sa dernière sauvegarde.", com.pocketstudio.model.DefaultNames.shown(song.first))
        }
        val lost = back.count { (id, song) -> song.second > 0 && id !in takesOnly }
        val takes = takesOnly.values.sum()
        val said = names + listOfNotNull(
            if (lost > 0) com.pocketstudio.app.rhythm.ProjectOpening.restoredNotice(lost) else null,
            if (takes > 0) com.pocketstudio.app.rhythm.ProjectOpening.takesGoneNotice(takes) else null,
        )
        RepairedSongs.keep(getApplication(), said.joinToString(" "), back.first().first)
        return catalog.list()
    }

    /** Says the songs brought back ([RepairedSongs]) not read yet: after what was just said of something else, never in its place. */
    private fun sayRepaired() {
        val (said, about) = RepairedSongs.unread(getApplication()) ?: return
        _state.update {
            val before = it.message
            when {
                before == null -> it.copy(message = said, messageOk = true, messageAbout = about)
                said in before -> it
                else -> it.copy(message = "$before $said")
            }
        }
    }

    /**
     * [block] on the catalog, after the operations asked before ([operations]); [counts]: a change
     * to the list ([ProjectsUi.busy] while it waits or runs), not just a look at it.
     */
    private fun io(what: String, failed: (String) -> Unit = {}, counts: Boolean = true, block: suspend () -> Unit) {
        if (counts) {
            running.incrementAndGet()
            _state.update { it.copy(busy = true) }
        }
        operations.trySend {
            try {
                beforeOperationForTest(what)
                block()
            } catch (e: kotlinx.coroutines.CancellationException) {
                // Not a failure: the screens were rebuilt (a new song opened from its own « then », which clears
                // this model) while the work ended. BenStudio Test, essai éclair n° 3: « Nouveau morceau impossible :
                // Job was cancelled » logged as an error for each song made and opened.
                throw e
            } catch (e: Exception) {
                AppLog.add("$what impossible : ${e.message}")
                val message = tr("%s impossible (%s).", what, if (e.isStorageFull()) tr("l'appareil est plein") else e.message ?: tr("erreur"))
                _state.update { it.copy(message = message, messageOk = false, messageAbout = null, loading = starterPending.get()) }
                withContext(Dispatchers.Main) { failed(message) }
            } finally {
                if (counts) {
                    running.decrementAndGet()
                    _state.update { it.copy(busy = running.get() > 0) }
                }
            }
        }
    }

    private companion object {
        /** How long a deletion waits for the last saves of a screen that closed. */
        const val CLOSING_WAIT_MS = 10_000L
        /** Lot F07, DIALOG-47: the first project the home showed, kept (see [keepStarter]). */
        const val KEPT_PREFS = "projects_kept"
        const val KEPT_STARTER = "starters"

        /** The names ProjectCatalog.nextName gives on its own (« Mon projet », « Mon projet 7 »). */
        val APP_NAME = Regex("""Mon projet( \d+)?""")

        /** The name a Remix's own project is made under (« Extraire la voix », « Remixer une chanson »). */
        const val REMIX = "Remix"

        /**
         * [this] as a new project starts. LOT-KICK-CORRIGE-2: a song that brings its own drums (the library's, « Fais-moi
         * un morceau », a remix, a guide mission) only gets the new project's master level; the new kick and the room
         * made for it ([asNewProject]) are for « Partir de zéro » and the starters.
         */
        fun Project.started(ownDrums: Boolean): Project = when {
            !ownDrums -> asNewProject()
            mixer.masterDb == 0f -> copy(mixer = mixer.copy(masterDb = com.pocketstudio.model.Mixer.NEW_PROJECT_DB))
            else -> this
        }
    }
}

/**
 * Lot TUTO-ECRANS, P-g12: the name typed in « Nom du morceau » on the way to a new song, taken once by the next
 * [ProjectsViewModel.create] (the page closes before the song is made). [suggested]: the next free name, written in
 * the field (saved in French, shown translated). A name asked long ago (a song never made: a style that failed) is
 * forgotten rather than given to a later song.
 */
object NewProjectName {
    @Volatile var suggested: String = "Mon projet 1"
    private class Asked(val name: String, val until: Long)
    private val asked = java.util.concurrent.atomic.AtomicReference<Asked?>(null)
    // The song is made right after the page asks (a minute is ample): a name asked for a creation that failed is not
    // carried to a later one.
    private const val KEEP_MS = 60_000L

    /** LOT-TUTO-ECRANS-3: « Fais-moi un morceau » makes its song after its own steps, longer than a minute. */
    const val WIZARD_KEEP_MS = 15 * 60_000L

    /** [keepMs]: how long the name waits for its song (a minute; the wizard's steps, [WIZARD_KEEP_MS]). */
    fun ask(name: String?, keepMs: Long = KEEP_MS) {
        asked.set(name?.trim()?.takeWhole(ProjectCatalog.MAX_NAME)?.ifBlank { null }?.let { Asked(it, System.currentTimeMillis() + keepMs) })
    }

    fun take(): String? = takeAt(System.currentTimeMillis())

    /** [take] as if it were [now] (tests). */
    internal fun takeAt(now: Long): String? = asked.getAndSet(null)?.takeIf { now < it.until }?.name
}

/**
 * C18-fichiers-35: what « Mes projets » has to say of the songs brought back from their copy, on disk until the page has
 * shown it. They are repaired when the app opens: another song opened from the home first took the view model, and the
 * words with it.
 */
internal object RepairedSongs {
    private const val PREFS = "projects_repaired"
    private const val SAID = "said"
    private const val ABOUT = "about"

    private fun prefs(context: android.content.Context) = context.getSharedPreferences(PREFS, android.content.Context.MODE_PRIVATE)

    /** [said] of the song [about], after what still waits to be read. */
    fun keep(context: android.content.Context, said: String, about: String) {
        val waiting = unread(context)
        prefs(context).edit().putString(SAID, listOfNotNull(waiting?.first, said).joinToString(" ")).putString(ABOUT, waiting?.second ?: about).commit()
    }

    /** The words not read yet and the song they speak of; null: none. */
    fun unread(context: android.content.Context): Pair<String, String?>? =
        prefs(context).let { p -> p.getString(SAID, null)?.let { it to p.getString(ABOUT, null) } }

    /** The page shows [message]: the words in it are read. */
    fun shown(context: android.content.Context, message: String) {
        if (unread(context)?.first?.let { it in message } == true) prefs(context).edit().clear().apply()
    }
}
