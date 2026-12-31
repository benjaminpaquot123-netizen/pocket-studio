package com.pocketstudio.app.padlive

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.automirrored.filled.Undo
import com.pocketstudio.app.rhythm.audible
import com.pocketstudio.model.LivePads
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.TrackChanges
import com.pocketstudio.ui.ScaledDropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.boundsInWindow
import kotlinx.coroutines.flow.update
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pocketstudio.model.DefaultNames
import com.pocketstudio.model.PadLive
import com.pocketstudio.model.Project
import com.pocketstudio.model.switchScene
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.ui.Neon

/** A pack's name as shown: its style's (translated), « Fête » for the ready-to-play set. */
internal fun packName(pack: PadLive.Pack): String = if (pack.style == null) tr("Fête") else DefaultNames.shown(pack.name)

/**
 * Under the bar: the pages A to D (a small dot under a page that holds sounds) and « Pack : Fête ▾ »,
 * which puts another style's pads on the page shown (« Annuler » brings the page back).
 */
@Composable
internal fun PageRow(ui: PadLiveUi, actions: PadLiveActions, onPack: (String) -> Unit = {}) {
    // A small phone (360 dp): the page letters a little narrower, « Fête ▾ » without « Pack : »,
    // the challenge's star with a small « Défi » under it (tour 11, mo11: the word was gone at 360 dp).
    // Lot B3 (persona Léo): the « Mode retours » bubble sat on « Défi » and « Pack » and took their touches: it keeps clear of this row.
    androidx.compose.runtime.DisposableEffect(Unit) {
        onDispose { com.pocketstudio.app.retours.Retours.keepClear.update { it - "padlive_pages" } }
    }
    androidx.compose.foundation.layout.BoxWithConstraints(
        Modifier.fillMaxWidth().onGloballyPositioned { c -> com.pocketstudio.app.retours.Retours.keepClear.update { it + ("padlive_pages" to c.boundsInWindow()) } },
    ) {
        val compact = maxWidth < 380.dp
        // Narrower (most phones, since the row's « ? »): « Défi » goes under its star, the pack keeps its name.
        val tiny = maxWidth < 420.dp
        // The lying phone's side column (about 280 dp; a 320 dp portrait phone leaves 296 dp and keeps one line): pages, « ? » and the challenge with its word did not fit on one line
        // (« Uitdaging » lost its line in Dutch): pages and « ? » on top, the pack and « Défi » under them.
        // Lot F43, LP-47: a row too full for the pack's name (LP-25) (Turkish « Défi » at 360 dp squeezed the button
        // to nothing, an empty box between « D » and « ? ») shows the challenge as its star alone (it still says its word).
        var squeezed by androidx.compose.runtime.remember(maxWidth, com.pocketstudio.model.i18n.I18n.lang, ui.pack) { mutableStateOf(false) }
        val narrow = maxWidth < 290.dp
        // T17-84: also when the name, one word under the icon at its smallest, is wider than that (Japanese « Drum & bass »).
        val name = PadLive.pack(ui.pack)?.let { packName(it) }.orEmpty()
        val measurer = androidx.compose.ui.text.rememberTextMeasurer()
        val packStyle = MaterialTheme.typography.labelMedium.copy(fontSize = PACK_NAME_SP, letterSpacing = 0.sp)
        val packMin = with(androidx.compose.ui.platform.LocalDensity.current) {
            val words = if (' ' in name) 0 else measurer.measure(name, packStyle, maxLines = 1, softWrap = false).size.width
            maxOf(PACK_NAME_MIN.roundToPx(), words + 1.dp.roundToPx())
        }
        val pages: @Composable () -> Unit = {
            Row(Modifier.clip(RoundedCornerShape(14.dp)).background(Neon.Surface).padding(4.dp), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                PadLive.PAGE_NAMES.forEachIndexed { page, letter ->
                    val chosen = page == ui.page
                    // T17-87: a page whose pack comes at the first look is not « vide ».
                    val filled = PadLive.filled(ui.pads, page) > 0 || page in ui.reserved
                    Box(
                        Modifier.size(width = if (compact) 36.dp else 44.dp, height = 44.dp).clip(RoundedCornerShape(10.dp)).background(if (chosen) Neon.SurfaceHigh else Neon.Surface)
                            .clickable(role = Role.Tab) { actions.setPage(page) }
                            .semantics {
                                selected = chosen
                                contentDescription = tr("Page %s", letter) + if (filled) "" else " · " + tr("vide")
                            }
                            .testTag("padlive_page_$letter"),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(letter, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold,
                            color = if (chosen) Neon.TextPrimary else Neon.TextSecondary)
                        if (filled && !chosen) {
                            Box(Modifier.align(Alignment.BottomCenter).padding(bottom = 5.dp).size(4.dp).clip(CircleShape).background(Neon.TextSecondary))
                        }
                    }
                }
            }
        }
        // Lot « Aide à jour »: pages, pack and the challenge's target in one « ? » (it fits beside them at 360 dp).
        val help: @Composable () -> Unit = {
            com.pocketstudio.ui.HelpDot(com.pocketstudio.app.help.ScreenHelp.PADLIVE_PAGES, about = listOf("padlive_page_*", "padlive_pack", "padlive_challenge_open"))
        }
        if (narrow) {
            androidx.compose.foundation.layout.Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    pages()
                    androidx.compose.foundation.layout.Spacer(Modifier.weight(1f))
                    help()
                }
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(Modifier.weight(1f)) { PackPicker(ui, actions, compact, onPack) }
                    ChallengeButton(ui, actions, tiny)
                }
            }
        } else {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(if (compact) 4.dp else 8.dp)) {
                pages()
                Box(Modifier.weight(1f).onGloballyPositioned { if (it.size.width < packMin) squeezed = true }) { PackPicker(ui, actions, compact, onPack) }
                help()
                ChallengeButton(ui, actions, tiny, starOnly = squeezed)
            }
        }
    }
}

/**
 * Lot B3: « Défi », lit while a challenge is open. Audit ultra round 2, zone 1, n° 3 (a child of 6 who cannot read
 * touched a red target and got a box of text): a big gold star, the challenges' own picture (the home's « Défis »
 * card, the stars won).
 */
@Composable
private fun ChallengeButton(ui: PadLiveUi, actions: PadLiveActions, compact: Boolean, starOnly: Boolean = false) {
    val on = ui.challenge != ChallengeUi.Off
    val gold = com.pocketstudio.app.onboarding.STAR_GOLD
    Row(
        Modifier.heightIn(min = 52.dp).clip(RoundedCornerShape(14.dp)).background(if (on) gold.copy(alpha = 0.26f) else Neon.Surface)
            .border(1.dp, gold.copy(alpha = if (on) 0.9f else 0.45f), RoundedCornerShape(14.dp))
            .clickable(role = Role.Button, onClick = actions.challenge)
            .semantics { contentDescription = tr("Défi : refais ce rythme") }
            .padding(horizontal = if (starOnly) 8.dp else if (compact) 10.dp else 14.dp).testTag("padlive_challenge_open"),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (starOnly) {
            Icon(androidx.compose.material.icons.Icons.Filled.Star, contentDescription = null, tint = gold, modifier = Modifier.size(28.dp))
        } else if (compact) {
            // Tour 11, mo11: on a small phone the word stays, stacked under a smaller star (same width as the star alone).
            androidx.compose.foundation.layout.Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(androidx.compose.material.icons.Icons.Filled.Star, contentDescription = null, tint = gold, modifier = Modifier.size(22.dp))
                Text(tr("Défi"), style = MaterialTheme.typography.labelSmall, color = Neon.TextPrimary, maxLines = 1, softWrap = false)
            }
        } else {
            Icon(androidx.compose.material.icons.Icons.Filled.Star, contentDescription = null, tint = gold, modifier = Modifier.size(28.dp))
            Text(" " + tr("Défi"), style = MaterialTheme.typography.titleMedium, color = Neon.TextPrimary, maxLines = 1)
        }
    }
}

/** Lot F43, LP-47: under this width, the pack button shows its icon alone (its name and arrow no longer fit beside it). */
private val PACK_WORDS_MIN = 140.dp

/** LP-25: from this width to [PACK_WORDS_MIN], the pack's name goes whole under its icon (as « Défi » under its star). */
private val PACK_NAME_MIN = 44.dp

/** The smallest the pack's name gets under its icon (LP-PETITS: no text of the pages under 10 sp). */
private val PACK_NAME_SP = 10.sp

@Composable
private fun PackPicker(ui: PadLiveUi, actions: PadLiveActions, compact: Boolean = false, onPack: (String) -> Unit = {}) {
    var open by rememberSaveable { mutableStateOf(false) }
    val current = PadLive.pack(ui.pack)
    androidx.compose.foundation.layout.BoxWithConstraints {
        // Lot F43, LP-47: too narrow for its name (an empty box between « D » and « ? »), the button keeps its icon.
        val iconOnly = maxWidth < PACK_NAME_MIN
        val under = !iconOnly && maxWidth < PACK_WORDS_MIN
        Row(
            Modifier.heightIn(min = 52.dp).widthIn(min = if (compact) 80.dp else 120.dp).clip(RoundedCornerShape(14.dp)).background(Neon.Surface)
                .clickable(enabled = ui.busy == null, role = Role.Button) { open = true }
                // Lot F43, LP-47: the button says its pack (TalkBack, the bench) and wears the packs' icon, even squeezed.
                .semantics { contentDescription = current?.let { tr("Pack : %s", packName(it)) } ?: tr("Pack…") }
                .padding(start = if (iconOnly || under) 0.dp else 10.dp, end = if (iconOnly || under) 0.dp else 14.dp).testTag("padlive_pack"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = if (iconOnly || under) Arrangement.Center else Arrangement.spacedBy(6.dp),
        ) {
            val icon: @Composable () -> Unit = {
                Icon(
                    Icons.Filled.LibraryMusic, contentDescription = null, tint = Neon.TextSecondary,
                    modifier = Modifier.size(22.dp).testTag("padlive_pack_icon"),
                )
            }
            if (under) {
                androidx.compose.foundation.layout.Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    icon()
                    // One word stays on one line (in Japanese, its last letter went alone under it).
                    val name = current?.let { packName(it) } ?: tr("Pack…")
                    com.pocketstudio.ui.FitText(
                        name, style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 0.sp), color = Neon.TextPrimary, maxLines = if (' ' in name) 2 else 1,
                        min = PACK_NAME_SP,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    )
                }
            } else icon()
            if (!iconOnly && !under) {
                // LP-25: the name whole (two lines, then smaller) before anything is cut.
                com.pocketstudio.ui.FitText(
                    current?.let { if (compact) packName(it) else tr("Pack : %s", packName(it)) } ?: tr("Pack…"),
                    Modifier.weight(1f, fill = false), MaterialTheme.typography.titleMedium, color = Neon.TextPrimary, maxLines = 2,
                )
                Icon(Icons.Filled.ArrowDropDown, contentDescription = null, tint = Neon.TextSecondary)
            }
        }
        ScaledDropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            PadLive.PACKS.forEach { pack ->
                DropdownMenuItem(
                    text = { Text(packName(pack)) },
                    onClick = {
                        open = false
                        onPack(pack.id)
                        actions.choosePack(pack.id)
                    },
                    modifier = Modifier.testTag("padlive_pack_${pack.id}"),
                )
            }
        }
    }
}

/** What « Annuler » under the pads gives back: a pack's pads (T17-46: and the takes that left with the old ones), or a pad cleared. */
internal class UndoOffer(val pads: LivePads, val pack: String? = null, val takes: List<String> = emptyList(), val pad: Int? = null) {
    /** S-31-4: how long its line still has to be seen (it does not run while « Gros pads » hides it). */
    var left = PACK_UNDO_MS

    /** « Annuler » was touched: it leaves at once. */
    var taken = false

    /** Its line was seen long enough. */
    var over: () -> Unit = {}
}

/**
 * Lot F15, LP-46: a pack chosen, then the pads it brought. « Annuler » (one undo step) gives the pads of before back while
 * nothing else changed since: a failed pack (same pads after the wait), another edit, a tempo change or an undo end the offer.
 * T17-45: a pad cleared from its settings is offered back the same way.
 * C18-live-56: any other change since (an effect, a level) ends it too, when the project [song] is told.
 */
@androidx.compose.runtime.Stable
internal class PackUndo {
    private var asked: Pair<String, LivePads>? = null
    private var askedOver: Project? = null
    private var sawBusy = false
    private var tempo = 0.0
    private var since: Project? = null

    /** The pads as my own hand left them while the pack was made: one pad at a time, a pack brings them together (null: it came). */
    private var byHand: LivePads? = null

    /** T17-45: the settings of this pad just closed, over these pads: « Vider » closes them, then empties the pad. */
    var closed by mutableStateOf<Pair<Int, LivePads>?>(null)
        private set

    /** What « Annuler » gives back now (null: nothing). */
    var offered by mutableStateOf<UndoOffer?>(null)
        private set

    private fun offer(o: UndoOffer) {
        o.over = { if (offered === o) offered = null }
        offered = o
    }

    fun chose(pack: String, pads: LivePads, song: Project? = null) {
        // S-31-3: a pack touched while another one chosen is being made is not loaded: the first one keeps its offer.
        if (asked != null && sawBusy) return
        asked = pack to pads
        askedOver = song
        byHand = pads
        sawBusy = false
        offered = null
    }

    fun closing(pad: Int, pads: LivePads) {
        closed = pad to pads
    }

    /** The settings closed without « Vider ». */
    fun forgetClosed() {
        closed = null
    }

    fun follow(busy: Boolean, pads: LivePads, canUndo: Boolean, tempoBpm: Double, song: Project? = null) {
        val c = closed
        if (c != null && pads != c.second) {
            val cleared = pads == c.second.withAt(c.first, null)
            if (cleared && !canUndo) return
            closed = null
            if (cleared) {
                asked = null
                offer(UndoOffer(pads, pad = c.first))
                tempo = tempoBpm
                since = song?.undoKey()
                return
            }
        }
        val a = asked
        if (a != null) {
            val hand = byHand
            if (busy && hand != null && pads != hand) byHand = pads.takeIf { (0 until LivePads.ALL).count { i -> pads.at(i) != hand.at(i) } == 1 }
            if (busy) {
                sawBusy = true
                return
            }
            if (pads != a.second && canUndo && laid(a.first, pads, song)) {
                offer(UndoOffer(pads, pack = a.first, takes = takesGone(a.second, pads)))
                tempo = tempoBpm
                since = song?.undoKey()
                asked = null
            } else if (sawBusy) asked = null
            return
        }
        val o = offered ?: return
        if (busy || !canUndo || pads != o.pads || tempoBpm != tempo) {
            offered = null
            return
        }
        val now = song?.undoKey()
        if (sameStep(since, now)) since = now else offered = null
    }

    /**
     * C18-live-122: the pack really put its pads: its page took its name (with the sounds, in one step), or, that page
     * having had the same pack already (or no project told), the pads changed otherwise than by my hand.
     */
    private fun laid(pack: String, pads: LivePads, song: Project?): Boolean {
        val over = askedOver
        val named = if (song == null || over == null) null else over.padLive.shownPage.let { page ->
            (song.padLive.packOf(page) == pack).takeUnless { it && over.padLive.packOf(page) == pack }
        }
        return named ?: (pads != byHand)
    }

    /** « Annuler » taken, or its time over. S-31-4: an offer hidden meanwhile (« Gros pads ») stays for the time left to it. */
    fun drop() {
        asked = null
        if (offered?.let { !it.taken && it.left > 2 * UNDO_TICK_MS } == true) return
        offered = null
    }

    /** « Annuler » would undo something newer: the offer leaves, a pack still on its way keeps its own. */
    fun withdraw() {
        offered = null
    }
}

/**
 * C18-live-56: this project without what « Annuler » does not count as a step: what is only shown or chosen while
 * playing (scene, page, held effects' settings, loop, guide), and the pads and tempo, compared on their own. Two equal
 * keys: the next « Annuler » still takes back what the offer names.
 */
internal fun Project.undoKey(): Project = switchScene(0).copy(
    tempoBpm = Project().tempoBpm, tempoLead = null, live = LivePads(), livePadsPending = false, padLive = com.pocketstudio.model.PadLiveSet(),
    liveFx = com.pocketstudio.model.LiveFxSettings(), liveQuantum = 1, liveQuantumFine = 0, loopPart = false,
    guide = com.pocketstudio.model.guide.GuideState.EMPTY, songCuts = com.pocketstudio.model.SongCuts(), remix = remix.copy(seconds = 0.0),
)

/**
 * From one [undoKey] to the other, no undo step was made: they are the same, or the pads of a performance were written
 * on their track meanwhile, which comes a moment after it and is no step of its own (Project.withPadsTrack).
 */
internal fun sameStep(before: Project?, now: Project?): Boolean {
    if (before == now) return true
    if (before == null || now == null) return false
    val same = now.withoutPadsOnEmptyTracks(before)
    return same == before || padsTracksAdded(before, same)
}

/** S-91-10: no track could be added: the pads were written on one [before] had empty, given back here as it was. */
private fun Project.withoutPadsOnEmptyTracks(before: Project): Project = copy(
    audioTracks = audioTracks.map { t ->
        before.audioTracks.firstOrNull { it.id == t.id && t.isWithPadsOf(it) } ?: t
    },
    // S-91-11: its strip was made heard with them.
    mixer = mixer.copy(channels = mixer.channels.mapIndexed { i, c ->
        val was = before.mixer.channels.getOrNull(i)
        val pads = audioTracks.any { t -> com.pocketstudio.model.AudioTrack.mixerChannel(t.id) == i && before.audioTracks.any { it.id == t.id && t.isWithPadsOf(it) } }
        if (was != null && pads && c == was.audible()) was else c
    }),
)

/** This track is [was] with a take's pads added: playing on it, or waiting in « Prises » (S-20-8, over the pads of the take after); its eighth take gone, if any. */
private fun com.pocketstudio.model.AudioTrack.isWithPadsOf(was: com.pocketstudio.model.AudioTrack): Boolean {
    val heard = was.clip == null && clip != null
    val pads = (if (heard) clip else previous)?.takeIf { it.name == DefaultNames.PADS_LIVE } ?: return false
    return this == (if (heard) was.copy(clip = pads) else was.copy(previous = pads, older = was.otherTakes)).sanitized()
}

private fun padsTracksAdded(before: Project, now: Project): Boolean {
    val written = now.audioTracks.filter { t -> before.audioTracks.none { it.id == t.id } }.ifEmpty { return false }
    if (written.any { (it.clip ?: it.previous)?.name != DefaultNames.PADS_LIVE }) return false
    val strips = written.map { com.pocketstudio.model.AudioTrack.mixerChannel(it.id) }
    val without = now.mixer.channels.mapIndexed { i, c -> if (i in strips) before.mixer.channels.getOrNull(i) ?: c else c }
    return now.copy(audioTracks = now.audioTracks - written.toSet(), mixer = now.mixer.copy(channels = without)) == before
}

/** [reservedPages], with the project they were read from: what « Annuler » needs to know if something else changed. */
internal class ReservedPages(private val pages: Set<Int>, val song: Project) : Set<Int> by pages {
    override fun equals(other: Any?) = other is ReservedPages && other.song === song && other.pages == pages
    override fun hashCode() = pages.hashCode()
}

/** The project behind this screen (null: told without one, as the tests of the screen alone do). */
internal val PadLiveUi.song: Project? get() = (reserved as? ReservedPages)?.song

/** T17-46: the names of my takes (« Ma prise 1 ») that [before] had and [now] has no more. */
internal fun takesGone(before: LivePads, now: LivePads): List<String> {
    val kept = now.all.mapNotNull { it?.file }.toSet()
    return before.all.filterNotNull().filter { it.file !in kept && isTakeName(it.name) }.map { it.name }.distinct()
}

private val DIGITS = Regex("\\p{Nd}+")

private fun isTakeName(name: String): Boolean =
    DIGITS.findAll(name).mapNotNull { it.value.toIntOrNull() }.any { n -> name == tr("Ma prise %d", n) || name == "Ma prise $n" }

/**
 * T17-87: the pages of a « Live » project that hold nothing yet but fill themselves with their pack as soon as they are
 * shown (the rule of [PadLiveController.fillShownPage]): they are not said « vide ».
 */
internal fun reservedPages(p: Project): Set<Int> = ReservedPages(
    if (!p.padLive.home) emptySet()
    else (1 until PadLive.PAGE_NAMES.size).filter { page ->
        PadLive.filled(p.live, page) == 0 && p.padLive.packOf(page).isEmpty() && PadLive.FIRST_PACKS.getOrNull(page) != null
    }.toSet(),
    p,
)

/** Lot F15, LP-46: how long « Pads du pack … · Annuler » stays under the pads. */
internal const val PACK_UNDO_MS = 12_000L
private const val UNDO_TICK_MS = 500L

/** Lot F15, LP-46: « Pads du pack Techno · ↶ Annuler », under the pads; T17-45: « Pad A2 vidé · ↶ Annuler ». */
@Composable
internal fun PackUndoLine(offer: UndoOffer, close: (() -> Unit)? = null, undo: () -> Unit) {
    val name = if (offer.pad != null) "clear" else "pack"
    androidx.compose.runtime.LaunchedEffect(offer) {
        while (offer.left > 0) {
            kotlinx.coroutines.delay(UNDO_TICK_MS)
            offer.left -= UNDO_TICK_MS
        }
        offer.over()
    }
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(Neon.SurfaceHigh).padding(start = 12.dp)
            .testTag("padlive_${name}_offer"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        val pack = offer.pack.orEmpty().let { id -> PadLive.pack(id)?.let { packName(it) } ?: id }
        // Two names at most: the line keeps its two lines under the pads.
        val takes = offer.takes.take(2).joinToString(", ") + if (offer.takes.size > 2) " +${offer.takes.size - 2}" else ""
        com.pocketstudio.ui.FitText(
            when {
                offer.pad != null -> tr("Pad %s vidé", padName(offer.pad))
                offer.takes.isNotEmpty() -> tr("Pads du pack %1\$s · retiré aussi : %2\$s", pack, takes)
                else -> tr("Pads du pack %s", pack)
            },
            Modifier.weight(1f), MaterialTheme.typography.bodyMedium, color = Neon.TextPrimary, maxLines = 2,
        )
        androidx.compose.material3.TextButton(onClick = { offer.taken = true; undo() }, modifier = Modifier.heightIn(min = 48.dp).testTag("padlive_${name}_undo")) {
            Icon(Icons.AutoMirrored.Filled.Undo, contentDescription = null, tint = Neon.Amber, modifier = Modifier.size(18.dp))
            Text(" " + tr("Annuler"), maxLines = 1, fontWeight = FontWeight.Bold, color = Neon.Amber)
        }
        if (close != null) androidx.compose.material3.IconButton(onClick = close, modifier = Modifier.size(44.dp).testTag("padlive_${name}_close")) {
            Icon(Icons.Filled.Close, contentDescription = tr("Fermer"), tint = Neon.TextSecondary, modifier = Modifier.size(18.dp))
        }
    }
}

/**
 * Lot F15, LP-39: what the next undo step erases when it is a take just made (a Live perf, a take put on a pad or in a
 * brick); null otherwise. Another change after the take (pads, tempo, C18-live-56: anything else undone in a step) or
 * nothing left to undo ends it: Annuler then undoes that change as before.
 */
@androidx.compose.runtime.Stable
internal class TakeUndo {
    var what by mutableStateOf<String?>(null)
        private set

    /** A take just left its sheet: its place (a pad, a brick) is on its way. */
    var placing by mutableStateOf(false)
        private set
    private var placingFrom: LivePads? = null
    private var pads: LivePads? = null
    private var tempo = 0.0
    private var since: Project? = null
    private var wasTakeDone = false

    /** C18-live-120: a song as seen here: its seconds, its parts when told. */
    private class Seen(val seconds: Int, val parts: List<Any>?)

    /** The song while no performance is just kept, and the other one it followed. */
    private var seen: Seen? = null
    private var seenBefore: Seen? = null
    private var wasDone = false

    fun follow(ui: PadLiveUi) {
        val done = ui.played is PlayedTakeUi.Done
        when {
            ui.takeDone && !wasTakeDone -> {
                val own = lastPerfSeconds(ui)
                note(tr("Annuler efface ta perf (%s) du morceau.", "%d:%02d".format(own / 60, own % 60)), ui)
                lastTold = since?.let { it to own }
            }
            // The brick comes in the same frame as the end of the sheet (placeInBrick): checked first.
            (wasDone || placing) && ui.message == tr("Ta prise est dans une brique du Live (Plus › Briques).") -> {
                stopPlacing()
                note(tr("Annuler retire ta prise de sa brique du Live."), ui)
            }
            // Only a sheet closed on Ready awaits a place: re-armed (Armed), nothing is placed.
            wasDone && !done -> {
                placing = ui.played == PlayedTakeUi.Ready
                placingFrom = ui.pads.takeIf { placing }
            }
            placing && ui.pads != placingFrom && ui.canUndo -> {
                // A take fills one pad; more changed pads (a pack) are not the take.
                val changed = (0 until LivePads.ALL).filter { ui.pads.at(it) != placingFrom?.at(it) }
                val pad = changed.singleOrNull()?.takeIf { ui.pads.at(it) != null }
                stopPlacing()
                if (pad != null) note(tr("Annuler retire ta prise du pad %s.", PadLive.PAGE_NAMES[PadLive.pageOf(pad)] + (pad % PadLive.PAGE_SIZE + 1)), ui)
                else clear()
            }
            what != null && (ui.pads != pads || ui.tempoBpm != tempo || !ui.canUndo) -> clear()
            what != null -> ui.song?.undoKey().let { now -> if (sameStep(since, now)) since = now else clear() }
        }
        if (!ui.takeDone) {
            val now = Seen(ui.perfSeconds, ui.song?.song)
            if (seen?.seconds != now.seconds || seen?.parts != now.parts) seenBefore = seen
            seen = now
        }
        wasTakeDone = ui.takeDone
        wasDone = done
    }

    /** C18-live-120: what « Annuler » erases: the performance's own part when it went after the song, all of it when it replaced it. */
    private fun lastPerfSeconds(ui: PadLiveUi): Int {
        val now = ui.song?.song
        // The song may be seen written a moment before its performance is said kept: the one before that, then.
        val before = (if (now != null && seen?.parts == now) seenBefore else seen)
            // Pad Live opened again on a performance already kept: the length told then.
            // S-50-4: found again after the app was started again, nothing was told yet: its own parts.
            ?: return lastTold?.takeIf { sameStep(it.first, ui.song?.undoKey()) }?.second ?: ui.takeSeconds.takeIf { it > 0 } ?: ui.perfSeconds
        val parts = before.parts
        val after = parts == null || now == null || now.size > parts.size && now.subList(0, parts.size) == parts
        // Its own parts, counted alone: two lengths each cut to the second would be one second off.
        if (after && parts != null && now != null) return perfSeconds(ui.song!!.let { it.copy(song = now.subList(parts.size, now.size)) })
        return (ui.perfSeconds - before.seconds).takeIf { after && it > 0 } ?: ui.perfSeconds
    }

    private fun note(said: String, ui: PadLiveUi) {
        what = said
        pads = ui.pads
        tempo = ui.tempoBpm
        since = ui.song?.undoKey()
    }

    fun stopPlacing() {
        placing = false
        placingFrom = null
    }

    private companion object {
        /** The last performance told, and its own seconds: kept when Pad Live closes, its screen's memory does not live on. */
        var lastTold: Pair<Project, Int>? = null
    }

    fun clear() {
        what = null
        pads = null
    }
}

/** Lot F15, LP-39: how long a take's place (its pad, its brick) is awaited once its sheet closed. */
internal const val TAKE_PLACING_MS = 10_000L

/** Lot F15, LP-39: « Annuler ta prise ? », what goes, « Oui, annuler » / « Garder ». */
@Composable
internal fun TakeUndoDialog(what: String, yes: () -> Unit, keep: () -> Unit) {
    com.pocketstudio.ui.ScaledAlertDialog(
        onDismissRequest = keep,
        modifier = Modifier.testTag("padlive_undo_confirm"),
        title = { Text(tr("Annuler ta prise ?")) },
        text = { Text(what, modifier = Modifier.testTag("padlive_undo_what")) },
        confirmButton = {
            androidx.compose.material3.TextButton(onClick = yes, modifier = Modifier.heightIn(min = 48.dp).testTag("padlive_undo_yes")) {
                Text(tr("Oui, annuler"), color = Neon.Amber, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            androidx.compose.material3.TextButton(onClick = keep, modifier = Modifier.heightIn(min = 48.dp).testTag("padlive_undo_keep")) {
                Text(tr("Garder"))
            }
        },
    )
}
