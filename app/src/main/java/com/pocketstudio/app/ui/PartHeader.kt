package com.pocketstudio.app.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.layout.heightIn
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.pocketstudio.model.Project
import com.pocketstudio.model.allScenes
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.model.sceneTitle
import com.pocketstudio.ui.Neon
import com.pocketstudio.ui.ScaledDropdownMenu

/**
 * What the editors (Rythme, Acide, Synthé, Audio) say above their grids: [title] the part being
 * edited (« Partie : C · Drop »), [note] one short line under it when there is something to know,
 * [loop] the part loops (the ⟳ icon lit in the accent), [empty] the part holds nothing yet (F103: its menu then offers a
 * new empty part, not a « copie »).
 */
data class PartHeaderUi(val title: String, val note: String? = null, val loop: Boolean = false, val empty: Boolean = false)

/**
 * The header of the editors for [p]: the part shown; while the song plays and the screens follow
 * it, a word that a touch on the grid keeps this part; once « ⟳ Partie » went on by itself
 * ([armedBySelf]), that this part loops and how to get the song back. [songPlaying]: the song
 * plays (not a part on its own); [loopPart]: « ⟳ Partie » is on. [waiting]: the part waiting for the next bar line
 * ([SessionUi.pending]); said only outside the song mode, where it is a part someone picked (round 5, A a #27: until
 * then nothing said the choice was taken). In the song mode it is the song's next part: not said.
 */
fun partHeader(p: Project, playing: Boolean, songPlaying: Boolean, loopPart: Boolean, armedBySelf: Boolean, waiting: Int? = null): PartHeaderUi =
    headerOf(p, playing, songPlaying, loopPart, armedBySelf, waiting).copy(empty = p.allScenes.getOrNull(p.scene)?.isEmpty != false)

private fun headerOf(p: Project, playing: Boolean, songPlaying: Boolean, loopPart: Boolean, armedBySelf: Boolean, waiting: Int?): PartHeaderUi {
    val title = tr("Partie : %s", p.sceneTitle(p.scene))
    val hasSong = p.song.isNotEmpty()
    val waits = waitingNote(p, playing, songPlaying, waiting)
    return when {
        waits != null -> PartHeaderUi(title, waits, loop = loopPart)
        armedBySelf && playing -> PartHeaderUi(title, loopingItselfNote(), loop = true)
        loopPart && hasSong -> PartHeaderUi(title, loopingNote(), loop = true)
        songPlaying -> PartHeaderUi(title, songPlaysNote())
        else -> PartHeaderUi(title)
    }
}

/**
 * « Drop arrive à la prochaine mesure… », or null. Only a part someone picked: while the song plays (song mode), what
 * waits is the song's own next part, staged ahead for the whole part (review G1, lot « bloquants »); a part picked then
 * leaves the song mode first.
 */
internal fun waitingNote(p: Project, playing: Boolean, songPlaying: Boolean, waiting: Int?): String? =
    if (playing && !songPlaying && waiting != null && waiting != p.scene && waiting in p.allScenes.indices) {
        tr("%s arrive à la prochaine mesure…", p.sceneTitle(waiting))
    } else null

private fun loopingItselfNote() = tr("Elle tourne en boucle pendant que tu la modifies. ⟳ Boucler, en haut, pour reprendre le morceau.")
private fun loopingNote() = tr("En boucle (⟳ Boucler). ▶ joue cette partie seule.")
private fun songPlaysNote() = tr("Le morceau joue : modifie cette partie et elle reste sous tes doigts, en boucle.")

/** The notes the music brings or takes away as it starts and stops (see [PartHeader], keepPlaceOf). */
internal fun partPlayNotes(): List<String> = listOf(loopingItselfNote(), loopingNote(), songPlaysNote())

/**
 * The editors' header: one line, the part's name in the accent when a touch on it lists the parts
 * (V2-303: plain otherwise, it is no button then); a short note under it when needed.
 * [parts] (the Mode simple, whose top bar has no part chip): a touch on the name lists the parts
 * to edit another ([pick]); [current] is the one shown.
 * [keepPlaceOf]: the notes whose place is kept, shown or not: the page under the header then never moves as one comes.
 */
@Composable
fun PartHeader(ui: PartHeaderUi, modifier: Modifier = Modifier, parts: List<String>? = null, current: Int = 0, pick: (Int) -> Unit = {}, newPart: (() -> Unit)? = null, keepPlaceOf: List<String> = emptyList()) {
    var open by androidx.compose.runtime.saveable.rememberSaveable { androidx.compose.runtime.mutableStateOf(false) }
    // Audit ultra round 1, n° 24 (seat B b looked here for a part B): the menu also makes a new part, so it shows with one part too.
    val menu = parts != null && (parts.size > 1 || newPart != null)
    Column(modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp).testTag("part_header")) {
        Row(
            if (menu) {
                Modifier.heightIn(min = 40.dp).clickable(role = androidx.compose.ui.semantics.Role.Button, onClickLabel = tr("Changer de partie")) { open = true }.testTag("part_header_pick")
            } else Modifier,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (ui.loop) {
                Icon(Icons.Filled.Repeat, contentDescription = tr("en boucle"), tint = Neon.Cyan, modifier = Modifier.padding(end = 4.dp).size(16.dp).testTag("part_header_loop"))
            }
            Text(
                ui.title, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = if (menu) Neon.Cyan else Neon.TextPrimary,
                maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f, fill = false).testTag("part_header_title"),
            )
            if (menu && parts != null) {
                Icon(Icons.Filled.ArrowDropDown, contentDescription = null, tint = Neon.Cyan, modifier = Modifier.size(20.dp))
                ScaledDropdownMenu(expanded = open, onDismissRequest = { open = false }, modifier = Modifier.testTag("part_header_menu")) {
                    Text(tr("Partie à modifier"), style = MaterialTheme.typography.labelSmall, color = Neon.TextSecondary, modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp))
                    parts.forEachIndexed { i, t ->
                        androidx.compose.material3.DropdownMenuItem(
                            // F38-B, SEA-31: each part's letter in its timeline colour, its name beside it, read at a glance.
                            text = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    androidx.compose.foundation.layout.Box(
                                        Modifier.size(26.dp).background(com.pocketstudio.app.session.sceneColor(i), CircleShape)
                                            .then(if (i == current) Modifier.border(2.dp, Neon.Cyan, CircleShape) else Modifier),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(
                                            com.pocketstudio.model.Scene.NAMES.getOrElse(i) { "?" }, style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold, color = androidx.compose.ui.graphics.Color.Black, modifier = Modifier.testTag("part_pick_mark_$i"),
                                        )
                                    }
                                    val name = t.substringAfter(" · ", "")
                                    if (name.isNotEmpty()) Text(
                                        name, fontWeight = if (i == current) FontWeight.Bold else FontWeight.Normal, color = if (i == current) Neon.Cyan else Neon.TextPrimary,
                                        maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(start = 10.dp).testTag("part_pick_name_$i"),
                                    )
                                }
                            },
                            onClick = { open = false; if (i != current) pick(i) },
                            modifier = Modifier.testTag("part_pick_$i"),
                        )
                    }
                    if (newPart != null) {
                        androidx.compose.material3.HorizontalDivider(color = Neon.Outline.copy(alpha = 0.45f))
                        androidx.compose.material3.DropdownMenuItem(
                            text = { Text(if (ui.empty) tr("+ Nouvelle partie vide") else tr("+ Nouvelle partie (copie de %s)", parts.getOrElse(current) { "" })) },
                            onClick = { open = false; newPart() },
                            modifier = Modifier.testTag("part_new"),
                        )
                    }
                }
            }
        }
        androidx.compose.foundation.layout.Box {
            // CMA-89: as high as the tallest of them, at this width and text size; neither seen nor read aloud.
            for (kept in keepPlaceOf) {
                Text(kept, style = MaterialTheme.typography.bodySmall, color = androidx.compose.ui.graphics.Color.Transparent, modifier = Modifier.clearAndSetSemantics { })
            }
            if (ui.note != null) {
                // mo1 (tour 11): whole at a big text size (two lines then « … » before: « ⟳ Boucler » lost at 130 %).
                Text(ui.note, style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary, modifier = Modifier.testTag("part_header_note"))
            }
        }
    }
}
