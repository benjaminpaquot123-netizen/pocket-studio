@file:OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)

package com.pocketstudio.app.session

import com.pocketstudio.app.rhythm.partIntentRefused
import com.pocketstudio.ui.ScaledBottomSheet

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.automirrored.filled.VolumeDown
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.pocketstudio.model.Project
import com.pocketstudio.model.Scene
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.songBars
import com.pocketstudio.model.curveBars
import com.pocketstudio.model.fadeReaches
import com.pocketstudio.model.buildUpBefore
import com.pocketstudio.model.breakAfter
import com.pocketstudio.model.fadeIn
import com.pocketstudio.model.fadeOut
import com.pocketstudio.model.fillAtEnd
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.model.i18n.trCount
import com.pocketstudio.model.insertSongPart
import com.pocketstudio.model.partToFollow
import com.pocketstudio.model.endsOnFill
import com.pocketstudio.model.hasEnding
import com.pocketstudio.model.partBar
import com.pocketstudio.model.partBars
import com.pocketstudio.model.AutoTarget
import com.pocketstudio.model.AutomationLane
import com.pocketstudio.model.partEnergy
import com.pocketstudio.model.partPlayedTimes
import com.pocketstudio.model.partSteps
import com.pocketstudio.model.sceneLabel
import com.pocketstudio.model.sceneTitle
import com.pocketstudio.model.variationOfPart
import com.pocketstudio.model.withEnding
import com.pocketstudio.model.withPartBars
import com.pocketstudio.model.addPartBars
import com.pocketstudio.model.doublePart
import com.pocketstudio.model.energyKeepsASound
import com.pocketstudio.model.energyLacksAScene
import com.pocketstudio.model.withCouplet
import com.pocketstudio.model.PartIntents
import com.pocketstudio.model.allScenes
import com.pocketstudio.model.withPartEnergy
import com.pocketstudio.model.partHeard
import com.pocketstudio.model.partPieces
import com.pocketstudio.model.duplicateSongParts
import com.pocketstudio.model.sectionScene
import com.pocketstudio.ui.MonoStyle
import com.pocketstudio.ui.LinkRow
import com.pocketstudio.ui.Neon
import com.pocketstudio.ui.pillColors

/** One intention of the part sheet (« Une intention, un bouton »): each is one undo step. */
sealed interface PartIntent {
    /** A copy of the part's scene for this part only. */
    data object Variation : PartIntent
    /** The scene shared by several parts, shown to edit them all (« Toutes les 3 »). */
    data object EditAll : PartIntent
    data object Fill : PartIntent
    data class Break(val bars: Int) : PartIntent
    data class BuildUp(val bars: Int) : PartIntent
    data object FadeIn : PartIntent
    data object FadeOut : PartIntent
    data object Ending : PartIntent
    data class Energy(val level: Int) : PartIntent
    /** V1-058: the level of the piece shown, on every piece of its part (« Drop », « Drop 2 », its crash bar). */
    data class WholeEnergy(val level: Int) : PartIntent
    /** C5: one bar more (1) or less (-1). */
    data class Length(val by: Int) : PartIntent
    data class Bars(val bars: Int) : PartIntent
    /** C5: twice as long (« ×2 »). */
    data object Double : PartIntent
    /** C6: a « Couplet » part added at the song's end. */
    data object Couplet : PartIntent
    /** V2-033: a copy of the whole part (all its pieces) right after it, from the row that shows them as one. */
    data object DuplicateWhole : PartIntent
}

/** [intent] done on song part [index] of [p] (the project as it is when nothing could be done). */
fun PartIntent.applyTo(p: Project, index: Int): Project = when (this) {
    PartIntent.Variation -> p.variationOfPart(index)
    PartIntent.EditAll -> p
    PartIntent.Fill -> p.fillAtEnd(index)
    is PartIntent.Break -> p.breakAfter(index, bars)
    is PartIntent.BuildUp -> p.buildUpWithRoom(index, bars)
    PartIntent.FadeIn -> p.fadeIn(index)
    PartIntent.FadeOut -> p.fadeOut(index)
    PartIntent.Ending -> p.withEnding()
    is PartIntent.Energy -> p.withEnergyReached(index, level)
    is PartIntent.WholeEnergy -> p.partPieces(index).fold(p) { q, i -> q.withEnergyReached(i, level) }
    is PartIntent.Length -> p.addPartBars(index, by)
    is PartIntent.Bars -> p.withPartBars(index, bars)
    PartIntent.Double -> p.doublePart(index)
    PartIntent.Couplet -> p.withCouplet()
    PartIntent.DuplicateWhole -> p.duplicateSongParts(p.partPieces(index))
}

/**
 * V2-052, V2-158: energy [level] on part [index]. A part that cannot have it stays wholly as it was, unless it gets
 * calmer all the same (« 1 » on drums and a bass: the bass stays, « 2 »): [doneFor] says the level it has.
 */
private fun Project.withEnergyReached(index: Int, level: Int): Project = when {
    // « 2 » is the basses: a sound kept there is never one of them (an empty 303 reads as a bass all the same).
    level == 2 && partEnergy(index) != 2 && energyKeepsASound(index, level) -> this
    // Nor is a recording: with no bass to hear, « 2 » changes nothing (V2-158).
    level == 2 && partEnergy(index) != 2 && withPartEnergy(index, level).let { q -> !q.partHeard(q.song[index]) } -> this
    else -> withPartEnergy(index, level).takeIf { q -> q.partEnergy(index).let { it == level || (it > level && it < partEnergy(index)) } } ?: this
}

/** Why part [index] of [this] cannot have energy [level], as the end of a sentence. */
private fun Project.energyReason(index: Int, level: Int): String = when {
    level >= 4 -> trCount(Scene.MAX, "l'énergie 4 demande une variante à elle, et la seule partie est prise. Vide-la pour continuer.", "l'énergie 4 demande une variante à elle, et les %d parties sont prises. Vide-en une pour continuer.", Scene.MAX)
    level == 3 -> tr("l'énergie 3 demande une batterie, en plus de la 808 seule.")
    energyLacksAScene(index, level) -> trCount(Scene.MAX, "l'énergie 2 demande une variante à elle, et la seule partie est prise. Vide-la pour continuer.", "l'énergie 2 demande une variante à elle, et les %d parties sont prises. Vide-en une pour continuer.", Scene.MAX)
    // Something else plays, that « 1 » would leave (a lead, a recording): it is the bass that lacks.
    level == 2 && (withPartEnergy(index, level).partEnergy(index) <= 2 || withPartEnergy(index, 1).partEnergy(index) == 1) -> tr("l'énergie 2 garde la basse, et cette partie n'a pas de basse.")
    level == 2 -> tr("l'énergie 2 coupe la batterie, et rien d'autre ne joue dans cette partie.")
    else -> tr("l'énergie 1 coupe la batterie et la basse, et rien d'autre ne joue dans cette partie.")
}

/** [doneText] with the whole truth of an energy: the level the part has now and why not the one asked, or the pieces that could not follow. */
internal fun PartIntent.doneFor(before: Project, index: Int, title: String): String {
    val has = if (this is PartIntent.Energy) applyTo(before, index).partEnergy(index) else 0
    if (this is PartIntent.Energy && has != level) return PartIntent.Energy(has).doneText(title) + ". " + before.energyReason(index, level).replaceFirstChar { it.uppercase() }
    return doneText(title) + piecesLeft(before, index)
}

/** After « Fait : énergie 4 sur … » on a whole part: how many of its pieces could not follow, and why (empty: all did). */
private fun PartIntent.piecesLeft(before: Project, index: Int): String {
    if (this !is PartIntent.WholeEnergy) return ""
    val after = applyTo(before, index)
    val left = before.partPieces(index).filter { after.partEnergy(it) != level }
    if (left.isEmpty()) return ""
    return ". " + trCount(left.size, "1 bout n'a pas pu suivre : %2\$s", "%1\$d bouts n'ont pas pu suivre : %2\$s", left.size, before.energyReason(left.first(), level))
}

/**
 * « Montée avant · N mes. »: N bars of build-up are added just before the part, a part of their own playing the
 * scene before again (lot L28, acidcore grave 2: only a curve over the bars already there said « Fait » with
 * nothing new in the list), and the rise runs over them. Tour 12, pro seat: always the full N bars.
 */
private fun Project.buildUpWithRoom(index: Int, bars: Int): Project {
    if (index <= 0 || index !in song.indices || song.size >= SongPart.MAX_PARTS) return buildUpBefore(index, bars)
    val added = insertSongPart(index, song[index - 1].scene).withPartBars(index, bars)
    if (added.song.size == song.size) return buildUpBefore(index, bars)
    // The bars play as the part before does: its silent tracks and its own choices (its drums, not its fill's roll).
    val lead = partToFollow(index - 1)
    val play = lead.play
    val roomed = added.copy(song = added.song.mapIndexed { i, part ->
        if (i != index) part
        else part.copy(muted = lead.muted, play = play, repeats = if (play.isEmpty()) part.repeats else 1, bars = if (play.isEmpty()) part.bars else added.partBars(index))
    })
    val done = roomed.buildUpBefore(index + 1, bars)
    return if (done == roomed) this else done
}

/** Where the sheet of part [index] goes once this is done on [p]: a build-up put before it pushes it one place on. */
fun PartIntent.sheetIndexAfter(p: Project?, index: Int): Int =
    if (this is PartIntent.BuildUp && p != null && applyTo(p, index).song.size > p.song.size) index + 1 else index

/** What the « Fait : … » line says once [intent] was done on the part titled [title]. */
fun PartIntent.doneText(title: String): String = when (this) {
    PartIntent.Variation -> tr("Fait : variation de %s, à modifier seule", title)
    PartIntent.EditAll -> title
    PartIntent.Fill -> tr("Fait : fill à la fin de %s", title)
    is PartIntent.Break -> com.pocketstudio.model.i18n.trCount(bars, "Fait : break de 1 mesure après %2\$s", "Fait : break de %1\$d mesures après %2\$s", bars, title)
    is PartIntent.BuildUp -> com.pocketstudio.model.i18n.trCount(bars, "Fait : montée de 1 mesure avant %2\$s", "Fait : montée de %1\$d mesures avant %2\$s", bars, title)
    PartIntent.FadeIn -> tr("Fait : fondu d'entrée sur %s", title)
    PartIntent.FadeOut -> tr("Fait : fondu de sortie sur %s", title)
    PartIntent.Ending -> tr("Fait : une fin de 4 mesures, le morceau s'arrête là")
    is PartIntent.Energy -> tr("Fait : énergie %1\$d sur %2\$s", level, title)
    is PartIntent.WholeEnergy -> tr("Fait : énergie %1\$d sur %2\$s", level, title)
    is PartIntent.Length, is PartIntent.Bars, PartIntent.Double -> tr("Fait : nouvelle longueur pour %s", title)
    PartIntent.Couplet -> tr("Fait : un Couplet ajouté à la fin du morceau")
    PartIntent.DuplicateWhole -> copySaidText(title)
}

/**
 * Why [intent] changed nothing (no room for a scene, a part or a curve, or a fade already there) on part [index] of
 * [project]; without a project, a fade says both reasons it can have.
 */
fun PartIntent.refusal(project: Project? = null, index: Int = 0): String = when (this) {
    PartIntent.FadeIn, PartIntent.FadeOut -> when {
        // C18T-69 (C18-rythme-428): the notice knows no project; the sheet's own line names the one reason.
        project == null -> tr("Rien n'a changé : le fondu est déjà là, les courbes sont toutes prises, ou le morceau est trop long.")
        !project.fadeReaches(index) -> trCount(
            project.curveBars,
            "Rien n'a changé : un fondu se pose dans la première mesure du morceau.",
            "Rien n'a changé : un fondu se pose dans les %d premières mesures du morceau.",
        )
        // The volume has its curve: only the same fade changes nothing.
        project.automation.any { it.target == AutoTarget.masterVolume() } ->
            tr("Rien n'a changé : le fondu est déjà là.")
        else -> tr("Rien n'a changé : les 16 courbes sont prises. Retires-en une dans Mix.")
    }
    // C18T-69 (C18-rythme-197): an ending is refused when its fade has no curve.
    PartIntent.Ending -> when {
        project == null -> tr("Rien n'a changé : les 16 courbes sont prises, il n'y a plus de place, ou le morceau est trop long.")
        project.songBars + PartIntents.BARS > project.curveBars ->
            trCount(
                project.curveBars,
                "Rien n'a changé : un fondu se pose dans la première mesure du morceau.",
                "Rien n'a changé : un fondu se pose dans les %d premières mesures du morceau.",
            )
        project.automation.size >= AutomationLane.MAX_LANES && project.automation.none { it.target == AutoTarget.masterVolume() } ->
            tr("Rien n'a changé : les 16 courbes sont prises. Retires-en une dans Mix.")
        else -> noRoom()
    }
    is PartIntent.BuildUp -> tr("Rien n'a changé : les 16 courbes sont prises. Retires-en une dans Mix.")
    is PartIntent.Energy -> if (project == null) noRoom() else tr("Rien n'a changé : %s", project.energyReason(index, level))
    is PartIntent.WholeEnergy -> project?.partPieces(index)?.firstOrNull { project.partEnergy(it) != level }
        ?.let { tr("Rien n'a changé : %s", project.energyReason(it, level)) } ?: noRoom()
    PartIntent.DuplicateWhole -> noRoomForPieces(project?.partPieces(index)?.count() ?: 0)
    else -> noRoom()
}

/** V2-033: a part of [pieces] pieces that the song has no more places for. */
internal fun noRoomForPieces(pieces: Int): String = trCount(
    pieces, "Il n'y a plus la place de copier ce bout : %2\$d parties au plus dans le morceau. Retires-en pour continuer.",
    "Il n'y a plus la place de copier ces %1\$d bouts : %2\$d parties au plus dans le morceau. Retires-en pour continuer.", pieces, SongPart.MAX_PARTS,
)

private fun noRoom() = tr("Rien n'a changé : il n'y a plus de place pour une partie (24 au plus, 128 dans le morceau). Vide-en une pour continuer.")

/** What the part sheet shows about song part [index]. */
data class PartSheetUi(
    val index: Int,
    /** « B · Drop ». */
    val title: String,
    val bars: Int,
    /** Parts of the song that play its scene (this one included). */
    val played: Int,
    val first: Boolean,
    /** 1..4 (see [com.pocketstudio.model.partEnergy]). */
    val energy: Int = 3,
    val endsOnFill: Boolean = false,
    /** Whole passes of its scene (null: a length of its own, in bars). */
    val repeats: Int? = null,
    val songSize: Int = 1,
    /** C6: the song has no Couplet yet and room for one (see [com.pocketstudio.model.withCouplet]). */
    val canAddCouplet: Boolean = false,
    /** The song already stops on its « Fin » (see [com.pocketstudio.model.withEnding]). */
    val hasEnding: Boolean = false,
    /** The name of the whole part, when it is in pieces that do not all have this piece's energy (null: nothing to spread). */
    val wholeEnergyOf: String? = null,
    /** V1-209: the number its title says (an unnamed part: the « Partie 18 » of its row; null: its name alone, see [partNumber]). */
    val number: Int? = index + 1,
    /** V2-107: which piece of its part the sheet sets, and of how many (null: a part in one piece). */
    val piece: Pair<Int, Int>? = null,
    /** The name of that piece (null: the title says it). */
    val pieceName: String? = null,
    /** Opened from the row of the whole part: « Monter », « Descendre » and « Dupliquer » take all its pieces. */
    val wholeMoves: Boolean = false,
    /** The title reads the same at each place of the part (no number of its own): the sheet says its place. */
    val sameTitle: Boolean = false,
)

/**
 * V1-209: the number of [song]'s part [index] in its sheet's title: an unnamed part is « Partie 18 » on its row, after its
 * brick; it says the same. A named one says its rank, or nothing (null) when an unnamed part of the song already bears
 * that number: two sheets never say the same one. [label]: a scene's name.
 */
internal fun partNumber(index: Int, song: List<SongPart>, label: (Int) -> String?): Int? {
    val scene = song.getOrNull(index)?.scene ?: return index + 1
    if (label(scene).isNullOrBlank()) return scene + 1
    return (index + 1).takeIf { n -> song.none { it.scene == n - 1 && label(it.scene).isNullOrBlank() } }
}

/**
 * S-annuler-3, S-n7-1: song part [index] in words that no other place of the same part bears: « A · Refrain » laid once, else
 * its number as its sheet says it, or its place in the song.
 */
internal fun partSaid(p: Project, index: Int): String {
    val part = p.song.getOrNull(index) ?: return ""
    val title = p.sceneTitle(part.scene)
    if (p.song.count { it.scene == part.scene } < 2) return title
    val number = partNumber(index, p.song, p::sceneLabel)?.takeIf { !p.sceneLabel(part.scene).isNullOrBlank() }
    return if (number != null) tr("Partie %1\$d · %2\$s", number, title) else title + " · " + placeSaid(index, p.song.size)
}

/** « Place 3 sur 8 dans le morceau »: what tells two places of the same part apart when no number does. */
internal fun placeSaid(index: Int, size: Int): String = tr("Place %1\$d sur %2\$d dans le morceau", index + 1, size)

/** The sheet of song part [index] of [p] (null: no such part). */
fun partSheetUi(p: Project, index: Int): PartSheetUi? {
    val part = p.song.getOrNull(index) ?: return null
    return PartSheetUi(
        index = index, number = partNumber(index, p.song, p::sceneLabel), title = p.sceneTitle(part.scene), bars = (p.partSteps(part) / p.stepsPerBar).coerceAtLeast(1),
        played = p.partPlayedTimes(index), first = index == 0, energy = p.partEnergy(index),
        endsOnFill = p.endsOnFill(index), repeats = if (part.bars == null) part.repeats else null, songSize = p.song.size,
        canAddCouplet = p.allScenes.none { it.label == PartIntents.COUPLET_LABEL } && p.withCouplet() != p,
        hasEnding = p.hasEnding(), wholeEnergyOf = wholeEnergyOf(p, index),
        sameTitle = partNumber(index, p.song, p::sceneLabel) == null || p.sceneLabel(part.scene).isNullOrBlank(),
    )
}

private fun wholeEnergyOf(p: Project, index: Int): String? {
    val level = p.partEnergy(index)
    if (p.partPieces(index).all { p.partEnergy(it) == level } || PartIntent.WholeEnergy(level).applyTo(p, index) == p) return null
    return p.sceneTitle(sectionScene(p.song[index].scene, p.allScenes.map { it.label }))
}

/** One button of the sheet (the timeline's menu shows those with [inMenu]). */
class PartChoice(val intent: PartIntent, val label: String, val tag: String, val icon: ImageVector, val enabled: Boolean = true, val inMenu: Boolean = true)

/** The intentions offered for a part, in the sheet's order: one list for the Morceau list and the timeline. */
fun partChoices(ui: PartSheetUi): List<PartChoice> = buildList {
    // Lot SESSION-SYNTH, CS-5: the same two buttons in the same place, the part played once or more.
    if (ui.played > 1) {
        add(PartChoice(PartIntent.Variation, tr("Celle-ci seulement"), "part_variation", Icons.Filled.AutoAwesome))
        add(PartChoice(PartIntent.EditAll, tr("Toutes les %d", ui.played), "part_edit_all", Icons.Filled.Edit, inMenu = false))
    } else {
        add(PartChoice(PartIntent.Variation, tr("Variation"), "part_variation", Icons.Filled.AutoAwesome))
        add(PartChoice(PartIntent.EditAll, tr("Toutes les parties"), "part_edit_all", Icons.Filled.Edit, enabled = false, inMenu = false))
    }
    add(PartChoice(PartIntent.Fill, tr("Fill à la fin"), "part_fill", Icons.Filled.GraphicEq, enabled = !ui.endsOnFill))
    add(PartChoice(PartIntent.Break(4), tr("Break après · 4 mes."), "part_break_4", Icons.Filled.Pause))
    add(PartChoice(PartIntent.Break(8), tr("Break après · 8 mes."), "part_break_8", Icons.Filled.Pause, inMenu = false))
    add(PartChoice(PartIntent.BuildUp(4), tr("Montée avant · 4 mes."), "part_buildup_4", Icons.AutoMirrored.Filled.TrendingUp, enabled = !ui.first))
    add(PartChoice(PartIntent.BuildUp(8), tr("Montée avant · 8 mes."), "part_buildup_8", Icons.AutoMirrored.Filled.TrendingUp, enabled = !ui.first, inMenu = false))
    add(PartChoice(PartIntent.FadeIn, tr("Fondu d'entrée"), "part_fade_in", Icons.AutoMirrored.Filled.VolumeUp))
    add(PartChoice(PartIntent.FadeOut, tr("Fondu de sortie"), "part_fade_out", Icons.AutoMirrored.Filled.VolumeDown))
    add(PartChoice(PartIntent.Ending, tr("Ajouter une fin"), "part_ending", Icons.Filled.Flag, enabled = ui.songSize < SongPart.MAX_PARTS && !ui.hasEnding))
    // C6: a Couplet in one touch, at the end of the song (made from its main part), when it has none.
    if (ui.canAddCouplet) add(PartChoice(PartIntent.Couplet, tr("Ajouter un Couplet"), "part_couplet", Icons.Filled.Add, inMenu = false))
}

/** The part's other actions (the Morceau list's: what plays, move, copy, insert, remove); null: none (the timeline has its own). */
class PartMoreActions(
    val whatPlays: () -> Unit = {},
    val moveUp: (() -> Unit)? = null,
    val moveDown: (() -> Unit)? = null,
    val duplicate: (() -> Unit)? = null,
    val insertAfter: (() -> Unit)? = null,
    val remove: () -> Unit = {},
    /** Audit ultra round 3, n° 35 (seat E a): the part's own name (« Drop », « Outro »), where the part is. */
    val rename: (() -> Unit)? = null,
    /** F41-B (SEA-50): why a greyed action can't be used (the song is full), said under the actions. */
    val greyedWhy: String? = null,
)

/** V2-107: which piece of a part in several the sheet sets, and what its arrows take. */
@Composable
private fun PieceLine(n: Int, of: Int, name: String, wholeMoves: Boolean) {
    val piece = tr("Tu règles le bout %1\$d sur %2\$d : %3\$s.", n, of, name)
    Text(
        if (wholeMoves) piece + " " + tr("« Monter », « Descendre » et « Dupliquer » prennent toute la partie.") else piece,
        style = MaterialTheme.typography.bodyMedium, color = Neon.TextSecondary, modifier = Modifier.testTag("part_sheet_piece"),
    )
}

/**
 * What the sheet says after [intent] on part [index] of [before] (null project: what it does; null: nothing to say,
 * a level or a length already there). Lot SESSION-SYNTH: only texts already translated.
 */
fun PartIntent.saidIn(before: Project?, index: Int, ui: PartSheetUi): String? = when {
    this == PartIntent.EditAll -> tr("Fait : %s.", ui.title + " · " + com.pocketstudio.model.i18n.trCount(ui.played, "1 partie", "%d parties")) + " " +
        tr("Les écrans restent sur la partie choisie : tu la modifies pendant que le morceau continue.")
    // C18T-69 (C18-rythme-282): the level already lit does nothing, whatever a finer detail would change.
    this is PartIntent.Energy && before?.partEnergy(index) == level -> null
    this is PartIntent.Energy && before != null && applyTo(before, index).let { it != before && it.partEnergy(index) != level } -> doneFor(before, index, ui.title)
    // C1: at energy 1 a part that would go silent keeps a sound, and the sheet says so.
    this is PartIntent.Energy && before != null && applyTo(before, index) != before && before.energyKeepsASound(index, level) ->
        doneText(ui.title) + " " + tr("Un son reste pour qu'elle ne soit pas muette.")
    this is PartIntent.WholeEnergy && before != null && applyTo(before, index) != before && before.partPieces(index).any { before.energyKeepsASound(it, level) } ->
        doneText(ui.title) + piecesLeft(before, index).ifEmpty { " " + tr("Un son reste pour qu'elle ne soit pas muette.") }
    // L28 (acidcore gêne 8): energy 4 that makes a « + » variant names it (a part of its own in the list).
    this is PartIntent.Energy && before != null && before.energyVariantMade(applyTo(before, index), index) != null ->
        doneText(ui.title) + ". " + before.energyVariantMade(applyTo(before, index), index)!!
    before == null -> doneText(ui.title)
    applyTo(before, index) != before -> doneFor(before, index, ui.title)
    this is PartIntent.Length || this is PartIntent.Bars || this == PartIntent.Double -> null
    else -> refusal(before, index)
}

/** « Partie « B · Drop 1 + » créée (copie de « A · Drop 1 »). » when [after] holds an energy variant [this] had not. */
private fun Project.energyVariantMade(after: Project, index: Int): String? {
    val made = after.allScenes.indices.firstOrNull { i ->
        after.allScenes[i].label.endsWith(Scene.ENERGY_SUFFIX) && allScenes.getOrNull(i)?.label != after.allScenes[i].label
    } ?: return null
    // What it copies: the drums the part played (its scene's, or its fill's).
    val base = song.getOrNull(index)?.sceneFor(SongPart.DRUMS) ?: return null
    return tr("Partie « %1\$s » créée (copie de « %2\$s »).", after.sceneTitle(made), after.sceneTitle(base))
}

/**
 * The part sheet (appui long ou ⋮ on a part): the intentions in big buttons, the energy and the
 * length; each touch does it (one undo step) and the sheet stays open, saying what was done
 * (lot SESSION-SYNTH, P-g7: several things set without opening it again). The part's other actions close it.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PartSheet(ui: PartSheetUi, onIntent: (PartIntent) -> Unit, close: () -> Unit, more: PartMoreActions? = null, project: Project? = null) {
    val state = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    // What the last touch did, with the part it names (a « Montée avant » the host follows moves the sheet one
    // part down: the line goes with it). Lot D, D3: « Fait » stays said after a fill or a break too.
    var saidAt by remember { mutableStateOf<Pair<Int, String>?>(null) }
    val said = saidAt?.takeIf { it.first == ui.index }?.second
    // Review: the line belongs to its touch; a part moved away from it forgets it (back again: nothing said).
    LaunchedEffect(ui.index) { if (saidAt?.first != ui.index) saidAt = null }
    // Review: a choice that adds parts (« Montée avant » making room before) moves this one: its index would name
    // another part, so the sheet closes, as it did before it stayed open. A size change this sheet's own touch
    // made, with its part where the touch leaves it (fill, break: after this one), keeps it open.
    val openSize = remember(ui.index) { ui.songSize }
    var ownChange by remember { mutableStateOf<Pair<Int, Int>?>(null) }
    if (ui.songSize != openSize && ownChange != (ui.index to ui.songSize)) {
        LaunchedEffect(Unit) { close() }
        return
    }
    ScaledBottomSheet(onDismissRequest = close, sheetState = state, containerColor = Neon.Surface, modifier = Modifier.testTag("part_sheet")) {
        PartSheetContent(ui, { intent ->
            val next = intent.sheetIndexAfter(project, ui.index)
            saidAt = intent.saidIn(project, ui.index, ui)?.let { next to it }
            ownChange = project?.let { next to intent.applyTo(it, ui.index).song.size }
            partIntentRefused = null
            onIntent(intent)
            // C18-morceau-10: refused (a take is being recorded): said in the sheet, never « Fait ».
            partIntentRefused?.let { saidAt = next to it }
        }, close, more?.let { m ->
            PartMoreActions(
                whatPlays = { close(); m.whatPlays() },
                // L28 (acidcore, gêne 5): a move keeps the sheet open on its part (three places up: three touches).
                moveUp = m.moveUp,
                moveDown = m.moveDown,
                duplicate = m.duplicate?.let { f -> { close(); f() } },
                // F41-B (SEA-50): what opens next (the picker, the naming) is asked before the sheet closes, so a
                // host that closes with its sheet (the timeline's menu) keeps it.
                insertAfter = m.insertAfter?.let { f -> { f(); close() } },
                remove = { close(); m.remove() },
                rename = m.rename?.let { f -> { f(); close() } },
                greyedWhy = m.greyedWhy,
            )
        }, said)
    }
}

/** The sheet's body (drawn alone in the screenshots). */
@Composable
fun PartSheetContent(ui: PartSheetUi, onIntent: (PartIntent) -> Unit, close: () -> Unit, more: PartMoreActions? = null, said: String? = null) {
    val choices = partChoices(ui)
    // V2-158: an energy is answered right under its buttons, and brought into view (at the top, it was off a phone lying down).
    var energyTouches by remember(ui.index) { mutableIntStateOf(0) }
    val tell = { i: PartIntent -> energyTouches = if (i is PartIntent.Energy || i is PartIntent.WholeEnergy) energyTouches + 1 else 0; onIntent(i) }
    fun choice(intent: PartIntent) = choices.first { it.intent == intent }
    Column(
        Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp).padding(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(ui.number?.let { tr("Partie %1\$d · %2\$s", it, ui.title) } ?: ui.title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, modifier = Modifier.testTag("part_sheet_title"))
                // F40 (SEA-20): the same words as the part's row (its length, its repeats); how many places of the song
                // share it is said once, over « Celle-ci seulement / Toutes les N », never as « jouée N fois ».
                // S-n7-1: a part without a name has the same title at each of its places: its place is said.
                val place = if (ui.played > 1 && ui.sameTitle) " · " + placeSaid(ui.index, ui.songSize) else ""
                Text(lengthWords(ui.bars, ui.repeats) + place, style = MonoStyle, color = Neon.TextSecondary, modifier = Modifier.testTag("part_sheet_length"))
                ui.piece?.let { (n, of) -> PieceLine(n, of, ui.pieceName ?: ui.title, ui.wholeMoves) }
            }
            TextButton(onClick = close, modifier = Modifier.testTag("part_sheet_close")) { Text(tr("Fermer")) }
        }
        // What the last touch did, in the sheet (it stays open; ↶ undoes it).
        if (energyTouches == 0) said?.let { SaidLine(it) }
        // The variation: when the scene is shared, the choice is said (« revient à plusieurs endroits (3) : celle-ci / toutes »).
        // CS-5: this row is always there, so every button keeps its place.
        // L28 (SYNTH-5): a part played once has no « others » to edit: no « Jouée 1 fois… Modifier : » over a greyed button.
        if (ui.played > 1) Text(tr("Revient à plusieurs endroits du morceau (%d). Modifier :", ui.played), style = MaterialTheme.typography.bodyMedium, modifier = Modifier.testTag("part_sheet_places"))
        PairRow(choice(PartIntent.Variation), choice(PartIntent.EditAll), tell)
        val rest = choices.filter { it.intent != PartIntent.Variation && it.intent != PartIntent.EditAll }
        rest.chunked(2).forEach { row -> PairRow(row[0], row.getOrNull(1), tell) }
        // Energy: what plays (1 the pads, 2 + bass, 3 + drums, 4 everything and more).
        Text(tr("Énergie : %d", ui.energy), style = MaterialTheme.typography.titleSmall, modifier = Modifier.testTag("part_energy_now"))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf(1 to tr("1 · nappes"), 2 to tr("2 · + basse"), 3 to tr("3 · + batterie"), 4 to tr("4 · à fond")).forEach { (level, label) ->
                FilterChip(
                    selected = ui.energy == level, onClick = { tell(PartIntent.Energy(level)) }, label = { Text(label) },
                    colors = pillColors(), modifier = Modifier.heightIn(min = 48.dp).testTag("part_energy_$level"),
                )
            }
        }
        // A folded row opens the sheet on its first piece, often one bar: the level goes to the whole part in one touch.
        ui.wholeEnergyOf?.let { whole ->
            IntentButton(PartChoice(PartIntent.WholeEnergy(ui.energy), tr("Énergie %1\$d sur tout « %2\$s »", ui.energy, whole), "part_energy_all", Icons.Filled.GraphicEq), tell, Modifier.fillMaxWidth())
        }
        if (energyTouches > 0) said?.let {
            val inView = remember { BringIntoViewRequester() }
            LaunchedEffect(energyTouches, it) { androidx.compose.runtime.withFrameNanos {}; inView.bringIntoView() }
            SaidLine(it, Modifier.bringIntoViewRequester(inView))
        }
        // Length (C5): a bar more or less, twice as long, or the bars typed.
        Text(tr("Longueur"), style = MaterialTheme.typography.titleSmall)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            IconButton(onClick = { tell(PartIntent.Length(-1)) }, enabled = ui.bars > 1, modifier = Modifier.testTag("part_shorter")) {
                Icon(Icons.Filled.Remove, contentDescription = tr("Une mesure de moins"))
            }
            IconButton(onClick = { tell(PartIntent.Length(1)) }, enabled = ui.bars < SongPart.MAX_BARS, modifier = Modifier.testTag("part_longer")) {
                Icon(Icons.Filled.Add, contentDescription = tr("Une mesure de plus"))
            }
            // The accent, and Material's faded grey while off, are too pale on this paper: the sheet's own inks (4.5:1 in every theme).
            val inks = ButtonDefaults.textButtonColors(contentColor = Neon.TextPrimary, disabledContentColor = Neon.TextSecondary)
            TextButton(onClick = { tell(PartIntent.Double) }, enabled = ui.bars < SongPart.MAX_BARS, colors = inks, modifier = Modifier.testTag("part_double")) { Text("×2") }
            var typed by rememberSaveable(ui.index, ui.bars) { mutableStateOf(ui.bars.toString()) }
            val n = typed.toIntOrNull()?.takeIf { it in 1..SongPart.MAX_BARS }
            // Round 2, n° 26: « 4 » selected at the touch, « 8 » typed gives 8 (not 48).
            com.pocketstudio.app.ui.SelectAllTextField(
                typed, { typed = it.filter(Char::isDigit).take(3) },
                label = { Text(tr("mesures")) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                keyboardActions = KeyboardActions(onDone = { n?.takeIf { it != ui.bars }?.let { tell(PartIntent.Bars(it)) } }),
                // The field gives way, never « OK »: the button stays on one line at any width.
                modifier = Modifier.weight(1f, fill = false).widthIn(max = 110.dp).testTag("part_bars_field"),
            )
            TextButton(onClick = { n?.let { tell(PartIntent.Bars(it)) } }, enabled = n != null && n != ui.bars, colors = inks, modifier = Modifier.testTag("part_bars_ok")) { Text(tr("OK"), maxLines = 1, softWrap = false) }
        }
        if (more != null) {
            var removing by remember(ui.index) { mutableStateOf(false) }
            Text(tr("Partie"), style = MaterialTheme.typography.titleSmall)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                more.rename?.let { SmallAction(Icons.Filled.Edit, tr("Renommer"), "part_rename_${ui.index}", true, it) }
                SmallAction(Icons.Filled.ArrowUpward, tr("Monter"), "part_up_${ui.index}", more.moveUp != null) { more.moveUp?.invoke() }
                SmallAction(Icons.Filled.ArrowDownward, tr("Descendre"), "part_down_${ui.index}", more.moveDown != null) { more.moveDown?.invoke() }
                SmallAction(Icons.Filled.ContentCopy, tr("Dupliquer"), "part_duplicate_${ui.index}", more.duplicate != null) { more.duplicate?.invoke() }
                SmallAction(Icons.Filled.Add, tr("Insérer après"), "part_insert_${ui.index}", more.insertAfter != null) { more.insertAfter?.invoke() }
                SmallAction(Icons.Filled.Delete, tr("Retirer"), "part_remove_${ui.index}", true) { removing = !removing }
            }
            more.greyedWhy?.let {
                Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.testTag("part_greyed_why_${ui.index}"))
            }
            // CS-7: removing asks first (one more touch, said where the finger is).
            // The question opens below the buttons: laid out (one frame), the sheet scrolls to show it whole.
            val confirmInView = remember { BringIntoViewRequester() }
            LaunchedEffect(removing) { if (removing) { androidx.compose.runtime.withFrameNanos {}; confirmInView.bringIntoView() } }
            if (removing) {
                OutlinedButton(onClick = { removing = false; more.remove() }, modifier = Modifier.bringIntoViewRequester(confirmInView).fillMaxWidth().heightIn(min = 48.dp).testTag("part_remove_confirm_${ui.index}")) {
                    Icon(Icons.Filled.Delete, contentDescription = null, modifier = Modifier.size(18.dp), tint = Neon.Red)
                    Spacer(Modifier.width(8.dp))
                    Text(tr("Retirer la partie du morceau"))
                }
            }
            // Tour 10, mo27: what opens another sheet is a link row (rule 12 of docs/DESIGN.md), not a small orange word.
            LinkRow(tr("Ce qui joue"), onClick = more.whatPlays, modifier = Modifier.testTag("part_what_plays_${ui.index}"), icon = Icons.Filled.Tune)
        }
        Spacer(Modifier.size(4.dp))
    }
}

/** What the last touch did (or why it did nothing). */
@Composable
private fun SaidLine(said: String, modifier: Modifier = Modifier) =
    Text(said, style = MaterialTheme.typography.bodyMedium, color = Neon.Cyan, modifier = modifier.testTag("part_sheet_done"))

/** Two big buttons side by side (one alone takes half the row). */
@Composable
private fun PairRow(a: PartChoice, b: PartChoice?, onIntent: (PartIntent) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        IntentButton(a, onIntent, Modifier.weight(1f))
        if (b != null) IntentButton(b, onIntent, Modifier.weight(1f)) else Spacer(Modifier.weight(1f))
    }
}

@Composable
private fun IntentButton(c: PartChoice, onIntent: (PartIntent) -> Unit, modifier: Modifier) {
    OutlinedButton(
        onClick = { onIntent(c.intent) }, enabled = c.enabled,
        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp, vertical = 8.dp),
        modifier = modifier.heightIn(min = 56.dp).testTag(c.tag),
    ) {
        Icon(c.icon, contentDescription = null, modifier = Modifier.size(20.dp), tint = if (c.enabled) Neon.Cyan else Neon.TextSecondary)
        Spacer(Modifier.width(8.dp))
        com.pocketstudio.ui.WholeWordsText(c.label, Modifier.weight(1f), maxLines = 2)
    }
}

@Composable
private fun SmallAction(icon: ImageVector, label: String, tag: String, enabled: Boolean, onClick: () -> Unit) {
    TextButton(onClick = onClick, enabled = enabled, modifier = Modifier.widthIn(min = 48.dp).heightIn(min = 48.dp).testTag(tag)) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(4.dp))
        Text(label, maxLines = 1)
    }
}
