package com.pocketstudio.app.export

import android.content.Context
import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.pocketstudio.app.projects.ProjectsViewModel
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.model.i18n.tr
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withTimeoutOrNull

/**
 * « Sauvegarder le morceau en .zip » (« Envoyer le projet » until the owner's answer 1A): a project packed with its
 * sounds, given to Android's share menu and copied to Documents › BenStudio, then said (« Projet sauvegardé : … »,
 * « Voir mes fichiers »).
 *
 * T5-ZIP (recette tel-03, and the review of the bench's lot 3): « Prêt à partager ? » and Mes projets › ⋯ each wrote
 * this by hand in AppRoot, so a fix could reach one and miss the other. Both now call this one sender.
 */
class ProjectZipSender internal constructor(
    private val context: Context, private val projectsVm: ProjectsViewModel, private val rhythmVm: RhythmViewModel,
) {
    /** The .zip just given to Android's share menu (its name, its copy kept in Documents › BenStudio): said until dismissed. */
    var saved by mutableStateOf<Pair<String, Boolean>?>(null)
        internal set

    /** What the song of [saved] names that is not in its .zip (C18-parcours-05): said with it. */
    var lacks by mutableStateOf<List<String>>(emptyList())
        internal set

    /** The open project, from « Prêt à partager ? » (a failure is said in a toast: no list to say it in). */
    fun sendOpen() = send(rhythmVm.projectId, rhythmVm.project.value.name, toast = true)

    /** Project [id] named [name], from Mes projets › ⋯ (the list says a failure). The open project is saved first. */
    fun send(id: String, name: String, toast: Boolean = false) {
        var late: String? = null
        projectsVm.exportZip(
            id, name, saveFirst = { rhythmVm.savedWithTake(id) { late = it } },
            failed = { if (toast) Toast.makeText(context, it, Toast.LENGTH_LONG).show() },
        ) { zip ->
            val without = listOfNotNull(late) + zip.lacks
            lacks = without
            // Said before Android's menu covers the app: what is about to be shared is not whole.
            if (without.isNotEmpty()) Toast.makeText(context, without.joinToString(" "), Toast.LENGTH_LONG).show()
            if (WavExporter.share(context, listOf(zip.file), tr("Partager le morceau (.zip)"))) saved = zip.file.name to zip.kept
            else shareMenuFailed(context)
        }
    }
}

/** Over the page the copy is asked from too: « Mes projets » covers the studio's line of messages. */
private fun RhythmViewModel.sayLate(why: String) {
    _notice.value = why
    Toast.makeText(getApplication<android.app.Application>(), why, Toast.LENGTH_LONG).show()
}

/**
 * Project [id] as it is about to be copied or packed: the open one written with everything in it. C18-remix-199: a
 * microphone take in progress is stopped and kept on its track first, a take just stopped lands there, and a Remix
 * piece being placed too; else the copy (or the .zip) went out without it. False: it could not be written.
 * [late]: told what the copy goes without when a piece or a take has not landed after [LANDING_MS] (S-07-5: it left without a word).
 */
suspend fun RhythmViewModel.savedWithTake(id: String, late: (String) -> Unit = ::sayLate): Boolean {
    if (id != projectId) return true
    keepTake()
    val landed = withTimeoutOrNull(LANDING_MS) {
        takeSaving.first { !it }
        stemBoard.state.first { it.busy == null }
    } != null
    val written = com.pocketstudio.app.rhythm.TakeVault.app.awaitIdle(LANDING_MS)
    // Landed while the takes were still being written: the copy has it.
    val whole = landed || (!takeSaving.value && stemBoard.state.value.busy == null)
    val saved = flushNow()
    if (saved && !(whole && written)) late(tr("Une pièce de Remix ou une prise n'avait pas fini de se poser : la copie part sans elle."))
    return saved
}

/** How long a copy waits for what is still landing in the song. */
private const val LANDING_MS = 30_000L

/** What « C'est prêt » says once a project's .zip is made: its file, where its copy is, and what it goes without ([lacks]). */
internal fun zipSavedLines(name: String, kept: Boolean, lacks: List<String> = emptyList()): List<String> =
    // Nothing is said saved when the copy failed: the .zip is then only in the cache and in the share menu.
    (if (kept) listOf(
        tr("Morceau sauvegardé : %s", name),
        tr("Une copie est dans Documents › BenStudio : tu la retrouves dans « Mes fichiers »."),
    ) else listOf(tr("Le .zip est prêt : %s. Mais la copie dans Documents n'a pas pu se faire : garde-le depuis le menu de partage.", name))) + lacks

/** The app's one [ProjectZipSender], with its « C'est prêt » window (the same as a shared song's) and « Mes fichiers » from it. */
@Composable
fun rememberProjectZipSender(rhythmVm: RhythmViewModel): ProjectZipSender {
    val context = LocalContext.current
    val projectsVm: ProjectsViewModel = androidx.lifecycle.viewmodel.compose.viewModel()
    val sender = remember(rhythmVm, projectsVm) { ProjectZipSender(context, projectsVm, rhythmVm) }
    var files by rememberSaveable { mutableStateOf(false) }
    sender.saved?.let { (name, kept) ->
        // Not kept: « Mes fichiers » would open Documents, where the .zip is not (tour 5, lot « moyens » C).
        ShareBilanDialog(zipSavedLines(name, kept, sender.lacks), dismiss = { sender.saved = null },
            seeFiles = if (kept) ({ sender.saved = null; files = true }) else null)
    }
    if (files) MyExportsDialog { files = false }
    return sender
}
