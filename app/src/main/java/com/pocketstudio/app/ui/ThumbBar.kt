package com.pocketstudio.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Redo
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.ui.Neon

/** What the thumb's bar shows: the same state as the top bar's ▶, ↶ and ↷, and the tempo. */
class ThumbBarUi(
    val playing: Boolean,
    val canUndo: Boolean,
    val canRedo: Boolean,
    val tempoBpm: Int,
    /** ↷ offered all the time (the Pro); false: only once there is something to bring back (the Mode simple). */
    val redoAlways: Boolean,
    /** Tour 5, chantier 4: the song plays (not one part looped), so « ▶ le morceau » shows ■. Defaults to [playing]. */
    val songPlaying: Boolean = playing,
)

class ThumbBarActions(
    val undo: () -> Unit,
    val redo: () -> Unit,
    val togglePlay: () -> Unit,
    val tempo: () -> Unit,
    /** The Mode simple: the top bar's « ⋮ » at the thumb too, the Plus page (tour 5, chantier 5); null: ⤴ Partager. */
    val more: (() -> Unit)?,
    val share: () -> Unit,
)

/**
 * Audit ultra round 1 (n° 21, four seats held the phone in one hand): ▶, ↶ Annuler, the tempo, Partager and the
 * Mode simple's « ⋯ » were only at the top of the screen, out of the thumb's reach. The same actions in a slim bar
 * right above the tabs (the top bar keeps them too); ↷ Rétablir there too, in the Mode simple once ↶ was used (n° 26).
 */
@Composable
fun ThumbBar(
    ui: ThumbBarUi, actions: ThumbBarActions,
    /** The folded Guide's pill, at the bar's end (a wide, short screen: [com.pocketstudio.app.guide.GuidePill]); null: none. */
    guide: (@Composable (Modifier) -> Unit)? = null,
) {
    val redoShown = ui.redoAlways || ui.canRedo
    val undoWord = tr("Annuler (défaire)")
    val redoWord = tr("Rétablir")
    val songWord = tr("le morceau")
    val tempoWord = tr("Tempo")
    val lastWord = if (actions.more != null) tr("Plus") else tr("Partager")
    var guideWidth by remember { mutableIntStateOf(0) }
  BoxWithConstraints(Modifier.fillMaxWidth()) {
    // ↷'s word counts even while its room is empty: the words never change size when it comes.
    val alone = thumbWordStyle(constraints.maxWidth, listOf(undoWord, redoWord, lastWord), songWord, tempoWord, "${ui.tempoBpm}")
    // V2-004: the last button as wide as without the Guide's pill, so it is the same button at the same place in every tab.
    val endPx = rememberTextMeasurer(cacheSize = 0).measure(lastWord, alone, softWrap = false, maxLines = 1).size.width
    val endWidth = with(LocalDensity.current) { maxOf(56.dp, endPx.toDp() + 9.dp) }
    val word = if (guide == null || guideWidth == 0) alone else {
        val room = constraints.maxWidth - guideWidth - with(LocalDensity.current) { endWidth.roundToPx() }
        thumbWordStyle(room, listOf(undoWord, redoWord), songWord, tempoWord, "${ui.tempoBpm}")
    }
    Row(
        Modifier.fillMaxWidth().background(lerp(Neon.Background, Color.Black, 0.06f)).padding(horizontal = 4.dp).testTag("thumb_bar"),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // V2-004: « Plus » is the bar's end in every tab, at one width; the Guide's pill, shown in some tabs only, takes its
        // room from the others (it stood after « Plus » and pushed it 58 dp aside).
        val end = Modifier.width(endWidth)
        Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceEvenly) {
            // ▶ and the tempo are measured first, whole; the other buttons share what is left (their words end in « … » before
            // the bar runs off the screen: a small phone at 130 % in German). All the words at one size: [thumbWordStyle].
            val share = Modifier.weight(1f, fill = false)
            ThumbButton(Icons.AutoMirrored.Filled.Undo, undoWord, tr("Annuler la dernière action"), ui.canUndo, "thumb_undo", word, share, actions.undo)
            if (redoShown) {
                ThumbButton(Icons.AutoMirrored.Filled.Redo, redoWord, redoWord, ui.canRedo, "thumb_redo", word, share, actions.redo)
            } else {
                // Tour 5, lot « langues » (t5-Bd-3: « إعادة » came where « تراجع » was, the 2nd touch redid): ↷'s room kept, empty
                // and silent, so ↶ never moves under the finger when ↷ comes.
                Box(share.alpha(0f).clearAndSetSemantics {}) {
                    ThumbButton(Icons.AutoMirrored.Filled.Redo, redoWord, redoWord, false, "thumb_redo_room", word, onClick = {})
                }
            }
            // « ▶ le morceau » in the middle (tour 5, chantier 4, Benjamin's 2B): the whole song; the top bar's is « ▶ cette partie ».
            val playing = ui.songPlaying
            val playColor = if (playing) Neon.Acid else Neon.Cyan
            val said = if (playing) tr("Arrêter") else tr("Jouer le morceau")
            Column(
                Modifier.widthIn(min = 56.dp).heightIn(min = 48.dp).clip(RoundedCornerShape(12.dp))
                    .clickable(role = Role.Button, onClickLabel = said, onClick = actions.togglePlay)
                    .semantics { contentDescription = said }
                    .padding(horizontal = 4.dp)
                    .testTag("thumb_play"),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Box(Modifier.requiredSize(32.dp).clip(CircleShape).background(playColor), contentAlignment = Alignment.Center) {
                    Icon(if (playing) Icons.Filled.Stop else Icons.Filled.PlayArrow, contentDescription = null, tint = Neon.OnAccent, modifier = Modifier.size(22.dp))
                }
                // Whole at any size and in any language (« der Song », « la canción »): never « le mor… ».
                Text(
                    songWord, style = word, fontWeight = FontWeight.Bold, color = if (playing) Neon.Acid else Neon.TextPrimary,
                    maxLines = 1, softWrap = false, textAlign = TextAlign.Center,
                )
            }
            Column(
                Modifier.widthIn(min = 64.dp).heightIn(min = 48.dp).clip(RoundedCornerShape(12.dp))
                    .clickable(role = Role.Button, onClickLabel = tr("Changer le tempo"), onClick = actions.tempo)
                    .semantics { contentDescription = tr("Tempo : %d BPM", ui.tempoBpm) }
                    .padding(horizontal = 6.dp)
                    .testTag("thumb_tempo"),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Text("${ui.tempoBpm}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Neon.TextPrimary, maxLines = 1)
                Text(tempoWord, style = word, color = Neon.TextSecondary, maxLines = 1, softWrap = false)
            }
            // Measured first, whole, as ▶ and the tempo.
            guide?.invoke(Modifier.onSizeChanged { guideWidth = it.width })
        }
        val more = actions.more
        if (more != null) {
            ThumbButton(Icons.Filled.MoreVert, lastWord, tr("Plus de choix"), true, "thumb_more", word, end, more)
        } else {
            ThumbButton(Icons.Filled.Share, lastWord, tr("Partager mon morceau"), true, "thumb_share", word, end, actions.share)
        }
    }
  }
}

/**
 * REP-BARRES, L-C6 (200 %: « Annuler » at 5 sp next to « le morceau » at 11): one size for every word of the bar, the
 * largest up to 11 sp that shows them all whole in [room] px: the [shared] buttons' words in a third each of what ▶
 * and the tempo leave. The line keeps its 12 sp: the bar stays as tall as before when its words shrink (at 200 % it lost
 * 13 dp, and the screen behind moved).
 */
@Composable
private fun thumbWordStyle(room: Int, shared: List<String>, song: String, tempo: String, bpm: String): TextStyle {
    val base = LocalTextStyle.current.merge(TextStyle(fontSize = WORD_SP.sp, lineHeight = 12.sp))
    val number = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
    val density = LocalDensity.current
    val measurer = rememberTextMeasurer(cacheSize = 0)
    val size = remember(room, shared, song, tempo, bpm.length, base, number, density, measurer) {
        fun px(dp: Dp) = with(density) { dp.roundToPx() }
        fun width(text: String, style: TextStyle) = measurer.measure(text, style, softWrap = false, maxLines = 1).size.width
        val bpmWidth = width(bpm, number)
        fun fits(sp: Float): Boolean {
            val style = base.copy(fontSize = sp.sp)
            val play = maxOf(px(56.dp), width(song, style.copy(fontWeight = FontWeight.Bold)) + 2 * px(4.dp))
            val beat = maxOf(px(64.dp), maxOf(width(tempo, style), bpmWidth) + 2 * px(6.dp))
            // A pixel less per button for the rounding of the shares.
            val each = (room - 2 * px(4.dp) - play - beat) / shared.size - 1
            return shared.all { width(it, style) + 2 * px(4.dp) <= each }
        }
        // By half points, as WholeWordsText.
        generateSequence(WORD_SP) { it - 0.5f }.takeWhile { it > WORD_MIN_SP }.firstOrNull(::fits) ?: WORD_MIN_SP
    }
    return base.copy(fontSize = size.sp)
}

/** The bar's words at 100 %, and the smallest they get with the phone's biggest font. */
private const val WORD_SP = 11f
private const val WORD_MIN_SP = 3.5f

/**
 * A switched-off thumb button (↶ with nothing to undo): still dimmed, but its word stays readable
 * (audit ultra round 2, n° 30, night theme: « Annuler » at 0.38 was 2.1:1, now 3.5:1 at night, 4.2:1 in Studio).
 */
internal const val THUMB_OFF_ALPHA = 0.6f

/** An icon over its word, 48 dp at least each way. */
@Composable
private fun ThumbButton(icon: ImageVector, label: String, description: String, enabled: Boolean, tag: String, word: TextStyle, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Column(
        modifier.widthIn(min = 56.dp).heightIn(min = 48.dp).clip(RoundedCornerShape(12.dp))
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .semantics { contentDescription = description }
            .alpha(if (enabled) 1f else THUMB_OFF_ALPHA)
            .padding(horizontal = 4.dp)
            .testTag(tag),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(icon, contentDescription = null, tint = Neon.TextPrimary, modifier = Modifier.size(22.dp))
        // Tour 5, lot « langues » (200 %: « Annul… », « Rückg… »): the word set smaller, whole, before any « … ».
        Text(label, style = word, color = Neon.TextSecondary, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center)
    }
}
