package com.pocketstudio.app.ui

import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pocketstudio.app.rhythm.RhythmViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

// The tutorial's own parts of the shell. Out of AppRoot.kt (lot decoupe-approot).

/**
 * F01 (GRILLE-PAD): the pad the drum grid turns to at a tutorial step's start, from the step's place ([place], where
 * « Je le fais » goes) and the pad its check names ([stepPad]).
 */
internal fun tutoGridPad(place: com.pocketstudio.app.tuto.TutoGo?, stepPad: Int?): Int? =
    // The place's pad is the dotted cells' (or the roll's own role: a clap roll on the clap, not the snare).
    place?.pad ?: stepPad

/**
 * F01 (TUTOB-31): the names the tutorial's kit puts on its pads, from [sounds] (pad -> pack id, sound): (pack id,
 * name, sound) per pad.
 */
internal fun tutoKitNamed(
    target: com.pocketstudio.model.tuto.TutoTarget,
    sounds: Map<Int, Pair<String, com.pocketstudio.model.PackSound>>,
): Map<Int, Triple<String, String, com.pocketstudio.model.PackSound>> =
    // The pads carry the style's name, the one the card offers (« Mettre les sons du kit Techno »), not each pack's.
    sounds.mapValues { (_, v) -> Triple(v.first, target.style.name, v.second) }

/** C18T-56, V1-116: Simple or Pro just chosen ([chosen]): the course shown goes to the level that goes with it. */
@Composable
internal fun TutoFollowsMode(tuto: com.pocketstudio.app.tuto.TutoController, chosen: androidx.compose.runtime.MutableState<Boolean?>) {
    val simple = chosen.value ?: return
    LaunchedEffect(tuto, simple) {
        tuto.setLevel(if (simple) com.pocketstudio.model.tuto.TutoLevel.Facile else com.pocketstudio.model.tuto.TutoLevel.Pro)
        chosen.value = null
    }
}

/** What a tutorial's step shows or moves on the drum grid (out of [AppRoot], whose compiled method is at its size limit). */
@Composable
internal fun TutoGridHints(tuto: com.pocketstudio.app.tuto.TutoController, tutoUi: com.pocketstudio.app.tuto.TutoUi?, rhythmVm: RhythmViewModel) {
    // Testers (lot « tuto 5 »): « Copier sur les mesures suivantes » next: offered over the grid too, where the eyes are.
    val tutoCopy = (tutoUi?.need as? com.pocketstudio.model.tuto.TutoNeed.Copy)?.role
    LaunchedEffect(tutoCopy) {
        com.pocketstudio.app.tuto.TutoHints.copy = if (tutoCopy != null) tuto::fulfilNeed else null
        com.pocketstudio.app.tuto.TutoHints.copyOnGrid = tutoCopy == "hat"
    }
    // The hits to take away left on another pad only (« Caisse » done, « Charley » next): that pad shown, said.
    val tutoErase = com.pocketstudio.app.tuto.TutoHints.erase
    val tutoPad by remember(rhythmVm) { rhythmVm.transport.map { it.selectedPad }.distinctUntilChanged() }.collectAsStateWithLifecycle(rhythmVm.transport.value.selectedPad)
    // Tour 6, seat D a (chapter 12, screen 177): « → <pad> » says the pad the grid turned to; another pad put on the grid
    // within that moment (the next step's cymbal) is the one named.
    LaunchedEffect(tutoPad) {
        val said = com.pocketstudio.app.tuto.TutoHints.banner ?: return@LaunchedEffect
        if (!said.startsWith("→ ")) return@LaunchedEffect
        val shown = "→ " + com.pocketstudio.app.rhythm.padName(rhythmVm.project.value, tutoPad)
        if (said != shown) com.pocketstudio.app.tuto.TutoHints.banner = shown
    }
    LaunchedEffect(tutoErase, tutoPad) {
        val left = tutoErase?.filterValues { it.isNotEmpty() }?.keys ?: return@LaunchedEffect
        if (left.isEmpty() || tutoPad in left) return@LaunchedEffect
        kotlinx.coroutines.delay(com.pocketstudio.app.tuto.TUTO_TURN_MS)
        val next = left.min()
        rhythmVm.selectPad(next)
        com.pocketstudio.app.tuto.TutoHints.banner = "→ " + com.pocketstudio.app.rhythm.padName(rhythmVm.project.value, next)
    }
    LaunchedEffect(tutoUi?.demoCells, tutoUi?.fade) {
        com.pocketstudio.app.tuto.TutoHints.fading = tutoUi?.demoCells?.let { (lane, cells) -> Triple(lane, cells, tutoUi?.fade ?: 0f) }
    }
    // A drum step shows its pad on the grid (its dotted cells in sight), without leaving the screen shown.
    // F01 (GRILLE-PAD): the pad the card names (a roll's own role, the dotted cells' pad), not always the step's first.
    LaunchedEffect(tutoUi?.current?.id) { tutoGridPad(tuto.place(), tutoUi?.pad)?.let(rhythmVm::selectPad) }
}

/** « Je le fais »'s ring stays this long, then goes by itself. */
internal const val TUTO_SPOT_MS = 2600L

/** The user's own music heard this long ticks a listening step about it (« Écoute toute ta batterie »). */
// Testers (lot « tuto 5 »): « ta batterie, puis l'exemple » not ticked when the example was touched within 2.5 s (a rule nobody saw).
internal const val TUTO_MINE_HEARD_MS = 600L

/** The synth's « Réglages du son » card ([com.pocketstudio.app.synth.SoundCard]). */
internal const val SYNTH_SETTINGS_SPOT = "synth_settings"

/** Tour 9 (D13): the « Volume visé » chips of the master card (mixer/MasterLoudness.kt), a loudness step's own place. */
internal const val LOUDNESS_TARGET_SPOT = "mixer_target"

/**
 * Tour 9 (D13; seat t9-14, Dutch at 200 % on a foldable): the master card, taller than the room above the tuto's panel, came
 * top first, and the « Volume visé » chips at its foot stayed half under the panel. A loudness step brings the chips first
 * (the card itself when it is folded and they are not there).
 */
internal fun tutoPlaceFor(ids: List<String>?, check: String?): List<String>? =
    if (ids != null && check?.startsWith("loudness:") == true && "mixer_master" in ids) listOf(LOUDNESS_TARGET_SPOT) + ids else ids

/** Where the tutorial is, for the « Mode retours » log: « chapitre 2/9 « Le rythme » · étape 3/5 (drums-kick) ». */
internal fun tutoWhere(u: com.pocketstudio.app.tuto.TutoUi): String {
    val c = u.chapters.getOrNull(u.chapter) ?: return ""
    return "chapitre ${u.chapter + 1}/${u.chapters.size} « ${c.title} » · étape ${u.step + 1}/${c.steps.size} (${u.current.id})"
}
