package com.pocketstudio.app.remix

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.pocketstudio.app.rhythm.DrumKitInfo
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.ui.Neon
import com.pocketstudio.ui.ScaledAlertDialog

/**
 * Audit ultra round 1, n° 2: no pad is free for a piece of the song (the kit's first eight are
 * never taken unasked): the 16 pads as the drums show them, the one touched takes it (its sound
 * is replaced, « Annuler » puts it back), « Annuler » here sends nothing. V2-058: the pads the beat
 * plays ([LocalPlayedPads]) carry a note, said under the title.
 */
@Composable
fun PadPickDialog(names: List<String>, onPick: (Int) -> Unit, onDismiss: () -> Unit) {
    val played = LocalPlayedPads.current()
    ScaledAlertDialog(
        onDismissRequest = onDismiss,
        // Audit ultra round 3, zone 1, n° 4: asked before every drum sound covered (a « free » kit pad holds a Tom médium too).
        title = { Text(tr("Sur quel pad ?")) },
        text = {
            // The phone lying down is too short for four rows: they scroll (C18-remix-165).
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    tr("Le son du pad touché est remplacé (la flèche retour le remet)."),
                    style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary,
                )
                if (played.isNotEmpty()) Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    PlayedMark()
                    Text(tr("Ton rythme joue ces pads."), style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary)
                }
                for (row in 0 until 4) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        for (col in 0 until 4) {
                            val lane = row * 4 + col
                            val name = names.getOrElse(lane) { "" }
                            val mine = lane in played
                            val said = if (mine) tr("Pad %1\$d : %2\$s, joué par ton rythme", lane + 1, name) else tr("Pad %1\$d : %2\$s", lane + 1, name)
                            Column(
                                Modifier.weight(1f).heightIn(min = 52.dp).clip(RoundedCornerShape(10.dp))
                                    .background(DrumKitInfo.colors[lane].copy(alpha = 0.28f))
                                    .clickable(role = Role.Button) { onPick(lane) }
                                    .semantics { contentDescription = said }
                                    .padding(4.dp).testTag("pad_pick_$lane"),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center,
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("${lane + 1}", style = MaterialTheme.typography.labelLarge, color = Neon.TextPrimary)
                                    if (mine) PlayedMark(Modifier.testTag("pad_pick_played_$lane"))
                                }
                                Text(
                                    name, style = MaterialTheme.typography.labelSmall, color = Neon.TextSecondary,
                                    maxLines = 2, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth(),
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = { TextButton(onClick = onDismiss, modifier = Modifier.testTag("pad_pick_cancel")) { Text(tr("Annuler")) } },
        modifier = Modifier.testTag("pad_pick"),
    )
}

/** V2-058: the pads the open song's beat plays, for a pad choice shown by a page that does not know the song. */
val LocalPlayedPads = staticCompositionLocalOf<() -> Set<Int>> { { emptySet() } }

/** The note on a pad the beat plays (the pad's own words say it to TalkBack). */
@Composable
private fun PlayedMark(modifier: Modifier = Modifier) =
    Icon(Icons.Filled.MusicNote, contentDescription = null, tint = Neon.Acid, modifier = modifier.size(14.dp))

/** The board's question ([StemBoardState.pick]), wherever the board's pieces are sent from. */
@Composable
fun PadPickHost(state: StemBoardState, actions: StemBoardActions) {
    state.pick?.let { pick ->
        CompositionLocalProvider(LocalPlayedPads provides { actions.router()?.playedPads().orEmpty() }) { PadPickDialog(pick.names, actions::pickPad, actions::dismissPick) }
    }
}

/**
 * Lot F51: what the cut screen keeps between two visits, per board (the board lives as long as the remix, not the
 * screen): SONS-09, the mode and the stem shown last on each song; SONS-08, the pieces already sent to the pads.
 * Main thread only. The empty board ([NoStemBoardActions], previews) keeps nothing.
 */
internal object CutVisits {
    private class Seen {
        val places = HashMap<String, Pair<com.pocketstudio.model.AutoCut, Int>>()
        val onPads = HashSet<StemSelection>()
        /** What the last send added (a pad picker cancelled undoes only these, never an earlier real send). */
        var added: Set<StemSelection> = emptySet()
        /** Remix audit 1215, P7: whether the board and the cut were open on the Remix page. */
        var boardOpen = false
        var cutOpen = false
        /** P7: the board's view (its zoom, the stretch chosen) on one song, kept while the board is open. */
        var view: Pair<String, StemBoardView>? = null
        /** V1-031: what ↶ knew on the song cut last. Only data: a [CutModel] kept here would hold the board itself. */
        var past: Pair<String, CutModel.Past>? = null
        /** C18-remix-62: per piece, what its live pads play. */
        val onPad = androidx.compose.runtime.mutableStateMapOf<String, PadBounds>()
        /** C18-remix-24: the update asked for, the piece's key, until it arrives. */
        var update: Pair<StemSelection, String>? = null
        /** What had arrived when it was asked for: seen again on coming back, it is not this update. */
        var before: Arrival? = null
        /** S-39-7: the first cuts found for the stems looked at, by song, stem and auto cut. */
        val found = HashMap<String, List<LongRange>>()
        /** Per piece brought up to date: the bounds its pads sound with each set of files they were seen holding. */
        val played = HashMap<String, HashMap<Map<Int, String>, PadBounds>>()
    }

    /** What the [pads] playing a piece sound: from [start] to [end], wherever its bars are now. */
    data class PadBounds(val pads: Set<Int>, val start: Long, val end: Long)

    private val seen = java.util.WeakHashMap<StemBoardActions, Seen>()

    /** Remix audit 1215, P7: the board itself, whatever wraps it ([beforePlay] wraps it again on every mode switch). */
    private tailrec fun base(actions: StemBoardActions): StemBoardActions = if (actions is PlayFirst) base(actions.base) else actions

    private fun of(actions: StemBoardActions): Seen? = base(actions).let { board -> if (board === NoStemBoardActions) null else seen.getOrPut(board) { Seen() } }

    /** Whether the board was open on the Remix page last (false the first time). */
    fun boardOpen(actions: StemBoardActions): Boolean = of(actions)?.boardOpen == true

    /** Whether the cut was open on the Remix page last (false the first time). */
    fun cutOpen(actions: StemBoardActions): Boolean = of(actions)?.cutOpen == true

    fun keepOpen(actions: StemBoardActions, board: Boolean, cut: Boolean) {
        of(actions)?.let { it.boardOpen = board; it.cutOpen = cut }
    }

    /** The board's view on song [setId]: the one kept since the board opened, else [made], kept from now on. */
    fun boardView(actions: StemBoardActions, setId: String, made: StemBoardView): StemBoardView {
        val seen = of(actions) ?: return made
        seen.view?.let { (id, kept) -> if (id == setId && kept.frames == made.frames) return kept }
        seen.view = setId to made
        return made
    }

    /** The board closed: it opens next time on the whole song, nothing chosen. */
    fun dropBoardView(actions: StemBoardActions) {
        of(actions)?.view = null
    }

    /** The mode and the stem shown last on song [setId], null the first time. */
    fun last(actions: StemBoardActions, setId: String): Pair<com.pocketstudio.model.AutoCut, Int>? = of(actions)?.places?.get(setId)

    fun keep(actions: StemBoardActions, setId: String, mode: com.pocketstudio.model.AutoCut, stem: Int) {
        of(actions)?.places?.put(setId, mode to stem)
    }

    /** S-39-7: the first cuts [key] found on an earlier visit, null when they were never looked for. */
    fun found(actions: StemBoardActions, key: String): List<LongRange>? = of(actions)?.found?.get(key)

    fun keepFound(actions: StemBoardActions, key: String, cuts: List<LongRange>) {
        of(actions)?.found?.put(key, cuts)
    }

    /** V1-031: ↶ after another tab, on the same song. */
    fun past(actions: StemBoardActions, setId: String): CutModel.Past? = of(actions)?.past?.takeIf { it.first == setId }?.second

    fun keepPast(actions: StemBoardActions, setId: String, past: CutModel.Past) {
        of(actions)?.past = setId to past
    }

    /** C18-remix-62: what the pads of each piece play, kept as long as the board (null: the empty board, nothing kept). */
    fun padBounds(actions: StemBoardActions): androidx.compose.runtime.snapshots.SnapshotStateMap<String, PadBounds>? = of(actions)?.onPad

    /** « Mettre à jour aussi » asked for the piece [key]: its pads play [sel] only once it arrived ([arrived]). */
    fun updating(actions: StemBoardActions, sel: StemSelection, key: String) {
        val seen = of(actions) ?: return
        seen.update = sel to key
        seen.before = actions.state.value.arrived
        noted(actions, seen, key)
    }

    /** The update just asked for was refused (the board says why, nothing is being made): what arrives later is not it. */
    fun refused(actions: StemBoardActions) {
        val seen = of(actions) ?: return
        val now = actions.state.value
        if (now.busy == null && now.message != null && now.arrived === seen.before) seen.update = null
    }

    /** What the pads of the piece [key] hold now sounds the bounds known of it now. */
    private fun noted(actions: StemBoardActions, seen: Seen, key: String) {
        val bounds = seen.onPad[key] ?: return
        val files = files(actions, bounds.pads) ?: return
        seen.played.getOrPut(key) { HashMap() }[files] = bounds
    }

    private fun files(actions: StemBoardActions, pads: Set<Int>): Map<Int, String>? =
        (base(actions) as? StemBoardRouter)?.let { board -> pads.associateWith(board::livePadFile) }

    /** The bounds the pads of [key] sound with the files they hold now, once it was updated: « Annuler » gives them the old ones back. */
    fun boundsPlayed(actions: StemBoardActions, key: String): PadBounds? {
        val seen = of(actions) ?: return null
        val played = seen.played[key] ?: return null
        return played[files(actions, seen.onPad[key]?.pads ?: return null)]
    }

    /** Another send: what arrives next is no longer the update. */
    fun sending(actions: StemBoardActions) {
        of(actions)?.update = null
    }

    /** [arrival] came: when it is the update asked for, the pads play it from now on. */
    fun arrived(actions: StemBoardActions, arrival: Arrival) {
        val sel = arrival.sel
        val seen = of(actions) ?: return
        val (asked, key) = seen.update ?: return
        if (asked != sel || arrival === seen.before) return
        seen.update = null
        seen.onPad[key]?.let { seen.onPad[key] = it.copy(start = sel.startFrame, end = sel.endFrame) }
        noted(actions, seen, key)
    }

    /**
     * V2-045: a track ([part]) or a Remix cell was just given [sel], as the workshop pieces [ids] are now: it plays these
     * bounds from here on, seen by the cut or not. Returns what was known of it before, for « Annuler » ([given]).
     */
    fun landedAt(actions: StemBoardActions, sel: StemSelection, kind: String, part: String, ids: List<String>): Map<String, PadBounds?> {
        val onPad = of(actions)?.onPad ?: return emptyMap()
        val keys = ids.map { "${sel.setId}/${sel.stem}/$it/$kind/$part" }
        val before = keys.associateWith { onPad[it] }
        keys.forEach { onPad[it] = PadBounds(emptySet(), sel.startFrame, sel.endFrame) }
        return before
    }

    /** « Annuler »: the places say again the bounds they had [before] ([landedAt]). */
    fun given(actions: StemBoardActions, before: Map<String, PadBounds?>) {
        val onPad = of(actions)?.onPad ?: return
        before.forEach { (key, bounds) -> if (bounds == null) onPad.remove(key) else onPad[key] = bounds }
    }

    /** The same piece (song, stem, start and end) whatever its fades. */
    private fun same(s: StemSelection) = StemSelection(s.setId, s.stem, s.startFrame, s.endFrame)

    private fun router(actions: StemBoardActions): StemBoardRouter? = base(actions) as? StemBoardRouter

    /** C18-remix-131: [heard] goes on, and [loop] goes round after it; false when [heard] is not what is heard. */
    fun loopHeard(actions: StemBoardActions, heard: StemSelection, loop: StemSelection): Boolean = router(actions)?.loopHeard(heard, loop) == true

    /** V1-147: whether « Dans le morceau » has places to offer: a song's parts, or a project's morceau. */
    fun asksPlace(actions: StemBoardActions): Boolean = router(actions) != null || actions.songParts().isNotEmpty()

    /** The place of [sel] in the song: null when it has none here ([StemBoardRouter.placeOf]). */
    fun ownPlace(actions: StemBoardActions, sel: StemSelection): StemDestination.Track? {
        val board = router(actions) ?: return StemDestination.Track()
        return board.placeOf(sel)?.let { StemDestination.Track(atStep = it) }
    }

    /** The step the song plays now, null when it does not. */
    fun songStep(actions: StemBoardActions): Int? = router(actions)?.songStep()

    /**
     * Whether one of [sels] is on a pad. The project's own board looks at its pads (C18-remix-21, C18-remix-63: a send
     * refused, or taken back since, put nothing there); another one is known by what was sent.
     */
    fun onPads(actions: StemBoardActions, sels: List<StemSelection>): Boolean = router(actions)?.let { board -> sels.any(board::isOnPad) } ?: sent(actions, sels)

    /** V2-001: whether a copy of a piece already on a pad has a pad to go on (another board than the project's: said by it). */
    fun roomForCopies(actions: StemBoardActions): Boolean = router(actions)?.roomForCopies() != false

    /** V2-001: « Envoyer encore »: [sels] on other pads, those they are on kept. */
    fun sendCopies(actions: StemBoardActions, sels: List<StemSelection>) {
        router(actions)?.sendCopies(sels) ?: actions.sendPieces(sels, StemDestination.Pad())
    }

    private fun sent(actions: StemBoardActions, sels: List<StemSelection>): Boolean = of(actions)?.onPads?.let { pads -> sels.any { same(it) in pads } } == true

    fun sentToPads(actions: StemBoardActions, sels: List<StemSelection>) {
        of(actions)?.let { seen -> seen.added = sels.map(::same).filterTo(HashSet()) { it !in seen.onPads }; seen.onPads.addAll(seen.added) }
    }

    /** The pad asked for and none touched: [sels] went nowhere. */
    fun notSent(actions: StemBoardActions, sels: List<StemSelection>) {
        of(actions)?.let { seen -> seen.onPads.removeAll(sels.map(::same).filterTo(HashSet()) { it in seen.added }); seen.added = emptySet() }
    }
}

/** Lot F51, SONS-08: « Sur les pads » again for a piece already on a pad: asked before making a copy. */
@Composable
fun PadsAgainDialog(several: Boolean, onSend: () -> Unit, onDismiss: () -> Unit) {
    ScaledAlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(tr("Déjà sur un pad")) },
        text = {
            Text(
                if (several) tr("Certains de ces bouts sont déjà sur un pad : les envoyer encore en fait des copies sur d'autres pads.")
                else tr("Ce bout est déjà sur un pad : l'envoyer encore en fait une copie sur un autre pad."),
            )
        },
        confirmButton = { TextButton(onClick = onSend, modifier = Modifier.testTag("cut_pads_again_yes")) { Text(tr("Envoyer encore")) } },
        dismissButton = { TextButton(onClick = onDismiss, modifier = Modifier.testTag("cut_pads_again_no")) { Text(tr("Annuler")) } },
        modifier = Modifier.testTag("cut_pads_again"),
    )
}

/**
 * V1-147: « Dans le morceau » asks where before anything is placed: a part of the song, the piece's own place, where
 * the song plays now, or its start when it has no part. [sels] start there; « Annuler » places nothing.
 */
@Composable
internal fun SongPlaceDialog(actions: StemBoardActions, sels: List<StemSelection>, onPick: (StemDestination.Track) -> Unit, onDismiss: () -> Unit) {
    val parts = remember { actions.songParts() }
    val own = remember { sels.firstOrNull()?.let { CutVisits.ownPlace(actions, it) } }
    // S-n6-5: where the song plays is read again at the touch: it went on while the question was read.
    val here = remember { CutVisits.songStep(actions) }
    ScaledAlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (parts.isEmpty()) (if (sels.size > 1) tr("Où les poser ?") else tr("Où le poser ?")) else tr("Dans quelle partie ?")) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                @Composable
                fun place(label: String, tag: String, dest: StemDestination.Track, now: () -> StemDestination.Track = { dest }) = OutlinedButton(
                    onClick = { onPick(now()) }, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag(tag),
                ) { Text(label, textAlign = TextAlign.Center) }
                own?.let { place(if (sels.size > 1) tr("À leur place dans la chanson") else tr("À sa place dans la chanson"), "song_place_own", it) }
                here?.let { place(tr("Là où joue le morceau"), "song_place_here", StemDestination.Track(atStep = it)) { StemDestination.Track(atStep = CutVisits.songStep(actions) ?: it) } }
                if (parts.isEmpty()) place(tr("Au début du morceau"), "song_place_start", StemDestination.Track(atStep = 0))
                // With its place in the song, as the workshop's parts: a part that comes back has the same name.
                parts.forEachIndexed { i, (name, step) -> place("${i + 1}. $name", "song_place_part_$i", StemDestination.Track(atStep = step)) }
            }
        },
        confirmButton = {},
        dismissButton = { TextButton(onClick = onDismiss, modifier = Modifier.testTag("song_place_cancel")) { Text(tr("Annuler")) } },
        modifier = Modifier.testTag("song_place"),
    )
}
