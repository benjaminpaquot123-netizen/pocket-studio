package com.pocketstudio.app.ui

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.NonRestartableComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.app.synth.TracksUi
import com.pocketstudio.model.NoteClip
import com.pocketstudio.model.Project
import com.pocketstudio.model.allScenes
import com.pocketstudio.model.firstTrackDeleted
import com.pocketstudio.model.guide.guideTracks
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.model.instrumentTracks
import com.pocketstudio.model.sceneLabel
import com.pocketstudio.model.sceneTitle
import com.pocketstudio.model.track
import com.pocketstudio.ui.Neon
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

// The tracks as the pages list them, and the part's header over a page. Out of AppRoot.kt (lot decoupe-approot).

/**
 * The editors' « Partie : C · Drop » line above [content] (given the modifier that fills the rest):
 * what part is edited, and whether it loops or the song plays (see [partHeader]).
 */
@Composable
internal fun WithPartHeader(vm: RhythmViewModel, simple: Boolean, shown: Boolean = true, chipSaysPart: Boolean = false, keepsNotePlace: Boolean = false, content: @Composable (Modifier) -> Unit) {
    Column(Modifier.fillMaxSize()) {
        PartHeaderLine(vm, simple, shown, chipSaysPart, keepsNotePlace)
        // T12-35: the ☆ of the ready-made sounds, in the editors' browsers.
        val fill = Modifier.weight(1f)
        com.pocketstudio.app.sounds.PresetStars { content(fill) }
    }
}

/**
 * The line of [WithPartHeader] by itself, for a page that lets it scroll away (Audio in very big letters).
 * [keepsNotePlace] (Audio, CMA-89): upright, the place of the note is kept, so « Enregistrer » stays under the finger as ▶ brings one.
 * Above 130 % of text (REP-ETAGE-1C) that place would hide the tracks: there the notes ▶ brings are not shown, and none is kept.
 * [waitingApart]: the part that waits is said by [PartWaitingNote], laid over the page, not here.
 */
@Composable
internal fun PartHeaderLine(vm: RhythmViewModel, simple: Boolean, shown: Boolean = true, chipSaysPart: Boolean = false, keepsNotePlace: Boolean = false, waitingApart: Boolean = false) {
    val project by vm.project.collectAsStateWithLifecycle()
    val transport by vm.transport.collectAsStateWithLifecycle()
    val sessionUi by vm.sessionUi.collectAsStateWithLifecycle()
    val loopPart by vm.loopPart.collectAsStateWithLifecycle()
    val armed by vm.loopArmedBySelf.collectAsStateWithLifecycle()
    val waiting = if (waitingApart) null else sessionUi.pending
    val header = partHeader(project, transport.playing, transport.playing && sessionUi.songIndex >= 0, loopPart, armed, waiting = waiting)
    // T17-124: the note that only explains the part's name; it never makes the line show by itself.
    val nameSaid = partNameSaid(project.sceneLabel(project.scene))
    // Lying down, the part's name alone is already in the top bar (its scene chip): the line is
    // shown only when it has something more to say, and the editor keeps its height.
    val lying = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE
    val still = keepsNotePlace && !lying
    val bigText = LocalDensity.current.fontScale > 1.3f
    val kept = if (still && !bigText) partPlayNotes() + listOfNotNull(nameSaid) else emptyList()
    val quiet = still && bigText && header.note in partPlayNotes()
    // The waiting part laid over the page is read in place of the note here, as when both shared this line; its place stays.
    val readApart = waitingApart && kept.isNotEmpty() &&
        waitingNote(project, transport.playing, transport.playing && sessionUi.songIndex >= 0, sessionUi.pending) != null
    val said = when {
        readApart -> header.copy(note = null)
        header.note == null || quiet -> header.copy(note = nameSaid)
        else -> header
    }
    // Audit final (20 M16): the Mode simple's top bar has no part chip; the part is chosen here.
    // [chipSaysPart]: the top bar's part chip is there too, upright as well; the line only for its note.
    if (shown && ((!lying && !chipSaysPart) || header.note != null)) {
        if (simple && !lying) PartHeader(
            said, parts = project.allScenes.indices.map { project.sceneTitle(it) }, current = project.scene, pick = vm::selectScene,
            // DIALOG-35: under « + Nouvelle partie vide » (the part shown is empty), a really empty part, not a copy.
            newPart = { vm.newSongPart(copy = !header.empty) }, keepPlaceOf = kept,
        )
        else PartHeader(said, keepPlaceOf = kept)
    }
}

/** « Drop arrive à la prochaine mesure… » laid over the page's top: read wherever the page is scrolled, and it moves nothing. */
@Composable
internal fun PartWaitingNote(vm: RhythmViewModel, modifier: Modifier = Modifier) {
    val project by vm.project.collectAsStateWithLifecycle()
    val transport by vm.transport.collectAsStateWithLifecycle()
    val sessionUi by vm.sessionUi.collectAsStateWithLifecycle()
    val note = waitingNote(project, transport.playing, transport.playing && sessionUi.songIndex >= 0, sessionUi.pending) ?: return
    Text(
        note, style = MaterialTheme.typography.bodySmall, color = Neon.TextPrimary,
        modifier = modifier.fillMaxWidth().background(Neon.Surface).padding(horizontal = 12.dp, vertical = 4.dp).testTag("part_header_note"),
    )
}

/**
 * « Basse en fantôme » under track [shown]: the Acid 303's line, or (no 303 line) the notes of the project's bass
 * track (audit ultra round 1, n° 35, seat D c: a Synthé over a « Basse » track showed no ghost at all).
 */
internal fun ghostNotes(p: Project, shown: Int): List<com.pocketstudio.model.Note> {
    val steps = p.track(shown).notes.steps
    NoteClip.ghostsOf(p.acid, steps).takeIf { it.isNotEmpty() }?.let { return it }
    val bass = p.instrumentTracks.firstOrNull { it.id != shown && com.pocketstudio.app.sounds.familyOfTrack(it.name) == "Basses" && it.notes.notes.isNotEmpty() } ?: return emptyList()
    val length = bass.notes.steps * com.pocketstudio.model.NoteClip.TICKS_PER_STEP
    if (length <= 0) return emptyList()
    // Its loop repeated over the shown track's.
    return (0 until (steps * com.pocketstudio.model.NoteClip.TICKS_PER_STEP + length - 1) / length).flatMap { k ->
        bass.notes.notes.map { it.copy(start = it.start + k * length) }
    }.filter { it.start < steps * com.pocketstudio.model.NoteClip.TICKS_PER_STEP }
}

/** T17-74: the audio tracks that hold a take or a file, by name, over a song without a part yet; a touch opens one. */
@Composable
internal fun LaidAudioTracks(p: Project, open: (Int) -> Unit) {
    val laid = p.audioTracks.filter { it.clip != null }
    if (laid.isEmpty()) return
    Row(
        Modifier.fillMaxWidth().horizontalScroll(androidx.compose.foundation.rememberScrollState()).padding(horizontal = 12.dp).testTag("laid_audio_tracks"),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(tr("Pistes audio"), style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary)
        laid.forEach { t ->
            TextButton(onClick = { open(t.id) }, modifier = Modifier.heightIn(min = 48.dp).testTag("laid_audio_${t.id}")) {
                Text(com.pocketstudio.model.DefaultNames.shown(t.name), color = com.pocketstudio.app.audiotracks.audioTrackColor(t), maxLines = 1)
            }
        }
    }
}

/** The project's Acid 303 plays somewhere (a step on in one of its parts): its row is shown. */
internal fun acidPlays(p: Project): Boolean = p.allScenes.any { s -> s.acid.steps.take(s.acid.length.coerceAtLeast(0)).any { it.gate } }

/** S23: a curve moves the volume of strip [ch] somewhere in the song (one with nothing drawn moves nothing). */
private fun Project.volumeFollowsACurve(ch: Int): Boolean = automation.any { l ->
    l.target.kind == com.pocketstudio.model.AutoTarget.VOLUME && l.target.ch == ch && when (l.mode) {
        com.pocketstudio.model.AutomationLane.SONG -> l.songValues
        com.pocketstudio.model.AutomationLane.PER_SCENE -> l.sceneValues.values.flatten()
        else -> l.values
    }.any { it != null }
}

/**
 * « Mes pistes » of the Mode simple: the drums, the acid when it plays (always at the [mix]), every instrument and
 * audio track, in everyday words, each with its mixer channel.
 */
internal fun simpleTracks(p: Project, hideFirst: Boolean = false, mix: Boolean = false): List<SimpleTrack> {
    val channels = p.mixer.channels
    fun track(key: String, ch: Int, name: String, color: Color, pads: List<SimplePad> = emptyList()): SimpleTrack {
        val c = channels.getOrNull(ch) ?: com.pocketstudio.model.Channel()
        // Every track can go but the Batterie (docs/DECISIONS.md, 2026-11-04).
        return SimpleTrack(key, ch, name, color, c.volume, c.mute, c.solo, pads, deletable = key != com.pocketstudio.model.SongPart.DRUMS, volumeCurve = p.volumeFollowsACurve(ch))
    }
    val acidPlays = acidPlays(p)
    // The drums' own sounds (the pads with hits), each heard alone from the Batterie's line.
    val pads = p.guideTracks().filter { it.key.startsWith("pad:") }.mapNotNull { t ->
        // Tour 6, seat Fa-1 (« Rim » at the Mix, « Bord de caisse » on the pad): each pad named as the pad shows it.
        t.key.removePrefix("pad:").toIntOrNull()?.let { SimplePad(it, com.pocketstudio.model.DefaultNames.shownPad(it, p.drums.lanes.getOrNull(it)?.sample?.name, p.padVoices[it]?.kind)) }
    }
    // n° 23: a project born from a Remix shows no empty « Batterie » or « Synthé » it never used.
    val remix = p.remix.setId != null
    val drumsEmpty = remix && p.allScenes.none { sc -> sc.drums.lanes.any { it.hits.isNotEmpty() } } && p.drums.lanes.none { it.hits.isNotEmpty() }
    // Owner (2026-11-04): the first track deleted from here stays hidden while it is blank.
    val firstHidden = hideFirst || p.firstTrackDeleted || (remix && com.pocketstudio.model.tuto.TutoChecks.blankFirst(p))
    return listOfNotNull(
        if (drumsEmpty) null else track(com.pocketstudio.model.SongPart.DRUMS, 0, tr("Batterie"), com.pocketstudio.app.live.DRUMS_COLOR, pads),
        // CMA-38: the Mix shows every track, the 303 too before it plays a step.
        if (acidPlays || mix) track(com.pocketstudio.model.SongPart.ACID, 1, tr("Acid 303"), com.pocketstudio.app.acid.AcidLook.Track) else null,
    ) + p.instrumentTracks.filter { !(firstHidden && it.id == 0) }.map { t ->
        track(com.pocketstudio.model.SongPart.inst(t.id), com.pocketstudio.model.InstrumentTrack.mixerChannel(t.id), com.pocketstudio.model.DefaultNames.shown(t.name), com.pocketstudio.ui.trackColor(t.color))
    } + p.audioTracks.map { t ->
        track(com.pocketstudio.model.SongPart.audio(t.id), com.pocketstudio.model.AudioTrack.mixerChannel(t.id), com.pocketstudio.model.DefaultNames.shown(t.name), com.pocketstudio.app.audiotracks.audioTrackColor(t))
    }
}

/** The Mode simple's title of Audio page [page] (shown alone there): Ma voix, Remix, Accordeur, Générer. */
internal fun simpleAudioTitle(page: Int): String = when (page) {
    0 -> tr("Ma voix")
    2 -> tr("Accordeur")
    3 -> tr("Générer")
    else -> tr("Remix")
}

/**
 * T17-124: what « Crash » and « Fill » mean, for the part header's note (null for any other name). The names
 * themselves stay: the song's structure and the tutorials compare them.
 */
private fun partNameSaid(label: String): String? = when (label) {
    com.pocketstudio.model.DrumArrangement.CRASH_LABEL -> tr("Un coup de cymbale marque le début de la phrase : le public sait que ça commence.")
    com.pocketstudio.model.PartIntents.FILL_LABEL -> tr("Un petit roulement de batterie à la fin d'une partie, pour annoncer la suivante.")
    else -> null
}

internal fun tracksUiOf(shell: Shell, fp: Project, selected: Int, freezing: Int?, bar: Boolean): TracksUi {
    val rhythmVm = shell.rhythmVm
    val simple = shell.simple
    var soundChooserTrack by shell.soundChooserTrackState
    var trackSheetKey by shell.trackSheetKeyState
    val trail = shell.trail
    val asks = shell.asks
    var fxChannel by shell.fxChannelState
    var audioPage by shell.audioPageState
    val go = shell.go
    val here = shell.here
    val tutoHidesFirst by shell.tutoHidesFirstState
    var soundSettingsAsked by shell.soundSettingsAskedState
    var settingsTakeTheBar by shell.settingsTakeTheBarState
    val keptFavorites by shell.keptFavoritesState
    // --- as it was in AppRoot()
    val frozen = com.pocketstudio.model.Freeze.frozenIds(fp)
    val kept = if (keptFavorites.synth.isEmpty() && keptFavorites.plaits.isEmpty()) emptyMap()
        else fp.instrumentTracks.mapNotNull { t -> rhythmVm.keptSoundName(t.id)?.let { t.id to it } }.toMap()
    return TracksUi(
        tracks = fp.instrumentTracks.filter { !((tutoHidesFirst || fp.firstTrackDeleted) && it.id == 0) },
        selected = selected,
        select = { id -> rhythmVm.selectTrack(id); go(AppTab.Synthe) },
        // Lot SONS-1, T12-70: a track added from the drums is shown, its chip selected (as a chip touched).
        add = { val p = rhythmVm.project.value; rhythmVm.addTrack(); if (rhythmVm.project.value !== p) go(AppTab.Synthe) },
        addKind = { kind, write -> val p = rhythmVm.project.value; rhythmVm.addTrackOf(kind, write); if (rhythmVm.project.value !== p) go(AppTab.Synthe) },
        rename = rhythmVm::renameTrack,
        setColor = rhythmVm::setTrackColor,
        duplicate = rhythmVm::duplicateTrack,
        remove = rhythmVm::deleteTrack,
        // Audit final (08, 01 M10): the Mode simple's tracks change their sound, name, colour;
        // effects, the track's sheet and freezing are the full mode's.
        effects = if (simple) null else ({ id -> fxChannel = com.pocketstudio.model.InstrumentTrack.mixerChannel(id) }),
        clear = rhythmVm::clearTrackNotes,
        scene = fp.sceneTitle(fp.scene),
        changeSound = { id -> rhythmVm.selectTrack(id); soundChooserTrack = id },
        soundSettings = if (simple) null else ({ id -> rhythmVm.selectTrack(id); go(AppTab.Synthe); settingsTakeTheBar = true; soundSettingsAsked++ }),
        sheet = if (simple) null else ({ id -> trackSheetKey = com.pocketstudio.app.guide.sheetKeyOf(id) }),
        freeze = if (simple) null else rhythmVm::freezeTrack,
        unfreeze = rhythmVm::unfreezeTrack,
        frozen = frozen,
        freezing = freezing,
        stale = frozen.filter { com.pocketstudio.model.Freeze.isStale(fp, it) }.toSet(),
        showBar = bar,
        simple = simple,
        addVoice = if (simple) null else ({ trail.leave(here(), AppTab.Audio); rhythmVm.addAudioTrack(); audioPage = 0; go(AppTab.Audio) }),
        addAcid = { asks.acidThere = acidPlays(fp); go(AppTab.Acide) },
        keptNames = kept,
    )
}

@Composable
@NonRestartableComposable
internal fun ColumnScope.SonsTracks(shell: Shell) {
    val rhythmVm = shell.rhythmVm
    val simple = shell.simple
    val tab by shell.tabState
    var audioPage by shell.audioPageState
    val go = shell.go
    val openRemix = shell.openRemix
    // --- as it was in AppRoot()
    val hp by rhythmVm.project.collectAsStateWithLifecycle()
    val hSelected by rhythmVm.selectedTrack.collectAsStateWithLifecycle()
    val hFreezing by rhythmVm.freezing.collectAsStateWithLifecycle()
    val hShown = if (hp.tracks.any { it.id == hSelected }) hSelected else 0
    SonsHeader(
        tab, tracksUiOf(shell, hp, if (tab == AppTab.Synthe) hShown else -1, hFreezing, bar = true),
        go = { t -> if (t == AppTab.Audio) audioPage = 0; go(t) }, audioTracks = hp.audioTracks.size, simple = simple,
        remixShown = tab == AppTab.Audio && audioPage == 1, openRemix = openRemix, voiceShown = tab == AppTab.Audio && audioPage == 0,
        songName = hp.remix.takeIf { it.setId != null }?.name?.ifBlank { tr("Remix") },
        acidInSong = acidPlays(hp),
    )
}
