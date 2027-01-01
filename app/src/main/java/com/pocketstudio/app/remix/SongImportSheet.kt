package com.pocketstudio.app.remix

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.pocketstudio.model.Project
import com.pocketstudio.model.Remix
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import com.pocketstudio.model.Scene
import com.pocketstudio.model.SongImport
import com.pocketstudio.model.SongPlace
import com.pocketstudio.model.SongSection
import com.pocketstudio.model.allScenes
import com.pocketstudio.model.firstTrackDeleted
import com.pocketstudio.model.partSteps
import com.pocketstudio.model.remixSteps
import com.pocketstudio.model.withRemixPlaced
import com.pocketstudio.model.onlyPassage
import com.pocketstudio.model.withSongSections
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.model.i18n.trCount
import com.pocketstudio.ui.Neon
import com.pocketstudio.ui.ScaledAlertDialog

/**
 * Step 5c, « Mettre Boys dans mon projet »: one screen with safe choices already made (the tempo
 * as step 4e says, the key, the whole song, its parts as bricks). « Mettre dans mon projet » puts
 * it in (one undo step), « Annuler » changes nothing. [sections] reads the song's parts (worker
 * thread); [put] gets the choices and the parts found.
 */
@Composable
fun SongImportSheet(
    set: StemSet, project: Project, sections: suspend () -> List<SongSection>,
    put: (SongImport, List<SongSection>) -> Unit, cancel: () -> Unit,
    /** V2-092: « Nouveau morceau », a new song made with this one, the open project untouched; null: not offered. */
    toNew: (() -> Unit)? = null,
) {
    val info = set.info
    var choice by remember(set.id) { mutableStateOf(SongImport.defaults(project, songBeats(set))) }
    var parts by remember(set.id) { mutableStateOf<List<SongSection>?>(null) }
    LaunchedEffect(set.id) { parts = partsOrNone(sections) }
    val passage = PassageBars.of(set, project.beatsPerBar)
    val songFree = project.song.isEmpty()
    // The parts that find no free brick (all of them: none is made), told before « Mettre dans mon projet ».
    // While they are still read, one part stands for them: no brick free at all is known at once.
    val asked = parts ?: listOf(SongSection("", 0, 8))
    val missing = remember(project, parts) { partsWithoutBrick(project, asked) }
    val scope = androidx.compose.runtime.rememberCoroutineScope()
    var going by remember(set.id) { mutableStateOf(false) }
    // V2-092: a new song made with this one instead of the open one.
    var fresh by remember(set.id) { mutableStateOf(false) }
    ScaledAlertDialog(
        onDismissRequest = cancel,
        modifier = Modifier.testTag("song_import"),
        title = { Text(if (fresh) tr("Faire un morceau avec cette chanson") else tr("Mettre %s dans mon projet", set.name)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                if (toNew != null) {
                    Heading(tr("Dans quel morceau ?"))
                    Choice(com.pocketstudio.model.DefaultNames.shown(project.name), !fresh, "import_here") { fresh = false }
                    Choice(tr("Nouveau morceau"), fresh, "import_new") { fresh = true }
                }
                if (fresh) {
                    // Nothing else to choose: it is made at the song's tempo and in its key.
                    val what = listOfNotNull(info.bpm.takeIf { it > 0 }?.let(::bpmText), info.keyLabel).joinToString(" · ")
                    Text(
                        if (what.isEmpty()) tr("Un nouveau morceau avec la chanson et ses pistes prêtes.")
                        else tr("Un nouveau morceau à son tempo et dans sa tonalité (%s), avec ses pistes prêtes.", what),
                        style = MaterialTheme.typography.bodyMedium, color = Neon.TextSecondary, modifier = Modifier.testTag("import_new_words"),
                    )
                    return@Column
                }
                if (tempoToChoose(info, project)) {
                    Heading(tr("Tempo"))
                    Choice(tr("Mon projet prend le tempo de %1\$s (%2\$s)", set.name, "%.0f BPM".format(info.bpm)), choice.takeTempo, "import_tempo_song") {
                        choice = choice.copy(takeTempo = true)
                    }
                    val mine = "%.0f BPM".format(project.tempoBpm)
                    // remix-125: a song too far from it is not fitted; the choice does not say it is.
                    Choice(if (tooFarToFit(info, project)) tr("Mon projet garde son tempo (%s)", mine) else tr("%1\$s se cale sur mon tempo (%2\$s)", set.name, mine), !choice.takeTempo, "import_tempo_mine") {
                        choice = choice.copy(takeTempo = false)
                    }
                }
                info.keyLabel?.let { key ->
                    Heading(tr("La tonalité"))
                    Text(tr("%1\$s est en %2\$s.", set.name, key), style = MaterialTheme.typography.bodyMedium, color = Neon.TextSecondary)
                    Row(
                        Modifier.fillMaxWidth().heightIn(min = 48.dp)
                            .toggleable(choice.setKey, role = Role.Checkbox) { choice = choice.copy(setKey = it) }.testTag("import_key"),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Checkbox(choice.setKey, onCheckedChange = null)
                        Spacer(Modifier.width(8.dp))
                        Text(tr("Mes synthés et basses jouent en %s", key))
                    }
                }
                Heading(tr("Où la mettre"))
                Choice(tr("Toute la chanson, à partir de la brique A"), choice.place == SongPlace.Whole, "import_whole") { choice = choice.copy(place = SongPlace.Whole) }
                if (passage.total > 1) {
                    Choice(tr("Seulement un passage"), choice.place == SongPlace.Passage, "import_passage") { choice = choice.copy(place = SongPlace.Passage) }
                    if (choice.place == SongPlace.Passage) {
                        Stepper(tr("De la mesure %d", choice.fromBar + 1), "import_from") { d ->
                            choice = choice.copy(fromBar = passage.start(choice.fromBar + d * 4))
                        }
                        Stepper(trCount(passage.length(choice), "1 mesure", "%d mesures"), "import_bars") { d ->
                            choice = choice.copy(bars = passage.stepped(choice, d))
                        }
                    }
                }
                Choice(tr("Juste la voix sur mon beat"), choice.place == SongPlace.VoiceOnly, "import_voice") { choice = choice.copy(place = SongPlace.VoiceOnly) }
                Heading(tr("Parties"))
                val can = songFree && choice.place != SongPlace.Passage && missing == 0
                Row(
                    Modifier.fillMaxWidth().heightIn(min = 48.dp)
                        .toggleable(choice.bricks && can, enabled = can, role = Role.Switch) { choice = choice.copy(bricks = it) }.testTag("import_bricks"),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(tr("Faire des briques avec ses parties"))
                        val found = parts
                        Text(
                            when {
                                !songFree -> tr("Ton morceau a déjà ses parties")
                                missing > 0 && choice.place != SongPlace.Passage -> noBrickWords(asked, missing)
                                found == null -> tr("Je cherche les parties…")
                                found.isEmpty() -> tr("Pas de parties trouvées")
                                else -> found.joinToString(" · ") { Scene.shownLabel(it.label) }
                            },
                            style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary,
                            modifier = Modifier.testTag("import_parts"),
                        )
                    }
                    Switch(choice.bricks && can, onCheckedChange = null, enabled = can)
                }
                // Lot F53: what « Mettre dans mon projet » will do, said before it is done.
                importNotes(set, project, passage.asked(choice.copy(bricks = choice.bricks && can && parts?.isEmpty() != true))).takeIf { it.isNotEmpty() }?.let { notes ->
                    Text(
                        notes.joinToString("\n"), style = MaterialTheme.typography.bodyMedium, color = Neon.TextSecondary,
                        modifier = Modifier.padding(top = 8.dp).testTag("import_notes"),
                    )
                }
            }
        },
        confirmButton = {
            val bricksPossible = songFree && choice.place != SongPlace.Passage && missing == 0
            Button(
                onClick = {
                    val found = parts
                    if (going) return@Button
                    going = true
                    if (fresh && toNew != null) return@Button toNew()
                    val asked = passage.asked(choice)
                    if (choice.bricks && bricksPossible && found == null) {
                        // The parts still being read: they are waited for, then it goes in (unless « Annuler » closed the sheet).
                        scope.launch { val read = partsOrNone(sections); put(asked.copy(bricks = read.isNotEmpty() && partsWithoutBrick(project, read) == 0), read) }
                    } else {
                        put(asked.copy(bricks = choice.bricks && bricksPossible && !found.isNullOrEmpty()), found.orEmpty())
                    }
                },
                modifier = Modifier.testTag("import_go"),
            ) { Text(if (fresh) tr("Créer le morceau") else tr("Mettre dans mon projet")) }
        },
        dismissButton = { TextButton(onClick = cancel, modifier = Modifier.testTag("import_cancel")) { Text(tr("Annuler")) } },
    )
}

/** The song's parts, none when they cannot be read. The sheet closed meanwhile stops it there: nothing goes in (C18-remix-27). */
private suspend fun partsOrNone(sections: suspend () -> List<SongSection>): List<SongSection> =
    try {
        sections()
    } catch (e: CancellationException) {
        throw e
    } catch (_: Throwable) {
        emptyList()
    }

/**
 * « Seulement un passage » of a song of [total] bars, counted in the project's bars, as the import takes them
 * (C18-remix-187, RhythmViewModel.useSong): it starts on bars 1, 5, 9… (C18-remix-184) and never goes past the song's end
 * (C18-remix-38). The length wished stays in the choice: it comes back where the song has room for it.
 */
private class PassageBars(val total: Int) {
    fun start(bar: Int) = bar.coerceIn(0, ((total - 1) / 4 * 4).coerceAtLeast(0))

    private fun left(choice: SongImport) = (total - choice.fromBar).coerceAtLeast(1)

    fun length(choice: SongImport) = minOf(choice.bars, left(choice))

    /** The length after « + » ([d] 1) or « − » (-1): 4, 8, 12… bars, or all that is left. */
    fun stepped(choice: SongImport, d: Int): Int {
        val now = length(choice)
        return when {
            d > 0 -> if (now >= left(choice)) choice.bars else (now / 4 + 1) * 4
            else -> ((now + 3) / 4 - 1) * 4
        }.coerceIn(4, 64)
    }

    /** [choice] as the import takes it: no longer than the song. */
    fun asked(choice: SongImport) = if (choice.place == SongPlace.Passage) choice.copy(bars = length(choice)) else choice

    companion object {
        fun of(set: StemSet, beatsPerBar: Int): PassageBars {
            val beats = beatsPerBar.coerceAtLeast(1)
            // The song is cut on its own bars of four beats: the fewest project bars that make whole ones.
            val whole = (1..4).first { it * beats % 4 == 0 }
            val songBeats = ((set.seconds - set.info.firstBeat) * set.info.bpm / 60.0 + 1e-6).toInt().coerceAtLeast(0)
            return PassageBars(songBeats / beats / whole * whole)
        }
    }
}

/**
 * How many of the song's parts find no free brick in [project] (a part heard twice is one brick): 0, they all go in.
 * [withSongSections] says what fits, one part more at a time: the rule stays in one place.
 */
internal fun partsWithoutBrick(project: Project, found: List<SongSection>): Int {
    if (found.isEmpty() || project.song.isNotEmpty() || project.withSongSections(found) != null) return 0
    val labels = found.distinctBy { it.label }
    return labels.size - (labels.indices.lastOrNull { it > 0 && project.withSongSections(labels.take(it)) != null } ?: 0)
}

private fun noBrickWords(found: List<SongSection>, missing: Int): String =
    if (missing == found.distinctBy { it.label }.size) tr("Les %d parties sont déjà prises : vide-en une pour recommencer.", Scene.MAX)
    else trCount(missing, "Plus de brique libre pour le dernier bout.", "Plus de brique libre pour les %d derniers bouts.", missing)

/**
 * Lot F53 (Remix 3): what the import will do that the user may not expect, one sentence each: the
 * tempo chosen confirmed (DIALOG-77), a project made as long as the song (DIALOG-76), the song's
 * end cut where the project's song ends (SONS-72). The song is put at the project's start. Its
 * parts made bricks ([SongImport.bricks]) hold it whole, however long (C18-remix-115).
 */
internal fun importNotes(set: StemSet, project: Project, choice: SongImport): List<String> {
    val info = set.info
    val notes = ArrayList<String>()
    val empty = emptyTracks(project)
    // Two at most, the drums and the first instrument: the plural says 2 itself.
    if (empty > 0) notes += trCount(empty, "1 piste vide sera masquée : elle revient dès que tu écris dedans.", "2 pistes vides seront masquées : elles reviennent dès que tu écris dedans.")
    if (info.bpm <= 0) return notes
    val far = !choice.takeTempo && tooFarToFit(info, project)
    if (tempoToChoose(info, project)) notes += if (choice.takeTempo) tr("Ton projet passera à %s.", bpmText(info.bpm))
    else if (far) tr("Le tempo de ton morceau est trop loin de celui de la chanson pour la caler (de la moitié au double).")
    else tr("%1\$s suivra ton tempo (%2\$s), sans changer de hauteur.", set.name, bpmText(project.tempoBpm))
    val tempo = if (choice.takeTempo) info.bpm else project.tempoBpm
    if (tempo <= 0) return notes
    // What is heard, in sixteenths: the whole song from its first beat, or the passage asked for.
    val songBeats = songBeats(set)
    val bar = project.beatsPerBar.coerceAtLeast(1).toDouble()
    val beats = if (choice.place == SongPlace.Passage) minOf(choice.bars * bar, songBeats - choice.fromBar * bar) else songBeats
    // Not fitted, the song keeps its own speed: it takes more of the project's steps, or fewer.
    val steps = kotlin.math.ceil(beats * 4 * (if (far) tempo / info.bpm else 1.0) - 1e-6).toLong()
    if (steps <= 0) return notes
    val asBricks = choice.bricks && choice.place != SongPlace.Passage
    val longest = if (asBricks) Long.MAX_VALUE else com.pocketstudio.model.SongPart.MAX_BARS.toLong() * project.stepsPerBar.coerceAtLeast(1)
    val projectSteps = if (far && project.song.isEmpty()) {
        // The song part « Mettre dans mon projet » makes (counted as if the song were fitted: too short, or too long, for it).
        val made = project.madeFor(set, choice)
        if (steps - made <= 1 && made - steps < project.stepsPerBar) notes += tr("Ton morceau va s'allonger pour durer autant que la chanson (%s).", clockOf(made * 15.0 / tempo))
        made
    } else if (project.song.isEmpty()) {
        notes += tr("Ton morceau va s'allonger pour durer autant que la chanson (%s).", clockOf(minOf(steps, longest) * 15.0 / tempo))
        longest
    } else project.song.sumOf { project.partSteps(it).toLong() }
    // A single step over is rounding, not a cut one hears (as remixOverrunSteps).
    val over = steps - projectSteps
    if (over > 1) notes += tr("La fin de %1\$s sera coupée : elle dure %2\$s de plus que ton morceau.", set.name, clockOf(over * 15.0 / tempo))
    return notes
}

/** V1-225: the tracks with nothing written that leave the list when the project's first song comes in: the drums, the first instrument. */
private fun emptyTracks(project: Project): Int {
    if (project.remix.setId != null) return 0
    val noBeat = (project.allScenes.map { it.drums } + project.drums).none { d -> d.lanes.any { it.hits.isNotEmpty() } }
    val noTune = !project.firstTrackDeleted && com.pocketstudio.model.tuto.TutoChecks.blankFirst(project)
    return listOf(noBeat, noTune).count { it }
}

/** The sixteenths of the song part made for [set] in a project that keeps its tempo and has no part yet (RhythmViewModel.useSong). */
private fun Project.madeFor(set: StemSet, choice: SongImport): Long {
    val whole = Remix(set.id, set.name, set.info.bpm, set.info.firstBeat, seconds = set.seconds, followTempo = true)
    val put = copy(remix = if (choice.place == SongPlace.Passage) choice.inSongBars(beatsPerBar).let { whole.onlyPassage(it.fromBar, it.bars) } else whole).withRemixPlaced()
    // The song's own parts hold it all, past what one part can be (withSongSections); a single step over is rounding there too.
    val perBar = stepsPerBar.coerceAtLeast(1).toLong()
    if (choice.bricks && choice.place != SongPlace.Passage) return ((put.remixSteps().toLong() - 1 + perBar - 1) / perBar).coerceAtLeast(1) * perBar
    return put.song.sumOf { put.partSteps(it).toLong() }
}

/** remix-125: the song is fitted from half to twice its speed (RhythmViewModel.stretchStems); past that it plays at its own. */
private fun tooFarToFit(info: SongInfo, project: Project) = info.bpm > 0 && project.tempoBpm > 0 && info.bpm / project.tempoBpm !in 0.5..2.0

/** How long the song is from its first beat, in beats; 0 when its tempo is not known. */
private fun songBeats(set: StemSet) = (set.seconds - set.info.firstBeat).coerceAtLeast(0.0) * set.info.bpm.coerceAtLeast(0.0) / 60.0

/** DIALOG-51: the tempo is asked only when the song's differs from the project's, as both are written (« 113 BPM » twice is no choice). */
private fun tempoToChoose(info: SongInfo, project: Project) = info.bpm > 0 && bpmText(info.bpm) != bpmText(project.tempoBpm)

private fun bpmText(bpm: Double) = "%.0f BPM".format(bpm)

/** « 1:05 », seconds rounded up. */
private fun clockOf(seconds: Double): String {
    val s = kotlin.math.ceil(seconds - 1e-6).toInt().coerceAtLeast(1)
    return "%d:%02d".format(s / 60, s % 60)
}

@Composable
private fun Heading(text: String) =
    Text(text, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = Neon.Cyan, modifier = Modifier.padding(top = 8.dp))

@Composable
private fun Choice(text: String, selected: Boolean, tag: String, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().heightIn(min = 48.dp).selectable(selected, role = Role.RadioButton, onClick = onClick).testTag(tag),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RadioButton(selected, onClick = null)
        Spacer(Modifier.width(8.dp))
        Text(text)
    }
}

@Composable
private fun Stepper(text: String, tag: String, step: (Int) -> Unit) {
    Row(Modifier.fillMaxWidth().padding(start = 40.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedButton(onClick = { step(-1) }, modifier = Modifier.testTag("${tag}_less")) { Text("−") }
        Text(text, Modifier.weight(1f), maxLines = 1)
        OutlinedButton(onClick = { step(1) }, modifier = Modifier.testTag("${tag}_more")) { Text("+") }
    }
}
