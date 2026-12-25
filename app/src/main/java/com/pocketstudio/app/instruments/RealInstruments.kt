package com.pocketstudio.app.instruments

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Piano
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Waves
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.pocketstudio.app.library.IndexState
import com.pocketstudio.model.MultiInstruments
import com.pocketstudio.model.i18n.percent
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.ui.Neon
import com.pocketstudio.ui.SectionLabel
import com.pocketstudio.ui.SoundTile
import com.pocketstudio.ui.TileGrid
import kotlin.math.roundToInt

/** Where one instrument of the chooser is: to download (its size), coming, on the phone, or not published yet. */
sealed interface RealState {
    /** [offline]: the catalogue is the copy kept on the phone, the network did not answer. */
    data class Missing(val sizeLabel: String, val offline: Boolean = false) : RealState
    data class Downloading(val progress: Float) : RealState
    /** Downloaded; [loading] while it is read into memory for a track. */
    data class Ready(val loading: Boolean = false) : RealState
    /** The catalogue does not list it (not built yet): nothing to download. */
    data object Unavailable : RealState
    /** The catalogue is being read: not known yet. */
    data object Checking : RealState
    /** The catalogue could not be read (offline): only a connection is missing. */
    data object Offline : RealState
}

data class RealInstrumentItem(
    val entry: MultiInstruments.Entry,
    val state: RealState,
    val selected: Boolean = false,
    val previewing: Boolean = false,
)

/**
 * The multizone instruments in the sound chooser (phase 38): real recordings (pianos, strings,
 * brass, woodwinds, harp) and the 808. A touch on a downloaded one gives it to the track; on one
 * not downloaded, the download starts and the track gets it when it is there. ▶ plays a few
 * seconds of it, downloaded or not.
 */
class RealInstrumentsUi(
    val items: List<RealInstrumentItem>,
    val pick: (MultiInstruments.Entry) -> Unit = {},
    val preview: (MultiInstruments.Entry) -> Unit = {},
    val cancel: (MultiInstruments.Entry) -> Unit = {},
    /** The 808 tile (null: not offered); [is808]: the track plays it. */
    val use808: (() -> Unit)? = null,
    val is808: Boolean = false,
    /** What the downloads have to say (one that failed, and why), or none. */
    val message: String? = null,
    /** Reads the catalogue again, offered when it could not be read ([RealState.Offline]) or is the copy of another time. */
    val retry: (() -> Unit)? = null,
)

private fun iconOf(category: String): ImageVector = when (category) {
    "piano" -> Icons.Filled.Piano
    "strings" -> Icons.Filled.Waves
    "brass" -> Icons.Filled.Campaign
    "woodwinds" -> Icons.Filled.Air
    else -> Icons.Filled.MusicNote
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RealInstruments(ui: RealInstrumentsUi, modifier: Modifier = Modifier) {
    Column(modifier.testTag("real_instruments"), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SectionLabel(tr("Instruments réels"), foldKey = "Instruments réels")
        Text(
            tr("Enregistrés note par note. À télécharger une seule fois (Wi-Fi conseillé) ; en attendant, la piste joue un son de synthé."),
            style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary,
        )
        if (ui.items.any { it.state == RealState.Offline || (it.state as? RealState.Missing)?.offline == true }) {
            // The button goes under the sentence when both do not fit side by side (a small phone, big letters).
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), itemVerticalAlignment = Alignment.CenterVertically) {
                Text(
                    tr("Il faut une connexion internet pour télécharger un instrument réel."),
                    style = MaterialTheme.typography.bodyMedium, color = Neon.Amber,
                    modifier = Modifier.testTag("real_offline").semantics { liveRegion = LiveRegionMode.Polite },
                )
                ui.retry?.let { TextButton(onClick = it, modifier = Modifier.testTag("real_retry")) { Text(tr("Réessayer")) } }
            }
        }
        // C18-rythme-167: a download asked for here that fails is said here, brought into sight if the list hides it.
        val sight = remember { BringIntoViewRequester() }
        var asked by remember { mutableStateOf(false) }
        // C18T-56, V1-055: the instrument last heard with ▶: its excerpt failing, its download is offered.
        var heard by remember { mutableStateOf<String?>(null) }
        ui.message?.let { said ->
            LaunchedEffect(said) { if (asked) sight.bringIntoView() }
            Text(
                said, style = MaterialTheme.typography.bodyMedium, color = Neon.Amber,
                modifier = Modifier.bringIntoViewRequester(sight).testTag("real_message").semantics { liveRegion = LiveRegionMode.Polite },
            )
            ui.items.firstOrNull { it.entry.pack == heard }?.let { tried ->
                (tried.state as? RealState.Missing)?.let { missing ->
                    val e = tried.entry
                    TextButton(onClick = { ui.pick(e) }, modifier = Modifier.testTag("real_message_get")) {
                        Text(tr("Télécharger %s (%s)", tr(e.name), missing.sizeLabel))
                    }
                }
            }
        }
        val tiles = ui.items.size + if (ui.use808 != null) 1 else 0
        TileGrid(tiles, minTileWidth = 240.dp) { i, m ->
            if (i == ui.items.size) {
                SoundTile(
                    title = tr("Basse 808"), icon = Icons.Filled.GraphicEq, accent = Neon.Magenta, selected = ui.is808,
                    onClick = { ui.use808?.invoke() }, subtitle = tr("Elle glisse d'une note à l'autre, rien à télécharger"),
                    modifier = m.testTag("real_808"),
                )
                return@TileGrid
            }
            val item = ui.items[i]
            val e = item.entry
            val subtitle = when (val st = item.state) {
                is RealState.Missing -> tr("À télécharger : %s", st.sizeLabel)
                is RealState.Downloading -> (st.progress * 100).roundToInt().let { done ->
                    // In big letters the word has no room beside the stop button: the ring and the number say it.
                    if (LocalDensity.current.fontScale > 1.5f) percent(done) else tr("Téléchargement… %d %%", done)
                }
                is RealState.Ready -> if (st.loading) tr("Préparation…") else tr(e.description)
                RealState.Unavailable -> tr("Bientôt disponible")
                RealState.Checking -> tr("Chargement…")
                RealState.Offline -> tr("Connexion internet nécessaire")
            }
            SoundTile(
                title = tr(e.name), icon = iconOf(e.category), accent = Neon.Cyan, selected = item.selected,
                onClick = {
                    when (item.state) {
                        // C18-rythme-180: a second touch lets it come (its own button stops it), and gives it to a track without it.
                        is RealState.Downloading -> if (!item.selected) ui.pick(e)
                        RealState.Unavailable, RealState.Checking, RealState.Offline -> Unit
                        is RealState.Missing -> {
                            asked = true
                            ui.pick(e)
                        }
                        is RealState.Ready -> ui.pick(e)
                    }
                },
                subtitle = subtitle,
                modifier = m.testTag("real_${e.pack}"),
                trailing = {
                    when (val st = item.state) {
                        is RealState.Downloading -> IconButton(
                            onClick = { ui.cancel(e) },
                            modifier = Modifier.testTag("real_stop_${e.pack}").semantics { contentDescription = tr("Arrêter le téléchargement") + " : " + tr(e.name) },
                        ) {
                            CircularProgressIndicator(progress = { st.progress }, modifier = Modifier.size(32.dp), strokeWidth = 3.dp, color = Neon.Cyan)
                            Icon(Icons.Filled.Stop, contentDescription = null, tint = Neon.Cyan, modifier = Modifier.size(18.dp))
                        }
                        RealState.Unavailable, RealState.Checking, RealState.Offline -> Unit
                        is RealState.Missing, is RealState.Ready -> IconButton(
                            onClick = {
                                // C18T-56, V1-055: an excerpt that cannot play says why in sight too.
                                asked = true
                                heard = e.pack
                                ui.preview(e)
                            },
                            modifier = Modifier.testTag("real_play_${e.pack}").semantics { contentDescription = if (item.previewing) tr("Arrêter") else tr("Écouter") },
                        ) {
                            Icon(if (item.previewing) Icons.Filled.Stop else Icons.Filled.PlayArrow, contentDescription = null, tint = Neon.Cyan)
                        }
                    }
                },
            )
        }
        // The credits the recordings ask for (Salamander: CC BY 3.0), always in sight.
        Text(
            tr("Enregistrements : Salamander Grand Piano V3 (Alexander Holm, CC BY 3.0), Splendid Grand Piano (Akai, domaine public), VS Chamber Orchestra (Versilian Studios, CC0)."),
            style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary, modifier = Modifier.testTag("real_credits"),
        )
    }
}

/**
 * The chooser's items from what the catalogue lists and what is on the phone. [list]: where the reading of the catalogue
 * is (C18-rythme-182: « Bientôt disponible » only when it was read and does not list the instrument); null: read.
 */
fun realItems(
    published: Map<String, com.pocketstudio.model.PackEntry>,
    installed: List<com.pocketstudio.model.PackManifest>,
    downloading: Map<String, Float>,
    loading: Set<String>,
    currentPack: String?,
    previewing: String?,
    list: IndexState? = null,
): List<RealInstrumentItem> = MultiInstruments.KNOWN.map { e ->
    val have = installed.firstOrNull { it.id == e.pack && it.instrument != null }
    val state = when {
        e.pack in downloading -> RealState.Downloading(downloading.getValue(e.pack))
        have != null -> RealState.Ready(loading = e.pack in loading)
        published[e.pack] != null -> RealState.Missing(published.getValue(e.pack).sizeLabel, offline = (list as? IndexState.Ready)?.offline == true)
        list is IndexState.Failed -> RealState.Offline
        list == IndexState.Loading -> RealState.Checking
        else -> RealState.Unavailable
    }
    RealInstrumentItem(e, state, selected = e.pack == currentPack, previewing = previewing == e.pack)
}
