package com.pocketstudio.app.guide

import androidx.compose.ui.unit.sp
import com.pocketstudio.model.i18n.upperShown
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.semantics.getOrNull
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layoutId
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import com.pocketstudio.app.learn.LocalLearn
import com.pocketstudio.app.learn.spot
import com.pocketstudio.model.guide.GuideStages
import com.pocketstudio.model.guide.GuideStatus
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.model.i18n.trCount
import com.pocketstudio.model.learn.SoundGlossary
import com.pocketstudio.ui.NeonCard
import com.pocketstudio.ui.fadingVerticalEdges
import androidx.compose.foundation.relocation.bringIntoViewRequester
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import com.pocketstudio.ui.Neon

/** What the Guide's bar and panel do (each one a call of [GuideViewModel], [GuideListen] or the app's navigation). */
class GuidePanelActions(
    /** Opens or folds the panel. */
    val toggle: () -> Unit = {},
    /** Option [option] of card [card]: applied, or its screen opened (« Voir le réglage »). */
    val apply: (card: String, option: String) -> Unit = { _, _ -> },
    /** « Voir le réglage »: option [option] of card [card] opens its screen; the card stays the one shown. */
    val open: (card: String, option: String) -> Unit = apply,
    /** « Retirer » or « Le remettre » in « Voilà ce que j'ai mis »: applied; the list stays open (T18-16, V2-119). */
    val toggleEffect: (card: String, option: String) -> Unit = apply,
    /** ▶ of an option: heard without then with it. */
    val listen: (card: String, option: String) -> Unit = { _, _ -> },
    val later: (card: String) -> Unit = {},
    val skip: (card: String) -> Unit = {},
    /** « Ne plus proposer »: refused for good, remembered in the project. */
    val refuse: (card: String) -> Unit = {},
    /** « Annuler mon choix ». */
    val undo: (card: String) -> Unit = {},
    /** A card of the plan shown (null: back to the next one). */
    val select: (card: String?) -> Unit = {},
    val dismissNotice: () -> Unit = {},
    /** G3: « La fiche de la piste » of track (its Guide key). */
    val sheet: (track: String) -> Unit = {},
    /** G4: a card of the levels shows: the song is measured (when the music is stopped). */
    val measure: () -> Unit = {},
    /** G4: another reference to compare with (« À côté d'un morceau que tu aimes »). */
    val pickReference: () -> Unit = {},
    /** G5 review: the « Sans / Avec » stops (a word's example starts: one sound at a time). */
    val stopListen: () -> Unit = {},
    /** « ▶ Écouter seul » of card [card]: its sound alone, in a loop (again: it stops). */
    val listenAlone: (card: String) -> Unit = {},
    /** The card heard alone keeps « Écouter seul » going while it shows (the returned call lets go). */
    val holdAlone: () -> (() -> Unit) = { {} },
)

/** The symbol of a card's status in the plan (« faite ✓, sautée ⟶, à revoir ↺ »). */
fun guideMark(status: GuideStatus): String = when (status) {
    GuideStatus.DONE, GuideStatus.DONE_ELSEWHERE -> "✓"
    GuideStatus.SKIPPED -> "⟶"
    GuideStatus.LATER -> "↺"
    GuideStatus.TODO -> "○"
}

/**
 * Where the Guide is, in a few words: the card to do (« la basse au Drop 2 »), an alert, or all done.
 * Remix testers (Sarah, Mehdi): « Étape 6/26 » became « Étape 7/26 » on the same card when another one
 * got done elsewhere (a share, a sound changed): it read as the Guide moving by itself, and 26 steps
 * scared a beginner. The bar shows the card; the % next to it is the one progress count.
 */
fun guideStepLine(ui: GuideUi): String {
    val next = ui.next
    return when {
        // F56, DIALOG-10: written in another language (the new one is on its way): no step meanwhile.
        ui.loading || ui.lang != com.pocketstudio.model.i18n.I18n.lang -> ""
        next == null -> tr("Tout est fait")
        next.alert || ui.step == 0 -> tr("À corriger : %s", next.title)
        else -> next.title
    }
}

/** The line of the open panel's bar: the card under it ([shown]) when that is not the next step (V2-321), else [guideStepLine]. */
private fun openStepLine(ui: GuideUi, shown: GuideCardUi?): String = when {
    shown == null || shown.id == ui.next?.id || ui.loading || ui.lang != com.pocketstudio.model.i18n.I18n.lang -> guideStepLine(ui)
    shown.alert -> tr("À corriger : %s", shown.title)
    else -> shown.title
}

/** N-t17petits-1: how far the song is, as shown: never a hundred per cent while a card is left to decide. */
private val GuideUi.shownPercent: Int get() = if (toDecide > 0) percent.coerceAtMost(99) else percent

/**
 * The Guide's bar (docs/PLAN-GUIDE.md §3.1), right above the spaces on every screen where the song
 * is made: « 🧭 Guide · Étape 12/34 : la basse au Drop 2 ». A touch opens the panel (the bar is
 * then its title), another folds it. Never over what is edited: it takes its own line. [shown]: the open panel's card.
 */
@Composable
fun GuideBar(ui: GuideUi, open: Boolean, toggle: () -> Unit, modifier: Modifier = Modifier, shown: GuideCardUi? = null) {
    val line = openStepLine(ui, shown)
    val said = if (open) tr("Replier le Guide") else tr("Ouvrir le Guide")
    Row(
        modifier.fillMaxWidth()
            .background(lerp(Neon.Background, Color.Black, 0.1f))
            .drawBehind { drawLine(Color.White.copy(alpha = 0.08f), Offset(0f, 0f), Offset(size.width, 0f), 1f) }
            .clickable(role = Role.Button, onClickLabel = said, onClick = toggle)
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal))
            .heightIn(min = 48.dp)
            .padding(start = 12.dp, end = 8.dp)
            .semantics { stateDescription = if (open) tr("ouvert") else tr("replié") }
            .spot("guide_bar", tr("Le Guide : où en est ton morceau"))
            .testTag("guide_bar"),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(Icons.Filled.Explore, contentDescription = null, tint = Neon.Cyan, modifier = Modifier.size(20.dp))
        Text(
            tr("Guide"), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = Neon.Cyan, maxLines = 1,
            modifier = Modifier.padding(start = 6.dp),
        )
        Text(
            if (line.isEmpty()) "" else " · $line", style = MaterialTheme.typography.bodyMedium, color = Neon.TextPrimary,
            // Tour 7, lot 3, D4 (pt-BR at 200 %: « Crie uma batida… »): folded, the whole step when open.
            // Tour 10, MISC-06: the folded banner holds on one line (ellipsis), so it never pushes the screen down.
            maxLines = if (open) Int.MAX_VALUE else 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f).testTag("guide_bar_step"),
        )
        if (!ui.loading && ui.total > 0) {
            Text(
                "${ui.shownPercent} %", style = MaterialTheme.typography.labelMedium, color = Neon.TextSecondary, maxLines = 1,
                modifier = Modifier.padding(horizontal = 6.dp),
            )
        }
        Icon(if (open) Icons.Filled.ExpandMore else Icons.Filled.ExpandLess, contentDescription = null, tint = Neon.TextSecondary, modifier = Modifier.size(22.dp))
    }
}

/**
 * Tour 5, chantier 4 (audit G6: « la ligne du Guide repliée en pastille quand barre + Guide ne tiennent pas »): the folded
 * Guide as a pill in the thumb's bar, on a wide but short screen (the Tab A11 upright at 130 %), its line's 48 dp to the
 * page. A touch opens the panel, as the bar's does; what it says is the bar's, for TalkBack too.
 */
@Composable
fun GuidePill(ui: GuideUi, toggle: () -> Unit, modifier: Modifier = Modifier) {
    val line = guideStepLine(ui)
    // As the thumb's bar's other buttons: its icon over its words, whole (« Guide 34 % »).
    androidx.compose.foundation.layout.Column(
        modifier.heightIn(min = 48.dp).clip(RoundedCornerShape(12.dp))
            .clickable(role = Role.Button, onClickLabel = tr("Ouvrir le Guide"), onClick = toggle)
            .semantics {
                stateDescription = tr("replié")
                contentDescription = tr("Guide") + (if (line.isEmpty()) "" else " · $line")
            }
            .padding(horizontal = 4.dp)
            .spot("guide_bar", tr("Le Guide : où en est ton morceau"))
            .testTag("guide_bar"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center,
    ) {
        Icon(Icons.Filled.Explore, contentDescription = null, tint = Neon.Cyan, modifier = Modifier.size(22.dp))
        Text(
            tr("Guide") + (if (!ui.loading && ui.total > 0) " ${ui.shownPercent} %" else ""),
            fontSize = 11.sp, lineHeight = 12.sp, fontWeight = FontWeight.Bold, color = Neon.Cyan, maxLines = 1, softWrap = false,
        )
    }
}

/**
 * The Guide's panel (§3.1): its bar on top, then « Où on en est » (the song, its progress, and the
 * three lines that welcome a return), the card (the next decision, or the one picked in the plan)
 * and the plan, folded by stage; in the Mode simple, the other stages under « Aller plus loin ».
 * [height]: about a third of the screen on a phone (40 %), half on a tablet or lying down; it scrolls inside. Nothing in it
 * is modal: the music and the screen above go on.
 */
@Composable
fun GuidePanel(
    ui: GuideUi,
    selected: String?,
    listen: GuideListenUi?,
    notice: String?,
    actions: GuidePanelActions,
    /** Null: as high as [modifier] lets it (lying down, on the side of the screen). */
    height: Dp?,
    modifier: Modifier = Modifier,
    /** G4: the reference's file name, when one is picked. */
    reference: String? = null,
    /** The card whose sound is heard alone (« Écouter seul »), if any. */
    aloneCard: String? = null,
    /** The phone's « Supprimer les animations »: the window's edge stays still. */
    reducedMotion: Boolean = com.pocketstudio.app.onboarding.animationsOff(androidx.compose.ui.platform.LocalContext.current),
) {
    val scroll = rememberScrollState()
    // Tour 6, G1: « ↓ La suite » adds its own line to the panel while the card goes on below (the card's choices keep the
    // room they had: GuideJourneyTest's budget). L31-GUIDE-1, SEA-62: so do the card's small actions, on a line of their own
    // under the scroll (in one pass: the card does not move under a finger when they come).
    // The window's edge beats softly (a double heartbeat), drawn only: the panel is not recomposed for it.
    val beat = rememberGuideBeat(animated = !reducedMotion)
    // V2-385: the card being read (the panel scrolled down it) stays when the song read again puts another one first,
    // until it is decided, put off or no longer the alert it was: going down to the card does not change the step.
    var held by remember { mutableStateOf<GuideCardUi?>(null) }
    val kept = held?.let { h -> ui.cards[h.id]?.takeIf { !it.status.settled && it.status != GuideStatus.LATER && (!h.alert || it.alert) } }
    val shown = if (ui.loading) null else selected?.let { ui.cards[it] } ?: kept ?: ui.alerts.firstOrNull() ?: ui.next
    ReadNoticeGoes(notice, actions.dismissNotice)
    // S-08-1: in large text on a low screen the ways out alone took the card's room, then the page's: they go with the
    // card, in the scroll, and the panel keeps the height it was given.
    val tight = androidx.compose.ui.platform.LocalDensity.current.fontScale > LARGE_TEXT &&
        (if (height != null) height < SHORT_PANEL else androidx.compose.ui.platform.LocalConfiguration.current.screenHeightDp < LOW_SCREEN)
    // V2-407: where the card and the window it scrolls in are.
    val cardAt = remember { arrayOfNulls<androidx.compose.ui.layout.LayoutCoordinates>(2) }
    // Upright on a wide screen only (a tablet): on a phone that line wraps and takes the room of the card's own choices
    // (Tour7GuideTargetInPanelTest); the panels' heights do not tell them apart (a 360 dp phone gets 264 dp, the 8-inch
    // tablet at 130 % 261 dp).
    val actionsApart = height != null && androidx.compose.ui.platform.LocalConfiguration.current.screenWidthDp >= ACTIONS_APART_FROM_WIDTH
    // Tour 12, T12-19 (ar: « ↓ La suite » scrolled the card while the page above went on, cut by the panel): the line
    // stands for the page's rest too, and shows it first. Read every so often while the panel is open (the page scrolls
    // under a finger or changes without the panel moving), and right after each touch.
    val view = androidx.compose.ui.platform.LocalView.current
    // The panel is the line « ↓ La suite » higher while it shows: its top is read as if the line showed, or a scroll
    // just above the panel would count as cut once the line goes and not once it shows (the line came and went, nl 130 %).
    val panelTop = remember { floatArrayOf(Float.NaN) }
    val signShown = remember { booleanArrayOf(false) }
    val signPx = with(androidx.compose.ui.platform.LocalDensity.current) { MORE_BELOW_HEIGHT.toPx() }
    var pageMore by remember { mutableStateOf(false) }
    androidx.compose.runtime.LaunchedEffect(Unit) {
        while (true) {
            val more = pageGoingOn(view, panelTop[0]) != null
            if (more != pageMore) pageMore = more
            kotlinx.coroutines.delay(PAGE_READ_MS)
        }
    }
    androidx.compose.ui.layout.Layout(
        modifier = (if (height != null) modifier.fillMaxWidth() else modifier).background(Neon.Background).guideEdge(beat, Neon.Cyan)
            .onGloballyPositioned { // Lying down the panel stands beside the page: nothing of it goes on under the panel.
                panelTop[0] = if (height != null) it.boundsInRoot().top - (if (signShown[0]) 0f else signPx) else Float.NaN
            }
            .testTag("guide_panel"),
        content = {
        GuideBar(ui, open = true, toggle = actions.toggle, shown = shown)
        // Another card shown (decided, picked in the plan): back to the top, where the card is.
        androidx.compose.runtime.LaunchedEffect(shown?.id, selected) {
            held = null
            launch { scroll.animateScrollTo(0) }.join()
            // A card picked in the plan is held by the pick itself.
            if (selected == null && shown != null) {
                androidx.compose.runtime.snapshotFlow { scroll.value }.first { it > 0 }
                held = shown
            }
        }
        Box(Modifier.fillMaxWidth().onGloballyPositioned { cardAt[0] = it }.layoutId(SCROLL_ID), contentAlignment = Alignment.TopCenter) {
            Column(
                // Tour 6, G1 (seat F a #23: the card's own buttons cut at the panel's edge, no sign of more): the edge
                // where more waits fades, and the line « ↓ La suite » under it brings it up.
                Modifier.widthIn(max = 720.dp).fillMaxWidth().fillMaxHeight().fadingVerticalEdges(scroll).verticalScroll(scroll)
                    .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal))
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                if (notice != null) NoticeLine(notice, actions.dismissNotice)
                if (ui.loading) {
                    Text(tr("Le Guide lit ton morceau…"), color = Neon.TextSecondary, modifier = Modifier.testTag("guide_loading").semantics { liveRegion = LiveRegionMode.Polite })
                } else {
                    PanelBody(
                        ui, selected, shown, listen, actions, reference, aloneCard, footer = !actionsApart,
                        waysOut = tight && !actionsApart, cardPlace = { cardAt[1] = it },
                    )
                }
                Spacer(Modifier.height(8.dp))
            }
        }
        // A line of its own under the card, never over it (a sign drawn over the card's edge took the touches meant for
        // the buttons under it); the panel is that line higher while it shows: the card keeps its room.
        signShown[0] = scroll.canScrollForward || pageMore
        if (signShown[0]) {
            val scope = androidx.compose.runtime.rememberCoroutineScope()
            // REV-L1042: while the page goes on too, « ↓ La suite » moves the page first (T12-19) and the card's choices
            // stayed under the fold, touch after touch: the card then has its own line beside it, that says what is there.
            val cardGoesOn = pageMore && scroll.canScrollForward && shown != null && (shown.options.isNotEmpty() || shown.sheet != null)
            val toTheCard = scroll.canScrollBackward || shown?.options.isNullOrEmpty()
            MoreBelow(
                // Once the card moved, its choices may be above: the line names the card, no longer the choices.
                cardWords = if (toTheCard) tr("La carte") else tr("Les choix"),
                toCard = if (cardGoesOn) ({
                    scope.launch {
                        // V2-407: « La carte » brings the card's top up at once when it is still under the page's words.
                        val (window, card) = cardAt
                        val down = if (toTheCard && window?.isAttached == true && card?.isAttached == true) card.positionInRoot().y - window.positionInRoot().y else 0f
                        scroll.animateScrollBy(if (down > 1f) down else scroll.viewportSize * MORE_BELOW_SHARE)
                    }
                }) else null,
            ) {
                scope.launch {
                    // The page first (most of its height in sight further), then the card: most of a panel's height
                    // further, what was cut at the edge comes up whole, the last line read stays in sight.
                    val page = pageGoingOn(view, panelTop[0])
                    val byPage = page?.config?.getOrNull(androidx.compose.ui.semantics.SemanticsActions.ScrollBy)?.action
                    if (page == null || byPage?.invoke(0f, page.boundsInRoot.height * MORE_BELOW_SHARE) != true) {
                        scroll.animateScrollBy(scroll.viewportSize * MORE_BELOW_SHARE)
                    }
                    kotlinx.coroutines.delay(MORE_BELOW_SETTLE_MS)
                    pageMore = pageGoingOn(view, panelTop[0]) != null
                }
            }
        }
        if (shown != null && actionsApart) {
            val picked = selected != null && shown.id != (ui.alerts.firstOrNull() ?: ui.next)?.id
            CardActions(
                shown, picked, actions,
                Modifier.widthIn(max = 720.dp).fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal))
                    .padding(horizontal = 12.dp).padding(bottom = 2.dp).testTag("guide_card_actions"),
            )
        } else if (shown != null && !tight) {
            WaysOut(
                shown, actions,
                Modifier.widthIn(max = 720.dp).fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal))
                    .padding(horizontal = 12.dp).layoutId(WAYS_OUT_ID).testTag("guide_ways_out"),
            )
        }
        },
    ) { measurables, constraints ->
        val loose = constraints.copy(minWidth = 0, minHeight = 0)
        val outside = measurables.filter { it.layoutId != SCROLL_ID }
        val others = outside.map { it.measure(loose) }
        val fixed = others.sumOf { it.height }
        val bar = others.firstOrNull()?.height ?: 0
        val room = if (constraints.hasBoundedHeight) constraints.maxHeight - fixed else Int.MAX_VALUE
        // C18T-08: the ways out's line comes from the panel's growth and from the card, in a share that follows the screen:
        // a low one takes it all from the card (the page above was left a 30 dp slit), a tall one nothing; on a 780 dp phone
        // the mix's faders stay whole above the panel (Coquille7GuideOnMixTest).
        val line = outside.indexOfFirst { it.layoutId == WAYS_OUT_ID }.let { if (it < 0) 0 else others[it].height }
        val ways = if (height == null) 0 else (line * ((TALL_PANEL - height) / (TALL_PANEL - SHORT_PANEL)).coerceIn(0f, 1f)).toInt()
        // In large text the ways out alone would take nearly all of it: the card keeps [CARD_MIN], the panel grows by what is
        // missing; without them (the song being read) the panel is as low as asked.
        val wanted = if (height != null) (height.roundToPx() - bar - ways).coerceAtLeast(if (line > 0) CARD_MIN.roundToPx() else 0) else room
        val scroll = measurables.first { it.layoutId == SCROLL_ID }
        // Unbounded and no height asked (never so today): the scroll part takes its own height rather than an infinite one.
        val scrollHeight = if (wanted == Int.MAX_VALUE) scroll.maxIntrinsicHeight(constraints.maxWidth)
        else wanted.coerceAtMost(room).coerceAtLeast(0)
        val box = scroll.measure(loose.copy(minHeight = scrollHeight, maxHeight = scrollHeight))
        val width = constraints.maxWidth
        layout(width, (fixed + scrollHeight).coerceIn(constraints.minHeight, constraints.maxHeight)) {
            var y = 0
            others.firstOrNull()?.let { it.placeRelative((width - it.width) / 2, 0); y = it.height }
            box.placeRelative((width - box.width) / 2, y)
            y += box.height
            others.drop(1).forEach { it.placeRelative((width - it.width) / 2, y); y += it.height }
        }
    }
}

/**
 * S-56-5: a message of the Guide shown in the open panel is read: it does not wait for the next time the Guide opens. The
 * panel closed by a screen turned or built again is not the user's: the message stays.
 */
@Composable
private fun ReadNoticeGoes(notice: String?, dismiss: () -> Unit) {
    val now = androidx.compose.runtime.rememberUpdatedState(notice to dismiss)
    val context = androidx.compose.ui.platform.LocalContext.current
    androidx.compose.runtime.DisposableEffect(Unit) {
        val upright = context.resources.configuration.orientation
        onDispose {
            val activity = generateSequence(context) { (it as? android.content.ContextWrapper)?.baseContext }.filterIsInstance<android.app.Activity>().firstOrNull()
            val turned = activity?.isChangingConfigurations == true || context.resources.configuration.orientation != upright
            val (read, gone) = now.value
            if (read != null && !turned) gone()
        }
    }
}

/** The layout id of the panel's scrolled part (the rest keeps its own height). */
private const val SCROLL_ID = "guide_scroll"

/** The layout id of a phone's line [WaysOut]. */
private const val WAYS_OUT_ID = "guide_ways_out"

/** A panel lower than this stands on a low screen (AppRoot's guidePanelHeightDp: 200 dp on 600 dp, 264 dp on a 780 dp phone). */
private val SHORT_PANEL = 240.dp

/** A panel this high stands on a tall screen: its ways out take nothing from the card. */
private val TALL_PANEL = 330.dp

/** A text larger than this is « large » (S-08-1). */
private const val LARGE_TEXT = 1.3f

/** A screen lower than this (dp) is low for a panel as high as it (lying down). */
private const val LOW_SCREEN = 480

/** The least height a card is read and scrolled in: two lines of a text 200 % and its margins. */
private val CARD_MIN = 100.dp

/** The screen's width (dp) from which the card's small actions stand on their own line under the scroll (SEA-62). */
private const val ACTIONS_APART_FROM_WIDTH = 440

/** How much of the panel's height « ↓ La suite » scrolls. */
private const val MORE_BELOW_SHARE = 0.7f

/** How often the open panel reads whether the page above goes on under it (ms). */
private const val PAGE_READ_MS = 400L

/** How long « ↓ La suite » lets the page's scroll settle before it reads whether more is left (ms). */
private const val MORE_BELOW_SETTLE_MS = 450L

/**
 * T12-19: the page's own vertical scroll above the Guide's panel (its biggest), when it goes on below; null else, or
 * when [panelTop] is unknown (the panel lying down beside the page). Read in the window's semantics, the way TalkBack
 * reaches every screen's scroll: the panel does not know the screens' own scroll states.
 */
private fun pageGoingOn(view: android.view.View, panelTop: Float): androidx.compose.ui.semantics.SemanticsNode? {
    if (panelTop.isNaN()) return null
    val root = (view as? androidx.compose.ui.node.RootForTest)?.semanticsOwner?.unmergedRootSemanticsNode ?: return null
    var best: androidx.compose.ui.semantics.SemanticsNode? = null
    var bestArea = 0f
    fun walk(node: androidx.compose.ui.semantics.SemanticsNode) {
        val config = node.config
        if (config.getOrNull(androidx.compose.ui.semantics.SemanticsProperties.TestTag) == "guide_panel") return
        val bounds = node.boundsInRoot
        if (bounds.top >= panelTop) return
        // Only a scroll the panel cuts (it reaches the panel's top): not a card shown whole above it.
        val range = config.getOrNull(androidx.compose.ui.semantics.SemanticsProperties.VerticalScrollAxisRange)
        if (range != null && config.getOrNull(androidx.compose.ui.semantics.SemanticsActions.ScrollBy) != null &&
            range.value() < range.maxValue() - 1f && bounds.height > 0f && bounds.bottom >= panelTop - 2f &&
            bounds.width * bounds.height > bestArea
        ) {
            best = node
            bestArea = bounds.width * bounds.height
        }
        node.children.forEach { walk(it) }
    }
    walk(root)
    return best
}

/** The height of the line « ↓ La suite ». */
private val MORE_BELOW_HEIGHT = 40.dp

/**
 * « ↓ La suite », the last line of the Guide's panel while its card goes on below (tour 6, G1): a beginner saw
 * buttons cut in half and did not know the panel scrolled. A touch brings the rest up; it goes at the card's end.
 * [toCard] (REV-L1042): « ↓ Les choix » ([cardWords]) beside it, the card's own rest, while [onClick] moves the page above.
 */
@Composable
private fun MoreBelow(cardWords: String, toCard: (() -> Unit)?, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().background(lerp(Neon.Background, Color.Black, 0.1f)).height(MORE_BELOW_HEIGHT)) {
        MoreBelowSign(tr("La suite"), "guide_more_below", Modifier.weight(1f), onClick)
        if (toCard != null) {
            Box(Modifier.padding(vertical = 10.dp).width(1.dp).fillMaxHeight().background(Neon.Outline.copy(alpha = 0.6f)))
            MoreBelowSign(cardWords, "guide_card_below", Modifier.weight(1f), toCard)
        }
    }
}

@Composable
private fun MoreBelowSign(words: String, tag: String, modifier: Modifier, onClick: () -> Unit) {
    Box(
        modifier.fillMaxHeight().clickable(role = Role.Button, onClick = onClick).testTag(tag)
            // Its own words say what it does, like the share sheet's « ↓ La suite »: no « ? » to add (ScreenScanTest, HELP).
            .semantics { set(com.pocketstudio.ui.HelpAbout, listOf(tag)) }
            .padding(horizontal = 4.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text("↓ $words", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = Neon.Cyan, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun PanelBody(
    ui: GuideUi, selected: String?, shown: GuideCardUi?, listen: GuideListenUi?, actions: GuidePanelActions, reference: String?, aloneCard: String?, footer: Boolean,
    /** S-08-1: the card's ways out right under it, in the scroll. */
    waysOut: Boolean,
    /** Where the card is, for « ↓ La carte ». */
    cardPlace: (androidx.compose.ui.layout.LayoutCoordinates) -> Unit,
) {
                // The bar says the step and how far; « Où on en est » in full comes first only to welcome a
                // return after days, else under the card (the decision stays in sight on a phone).
                if (ui.back) WhereWeAre(ui)
                if (shown != null) {
                    val picked = selected != null && shown.id != (ui.alerts.firstOrNull() ?: ui.next)?.id
                    // G4: a card of the levels needs the song's measures (each track alone, mono, phone).
                    androidx.compose.runtime.LaunchedEffect(shown.id, ui.measured) { if (shown.stage == 6 && !ui.measured) actions.measure() }
                    Box(Modifier.fillMaxWidth().onGloballyPositioned(cardPlace)) {
                        GuideCard(shown, listen, actions, picked = picked, measuring = ui.measuring, reference = reference, alone = aloneCard == shown.id, footer = footer)
                    }
                    if (waysOut) WaysOut(shown, actions, Modifier.fillMaxWidth().testTag("guide_ways_out"))
                } else {
                    Text(ui.summary.firstOrNull() ?: tr("Tout est fait"), style = MaterialTheme.typography.titleMedium, modifier = Modifier.testTag("guide_all_done"))
                }
                if (!ui.back) WhereWeAre(ui)
                GuidePlan(ui.plan, shown?.id, actions.select, tag = "guide_plan")
                if (ui.further.isNotEmpty()) FurtherPlan(ui.further, shown?.id, actions.select)
}

/** A thing the Guide could not do, and why, in a line that goes with ✕. */
@Composable
private fun NoticeLine(text: String, dismiss: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(Neon.Amber.copy(alpha = 0.18f)).border(1.dp, Neon.Amber, RoundedCornerShape(10.dp))
            .padding(start = 10.dp).testTag("guide_notice")
            // Audit final (22): TalkBack reads what the Guide could not do when it shows.
            .semantics { liveRegion = LiveRegionMode.Polite },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(text, style = MaterialTheme.typography.bodyLarge, color = Neon.TextPrimary, modifier = Modifier.weight(1f).padding(vertical = 8.dp))
        Box(
            Modifier.size(48.dp).clickable(role = Role.Button, onClickLabel = tr("Fermer"), onClick = dismiss).testTag("guide_notice_close"),
            contentAlignment = Alignment.Center,
        ) { Text("✕", color = Neon.TextSecondary) }
    }
}

/**
 * « Où on en est » (§3.1, §3.6): the song in a line, how far it is, and the three lines (« Tu en
 * étais à… », « Fait : … », « Reste : … ») folded under it; open by themselves when the Guide comes
 * back after a day or more.
 */
@Composable
private fun WhereWeAre(ui: GuideUi) {
    var open by rememberSaveable(ui.back) { mutableStateOf(ui.back) }
    Column(Modifier.fillMaxWidth().testTag("guide_where"), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        // One line: how far the song is; a touch says the rest (the card stays in sight under it).
        Row(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp))
                .clickable(role = Role.Button, onClickLabel = if (open) tr("Replier") else tr("Où on en est")) { open = !open }
                .heightIn(min = 48.dp).padding(horizontal = 4.dp).testTag("guide_where_toggle"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(tr("Où on en est"), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = Neon.Cyan, maxLines = 1)
            Box(Modifier.weight(1f)) { Progress(ui.shownPercent) }
            Text(
                tr("%d à décider", ui.toDecide), style = MaterialTheme.typography.labelMedium, color = Neon.TextSecondary,
                maxLines = 1, modifier = Modifier.testTag("guide_progress"),
            )
            Icon(if (open) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore, contentDescription = null, tint = Neon.TextSecondary, modifier = Modifier.size(18.dp))
        }
        if (open) {
            Column(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(Neon.Surface).padding(10.dp).testTag("guide_summary"),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(ui.header, style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary)
                ui.summary.forEach { Text(it, style = MaterialTheme.typography.bodyMedium, color = Neon.TextPrimary) }
            }
        }
    }
}

@Composable
private fun Progress(percent: Int) {
    val f = (percent / 100f).coerceIn(0f, 1f)
    Box(Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)).background(Neon.SurfaceHigh)) {
        Box(Modifier.fillMaxWidth(f).fillMaxHeight().clip(RoundedCornerShape(3.dp)).background(Neon.Acid))
    }
}

/**
 * One card, one decision (§3.2): its stage, its title, its why; each option to choose (▶ to hear
 * it without then with it first, at the same loudness, when it changes the song); « Voir le
 * réglage » for the options that open a screen; then « Plus tard », « Sauter », « En savoir plus »,
 * « Annuler mon choix » once applied, « Ne plus proposer ».
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GuideCard(
    card: GuideCardUi, listen: GuideListenUi?, actions: GuidePanelActions, modifier: Modifier = Modifier, picked: Boolean = false,
    measuring: Boolean = false, reference: String? = null,
    /** Its sound is heard alone in a loop now (« Écouter seul »). */
    alone: Boolean = false,
    /** False: the panel shows all the card's small actions on a line of its own, under its scroll ([CardActions]); true: its ways out only ([WaysOut]). */
    footer: Boolean = true,
) {
    val learn = LocalLearn.current
    // A card about one sound (chapter 1: the kick, the bass…): « Écouter seul » first, the loop kept while it shows.
    // The effects' cards have their own « Sans / Avec ».
    val canAlone = card.sheet != null && (card.stage == 1 || card.id.startsWith("sound."))
    com.pocketstudio.app.rhythm.HoldAlone(alone, actions.holdAlone)
    NeonCard(modifier.testTag("guide_card_${card.id}"), accent = if (card.alert) Neon.Amber else Neon.Cyan) {
        // C18T-08: the stage, the title and the why are one block, close together: the room goes to the card's choices.
        Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    (if (card.alert) tr("À corriger") else if (card.stage == GuideStages.START) card.stageTitle
                    // Audit final: a stage of the plan is a « chapitre » (« Étape n/N » counts the cards).
                    else tr("Chapitre %1\$d · %2\$s", card.stage, card.stageTitle)).upperShown(),
                    style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = if (card.alert) Neon.Amber else Neon.Cyan,
                    modifier = Modifier.weight(1f),
                )
                if (card.status != GuideStatus.TODO) {
                    Text(
                        guideMark(card.status) + " " + statusWord(card.status), style = MaterialTheme.typography.labelMedium, color = Neon.TextSecondary,
                        modifier = Modifier.testTag("guide_card_status"),
                    )
                }
            }
            // Audit ultra round 1, n° 25 (seats B b, C c: « tout en petit texte »): the card's title a size larger (its
            // choices stay in the panel's height without a scroll: GuideJourneyTest's budget).
            Text(card.title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Neon.TextPrimary)
            if (card.why.isNotBlank()) Text(card.why, style = MaterialTheme.typography.bodyMedium, color = Neon.TextSecondary)
        }
        // G4: what the Guide hears in the song about this card (its measures, its analysis).
        if (measuring && card.stage == 6) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.testTag("guide_measuring")) {
                CircularProgressIndicator(Modifier.size(16.dp), strokeWidth = 2.dp, color = Neon.Cyan)
                Text(tr("Le Guide écoute chaque piste…"), style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary, modifier = Modifier.padding(start = 8.dp))
            }
        }
        card.heard.forEach { line ->
            Row(Modifier.testTag("guide_heard"), verticalAlignment = Alignment.Top) {
                Text("•", color = Neon.Cyan, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.width(14.dp))
                Text(line, style = MaterialTheme.typography.bodyMedium, color = Neon.TextPrimary)
            }
        }
        val choices = card.options.filter { it.opens == null }
        val opens = (card.options + card.elsewhere).filter { it.opens != null }
        // Owner's request: one sentence, the one thing to do now.
        // Owner's request: one sentence, the one thing to do now; « Écouter seul » on its line.
        val step = nextStep(card, choices, opens, canAlone, alone)
        // Tour 7, D2 (seat 3a #11): « À toi : touche « Le son de la mélodie » » and that button far below, under the
        // panel's fold. The button the step names, when it opens a screen, stands right under it, and the panel brings
        // both into view as the card shows.
        val named = opens.firstOrNull()?.takeIf { step != null && !canAlone && choices.none { !it.later } }
        val stepInView = androidx.compose.runtime.remember { androidx.compose.foundation.relocation.BringIntoViewRequester() }
        if (named != null) {
            androidx.compose.runtime.LaunchedEffect(card.id) {
                // After the panel's own « back to the top » for a new card has started (it is cancelled by this one).
                androidx.compose.runtime.withFrameNanos { }
                androidx.compose.runtime.withFrameNanos { }
                stepInView.bringIntoView()
            }
        }
        // Tour 8, R (guide2): no empty block (and its spacing) when the card has no step to show.
        if (step != null || canAlone || named != null) Column(Modifier.fillMaxWidth().testTag("guide_step_block").then(if (named != null) Modifier.bringIntoViewRequester(stepInView) else Modifier), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        if (step != null || canAlone) {
            Row(
                Modifier.fillMaxWidth().padding(top = 2.dp), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (step != null) {
                    Row(Modifier.weight(1f).testTag("guide_next_step"), verticalAlignment = Alignment.Top) {
                        Text(com.pocketstudio.model.i18n.sequenceArrow(), color = Neon.Acid, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, modifier = Modifier.width(26.dp))
                        Text(step, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = Neon.TextPrimary)
                    }
                } else {
                    Spacer(Modifier.weight(1f))
                }
                if (canAlone) com.pocketstudio.app.rhythm.AloneButton(alone, tr("Écouter seul"), card.sheetName, "guide_alone") { actions.listenAlone(card.id) }
            }
        }
        if (named != null) OpenRow(card.id, named, primary = true, actions)
        }
        // C18T-08 (V1-064): « change le son pour comparer » comes with the way to another sound, right under it.
        val anotherSound = opens.firstOrNull { it.opens in SOUND_SPOTS && !it.refused }?.takeIf { canAlone && alone }
        if (canAlone) {
            if (alone) {
                Text(
                    if (anotherSound != null) tr("Joue en boucle, tout seul : change le son pour comparer.") else tr("Joue en boucle, tout seul."), style = MaterialTheme.typography.bodySmall, color = Neon.Acid,
                    modifier = Modifier.testTag("guide_alone_hint"),
                )
                if (anotherSound != null) OpenRow(card.id, anotherSound, primary = false, actions)
            }
        }
        // Tour 6, G3: « Plus tard » is never the card's big button (the first choice is, when it is a real one).
        choices.forEachIndexed { i, o -> OptionRow(card.id, o, primary = i == 0 && !o.later, listen, actions) }
        // Under the decision (it stays two gestures away), effect by effect.
        if (card.effects.isNotEmpty()) EffectsList(card.id, card.effects, listen, actions)
        if (reference != null && card.options.any { it.listen == "reference" }) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Text(tr("Morceau : %s", reference), style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary, modifier = Modifier.weight(1f))
                SmallAction(tr("Changer"), "guide_reference_change") { actions.pickReference() }
            }
        }
        val elsewhere = card.elsewhere.filter { it.opens == null && !it.refused }
        if (elsewhere.isNotEmpty()) {
            Text(tr("Ailleurs ?").upperShown(), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = Neon.TextSecondary, modifier = Modifier.padding(top = 4.dp))
            elsewhere.forEach { o -> OptionRow(card.id, o, primary = false, listen, actions) }
        }
        val otherOpens = opens.filter { it !== named && it !== anotherSound }
        if (otherOpens.isNotEmpty() || card.sheet != null) {
            Text(tr("Ouvrir l'écran du réglage").upperShown(), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = Neon.TextSecondary, modifier = Modifier.padding(top = 4.dp))
            // G3: the track's whole sheet (its sound and layers, when, effects, history), one touch away.
            card.sheet?.let { key ->
                Row(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp))
                        .clickable(role = Role.Button, onClickLabel = tr("Ouvrir l'écran du réglage")) { actions.sheet(key) }
                        .heightIn(min = 48.dp).padding(horizontal = 4.dp)
                        .testTag("guide_sheet"),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("↗", color = Neon.Cyan.copy(alpha = 0.75f), style = MaterialTheme.typography.titleSmall, modifier = Modifier.width(24.dp))
                    Text(tr("La fiche de la piste « %s »", card.sheetName), style = MaterialTheme.typography.bodyMedium, color = Neon.Cyan.copy(alpha = 0.85f), modifier = Modifier.weight(1f))
                }
            }
            otherOpens.forEach { o -> OpenRow(card.id, o, primary = false, actions) }
        }
        val word = SoundGlossary.ALL.firstOrNull { it.key == card.lexicon }
        // G5: the card's word, heard and said in a line before the decision (« pré-entraînement »); the glossary one touch further.
        if (word != null) WordLine(word, learn, actions.stopListen)
        if (footer) CardActions(card, picked, actions, Modifier.padding(top = 4.dp), waysOut = false)
    }
}

/** The screens where a card's sound is swapped for another. */
private val SOUND_SPOTS = setOf("sounds.track", "rhythm.kit", "acid")

/**
 * The card's small actions: « Plus tard », « Sauter », « En savoir plus », « Annuler mon choix », « Ne plus proposer ».
 * L31-GUIDE-1, SEA-62 (tablet, 130 %, on Envoyer: the four under the panel's fold, behind the bottom bar):
 * a wide upright panel (a tablet) shows them on a line of their own under the card's scroll, always in sight.
 * [waysOut] false: without the three that leave the card, which a phone has under its scroll ([WaysOut]).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CardActions(card: GuideCardUi, picked: Boolean, actions: GuidePanelActions, modifier: Modifier = Modifier, waysOut: Boolean = true) {
    val learn = LocalLearn.current
    val word = SoundGlossary.ALL.firstOrNull { it.key == card.lexicon }
    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(2.dp), modifier = modifier) {
        // A card picked in the plan: the way back to the one in progress.
        if (picked) SmallAction("← " + tr("Revenir à l'étape en cours"), "guide_back_to_next") { actions.select(null) }
        if (waysOut && !card.status.settled && card.status != GuideStatus.LATER) SmallAction(tr("Plus tard"), "guide_later") { actions.later(card.id) }
        if (waysOut && !card.status.settled) SmallAction(tr("Sauter"), "guide_skip") { actions.skip(card.id) }
        if (word != null) SmallAction(tr("En savoir plus"), "guide_learn") { learn.open(word.term) }
        if (card.undoable) SmallAction(tr("Annuler mon choix"), "guide_undo") { actions.undo(card.id) }
        if (waysOut && card.status != GuideStatus.SKIPPED) SmallAction(tr("Ne plus proposer"), "guide_refuse") { actions.refuse(card.id) }
    }
}

/**
 * C18T-08 (V1-148): a phone's card kept « Plus tard », « Sauter » and « Ne plus proposer » far under the panel's fold.
 * They stand on one line under its scroll, always in sight: each its own width when they fit, else the room shared
 * between them in proportion, the words on two lines rather than cut.
 */
@Composable
private fun WaysOut(card: GuideCardUi, actions: GuidePanelActions, modifier: Modifier = Modifier) {
    androidx.compose.ui.layout.Layout(
        content = {
            if (!card.status.settled && card.status != GuideStatus.LATER) SmallAction(tr("Plus tard"), "guide_later", tight = true) { actions.later(card.id) }
            if (!card.status.settled) SmallAction(tr("Sauter"), "guide_skip", tight = true) { actions.skip(card.id) }
            if (card.status != GuideStatus.SKIPPED) SmallAction(tr("Ne plus proposer"), "guide_refuse", tight = true) { actions.refuse(card.id) }
        },
        modifier = modifier,
    ) { measurables, constraints ->
        val gap = 6.dp.roundToPx()
        val room = constraints.maxWidth - gap * (measurables.size - 1).coerceAtLeast(0)
        val natural = measurables.map { it.maxIntrinsicWidth(Constraints.Infinity) }
        // A word is never broken: each keeps at least its longest word's width, what is left goes to those that miss it.
        val least = measurables.map { it.minIntrinsicWidth(Constraints.Infinity) }
        val missing = natural.zip(least) { n, l -> n - l }
        val spare = (room - least.sum()).coerceAtLeast(0)
        val widths = if (natural.sum() <= room) natural else least.mapIndexed { i, l -> l + (spare.toLong() * missing[i] / missing.sum().coerceAtLeast(1)).toInt().coerceAtMost(missing[i]) }
        val placed = measurables.mapIndexed { i, m -> m.measure(Constraints(maxWidth = widths[i].coerceAtMost(constraints.maxWidth))) }
        // Very large words (200 %): on more lines when even the longest words do not fit side by side.
        val at = ArrayList<Pair<Int, Int>>()
        var x = 0
        var y = 0
        var line = 0
        placed.forEach { p ->
            if (x > 0 && x + p.width > constraints.maxWidth) {
                x = 0
                y += line
                line = 0
            }
            at += x to y
            x += p.width + gap
            line = maxOf(line, p.height)
        }
        layout(constraints.maxWidth, y + line) { placed.forEachIndexed { i, p -> p.placeRelative(at[i].first, at[i].second) } }
    }
}

/** « ↗ » and an option that opens a screen (« Ouvrir l'écran du réglage »: REV-L1193, it says where it leads); [primary]: the one the card's step names, a full button. */
@Composable
private fun OpenRow(card: String, o: GuideOptionUi, primary: Boolean, actions: GuidePanelActions) {
    val shape = RoundedCornerShape(if (primary) 12.dp else 10.dp)
    Row(
        Modifier.fillMaxWidth().clip(shape).then(if (primary) Modifier.background(Neon.Cyan) else Modifier)
            .clickable(role = Role.Button, onClickLabel = tr("Ouvrir l'écran du réglage")) { actions.open(card, o.id) }
            .heightIn(min = if (primary) 52.dp else 48.dp).padding(horizontal = if (primary) 12.dp else 4.dp)
            .semantics(mergeDescendants = true) { contentDescription = tr("Ouvrir l'écran : %s", o.label) }
            .testTag("guide_open_${o.id}"),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text("↗", color = if (primary) Neon.OnAccent else Neon.Cyan.copy(alpha = 0.75f), style = MaterialTheme.typography.titleSmall, modifier = Modifier.width(24.dp))
        Text(
            o.label, style = if (primary) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyMedium,
            fontWeight = if (primary) FontWeight.Bold else FontWeight.Normal,
            color = if (primary) Neon.OnAccent else Neon.Cyan.copy(alpha = 0.85f), modifier = Modifier.weight(1f),
        )
    }
}

/**
 * The word a card is about (« Sidechain (pompe) »), what it means in a line, and ▶ its example (the
 * glossary's): heard before deciding, not after. A touch on the line opens the glossary on it.
 */
@Composable
private fun WordLine(word: com.pocketstudio.model.learn.SoundWord, learn: com.pocketstudio.app.learn.LearnHost, stopListen: () -> Unit) {
    val playing by learn.playing.collectAsStateWithLifecycle()
    val mine = playing?.takeIf { it.key == word.key }
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(Neon.SurfaceHigh.copy(alpha = 0.6f)).testTag("guide_word"),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier.size(48.dp).clip(CircleShape)
                .clickable(role = Role.Button, onClickLabel = if (mine != null) tr("Arrêter") else tr("Écouter un exemple")) { stopListen(); learn.toggle(word.key) }
                .semantics { contentDescription = tr("Écouter un exemple : %s", word.term) }
                .testTag("guide_word_listen"),
            contentAlignment = Alignment.Center,
        ) {
            when {
                mine?.preparing == true -> CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp, color = Neon.Cyan)
                mine != null -> Icon(Icons.Filled.Stop, contentDescription = null, tint = Neon.Acid, modifier = Modifier.size(20.dp))
                else -> Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = Neon.Cyan, modifier = Modifier.size(22.dp))
            }
        }
        Column(
            Modifier.weight(1f).clickable(role = Role.Button, onClickLabel = tr("En savoir plus")) { learn.open(word.term) }
                .padding(end = 10.dp, top = 6.dp, bottom = 6.dp),
        ) {
            Text(tr("Le mot : %s", word.term), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = Neon.Cyan)
            Text(word.text, style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary)
        }
    }
}

/**
 * « À toi : … »: the one thing to do now on [card]: hear its sound alone first (a card about one
 * sound), then its first choice; a card that only opens a screen: that screen. Null once settled.
 */
internal fun nextStep(card: GuideCardUi, choices: List<GuideOptionUi>, opens: List<GuideOptionUi>, canAlone: Boolean, alone: Boolean): String? {
    if (card.status.settled) return null
    // Tour 6, G3 (seat F b: « À toi : touche « Plus tard » »): putting the card off is a way out, never the task;
    // a card whose only real choice opens a screen names that screen.
    val first = choices.firstOrNull { !it.later }
    return when {
        canAlone && !alone -> tr("À toi : écoute ce son tout seul, puis décide.")
        canAlone && first != null -> tr("À toi : il te plaît ? Touche « %s ».", first.label)
        first != null -> tr("À toi : touche « %s ».", first.label)
        // F57, TUTOA-44: arranging the parts says the gesture after the screen (its card's « why » alone was missed).
        card.id == "start.arrange" && opens.isNotEmpty() ->
            tr("À toi : touche « %s », puis garde le doigt sur une partie pour lui ajouter un Fill, un Break ou une Montée.", opens.first().label)
        opens.isNotEmpty() -> tr("À toi : touche « %s ».", opens.first().label)
        else -> null
    }
}

private fun statusWord(status: GuideStatus): String = when (status) {
    GuideStatus.DONE -> tr("fait")
    GuideStatus.DONE_ELSEWHERE -> tr("déjà en place")
    GuideStatus.SKIPPED -> tr("sauté")
    GuideStatus.LATER -> tr("à revoir")
    GuideStatus.TODO -> ""
}

/** V2-318: « Retirer » an effect, or to hear it without its chain, is heard with it first, then without ([GuideListen.takesOf]). */
private fun withFirst(option: String) = com.pocketstudio.model.guide.GuideActions.isDynamic(option) && option.substringBefore('@') in setOf("off", "dry")

private fun pressToHear(option: String) = if (withFirst(option)) tr("Écouter avec puis sans") else tr("Écouter sans puis avec")

private fun hearWords(option: String, what: String) = if (withFirst(option)) tr("Écouter « %s » : avec, puis sans", what) else tr("Écouter « %s » : sans, puis avec", what)

/** An option: ▶ (heard without then with it) when it changes the song, its button, its why and starting value. */
@Composable
private fun OptionRow(card: String, o: GuideOptionUi, primary: Boolean, listen: GuideListenUi?, actions: GuidePanelActions) {
    val mine = listen?.takeIf { it.card == card && it.option == o.id }
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (o.heard || o.listen != null) {
                Box(
                    Modifier.size(48.dp).clip(CircleShape)
                        .clickable(role = Role.Button, onClickLabel = if (mine != null) tr("Arrêter") else pressToHear(o.id)) { actions.listen(card, o.id) }
                        .semantics { contentDescription = hearWords(o.id, o.label) }
                        .testTag("guide_listen_${o.id}"),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        Modifier.size(36.dp).clip(CircleShape).background(if (mine != null && !mine.failed) Neon.Acid else Neon.SurfaceHigh),
                        contentAlignment = Alignment.Center,
                    ) {
                        when {
                            mine?.preparing == true -> CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp, color = Neon.TextPrimary)
                            mine != null && !mine.failed -> Icon(Icons.Filled.Stop, contentDescription = null, tint = Color.Black, modifier = Modifier.size(20.dp))
                            else -> Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = Neon.TextPrimary, modifier = Modifier.size(22.dp))
                        }
                    }
                }
                Spacer(Modifier.width(6.dp))
            }
            val shape = RoundedCornerShape(12.dp)
            Box(
                Modifier.weight(1f).heightIn(min = if (primary) 52.dp else 48.dp).clip(shape)
                    .background(if (primary) Neon.Cyan else Color.Transparent)
                    .border(1.dp, if (primary) Neon.Cyan else Neon.Outline.copy(alpha = 0.6f), shape)
                    // A check is heard, not applied: the option itself plays it.
                    .clickable(role = Role.Button) { if (o.listen != null) actions.listen(card, o.id) else actions.apply(card, o.id) }
                    .padding(horizontal = 12.dp, vertical = 8.dp)
                    .testTag("guide_option_${o.id}"),
                contentAlignment = Alignment.CenterStart,
            ) {
                Text(
                    o.label + (o.value?.let { " · $it" } ?: ""),
                    style = if (primary) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyMedium,
                    fontWeight = if (primary) FontWeight.Bold else FontWeight.Normal,
                    color = if (primary) Neon.OnAccent else Neon.TextPrimary,
                )
            }
        }
        when {
            mine?.failed == true -> Text(
                tr("Écoute impossible ici : applique, écoute, et « Annuler mon choix » si ça ne va pas."),
                style = MaterialTheme.typography.bodySmall, color = Neon.Amber, modifier = Modifier.testTag("guide_listen_failed"),
            )
            mine != null && !mine.preparing -> Takes(mine)
            o.why.isNotBlank() -> Text(o.why, style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary, modifier = Modifier.padding(start = if (o.heard || o.listen != null) 54.dp else 4.dp))
        }
    }
}

/** The two takes as they play (« Sans ▸ Avec », « Stéréo ▸ Mono »…), the one heard lit, and what the Guide says of them. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Takes(mine: GuideListenUi) {
    Column(Modifier.testTag("guide_listen_takes"), verticalArrangement = Arrangement.spacedBy(2.dp)) {
        FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(mine.labels[0], style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = if (mine.take == 0) Neon.Acid else Neon.TextSecondary)
            Text("▸", color = Neon.TextSecondary)
            Text(mine.labels[1], style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = if (mine.take == 1) Neon.Acid else Neon.TextSecondary)
            Text(if (mine.matched) tr("au même volume") else tr("tel quel"), style = MaterialTheme.typography.labelMedium, color = Neon.TextSecondary)
        }
        mine.note?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary, modifier = Modifier.testTag("guide_listen_note")) }
    }
}

/**
 * G4: « Voilà ce que j'ai mis », effect by effect (docs/PLAN-GUIDE.md §3.5, stage 3): each track's
 * effects under its name, each with its why, ▶ to hear it without (or with, when set aside) at the
 * same loudness, and « Retirer » / « Le remettre » (its settings kept, « Annuler mon choix » too).
 */
@Composable
private fun EffectsList(card: String, effects: List<GuideFxUi>, listen: GuideListenUi?, actions: GuidePanelActions) {
    val groups = effects.groupBy { it.track }
    // Audit final: several tracks (« Voilà ce que j'ai mis »): each one folded on a line, so the card's choice
    // (« Tout garder ») stays in sight; one track (its own card): its effects shown.
    val folds = groups.size > 1
    var openTrack by rememberSaveable(card) { mutableStateOf<String?>(null) }
    Column(Modifier.fillMaxWidth().padding(top = 2.dp).testTag("guide_effects"), verticalArrangement = Arrangement.spacedBy(2.dp)) {
        groups.forEach { (track, list) ->
            if (folds) {
                val open = openTrack == track
                Row(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp))
                        .clickable(role = Role.Button, onClickLabel = if (open) tr("Replier") else tr("Déplier")) { openTrack = if (open) null else track }
                        .heightIn(min = 48.dp).padding(horizontal = 4.dp).testTag("guide_fx_track_$track"),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(list.first().trackName.upperShown(), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = Neon.Cyan)
                        Text(
                            list.joinToString(", ") { it.name }, style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary,
                        )
                    }
                    Icon(if (open) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore, contentDescription = null, tint = Neon.TextSecondary, modifier = Modifier.size(18.dp))
                }
                if (!open) return@forEach
            } else {
                Text(list.first().trackName.upperShown(), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = Neon.Cyan, modifier = Modifier.padding(top = 4.dp))
            }
            list.forEach { fx ->
                val mine = listen?.takeIf { it.card == card && it.option == fx.option }
                Row(Modifier.fillMaxWidth().testTag("guide_fx_${fx.option}"), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier.size(48.dp).clip(CircleShape)
                            .clickable(role = Role.Button, onClickLabel = if (mine != null) tr("Arrêter") else pressToHear(fx.option)) { actions.listen(card, fx.option) }
                            .semantics { contentDescription = hearWords(fx.option, fx.name) }
                            .testTag("guide_fx_listen_${fx.option}"),
                        contentAlignment = Alignment.Center,
                    ) {
                        Box(Modifier.size(32.dp).clip(CircleShape).background(if (mine != null && !mine.failed) Neon.Acid else Neon.SurfaceHigh), contentAlignment = Alignment.Center) {
                            when {
                                mine?.preparing == true -> CircularProgressIndicator(Modifier.size(16.dp), strokeWidth = 2.dp, color = Neon.TextPrimary)
                                mine != null && !mine.failed -> Icon(Icons.Filled.Stop, contentDescription = null, tint = Color.Black, modifier = Modifier.size(18.dp))
                                else -> Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = Neon.TextPrimary, modifier = Modifier.size(20.dp))
                            }
                        }
                    }
                    Column(Modifier.weight(1f).padding(horizontal = 4.dp)) {
                        Text(
                            fx.name + if (fx.off) " · " + tr("retiré") else "", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold,
                            color = if (fx.off) Neon.TextSecondary else Neon.TextPrimary,
                        )
                        when {
                            mine?.failed == true -> Text(tr("Écoute impossible ici."), style = MaterialTheme.typography.bodySmall, color = Neon.Amber)
                            mine != null && !mine.preparing -> Takes(mine)
                            fx.why.isNotBlank() -> Text(fx.why, style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary)
                        }
                    }
                    SmallAction(if (fx.off) tr("Le remettre") else tr("Retirer"), "guide_fx_toggle_${fx.option}") { actions.toggleEffect(card, fx.option) }
                }
            }
        }
    }
}

@Composable
private fun SmallAction(text: String, tag: String, tight: Boolean = false, onClick: () -> Unit) {
    Box(
        Modifier.heightIn(min = 48.dp).clip(RoundedCornerShape(20.dp)).clickable(role = Role.Button, onClick = onClick).testTag(tag),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text, style = MaterialTheme.typography.labelLarge, color = Neon.TextPrimary, textAlign = if (tight) androidx.compose.ui.text.style.TextAlign.Center else null,
            modifier = Modifier.border(1.dp, Neon.Outline, RoundedCornerShape(20.dp)).padding(horizontal = if (tight) 10.dp else 12.dp, vertical = 7.dp),
        )
    }
}

/** The plan (§3.1): each stage on a line (✓ once settled, else how many are done), opened to its cards by a touch. */
@Composable
private fun GuidePlan(stages: List<GuideStageUi>, current: String?, select: (String) -> Unit, tag: String) {
    var openStage by rememberSaveable(tag) { mutableStateOf<Int?>(null) }
    val currentStage = stages.firstOrNull { s -> s.items.any { it.id == current } }?.stage
    Column(Modifier.fillMaxWidth().testTag(tag), verticalArrangement = Arrangement.spacedBy(2.dp)) {
        if (tag == "guide_plan") {
            Text(tr("Le plan").upperShown(), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = Neon.Cyan, modifier = Modifier.padding(top = 4.dp, bottom = 2.dp))
        }
        stages.forEach { s ->
            val open = openStage == s.stage
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp))
                    .clickable(role = Role.Button, onClickLabel = if (open) tr("Replier") else tr("Déplier")) { openStage = if (open) null else s.stage }
                    .heightIn(min = 48.dp).padding(horizontal = 4.dp)
                    .testTag("guide_stage_${s.stage}"),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    if (s.settled) "✓" else "${s.done}/${s.items.size}", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold,
                    color = if (s.settled) Neon.Acid else if (s.stage == currentStage) Neon.Cyan else Neon.TextSecondary,
                    // C18T-08 (V1-180): in large text the count takes the width it needs, on one line, apart from the name.
                    maxLines = 1, softWrap = false, modifier = Modifier.widthIn(min = 44.dp).padding(end = 8.dp),
                )
                Text(
                    s.title, style = MaterialTheme.typography.bodyLarge, color = if (s.stage == currentStage) Neon.Cyan else Neon.TextPrimary,
                    fontWeight = if (s.stage == currentStage) FontWeight.Bold else FontWeight.Normal, modifier = Modifier.weight(1f),
                )
                Icon(if (open) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore, contentDescription = null, tint = Neon.TextSecondary.copy(alpha = 0.7f), modifier = Modifier.size(18.dp))
            }
            if (open) s.items.forEach { item ->
                val here = item.id == current
                Row(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).clickable(role = Role.Button) { select(item.id) }
                        .heightIn(min = 44.dp).padding(start = 44.dp, end = 4.dp)
                        .testTag("guide_item_${item.id}"),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        if (here) "●" else guideMark(item.status), color = if (item.status.done) Neon.Acid else if (here) Neon.Cyan else Neon.TextSecondary,
                        modifier = Modifier.width(24.dp),
                    )
                    Text(
                        item.title + if (item.auto) " · " + tr("déjà en place") else "", style = MaterialTheme.typography.bodyMedium,
                        color = if (here) Neon.Cyan else if (item.status.settled) Neon.TextSecondary else Neon.TextPrimary,
                    )
                }
            }
        }
    }
}

/** The Mode simple's « Aller plus loin » (§3.7): the stages it leaves out, folded, each card still reachable. */
@Composable
private fun FurtherPlan(stages: List<GuideStageUi>, current: String?, select: (String) -> Unit) {
    var open by rememberSaveable { mutableStateOf(false) }
    Column(Modifier.fillMaxWidth().testTag("guide_further")) {
        Row(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).clickable(role = Role.Button) { open = !open }
                .heightIn(min = 48.dp).padding(horizontal = 4.dp).testTag("guide_further_toggle"),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(tr("Aller plus loin"), style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold, color = Neon.TextPrimary, modifier = Modifier.weight(1f))
            Text(
                stages.sumOf { it.items.size }.let { n -> trCount(n, "1 étape de plus", "%d étapes de plus") }, style = MaterialTheme.typography.labelMedium, color = Neon.TextSecondary,
                modifier = Modifier.padding(horizontal = 6.dp),
            )
            Icon(if (open) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore, contentDescription = null, tint = Neon.TextSecondary, modifier = Modifier.size(18.dp))
        }
        if (open) GuidePlan(stages, current, select, tag = "guide_further_plan")
    }
}

/** « Voir le réglage »: next to the control lit, what it is (the Guide's card waits in its bar). */
@Composable
fun GuideSpotCard(close: () -> Unit, modifier: Modifier = Modifier) {
    Box(modifier.padding(16.dp).widthIn(max = 480.dp)) {
        NeonCard(Modifier.testTag("guide_spot"), accent = Neon.Amber) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Explore, contentDescription = null, tint = Neon.Amber, modifier = Modifier.size(20.dp))
                Text(
                    tr("Le réglage est ici. Le Guide t'attend dans sa barre, en bas."), style = MaterialTheme.typography.bodyLarge, color = Neon.TextPrimary,
                    modifier = Modifier.weight(1f).padding(start = 8.dp),
                )
            }
            Box(
                Modifier.align(Alignment.End).heightIn(min = 48.dp).clip(RoundedCornerShape(20.dp)).background(Neon.Amber)
                    .clickable(role = Role.Button, onClick = close).padding(horizontal = 18.dp).testTag("guide_spot_close"),
                contentAlignment = Alignment.Center,
            ) { Text(tr("Compris"), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = Color.Black) }
        }
    }
}
