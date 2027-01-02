package com.pocketstudio.app.library

import com.pocketstudio.ui.pressScale
import com.pocketstudio.ui.ScaledAlertDialog

import com.pocketstudio.model.i18n.tr
import com.pocketstudio.ui.fadingHorizontalScroll
import com.pocketstudio.app.help.Glossary
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.CloudDownload
import com.pocketstudio.ui.LinkRow
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.remember
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import com.pocketstudio.ui.fadingEdges
import androidx.compose.ui.unit.dp
import com.pocketstudio.model.PackManifest
import com.pocketstudio.model.SoundPacks
import com.pocketstudio.model.StarterWizard
import com.pocketstudio.app.rhythm.DrumKitInfo
import com.pocketstudio.app.sounds.SoundLooks
import com.pocketstudio.ui.FamilyChip
import com.pocketstudio.ui.Neon
import com.pocketstudio.ui.NeonCard
import kotlinx.coroutines.launch
import com.pocketstudio.ui.SectionLabel
import com.pocketstudio.ui.SoundTile
import com.pocketstudio.ui.TileGrid

class LibraryUi(
    val packs: PacksUi,
    val playing: SoundRef? = null,
    /** Where a chosen sound goes, e.g. "le pad 3 (Caisse)". */
    val target: String,
    /** The kind shown first (the pad's own: kick for pad 1…). */
    val startKind: String = "kick",
    /** Bytes on the phone per installed pack. */
    val sizes: Map<String, Long> = emptyMap(),
    /** The song plays (its Play/Stop stays at hand while the library covers the screen). */
    val songPlaying: Boolean = false,
    /** The style the project was made from (the assistant names it after it), if known: its packs come first. */
    val styleId: String? = null,
    /** On mobile data (not Wi-Fi): downloading everything is announced with a warning. */
    val metered: Boolean = false,
    /** « Ma bibliothèque »: the sounds the user kept, shown in their family with an « À moi » badge. */
    val mine: List<com.pocketstudio.model.MySound> = emptyList(),
    /** « Récents » and « Favoris » of the sound browser (keys, see [keyOf]). */
    val recents: List<String> = emptyList(),
    val favorites: List<String> = emptyList(),
    /** Lot 4a: opened on « Ma bibliothèque » (the family of the user's latest sound first). */
    val startMine: Boolean = false,
    /** Audit ultra round 1, n° 3: the songs separated on the phone (id, name), the project's first: their stems are cut from here. */
    val songs: List<Pair<String, String>> = emptyList(),
    /** Audit ultra round 2, zone 1, n° 6: the screen's title (null: « Bibliothèque de sons »); a pad held says « Changer le son ». */
    val title: String? = null,
    /** The sound on the target now (« Kick »), marked in the list where it is (null: none). */
    val current: String? = null,
    /** Remix audit 1215, X2: the workshop's pieces, first of the folders (null: none to offer). */
    val pieces: PiecesFolderUi? = null,
)

class LibraryActions(
    val close: () -> Unit = {},
    val preview: (SoundRef) -> Unit = {},
    val use: (SoundOption) -> Unit = {},
    val download: (String) -> Unit = {},
    val cancelDownload: (String) -> Unit = {},
    val deletePack: (String) -> Unit = {},
    val togglePlay: () -> Unit = {},
    /** « Tout télécharger » (false) or « Tout compléter » (true). */
    val downloadAll: (complete: Boolean) -> Unit = {},
    val cancelAll: () -> Unit = {},
    /** A kept sound renamed, filed under another family, deleted (« Ma bibliothèque »). */
    val renameMine: (String, String) -> Unit = { _, _ -> },
    val setMineKind: (String, String) -> Unit = { _, _ -> },
    val deleteMine: (String) -> Unit = {},
    /** ☆ on a sound: in « Favoris » or out. */
    val toggleFavorite: (SoundRef) -> Unit = {},
    /** Audit ultra round 1, n° 3: « Découper « Boys » »: the Remix's cut screen of that song (the library closes). */
    val cutSong: (String) -> Unit = {},
    /** T18-17, V2-099: a downloaded pack's whole kit on the pads (null: opened for a pad of the Live or a track). */
    val useKit: ((String) -> Unit)? = null,
)

/**
 * The sound library: every kind of sound (kicks, snares, stabs…), from the built-in kit and the
 * downloaded packs, to hear and put on a pad; and the packs themselves, to download or delete.
 */
@Composable
fun LibraryScreen(ui: LibraryUi, actions: LibraryActions) {
    var kind by rememberSaveable { mutableStateOf(if (ui.startMine) ui.mine.lastOrNull()?.kind?.takeIf { it in libraryKinds(ui.mine) } ?: ui.startKind else ui.startKind) }
    // A list to read: centred at a comfortable width on a tablet.
    com.pocketstudio.ui.ReadingWidth {
        Column(Modifier.fillMaxSize().background(Neon.Background).testTag("library")) {
            Row(Modifier.fillMaxWidth().padding(start = 16.dp, end = 4.dp, top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    com.pocketstudio.ui.WholeWordsText(ui.title ?: tr("Bibliothèque de sons"), style = MaterialTheme.typography.titleLarge, modifier = Modifier.testTag("library_title"))
                    // T18-17, V2-070: where the sound will go, as easy to read as the title.
                    com.pocketstudio.ui.WholeWordsText(tr("Pour %s", ui.target), style = MaterialTheme.typography.titleMedium, color = Neon.Cyan, modifier = Modifier.testTag("library_target"))
                }
                // The song's Play/Stop, as discreet as in the top bar: stop it to hear the sounds alone.
                IconButton(onClick = actions.togglePlay, modifier = Modifier.testTag("library_play")) {
                    Icon(
                        if (ui.songPlaying) Icons.Filled.Stop else Icons.Filled.PlayArrow,
                        contentDescription = if (ui.songPlaying) tr("Arrêter le morceau") else tr("Jouer le morceau"),
                        tint = if (ui.songPlaying) Neon.Acid else Neon.Cyan,
                    )
                }
                IconButton(onClick = actions.close, modifier = Modifier.testTag("library_close")) { Icon(Icons.Filled.Close, contentDescription = tr("Fermer")) }
            }
            val scroll = rememberScrollState()
            val scope = androidx.compose.runtime.rememberCoroutineScope()
            // Audit ultra round 1, n° 12: a pack's « Voir ses sons » puts its name in the search.
            var searchAsked by rememberSaveable { mutableStateOf<String?>(null) }
            // T18-17, V2-065: asked again for the same pack, it answers again; the list then goes to the sounds' card.
            var searchTurn by rememberSaveable { mutableIntStateOf(0) }
            var soundsAt by remember { mutableIntStateOf(0) }
            val folds = com.pocketstudio.ui.LocalFoldStore.current
            val arrived = rememberArrivedPacks(ui.packs)
            // T18-17, V2-064: the packs asked for under a search, and its words: their sounds enter it under the offers.
            val asked = remember { androidx.compose.runtime.mutableStateMapOf<String, String>() }
            // DIALOG-16 (lot F10): a notice (a sound not ready, a pack's error) floats over the bottom of the list, always
            // seen, and never pushes the families and the sounds down while a finger is on them.
            // C18-fichiers-15 and 19: so is what went wrong with the user's own sounds, until the library is left.
            val trouble by MySoundLibrary.trouble.collectAsState()
            val context = androidx.compose.ui.platform.LocalContext.current
            // S-n3-4: read once it stayed a moment: words that came as the library closes are said the next time.
            LaunchedEffect(trouble) { trouble?.let { kotlinx.coroutines.delay(TIME_TO_READ_MS); MySoundLibrary.seen(context.applicationContext, it) } }
            // Not when Android only rebuilds the screen (the system's text size changed under the notice).
            DisposableEffect(Unit) {
                MySoundLibrary.screenOn(true)
                onDispose {
                    if (!context.isRebuilding()) MySoundLibrary.troubleRead()
                    MySoundLibrary.screenOn(false)
                }
            }
            val notice = listOfNotNull(ui.packs.message, trouble?.let(::troubleWords)).joinToString("\n").ifEmpty { null }
            // V2-372: « C'est prêt » floats there too: in the list, it pushed down what was under the finger.
            val ready = ui.packs.readyNote
            // V1-168: the star just taken off, said a while with « Annuler ».
            val unstarred = rememberStarUndo()
            // The list ends above the notice, however many lines it takes.
            var noticeHeight by remember { mutableIntStateOf(0) }
            val underNow = if (notice != null || ready != null || unstarred.taken != null) maxOf(72.dp, with(LocalDensity.current) { noticeHeight.toDp() }) else 12.dp
            // V2-372: a notice that goes takes no room back under the last packs: they would come down under the finger.
            val widestUnder = remember { floatArrayOf(0f) }
            widestUnder[0] = maxOf(widestUnder[0], underNow.value)
            val underList = widestUnder[0].dp
            androidx.compose.foundation.layout.Box(Modifier.weight(1f)) {
            Column(
                Modifier.fillMaxSize().testTag("library_list").verticalScroll(scroll).padding(start = 12.dp, end = 12.dp, top = 12.dp, bottom = underList),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // Audit ultra round 1, n° 3 (two testers looked here for their song's voice): the songs separated
                // on the phone, each one touch from its cut screen (the pieces then come back as sounds).
                if (ui.songs.isNotEmpty()) SeparatedSongs(ui.songs, actions.cutSong)
                // The family of sounds (the pad's own first), then the shared browser: folders by
                // meaning, « Récents », « Favoris », « Ma bibliothèque » and the search at the top.
                Row(Modifier.fadingHorizontalScroll(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    libraryKinds(ui.mine).forEach { k ->
                        val label = SoundPacks.KIND_LABELS.getValue(k)
                        val look = SoundLooks.of(k)
                        FamilyChip(tr(label), look.icon, look.color, selected = kind == k, onClick = { kind = k }, modifier = Modifier.testTag("library_kind_$k"))
                    }
                }
                val shelves = androidx.compose.runtime.remember(kind, ui.packs.installed, ui.styleId) {
                    shelvesOf(libraryChoices(kind, ui.packs.installed, ui.styleId), ui.packs.installed, ui.styleId, party = true, kind = kind)
                }
                // V1-038: « Ma bibliothèque » holds every kept sound, whatever the family open; that family's first.
                val mine = ui.mine.sortedBy { it.kind != kind }
                val mineOfKind = mine.any { it.kind == kind }
                // The family's last kept sound filed elsewhere or deleted: back to its folders, as when it is opened.
                var emptied by rememberSaveable(kind) { mutableIntStateOf(0) }
                var hadMine by remember(kind) { mutableStateOf(mineOfKind) }
                LaunchedEffect(kind, mineOfKind) {
                    if (hadMine && !mineOfKind && !ui.startMine) emptied++
                    hadMine = mineOfKind
                }
                // Audit ultra round 2, zone 1, n° 6: the sound on the pad now, marked where it is in the list.
                val current = androidx.compose.runtime.remember(shelves, mine, ui.current, ui.recents) {
                    ui.current?.let { now ->
                        // S-76-4: of several sounds of that name, the one last put somewhere; else the first.
                        // A sound's name as stored on the pad.
                        val sounds = shelves.flatMap { it.all }
                        lastUsed((sounds + mine.map { SoundOption(SoundRef.Mine(it.id), it.name) }).filter { o ->
                            o.name.substringBefore(" · ") == now || o.name == now
                        }, ui.recents)
                            // C18T-N9, V1-150: a sound of the app's has its mark. S-n9-4: never by its name as shown, which a file of mine may have.
                            ?: lastUsed(sounds.filter { o -> com.pocketstudio.model.DefaultNames.ofLibrary(o.name.substringBefore(" · ")) == now }, ui.recents)
                    }
                }
                val soundsRoom = remember { HeldRoom() }
                val newsRoom = remember { HeldRoom() }
                var packsAt by remember { mutableIntStateOf(0) }
                // The last touch was on the packs, not on the sounds.
                var packsTouched by remember { mutableStateOf(false) }
                val elsewhere = remember(shelves, ui.mine, ui.favorites, ui.packs.installed) { favoriteFamiliesElsewhere(kind, ui.mine, ui.favorites, ui.packs.installed, shelves) }
                NeonCard(modifier = Modifier.testTag("library_sounds").onGloballyPositioned {
                    soundsAt = it.positionInParent().y.toInt()
                    // V2-372: a pack that lands brings its folders up here; the packs under the finger stay where they are.
                    val phone = ui.packs.installed.map { p -> p.id }
                    if (phone != soundsRoom.packs && soundsRoom.height > 0 && (packsTouched && packsAt - scroll.value < scroll.viewportSize || packsAt in 1..scroll.value)) {
                        scroll.dispatchRawDelta((it.size.height - soundsRoom.height).toFloat())
                    }
                    soundsRoom.packs = phone
                    soundsRoom.height = it.size.height
                }.onTouch { packsTouched = false }) {
                    SectionLabel(tr("Sons"), foldKey = SOUNDS_FOLD)
                    ShelfBrowser(
                        ShelfBrowserUi(
                            shelves, kind, recents = ui.recents, favorites = ui.favorites, playing = ui.playing, tag = "library",
                            chosen = current, chosenNote = tr("✓ Sur le pad maintenant"),
                            // The user's own sounds of this family found at once, as before (« À moi » first).
                            // « Ma bibliothèque » asked for (a live pad): there even when it is empty, to say so.
                            start = MINE.takeIf { mineOfKind || ui.startMine }, stateKey = "library_${kind}_$emptied",
                            use = tr("Poser"),
                            mine = mine.map { SoundOption(SoundRef.Mine(it.id), it.name) },
                            mineContent = { MySoundsCard(mine, null, ui, actions) },
                            // Lot C: the pieces kept from a song in its own folder (« Ma bibliothèque › Boys »).
                            mineGroupOf = { o -> (o.ref as? SoundRef.Mine)?.let { r -> mine.firstOrNull { it.id == r.id }?.origin } },
                            mineContentOf = { some ->
                                val ids = some.mapNotNull { (it.ref as? SoundRef.Mine)?.id }.toSet()
                                MySoundsCard(mine.filter { it.id in ids }, null, ui, actions)
                            },
                            search = { q -> librarySearch(q, ui, shelves, kind, ofPack = searchAsked) },
                            searchMore = { q -> PackOffers(q, ui, actions, arrived) { asked[it] = q } },
                            searchLate = asked.toMap(), morePacks = ui.packs.toDownload.isNotEmpty(),
                            searchAsked = searchAsked, searchKey = "library", searchTurn = searchTurn,
                            favoritesElsewhere = elsewhere, folded = folds.isFolded(SOUNDS_FOLD), backToFolders = true,
                            kindOf = { o -> soundKind(o.ref, ui.mine) },
                            pieces = ui.pieces,
                        ),
                        ShelfBrowserActions(
                            preview = { actions.preview(it.ref) },
                            choose = { actions.use(it.asPlaced()) },
                            toggleFavorite = { o ->
                                unstarred.toggle(starName(o), keyOf(o.ref) in ui.favorites) { actions.toggleFavorite(o.ref) }
                            },
                        ),
                    )
                    if (shelves.isEmpty() && !mineOfKind) {
                        Text(
                            // A pack is promised only while some are to come.
                            if (ui.packs.toDownload.isNotEmpty()) tr("Aucun son de ce type pour l'instant : télécharge un pack ci-dessous qui en contient.")
                            else tr("Aucun son de ce type pour l'instant."),
                            style = MaterialTheme.typography.bodyMedium, color = Neon.TextSecondary)
                    }
                    Text(tr("Touche un son pour l'écouter, « Poser » pour le mettre sur %s.", ui.target),
                        style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary)
                }
                Column(Modifier.onGloballyPositioned { packsAt = it.positionInParent().y.toInt() + newsRoom.height }.onTouch { packsTouched = true }) {
                Column(Modifier.holdsRoom(newsRoom, below = 12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                // T15-Hb1, V2-350: always under the sounds, whenever the catalogue comes: the favourites keep their place
                // from one opening to the next. New packs or richer versions published: one touch brings them all.
                AllPacksNews(ui, actions)
                // Without its pack, a style has one or two kicks to offer: the pack is proposed first.
                StylePackOffer(ui, actions, arrived)
                }
                PackList(ui, actions, arrived, show = { name ->
                    // Audit ultra round 1, n° 12: a pack on the phone shows its sounds (the search, under the eyes).
                    asked.clear()
                    searchAsked = name
                    searchTurn++
                    folds.setFolded(SOUNDS_FOLD, false)
                    scope.launch { scroll.animateScrollTo(soundsAt) }
                })
                }
            }
            if (notice != null || ready != null || unstarred.taken != null) {
                Column(
                    Modifier.align(Alignment.BottomCenter).fillMaxWidth().onSizeChanged { noticeHeight = it.height }.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    ready?.let { ReadyLine(it, Modifier.floatingNotice(Neon.Acid).padding(horizontal = 12.dp, vertical = 10.dp).testTag("library_ready")) }
                    notice?.let {
                        Text(
                            it, color = Neon.Amber, style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.floatingNotice(Neon.Amber).padding(horizontal = 12.dp, vertical = 10.dp).testTag("library_message"),
                        )
                    }
                    UnstarredNotice(unstarred, "library")
                }
            }
            }
        }
    }
}

/** S-76-4: of several sounds of one name, the one last put somewhere ([recents], the latest first); else the first. */
internal fun lastUsed(same: List<SoundOption>, recents: List<String>): SoundRef? =
    same.minByOrNull { o -> recents.indexOf(keyOf(o.ref)).let { if (it < 0) Int.MAX_VALUE else it } }?.ref

/** V1-168: the star just taken off, wherever sounds wear one, and how to give it back ([rememberStarUndo], [UnstarredNotice]). */
@androidx.compose.runtime.Stable
internal class StarUndo {
    class Taken(val name: String, val giveBack: () -> Unit)

    var taken by mutableStateOf<Taken?>(null)

    /** The star of the sound shown as [name] touched: [toggle] gives it or, when it [was] there, takes it off (said). */
    fun toggle(name: String, was: Boolean, toggle: () -> Unit) {
        taken = if (was) Taken(name, toggle) else null
        toggle()
    }
}

/** A star taken off is said a while, then no more. */
@Composable
internal fun rememberStarUndo(): StarUndo {
    val undo = remember { StarUndo() }
    LaunchedEffect(undo.taken) { if (undo.taken != null) { kotlinx.coroutines.delay(TIME_TO_UNDO_MS); undo.taken = null } }
    return undo
}

/** A sound's name as its tile shows it. */
internal fun starName(option: SoundOption): String = tr(option.name.substringBefore(" · "))

/** « … » retiré des favoris, and « Annuler »: floats over the page whose tags start with [tag]. */
@Composable
internal fun UnstarredNotice(undo: StarUndo, tag: String, modifier: Modifier = Modifier) {
    val star = undo.taken ?: return
    Row(
        modifier.floatingNotice(Neon.TextSecondary).padding(start = 12.dp, end = 4.dp).testTag("${tag}_unstarred").semantics { liveRegion = LiveRegionMode.Polite },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(tr("« %s » retiré des favoris.", star.name), style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f).padding(vertical = 8.dp))
        TextButton(onClick = { undo.taken = null; star.giveBack() }, modifier = Modifier.testTag("${tag}_unstarred_undo")) { Text(tr("Annuler")) }
    }
}

/** A message over the bottom of the list, on a ground of its own. */
@Composable
private fun Modifier.floatingNotice(color: androidx.compose.ui.graphics.Color): Modifier {
    val shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp)
    return fillMaxWidth().background(Neon.Background.copy(alpha = 0.96f), shape).border(1.dp, color.copy(alpha = 0.6f), shape)
}

/** V2-372: the tallest a part of the list was since the library opened, at the [width] it has. */
private class HeldRoom {
    var height = 0
    var width = 0
    /** The packs on the phone when it was that tall. */
    var packs: List<String> = emptyList()
    /** Its pack was on its way. */
    var awaited = false
}

/** V2-372: keeps the [room] it once took: what goes away at the end of a download lets nothing under it move up. */
private fun Modifier.holdsRoom(room: HeldRoom, below: androidx.compose.ui.unit.Dp = 0.dp) = layout { measurable, constraints ->
    val placed = measurable.measure(constraints)
    if (room.width != constraints.maxWidth) room.height = 0
    room.width = constraints.maxWidth
    room.height = maxOf(room.height, placed.height)
    layout(placed.width, if (room.height == 0) 0 else room.height + below.roundToPx()) { placed.place(0, 0) }
}

/** Tells of every touch inside, and takes none. */
private fun Modifier.onTouch(touched: () -> Unit) = pointerInput(Unit) {
    awaitEachGesture {
        awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
        touched()
    }
}

/** Measured, so that its room is there, and neither shown nor said. */
private fun Modifier.onlyItsRoom() = clearAndSetSemantics {}.layout { measurable, constraints ->
    val kept = measurable.measure(constraints)
    layout(kept.width, kept.height) {}
}

/** What the sounds' card is remembered folded by. */
private const val SOUNDS_FOLD = "Sons de la bibliothèque"

/**
 * T18-17, V2-064: the packs seen downloading on this screen and now on the phone, while « C'est prêt » is said: it is
 * then also said where « Télécharger » was touched.
 */
@Composable
private fun rememberArrivedPacks(packs: PacksUi): Set<String> {
    var seen by rememberSaveable { mutableStateOf(arrayListOf<String>()) }
    val new = packs.downloading.keys - seen.toSet()
    LaunchedEffect(new) { if (new.isNotEmpty()) seen = ArrayList(seen + new) }
    if (packs.readyNote == null) return emptySet()
    return packs.installed.map { it.id }.filter { it in seen && it !in packs.downloading }.toSet()
}

/** The green « C'est prêt » of one pack, where its « Télécharger » was. */
@Composable
private fun PackReadyLine(name: String, tag: String, modifier: Modifier = Modifier) =
    ReadyLine(tr("C'est prêt : le pack « %s » est sur ton téléphone.", packShown(name)), modifier.testTag(tag))

/**
 * T18-17, V2-142: the other families that hold a favourite this one cannot show, by their shown names. A favourite whose
 * pack is gone from the phone is in no family.
 */
internal fun favoriteFamiliesElsewhere(
    kind: String, mine: List<com.pocketstudio.model.MySound>, favorites: List<String>, installed: List<PackManifest>, shelves: List<SoundShelf>,
): List<String> {
    val shown = (shelves.flatMap { it.all }.map { keyOf(it.ref) } + mine.map { keyOf(SoundRef.Mine(it.id)) }).toSet()
    val families = favorites.filter { it !in shown }.mapNotNull { key ->
        val id = key.substringAfter(':')
        when (key.substringBefore(':')) {
            "pack" -> installed.firstOrNull { it.id == id.substringBefore('/') }
                ?.sounds?.firstOrNull { it.file == id.substringAfter('/') }?.kind
            "party" -> com.pocketstudio.model.PartySounds.byId(id)?.kind
            "kit" -> StarterWizard.Role.entries.firstOrNull { id.toIntOrNull() in it.builtIn }?.packKind
            else -> null
        }
    }
    return SoundPacks.KIND_LABELS.filterKeys { it != kind && it in families }.values.map { tr(it) }
}

/**
 * C18T-N9, V1-150: the sound as « Poser » hands it over: one of the app's keeps where it comes from in its name (the pad
 * then says it in the interface's language, as its tile does); one of the user's keeps its own name.
 */
internal fun SoundOption.asPlaced(): SoundOption =
    if (ref is SoundRef.Mine) this
    else copy(name = com.pocketstudio.model.DefaultNames.ofLibrary(name.substringBefore(" · ")) + name.substring(name.substringBefore(" · ").length))

/**
 * Audit ultra round 1, n° 11: « funk » found nothing while the « Disco / funk » pack was one download
 * away: the packs not on the phone whose name holds the words, each with its « Télécharger ».
 */
@Composable
private fun PackOffers(query: String, ui: LibraryUi, actions: LibraryActions, arrived: Set<String>, asked: (String) -> Unit) {
    val words = com.pocketstudio.model.PackSearch.fold(query).split(' ').filter { it.isNotBlank() }
    if (words.isEmpty()) return
    val index = (ui.packs.index as? IndexState.Ready)?.index ?: return
    val offers = index.packs.filter { entry ->
        (entry.id in arrived || ui.packs.installed.none { it.id == entry.id }) &&
            words.all { w -> listOf(entry.name, tr(entry.name), entry.id).any { w in com.pocketstudio.model.PackSearch.fold(it) } }
    }
    if (offers.isEmpty()) return
    if (offers.any { it.id !in arrived }) Text(tr("À télécharger pour « %s » :", query), style = MaterialTheme.typography.bodyMedium, color = Neon.TextPrimary, modifier = Modifier.testTag("library_offers"))
    offers.forEach { entry ->
        if (entry.id in arrived) return@forEach PackReadyLine(entry.name, "library_offer_ready_${entry.id}")
        val progress = ui.packs.downloading[entry.id]
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(tr(entry.name))
                Text("${com.pocketstudio.model.i18n.trCount(entry.sounds, "1 son", "%d sons")} · ${entry.sizeLabel}", style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary)
                if (progress != null) LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth(), color = Neon.Cyan)
            }
            if (progress == null) {
                OutlinedButton(onClick = { asked(entry.id); actions.download(entry.id) }, modifier = Modifier.testTag("library_offer_${entry.id}")) { Text(tr("Télécharger")) }
            }
        }
    }
}

/** « Tes chansons séparées »: each song's « Découper », its stems' pieces then go on the pads. */
@Composable
private fun SeparatedSongs(songs: List<Pair<String, String>>, cut: (String) -> Unit) {
    NeonCard(accent = com.pocketstudio.app.remix.SONG_COLOR, modifier = Modifier.testTag("library_songs")) {
        SectionLabel(tr("Tes chansons séparées"), color = com.pocketstudio.app.remix.SONG_COLOR)
        Text(
            tr("Leurs pistes (voix, batterie, basse, le reste) se découpent en bouts pour tes pads : coupe, puis touche « Sur un pad »."),
            style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary,
        )
        songs.forEach { (id, name) ->
            androidx.compose.material3.OutlinedButton(onClick = { cut(id) }, modifier = Modifier.fillMaxWidth().testTag("library_cut_$id")) {
                Icon(Icons.Filled.ContentCut, contentDescription = null)
                Text(" " + tr("Découper « %s »", bareName(name)), maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
            }
        }
    }
}

/**
 * The families of the library, in the app's order; those that hold sounds the user kept come
 * first (found at once), and « Boucles » shows only then (no pack sound is a loop to put on a pad).
 */
internal fun libraryKinds(mine: List<com.pocketstudio.model.MySound>): List<String> {
    val own = mine.map { it.kind }.toSet()
    val all = SoundPacks.KIND_LABELS.keys.filter { it != "loop" || it in own }
    return all.filter { it in own } + all.filter { it !in own }
}

/** A kept sound found by a search: its name (as saved and as shown) or its family's. */
private fun matches(s: com.pocketstudio.model.MySound, query: String): Boolean {
    // DIALOG-12/13 (lot BIBLIO-2): folded as every other search (« cirpma » finds « çırpma »), the kind's everyday words too.
    val q = com.pocketstudio.model.PackSearch.fold(query)
    if (q.isEmpty()) return false
    val label = SoundPacks.KIND_LABELS[s.kind].orEmpty()
    val names = listOf(s.name, com.pocketstudio.model.DefaultNames.shownSample(s.name), label, tr(label))
    return names.any { q in com.pocketstudio.model.PackSearch.fold(it) } || q in com.pocketstudio.model.PackSearch.fold(com.pocketstudio.model.PackSearch.everyday(s.kind))
}

/** « de Boys · 98 BPM · La mineur · 2,4 s »: what is known of a kept sound (A9: the song a piece was cut from first). */
internal fun mySoundDetails(s: com.pocketstudio.model.MySound): String = listOfNotNull(
    s.song?.let { tr("de %s", it) },
    s.bpm.takeIf { it > 0 }?.let { "%.0f BPM".format(it) },
    com.pocketstudio.app.remix.SongInfo(root = s.root.takeIf { it in 0..11 }, minor = s.minor).keyLabel,
    tr("%.1f s", s.seconds),
).joinToString(" · ")

/**
 * The user's own sounds, as the app's are shown (the same tiles, in their family's colour), with
 * an « À moi » badge: touch to hear, « Poser » to use, ✎ to rename, file elsewhere or delete.
 * [kind] null: the sounds of several families (« Ma bibliothèque » whole, a search), each in its own colour.
 */
@Composable
private fun MySoundsCard(sounds: List<com.pocketstudio.model.MySound>, kind: String?, ui: LibraryUi, actions: LibraryActions) {
    var editing by rememberSaveable { mutableStateOf<String?>(null) }
    // The sound being renamed: its card above the others.
    editing?.let { id ->
        val s = sounds.firstOrNull { it.id == id }
        if (s == null) editing = null else MySoundEditor(s, actions, onDone = { editing = null })
    }
    // Tour 9, R9: it lies inside the « Sons » card, so no card of its own (a card in a card took 32 dp off each tile).
    Column(Modifier.fillMaxWidth().testTag("library_mine"), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SectionLabel(tr("Ma bibliothèque"))
        TileGrid(sounds.size, minTileWidth = 260.dp) { i, m ->
            val s = sounds[i]
            val look = SoundLooks.of(kind ?: s.kind)
            val ref = SoundRef.Mine(s.id)
            val playing = ui.playing == ref
            SoundTile(
                // A9 (audit remix 1215): a piece's name without its song, « de <chanson> » said under it.
                title = com.pocketstudio.model.DefaultNames.shownSample(s.shortName), icon = if (playing) Icons.Filled.GraphicEq else look.icon,
                accent = look.color, selected = playing, onClick = { actions.preview(ref) },
                // Tour 9, R9: « À moi » starts the line under the name (a pill beside it took a third of the name's room).
                subtitle = tr("À moi") + " · " + if (playing) tr("En écoute… touche pour arrêter") else mySoundDetails(s),
                trailing = {
                    // Tour 9, R9 (audit remix 1215): the pencil over « Poser », not beside it, so a 30-letter name keeps
                    // two lines of room in the tile.
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        IconButton(onClick = { editing = s.id }, modifier = Modifier.testTag("library_mine_edit_$i")) {
                            Icon(Icons.Filled.Edit, contentDescription = tr("Modifier %s", com.pocketstudio.model.DefaultNames.shownSample(s.name)), tint = Neon.TextSecondary)
                        }
                        FilledTonalButton(onClick = { actions.use(SoundOption(ref, s.name)) }, contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp),
                            modifier = Modifier.pressScale().testTag("library_mine_use_$i")) { Text(tr("Poser"), maxLines = 1) }
                    }
                },
                modifier = m.testTag("library_mine_$i"),
            )
        }
        // Tour 9, R9: « Touche un son pour l'écouter… » is said once, under the whole « Sons » card that holds this one.
    }
}

/**
 * Rename a kept sound, put it in another family, or delete it (asked first): a card in place of
 * its tile, in the library itself (the name typed with the sounds still in view).
 */
@Composable
internal fun MySoundEditor(s: com.pocketstudio.model.MySound, actions: LibraryActions, onDone: () -> Unit) {
    var name by rememberSaveable(s.id) { mutableStateOf(com.pocketstudio.model.DefaultNames.shownSample(s.name)) }
    var kind by rememberSaveable(s.id) { mutableStateOf(s.kind) }
    var deleting by rememberSaveable(s.id) { mutableStateOf(false) }
    NeonCard(accent = SoundLooks.of(kind).color, modifier = Modifier.testTag("library_mine_editor")) {
        SectionLabel(tr("Mon son"))
        // Round 2, n° 26: the name selected at the touch, what is typed replaces it.
        com.pocketstudio.app.ui.SelectAllTextField(
            value = name, onValueChange = { name = it.take(com.pocketstudio.model.MySounds.MAX_NAME) },
            label = { Text(tr("Nom")) }, modifier = Modifier.fillMaxWidth().testTag("library_mine_name"),
        )
        Text(tr("Famille"), style = MaterialTheme.typography.labelLarge, color = Neon.TextSecondary)
        // V1-167: the row opens on the sound's own family (the twentieth of the row for a noise).
        val families = rememberScrollState()
        var ownAt by remember(s.id) { mutableStateOf<Int?>(null) }
        val before = with(LocalDensity.current) { 40.dp.roundToPx() }
        val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
        LaunchedEffect(ownAt) { ownAt?.let { families.scrollTo((it - before).coerceAtLeast(0)) } }
        Row(Modifier.fadingEdges(families).horizontalScroll(families), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            com.pocketstudio.model.MySounds.KINDS.forEach { k ->
                val label = SoundPacks.KIND_LABELS.getValue(k)
                val look = SoundLooks.of(k)
                FamilyChip(tr(label), look.icon, look.color, selected = kind == k, onClick = { kind = k },
                    modifier = (if (k == s.kind) Modifier.onGloballyPositioned {
                        // How far from the row's start: its right end in Arabic, where a scroll of 0 is.
                        val left = it.positionInParent().x.toInt()
                        if (ownAt == null) ownAt = if (rtl) (it.parentLayoutCoordinates?.size?.width ?: 0) - left - it.size.width else left
                    } else Modifier)
                        .testTag("library_mine_kind_$k"))
            }
        }
        Text(mySoundDetails(s), style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary)
        // C18-langues-18: a word that does not fit goes down whole, never cut in two.
        @OptIn(ExperimentalLayoutApi::class)
        FlowRow(Modifier.fillMaxWidth()) {
            TextButton(onClick = { deleting = true }, modifier = Modifier.testTag("library_mine_delete")) { Text(tr("Supprimer"), color = Neon.RedText, maxLines = 1, softWrap = false) }
            FlowRow(Modifier.weight(1f), horizontalArrangement = Arrangement.End) {
                TextButton(onClick = onDone, modifier = Modifier.testTag("library_mine_cancel")) { Text(tr("Annuler"), maxLines = 1, softWrap = false) }
                FilledTonalButton(
                    onClick = {
                        onDone()
                        val shown = com.pocketstudio.model.DefaultNames.shownSample(s.name)
                        if (name.isNotBlank() && name.trim() != shown) actions.renameMine(s.id, name.trim())
                        if (kind != s.kind) actions.setMineKind(s.id, kind)
                    },
                    modifier = Modifier.testTag("library_mine_save"),
                    // AIL-46: « Enregistrer » is the microphone's word in some languages.
                ) { Text(tr("Garder"), maxLines = 1, softWrap = false) }
            }
        }
    }
    if (deleting) {
        ScaledAlertDialog(
            onDismissRequest = { deleting = false },
            title = { Text(tr("Supprimer ce son ?")) },
            text = { Text(tr("« %s » quitte ta bibliothèque. Les projets qui l'utilisent gardent leur copie.", bareName(com.pocketstudio.model.DefaultNames.shownSample(s.name)))) },
            confirmButton = {
                TextButton(onClick = { deleting = false; onDone(); actions.deleteMine(s.id) }, modifier = Modifier.testTag("library_mine_delete_confirm")) {
                    Text(tr("Supprimer"), color = Neon.RedText)
                }
            },
            dismissButton = { TextButton(onClick = { deleting = false }) { Text(tr("Annuler")) } },
        )
    }
}

/** How long a notice about the user's own sounds stays on the screen before it counts as read. */
private const val TIME_TO_READ_MS = 1_000L

/** V1-168: how long « Annuler » stays after a star taken off. */
private const val TIME_TO_UNDO_MS = 8_000L

/** Whether this screen's activity goes away only to come back (a configuration change). */
private tailrec fun android.content.Context.isRebuilding(): Boolean = when (this) {
    is android.app.Activity -> isChangingConfigurations
    is android.content.ContextWrapper -> baseContext.isRebuilding()
    else -> false
}

/** The id of the "other sounds of the kit" category. */
internal const val KIT_OTHER_CATEGORY = "kit_other"

/**
 * The categories of [kind] in the library: the packs of the project's style first ([styleId]),
 * the kit's own voice(s) for that kind, then the kit's other voices (a tom or a rim can make a
 * kick or a snare), then the other packs.
 */
internal fun libraryChoices(kind: String, installed: List<PackManifest>, styleId: String?): List<SoundCategory> {
    val role = StarterWizard.Role.entries.firstOrNull { it.id == kind } ?: return libraryCategories(kind, installed)
    val categories = soundCategories(role, styleId, installed).toMutableList()
    // Names in French, as a project stores them (shown translated).
    val others = DrumKitInfo.names.indices.filter { it !in role.builtIn }
        .map { SoundOption(SoundRef.Kit(it), com.pocketstudio.model.i18n.I18n.frenchOf(DrumKitInfo.names[it])) }
    val kit = categories.indexOfFirst { it.id == KIT_CATEGORY }
    categories.add(kit + 1, SoundCategory(KIT_OTHER_CATEGORY, tr("Autres sons du kit"), others))
    return categories
}

/** The style the assistant made the project from, read from its name (« Trap », « Trap 2 »), if any. */
internal fun styleOfProject(name: String): String? =
    StarterWizard.STYLES.filter { name == it.name || name.startsWith(it.name + " ") }.maxByOrNull { it.name.length }?.id

/**
 * The packs that make the project's style sound right, not yet on the device: one button gets
 * them all (the library otherwise offers only the kit's one or two sounds of a kind).
 */
@Composable
private fun StylePackOffer(ui: LibraryUi, actions: LibraryActions, arrived: Set<String>) {
    val style = ui.styleId?.let(StarterWizard::style) ?: return
    val index = (ui.packs.index as? IndexState.Ready)?.index ?: return
    val ofStyle = style.packs.mapNotNull { id -> index.packs.firstOrNull { it.id == id } }
    val missing = ofStyle.filter { e -> ui.packs.installed.none { it.id == e.id } }
    if (missing.isEmpty()) return ofStyle.filter { it.id in arrived }.forEach { PackReadyLine(it.name, "library_style_ready_${it.id}") }
    val downloading = missing.mapNotNull { ui.packs.downloading[it.id] }
    NeonCard(accent = Neon.Cyan, modifier = Modifier.testTag("library_style_packs")) {
        SectionLabel(tr("Les vrais sons du style"))
        Text(
            tr("Plus de sons %s : %s (%s), à télécharger seulement si tu veux.", tr(style.name), missing.joinToString(com.pocketstudio.model.i18n.listComma()) { packShown(it.name) }, mb(missing.sumOf { it.sizeBytes })),
            style = MaterialTheme.typography.bodyMedium,
        )
        if (downloading.isNotEmpty()) {
            LinearProgressIndicator(progress = { downloading.average().toFloat() }, modifier = Modifier.fillMaxWidth(), color = Neon.Cyan)
        } else {
            androidx.compose.material3.Button(
                onClick = { missing.forEach { actions.download(it.id) } },
                modifier = Modifier.pressScale().fillMaxWidth().testTag("library_style_packs_download"),
            ) { Text(tr("Télécharger les sons du style")) }
        }
    }
}

/** V2-295: by the names as shown, in the alphabetical order of the language read (É with E). */
private fun sortedForReading(packs: List<com.pocketstudio.model.PackEntry>): List<com.pocketstudio.model.PackEntry> {
    val order = java.text.Collator.getInstance(com.pocketstudio.model.i18n.I18n.lang.locale)
    return packs.sortedWith { a, b -> order.compare(packShown(a.name), packShown(b.name)) }
}

/** Every pack of the index: installed (its size, delete), downloading, or to download. */
@Composable
private fun PackList(ui: LibraryUi, actions: LibraryActions, arrived: Set<String>, show: (String) -> Unit = {}) {
    val packs = ui.packs
    var deleting by rememberSaveable { mutableStateOf<String?>(null) }
    // The confirmation of « Tout télécharger » (null: closed).
    var asking by rememberSaveable { mutableStateOf<Boolean?>(null) }
    NeonCard(modifier = Modifier.testTag("library_packs")) {
        SectionLabel(tr("Packs de sons"), help = Glossary.SOUND_PACK)
        when (val index = packs.index) {
            IndexState.Loading -> Text(tr("Chargement de la liste…"), color = Neon.TextSecondary)
            IndexState.Unavailable -> Text(tr("Aucun pack à télécharger : les sons intégrés sont tous là, prêts à servir."), color = Neon.TextSecondary)
            is IndexState.Failed -> Text(index.message, color = Neon.Amber)
            is IndexState.Ready -> {
                Text(tr("À télécharger seulement si tu veux ; chaque pack peut se supprimer pour libérer la place."),
                    style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary)
                val all = packs.toDownload
                val offered = all.isNotEmpty() && packs.queue == null
                val buttonRoom = remember { HeldRoom() }
                if (offered || buttonRoom.height > 0) androidx.compose.foundation.layout.Box(Modifier.fillMaxWidth().holdsRoom(buttonRoom)) {
                    if (offered) androidx.compose.material3.Button(
                        onClick = { asking = false },
                        modifier = Modifier.pressScale().fillMaxWidth().testTag("library_download_all"),
                    ) {
                        Icon(Icons.Filled.CloudDownload, contentDescription = null)
                        val size = mb(com.pocketstudio.model.PackCatalog.totalBytes(all))
                        // C18-langues-31: one pack left, said in the singular.
                        Text(" " + if (all.size == 1) tr("Tout télécharger (1 pack, %s)", size) else tr("Tout télécharger (%1\$d packs, %2\$s)", all.size, size))
                    }
                }
                val coming = packs.queue?.ids.orEmpty()
                val sorted = remember(index.index, com.pocketstudio.model.i18n.I18n.lang) { sortedForReading(index.index.packs) }
                sorted.forEach { entry ->
                    val installed = packs.installed.any { it.id == entry.id }
                    val progress = packs.downloading[entry.id]
                    val outdated = entry.id in packs.outdated
                    val shows = installed && progress == null && !(outdated && packs.queue == null)
                    // V2-372: what a pack brings (its links, « C'est prêt ») has its room as soon as it is asked for: its
                    // end moves no other pack. Deleted, stopped or failed (a new version too): the room goes, no hole stays.
                    val room = remember(entry.id) { HeldRoom() }
                    val awaited = progress != null || entry.id in coming
                    if (!awaited && (!installed || outdated && room.awaited)) room.height = 0
                    room.awaited = awaited
                    Column(Modifier.fillMaxWidth().holdsRoom(room), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.heightIn(min = 48.dp).testTag("library_pack_${entry.id}")) {
                        Column(Modifier.weight(1f)) {
                            Text(tr(entry.name))
                            Text(
                                com.pocketstudio.model.i18n.trCount(entry.sounds, "1 son", "%d sons") + " · " +
                                    if (installed) tr("%s sur l'appareil", mb(ui.sizes[entry.id] ?: entry.sizeBytes)) else entry.sizeLabel,
                                style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary,
                            )
                            if (outdated) Text(tr("Nouvelle version : plus de sons"), style = MaterialTheme.typography.labelSmall, color = Neon.Acid)
                            if (progress != null) LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth(), color = Neon.Cyan)
                        }
                        when {
                            progress != null -> TextButton(onClick = { actions.cancelDownload(entry.id) }) { Text(tr("Annuler")) }
                            packs.queue != null && !installed -> {}
                            outdated && packs.queue == null -> OutlinedButton(onClick = { actions.download(entry.id) }, modifier = Modifier.testTag("library_update_${entry.id}")) {
                                Text(tr("Mettre à jour"))
                            }
                            installed -> TextButton(onClick = { deleting = entry.id }, modifier = Modifier.testTag("library_delete_${entry.id}")) {
                                Text(tr("Supprimer"), color = Neon.RedText)
                            }
                            else -> OutlinedButton(onClick = { actions.download(entry.id) }, modifier = Modifier.testTag("library_download_${entry.id}")) {
                                Text(tr("Télécharger"))
                            }
                        }
                    }
                    // Audit ultra round 1, n° 12: a pack downloaded was nowhere to be found (« Supprimer » only).
                    // Tour 10, mo27: what opens its sounds is a link row (rule 12), under the pack's line.
                    if (shows) {
                        LinkRow(
                            tr("Voir ses sons"), onClick = { show(entry.name) },
                            modifier = Modifier.testTag("library_show_${entry.id}"), icon = Icons.Filled.LibraryMusic,
                        )
                        PackKitLink(entry.id, entry.name, packs, actions.useKit)
                    } else if (awaited) {
                        LinkRow(tr("Voir ses sons"), onClick = {}, modifier = Modifier.clearAndSetSemantics {}, icon = Icons.Filled.LibraryMusic, enabled = false)
                        if (actions.useKit != null && !com.pocketstudio.model.MultiInstruments.isInstrument(entry)) {
                            KitRow(entry.name, Modifier.onlyItsRoom()) {}
                        }
                        // « C'est prêt » is never said of what the queue brings.
                        if (progress != null) PackReadyLine(entry.name, "", Modifier.onlyItsRoom())
                    }
                    // T18-17, V2-064: said again where « Télécharger » was just touched.
                    if (entry.id in arrived) PackReadyLine(entry.name, "library_ready_${entry.id}")
                    }
                }
                // Some packs' sounds come out of Stable Audio Open: its licence asks for the mention.
                Text(
                    "Powered by Stability AI · Stable Audio Open, " + tr("licence Stability AI Community."),
                    style = MaterialTheme.typography.labelSmall, color = Neon.TextSecondary, modifier = Modifier.testTag("library_powered"),
                )
            }
        }
    }
    asking?.let { complete ->
        DownloadAllDialog(ui, complete, onDismiss = { asking = null }, onConfirm = { asking = null; actions.downloadAll(complete) })
    }
    deleting?.let { id ->
        val entry = (packs.index as? IndexState.Ready)?.index?.packs?.firstOrNull { it.id == id }
        val name = entry?.name?.let { packName -> tr(packName) } ?: id
        // AIL-24: a project copies the sounds of a pack, but only names an instrument.
        val instrument = entry?.let(com.pocketstudio.model.MultiInstruments::isInstrument) == true || packs.installed.any { it.id == id && it.instrument != null }
        ScaledAlertDialog(
            onDismissRequest = { deleting = null },
            title = { Text(tr("Supprimer le pack ?")) },
            text = { Text(if (instrument) tr("« %s » quitte l'appareil. Dans tes projets, les pistes qui l'utilisent joueront leur son de synthé tant que tu ne l'as pas retéléchargé.", name) else tr("Les sons de « %s » quittent l'appareil. Tes projets gardent ceux qu'ils utilisent ; pour les autres, il faudra retélécharger le pack.", name)) },
            confirmButton = {
                TextButton(onClick = { deleting = null; actions.deletePack(id) }, modifier = Modifier.testTag("library_delete_confirm")) {
                    Text(tr("Supprimer"), color = Neon.RedText)
                }
            },
            dismissButton = { TextButton(onClick = { deleting = null }) { Text(tr("Annuler")) } },
        )
    }
}

/** T18-17, V2-099: a pack with drums goes whole on the pads in one touch, as « Kit ▾ » does in the drums. */
@Composable
private fun PackKitLink(id: String, name: String, packs: PacksUi, useKit: ((String) -> Unit)?) {
    if (useKit == null || packs.installed.none { it.id == id && com.pocketstudio.model.PackKits.hasDrums(it) }) return
    KitRow(name, Modifier.testTag("library_kit_$id")) { useKit(id) }
}

@Composable
private fun KitRow(name: String, modifier: Modifier, onClick: () -> Unit) =
    LinkRow(tr("Mettre les sons du kit %s sur les pads", packShown(name)), onClick = onClick, modifier = modifier, icon = Icons.Filled.GridView)

private fun mb(bytes: Long) = when {
    bytes < 1_000_000 -> tr("%d ko", (bytes / 1000).coerceAtLeast(1))
    bytes < 1_000_000_000 -> tr("%.1f Mo", bytes / 1e6)
    else -> tr("%.2f Go", bytes / 1e9)
}

/**
 * Between the sounds and the packs: the download-all queue while it runs (which pack, how far, Stop), or
 * a badge when packs were published or enriched since the user last looked (« Tout compléter »).
 */
@Composable
private fun AllPacksNews(ui: LibraryUi, actions: LibraryActions) {
    val packs = ui.packs
    val queue = packs.queue
    var asking by rememberSaveable { mutableStateOf(false) }
    if (queue != null) {
        NeonCard(accent = Neon.Cyan, modifier = Modifier.testTag("library_queue")) {
            SectionLabel(tr("Téléchargement de la bibliothèque"))
            Text(
                if (queue.current != null) tr("Pack %1\$d sur %2\$d : %3\$s", queue.done + 1, queue.count, tr(queue.current)) else tr("Presque fini…"),
                style = MaterialTheme.typography.bodyMedium,
            )
            LinearProgressIndicator(progress = { queue.fraction }, modifier = Modifier.fillMaxWidth(), color = Neon.Cyan)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(tr("Tu peux continuer à jouer pendant ce temps."), style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary, modifier = Modifier.weight(1f))
                TextButton(onClick = actions.cancelAll, modifier = Modifier.testTag("library_queue_stop")) { Text(tr("Arrêter")) }
            }
        }
        return
    }
    val news = packs.toComplete
    if (news.isEmpty()) return
    val updates = news.count { it.id in packs.outdated }
    NeonCard(accent = Neon.Acid, modifier = Modifier.testTag("library_news")) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            SectionLabel(tr("Nouveaux sons"), Modifier.weight(1f))
            // The badge: how many packs are new or richer.
            Text(
                "${news.size}", color = Neon.Background, style = MaterialTheme.typography.labelLarge,
                modifier = Modifier.background(Neon.Acid, androidx.compose.foundation.shape.CircleShape).padding(horizontal = 8.dp, vertical = 2.dp).testTag("library_news_badge"),
            )
        }
        Text(
            when {
                updates == 0 -> tr("Nouveaux packs à découvrir : %1\$d (%2\$s).", news.size, mb(com.pocketstudio.model.PackCatalog.totalBytes(news)))
                updates == news.size -> tr("Packs enrichis de nouveaux sons : %1\$d (%2\$s).", news.size, mb(com.pocketstudio.model.PackCatalog.totalBytes(news)))
                else -> tr("Nouveaux packs : %1\$d · mises à jour : %2\$d (%3\$s).", news.size - updates, updates, mb(com.pocketstudio.model.PackCatalog.totalBytes(news)))
            },
            style = MaterialTheme.typography.bodyMedium,
        )
        androidx.compose.material3.Button(onClick = { asking = true }, modifier = Modifier.pressScale().fillMaxWidth().testTag("library_complete_all")) {
            Text(tr("Tout compléter"))
        }
    }
    if (asking) DownloadAllDialog(ui, complete = true, onDismiss = { asking = false }, onConfirm = { asking = false; actions.downloadAll(true) })
}

/** What « Tout télécharger » / « Tout compléter » will fetch, its size, and a word about mobile data. */
@Composable
private fun DownloadAllDialog(ui: LibraryUi, complete: Boolean, onDismiss: () -> Unit, onConfirm: () -> Unit) {
    val entries = if (complete) ui.packs.toComplete else ui.packs.toDownload
    val size = mb(com.pocketstudio.model.PackCatalog.totalBytes(entries))
    ScaledAlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (complete) tr("Tout compléter ?") else tr("Tout télécharger ?")) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    if (entries.size == 1) tr("1 pack, %s en tout. Si la connexion coupe, ça reprend où ça s'était arrêté.", size)
                    else tr("%1\$d packs, %2\$s en tout. Ils arrivent l'un après l'autre ; si la connexion coupe, ça reprend où ça s'était arrêté.", entries.size, size),
                )
                if (ui.metered) {
                    Text(tr("Tu n'es pas en Wi-Fi : ça compte sur ton forfait mobile. Mieux vaut attendre le Wi-Fi."),
                        color = Neon.Amber, modifier = Modifier.testTag("library_all_metered"))
                } else {
                    Text(tr("Conseil : en Wi-Fi, c'est plus rapide et ça ne touche pas ton forfait."), style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary)
                }
            }
        },
        confirmButton = { TextButton(onClick = onConfirm, modifier = Modifier.testTag("library_all_confirm")) { Text(tr("Télécharger")) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(tr("Annuler")) } },
    )
}

/**
 * The sounds that match [query]: the user's own (name or family), the party sounds, then the
 * downloaded packs' (name, tags, kind, pack), to hear and place. T18-17, V2-108: those of the family open, [kind], come
 * first (the built-in kit's in [shelves] are all of it), a pack of this very name before the others; V2-065: when that
 * pack was asked for ([ofPack], « Voir ses sons »), all its sounds come before anything else. Nothing is cut here: the
 * browser shows the first ones, so none may be left out before they are sorted.
 */
internal fun librarySearch(query: String, ui: LibraryUi, shelves: List<SoundShelf> = emptyList(), kind: String? = null, ofPack: String? = null): List<SoundOption> {
    val q = query.trim().lowercase()
    if (q.isEmpty()) return emptyList()
    val mine = ui.mine.filter { matches(it, query) }.map { SoundOption(SoundRef.Mine(it.id), it.name) }
    // Audit ultra round 3, n° 33 (seats F a, D b): « caisse », « conga », « davul », « trampet » found nothing while the
    // built-in kit has them: the kit's sounds are searched too, by every name they show (Pro and everyday words).
    val kit = shelves.flatMap { it.all }.filter { it.ref is SoundRef.Kit }.distinctBy { it.ref }.filter { nameFound(query, it.name) }
    val party = com.pocketstudio.model.PartySounds.ALL
        .filter { s -> listOf(s.name, s.group, com.pocketstudio.model.PartySounds.FAMILY).any { nameFound(query, it) } }
        .map { SoundOption(SoundRef.Party(it.id), it.name) }
    val packs = com.pocketstudio.model.PackSearch.find(query, ui.packs.installed, limit = Int.MAX_VALUE)
        .map { hit -> SoundOption(SoundRef.Pack(hit.pack.id, hit.sound), "${hit.sound.name} · ${hit.pack.name}") }
    val found = mine + kit + party + packs
    val words = com.pocketstudio.model.PackSearch.fold(query)
    val named = ui.packs.installed.filter { com.pocketstudio.model.PackSearch.fold(it.name) == words }.map { it.id }.toSet()
    val wanted = ofPack != null && com.pocketstudio.model.PackSearch.fold(ofPack) == words
    fun ofNamed(o: SoundOption) = (o.ref as? SoundRef.Pack)?.let { it.packId in named } ?: false
    return found.sortedWith(
        compareBy(
            { wanted && !ofNamed(it) },
            { kind != null && it.ref !is SoundRef.Kit && soundKind(it.ref, ui.mine) != kind },
            { it.ref is SoundRef.Pack && !ofNamed(it) },
        ),
    )
}

/**
 * A name (in French, as stored) found by [query] as it is written, as the app shows it in the language, or as its
 * everyday word (« grosse caisse » finds « Kick » in Pro too); accents and capitals do not count.
 */
internal fun nameFound(query: String, name: String): Boolean {
    val words = com.pocketstudio.model.PackSearch.fold(query).split(' ').filter { it.isNotBlank() }
    if (words.isEmpty()) return false
    val plain = com.pocketstudio.model.i18n.I18n.EVERYDAY[name]
    // DIALOG-12 (lot BIBLIO-2): the common word of each language too (« alkış » finds the clap).
    val everyday = com.pocketstudio.model.PackSearch.everyday(name)
    val text = listOfNotNull(name, tr(name), plain, plain?.let { tr(it) }, everyday).joinToString(" ") { com.pocketstudio.model.PackSearch.fold(it) }
    return words.all { it in text }
}

/** The kind of a sound, for its tile's colour in a mixed list. */
internal fun soundKind(ref: SoundRef, mine: List<com.pocketstudio.model.MySound>): String? = when (ref) {
    is SoundRef.Pack -> ref.sound.kind
    is SoundRef.Party -> com.pocketstudio.model.PartySounds.byId(ref.id)?.kind
    is SoundRef.Mine -> mine.firstOrNull { it.id == ref.id }?.kind
    else -> null
}
