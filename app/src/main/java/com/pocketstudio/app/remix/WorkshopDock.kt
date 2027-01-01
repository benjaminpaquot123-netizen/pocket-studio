package com.pocketstudio.app.remix

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.QueueMusic
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsPropertyKey
import androidx.compose.ui.semantics.SemanticsPropertyReceiver
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.ui.Neon
import com.pocketstudio.ui.ScaledAlertDialog
import kotlinx.coroutines.delay

/** W8: how long the « where it went » banner stays before it leaves by itself. */
internal const val WORKSHOP_BANNER_MS = 6_000L

/** X1: lit while a lifted piece is over this drop target (the screen lights it; tests read it). */
internal val DropHover = SemanticsPropertyKey<Boolean>("DropHover")
internal var SemanticsPropertyReceiver.dropHover by DropHover

/** The dock's open panel: the 16 live pads, or the song's parts. */
internal enum class DockPanel { Pads, Parts }

/**
 * Remix audit 1215, lot 4 (W6, W7, W8, W11): where the piece chosen in the workshop goes. Three targets: a pad (the 16
 * live pads, a taken one asks « Remplacer » or « Mettre sur le suivant libre », nothing aimed at takes the first free
 * one), the song (one of its parts, the piece set at its start) and the Live. Then a banner says where the piece went
 * for [WORKSHOP_BANNER_MS], with « Annuler » and the way there ([onGo]).
 *
 * [chosen]: the piece touched last ([chosenName] its name), null before any. [stacked]: the targets one under the
 * other (the dock on the right, in landscape), else side by side (the dock under the shelf).
 */
@Composable
internal fun WorkshopDock(
    actions: StemBoardActions,
    work: StemBoardState,
    chosen: StemSelection?,
    chosenName: String?,
    stacked: Boolean,
    onGo: (Landing.Kind) -> Unit,
    modifier: Modifier = Modifier,
    drag: WorkshopDrag? = null,
    /** C18-remix-162: the open panel and the taken pad asked about, held by the screen: the dock changes place when the phone turns. */
    panelState: MutableState<DockPanel?> = rememberSaveable { mutableStateOf(null) },
    askingState: MutableState<Int?> = rememberSaveable { mutableStateOf(null) },
) {
    var panel by panelState
    var asking by askingState
    val shown = panel.takeIf { chosen != null }
    // A piece in the air goes where its finger lets go (the drop puts it down first): another finger's touch sends nothing.
    fun carried() = drag?.piece != null
    fun send(dest: StemDestination) {
        if (carried()) return
        chosen?.let { actions.send(it, dest) }
        panel = null
        asking = null
    }
    // X1: a piece held a while over « Sur un pad » or « Dans le morceau » opens its pads or its parts.
    val hover = drag?.hover
    LaunchedEffect(hover) {
        val opens = when (hover) {
            "pads" -> DockPanel.Pads
            "track" -> DockPanel.Parts
            else -> return@LaunchedEffect
        }
        delay(WORKSHOP_SPRING_MS)
        panel = opens
    }
    LaunchedEffect(work.message, work.landed) {
        if (work.message != null) {
            delay(WORKSHOP_BANNER_MS)
            actions.dismissMessage()
        }
    }
    Column(modifier.testTag("workshop_dock"), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        // The latest news first: at the dock's foot it fell under the fold (landscape, 1.5) and left unseen after 6 s.
        val said = work.busy ?: work.message
        if (said != null) DockBanner(said, work.landed.takeIf { work.busy == null }, onUndo = actions::undoLast, onGo = onGo)
        Text(
            if (chosenName == null) tr("Touche un bout pour l'écouter, puis choisis où le mettre.") + " " + tr("Ou reste appuyé dessus, et glisse-le.") else tr("Où mettre « %s » ?", chosenName),
            style = MaterialTheme.typography.bodyMedium, color = if (chosenName == null) Neon.TextSecondary else MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.testTag("workshop_dock_hint"),
        )
        val targets = listOf(
            DockTargetSpec("workshop_to_pads", "pads", Icons.Filled.GridView, tr("Sur un pad"), DockPanel.Pads),
            DockTargetSpec("workshop_to_track", "track", Icons.AutoMirrored.Filled.QueueMusic, tr("Dans le morceau"), DockPanel.Parts),
            DockTargetSpec("workshop_to_live", "live", Icons.Filled.Apps, tr("Dans le Live"), null),
        )
        val onTarget = { t: DockTargetSpec -> if (t.panel == null) send(StemDestination.Live) else panel = if (panel == t.panel) null else t.panel }
        // X1: a piece dropped on the Live goes there; on « Sur un pad » or « Dans le morceau », their panel opens.
        val onDropped = { t: DockTargetSpec -> if (t.panel == null) send(StemDestination.Live) else panel = t.panel }
        @Composable
        fun target(t: DockTargetSpec, row: Boolean, m: Modifier) {
            val drop = rememberDropTarget(drag, t.key) { onDropped(t) }
            DockTarget(t, chosen != null, shown == t.panel && t.panel != null, drag.lit(t.key), row, m.then(drop)) { onTarget(t) }
        }
        if (stacked) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                targets.forEach { t -> target(t, row = true, Modifier.fillMaxWidth()) }
            }
        } else {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                targets.forEach { t -> target(t, row = false, Modifier.weight(1f)) }
            }
        }
        when (shown) {
            DockPanel.Pads -> {
                val pads = actions.livePads()
                DockPads(pads, drag, onPad = { i -> if (pads[i] == null) send(StemDestination.LivePad(i)) else if (!carried()) asking = i }, onFirst = { send(StemDestination.Pad()) })
            }
            DockPanel.Parts -> DockParts(actions.songParts(), drag) { step -> send(StemDestination.Track(atStep = step)) }
            null -> {}
        }
    }
    asking?.takeIf { chosen != null }?.let { i ->
        val pads = actions.livePads()
        BusyPadDialog(
            pad = i, held = pads.getOrNull(i).orEmpty(),
            next = (((i + 1) until pads.size) + (0 until i)).firstOrNull { pads[it] == null },
            onPut = { send(StemDestination.LivePad(it)) }, onDismiss = { asking = null },
        )
    }
}

private class DockTargetSpec(val tag: String, val key: String, val icon: ImageVector, val label: String, val panel: DockPanel?)

/** X1: what lights a target while a lifted piece is over it. */
private val litStroke: BorderStroke @Composable get() = BorderStroke(2.dp, Neon.Acid)

/**
 * A target: its icon over its name (side by side), or before it (one under the other); lit while its panel is open, and
 * outlined in green while a lifted piece is over it ([lit]).
 */
@Composable
private fun DockTarget(t: DockTargetSpec, enabled: Boolean, open: Boolean, lit: Boolean, row: Boolean, modifier: Modifier, onClick: () -> Unit) {
    OutlinedButton(
        onClick = onClick, enabled = enabled, modifier = modifier.heightIn(min = 56.dp).testTag(t.tag),
        shape = RoundedCornerShape(12.dp), contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
        colors = when {
            lit -> ButtonDefaults.outlinedButtonColors(containerColor = Neon.Acid.copy(alpha = 0.25f))
            open -> ButtonDefaults.outlinedButtonColors(containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f))
            else -> ButtonDefaults.outlinedButtonColors()
        },
        border = if (lit) litStroke else ButtonDefaults.outlinedButtonBorder(enabled),
    ) {
        if (row) {
            Icon(t.icon, contentDescription = null, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(8.dp))
            Text(t.label, style = MaterialTheme.typography.labelLarge)
        } else {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(t.icon, contentDescription = null, modifier = Modifier.size(20.dp))
                Text(t.label, style = MaterialTheme.typography.labelMedium, textAlign = TextAlign.Center)
            }
        }
    }
}

/** W6: the 16 live pads, four by four (a taken one shows what it holds), and « Le premier pad libre ». */
@Composable
private fun DockPads(pads: List<String?>, drag: WorkshopDrag?, onPad: (Int) -> Unit, onFirst: () -> Unit) {
    // V2-008: where the dock is still too short for them, it scrolls to the pads (not under a finger carrying a piece).
    val sight = remember { BringIntoViewRequester() }
    LaunchedEffect(Unit) {
        withFrameNanos { }
        if (drag?.piece == null) sight.bringIntoView()
    }
    Text(tr("Sur quel pad ?"), style = MaterialTheme.typography.titleSmall)
    Column(Modifier.bringIntoViewRequester(sight), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        pads.indices.chunked(4).forEach { four ->
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                four.forEach { i ->
                    val held = pads[i]
                    val drop = rememberDropTarget(drag, "pad:$i") { onPad(i) }
                    val lit = drag.lit("pad:$i")
                    Column(
                        Modifier.weight(1f).heightIn(min = 48.dp).clip(RoundedCornerShape(10.dp))
                            .then(if (lit) Modifier.border(litStroke, RoundedCornerShape(10.dp)) else Modifier)
                            .background(
                                when {
                                    lit -> Neon.Acid.copy(alpha = 0.3f)
                                    held == null -> Neon.SurfaceHigh.copy(alpha = 0.6f)
                                    else -> MaterialTheme.colorScheme.primary.copy(alpha = 0.18f)
                                },
                            )
                            .clickable(role = Role.Button) { onPad(i) }.padding(4.dp).testTag("workshop_pad_$i").then(drop),
                        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center,
                    ) {
                        Text("${i + 1}", style = MaterialTheme.typography.titleSmall)
                        if (held != null) {
                            Text(held, style = MaterialTheme.typography.labelSmall, color = Neon.TextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
                repeat(4 - four.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        // C18-remix-48: with the 16 pads taken there is no free one: the button rests, and the line says what to do.
        val free = pads.any { it == null }
        if (!free) {
            Text(
                tr("Aucun pad n'est libre : touche celui que tu veux remplacer."), style = MaterialTheme.typography.bodyMedium,
                color = Neon.Amber, modifier = Modifier.testTag("workshop_pads_full"),
            )
        }
        val first = rememberDropTarget(drag, "pad:first") { if (free) onFirst() }
        OutlinedButton(
            onClick = onFirst, enabled = free, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("workshop_pad_first").then(first),
            border = if (free && drag.lit("pad:first")) litStroke else ButtonDefaults.outlinedButtonBorder(free),
        ) {
            Text(tr("Le premier pad libre"))
        }
    }
}

/** W7: the song's parts (the piece goes at the start of the one chosen); no part yet: the start of the song. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DockParts(parts: List<Pair<String, Int>>, drag: WorkshopDrag?, onPart: (Int) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(tr("Dans quelle partie ?"), style = MaterialTheme.typography.titleSmall)
        if (parts.isEmpty()) {
            val start = rememberDropTarget(drag, "part:start") { onPart(0) }
            OutlinedButton(
                onClick = { onPart(0) }, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("workshop_part_start").then(start),
                border = if (drag.lit("part:start")) litStroke else ButtonDefaults.outlinedButtonBorder(true),
            ) {
                Text(tr("Au début du morceau"))
            }
        }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            parts.forEachIndexed { i, (name, step) ->
                val drop = rememberDropTarget(drag, "part:$i") { onPart(step) }
                OutlinedButton(
                    onClick = { onPart(step) }, modifier = Modifier.heightIn(min = 48.dp).testTag("workshop_part_$i").then(drop),
                    border = if (drag.lit("part:$i")) litStroke else ButtonDefaults.outlinedButtonBorder(true),
                ) {
                    // C18-remix-194: with its place in the song, as the video's parts: a part that comes back has the same name.
                    Text("${i + 1}. $name", maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}

/** W8: where the piece went; « Annuler » and the way there when it went somewhere ([landed]). */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DockBanner(said: String, landed: Landing?, onUndo: () -> Unit, onGo: (Landing.Kind) -> Unit) {
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f))
            .semantics(mergeDescendants = true) {}.padding(horizontal = 12.dp, vertical = 8.dp).testTag("workshop_banner"),
    ) {
        Text(said, style = MaterialTheme.typography.bodyMedium)
        if (landed != null) {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                BannerAction(tr("Annuler"), "workshop_banner_undo", onUndo)
                val way = when (landed.kind) {
                    Landing.Kind.PAD -> tr("Aller aux pads")
                    Landing.Kind.TRACK -> tr("Aller au morceau")
                    Landing.Kind.LIVE -> tr("Aller au Live")
                }
                BannerAction(way, "workshop_banner_go") { onGo(landed.kind) }
            }
        }
    }
}

/** A banner's action: the text is the button (its tag and its words on one node, merged or not). */
@Composable
internal fun BannerAction(label: String, tag: String, onClick: () -> Unit) {
    Text(
        label, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary, maxLines = 1,
        modifier = Modifier.heightIn(min = 48.dp).clip(RoundedCornerShape(8.dp)).clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 12.dp).wrapContentHeight(Alignment.CenterVertically).testTag(tag),
    )
}

/** W6: pad [pad] already holds [held]: put it there all the same, or on the next free one ([next], none when all are taken). */
@Composable
private fun BusyPadDialog(pad: Int, held: String, next: Int?, onPut: (Int) -> Unit, onDismiss: () -> Unit) {
    ScaledAlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(tr("Sur quel pad ?")) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(tr("Déjà sur le pad %s : « %s ».", com.pocketstudio.app.padlive.padName(pad), held))
                if (next != null) {
                    Button(onClick = { onPut(next) }, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("workshop_pad_next")) {
                        Text(tr("Mettre sur le suivant libre"))
                    }
                }
                OutlinedButton(onClick = { onPut(pad) }, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("workshop_pad_replace")) {
                    Text(tr("Remplacer"))
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(tr("Annuler")) } },
        modifier = Modifier.testTag("workshop_pad_busy"),
    )
}
