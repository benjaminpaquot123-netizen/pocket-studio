package com.pocketstudio.app.sounds

import com.pocketstudio.model.i18n.tr
import com.pocketstudio.model.SoundShelves
import com.pocketstudio.app.library.MINE
import com.pocketstudio.app.library.ShelfBrowser
import com.pocketstudio.app.library.ShelfBrowserActions
import com.pocketstudio.app.library.ShelfBrowserUi
import com.pocketstudio.app.library.SoundOption
import com.pocketstudio.app.library.SoundRef
import com.pocketstudio.app.library.SoundShelf
import com.pocketstudio.app.library.keyOf
import com.pocketstudio.app.library.shelfSearch
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.remember

import com.pocketstudio.ui.fadingHorizontalScroll
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.pocketstudio.model.NamedSound
import com.pocketstudio.model.PlaitsPatch
import com.pocketstudio.model.SoundCategories
import com.pocketstudio.model.SynthPatch
import com.pocketstudio.model.TrackRoles
import com.pocketstudio.ui.FamilyChip
import com.pocketstudio.ui.Neon
import com.pocketstudio.ui.SoundTile
import com.pocketstudio.ui.TileGrid

/**
 * T12-35: the ☆ of the ready-made synth sounds, by [presetMark], in the same notebook as the other sounds'; null: no ☆
 * (a browser shown alone). Beside the browser, not in [SoundBrowserUi]: the screens rebuild it field by field.
 */
internal val LocalPresetStars = androidx.compose.runtime.compositionLocalOf<com.pocketstudio.app.library.SoundMarksUi?> { null }

/** Gives the browsers of [content] their ☆ ([LocalPresetStars]), from the app's one notebook. */
@Composable
internal fun PresetStars(content: @Composable () -> Unit) {
    val vm: com.pocketstudio.app.library.SoundLibraryViewModel = androidx.lifecycle.viewmodel.compose.viewModel()
    val favorites by vm.favorites.collectAsStateWithLifecycle()
    val stars = remember(vm, favorites) { com.pocketstudio.app.library.SoundMarksUi(favorites = favorites, toggle = vm::toggleFavorite) }
    androidx.compose.runtime.CompositionLocalProvider(LocalPresetStars provides stars, content = content)
}

/**
 * What a ready-made sound is starred by: its synth and its name (a hash, so any name makes a well-formed key), never its
 * place in the list, which moves when sounds are added.
 */
internal fun presetMark(s: NamedSound<*>): SoundRef {
    val engine = when (s.sound) {
        is PlaitsPatch -> "plaits"
        is com.pocketstudio.model.SynthPatch -> "synth"
        else -> "acid"
    }
    return SoundRef.Mine("preset_${engine}_" + java.util.UUID.nameUUIDFromBytes(s.name.toByteArray()))
}

/** Whether [a] and [b] are one sound, its volume aside: a ready-made one keeps the volume set on its track. */
private fun sameSound(a: NamedSound<*>, b: NamedSound<*>): Boolean {
    val x = a.sound
    val y = b.sound
    return when {
        x is SynthPatch && y is SynthPatch -> x.withoutVolume() == y.withoutVolume()
        x is PlaitsPatch && y is PlaitsPatch -> x.sanitized() == y.sanitized()
        else -> x == y
    }
}

private fun SynthPatch.withoutVolume() = sanitized().with(SynthPatch.LEVEL, 0.5f).with(SynthPatch.GAIN, 0.5f).values

/** What a sound browser shows: built-in sounds by family, the user's favourites, and the current sound. */
class SoundBrowserUi(
    val categories: List<String>,
    val sounds: List<NamedSound<*>>,
    val favorites: List<NamedSound<*>>,
    /** Name of the built-in sound or favourite the instrument plays now, if any. */
    val current: String?,
    val pick: (Int) -> Unit = {},
    val pickFavorite: (Int) -> Unit = {},
    val deleteFavorite: (Int) -> Unit = {},
    val random: () -> Unit = {},
    val save: () -> Unit = {},
    /** Prefix of the test tags (several browsers live in the app). */
    val tag: String = "sounds",
    /** A few words under a sound's name. */
    val describe: (NamedSound<*>) -> String? = { null },
    /** « Au hasard » and « Garder ce son » under the tiles (false: a sound only picked, a layer's). */
    val extras: Boolean = true,
    /** The family to open on when the sound playing is none of these (n° 35: a lead track opened on « Basses »). */
    val family: String? = null,
    /**
     * Audit ultra round 1, n° 35 (seat D c): « Garder ce son » asks for a name ([nextName] offered) and keeps it under
     * it; null: kept at once under « Mon son N » ([save]).
     */
    val saveNamed: ((String) -> Unit)? = null,
    val nextName: String = "",
    /** The kept sound that is this sound now (null: none): « Garder ce son » says it is there already. */
    val keptAs: String? = null,
    /** « Renommer » a kept sound (its index in [favorites], the new name); null: not offered. */
    val rename: ((Int, String) -> Unit)? = null,
    /** The track these sounds are for (null: only one, or not known): another one shown closes the search of the one before. */
    val owner: Int? = null,
)

/**
 * The sound family a track's name asks for (« Lead », « Mélodie » → Leads; « Basse » → Basses; « Accords »
 * → Nappes…), null when its name says none (audit ultra round 1, n° 35).
 */
fun familyOfTrack(name: String): String? {
    // « Basson » is no bass (AIL-36).
    val n = TrackRoles.withoutBassoon(name)
    return when {
        "808" in n || "bass" in n -> "Basses"
        "accord" in n || "nappe" in n || "chord" in n || n.startsWith("pad") -> "Nappes"
        "arp" in n || "pluck" in n -> "Pluck"
        "lead" in n || "mélod" in n || "melod" in n || "riff" in n || "contre" in n -> "Leads"
        "piano" in n || "clavier" in n || "orgue" in n || "keys" in n -> "Claviers"
        else -> null
    }
}

/**
 * Lot C10 (SONS-47): the family a track's sounds open on. Its name first ([familyOfTrack]); a name that says none
 * (« Piste 2 »): its notes, low (median under C3) the basses, else the leads; never the basses for a melodic track,
 * nor for a bassoon, which plays low.
 */
fun familyOfTrack(track: com.pocketstudio.model.InstrumentTrack): String {
    familyOfTrack(track.name)?.let { return it }
    if (TrackRoles.isBassoonName(track.name)) return "Leads"
    val pitches = track.notes.notes.map { it.pitch }.sorted()
    return if (pitches.isNotEmpty() && pitches[pitches.size / 2] < 48) "Basses" else "Leads"
}

/**
 * Ready-made sounds (settings, not files) in the app's one sound browser ([ShelfBrowser], 7d):
 * search, the kept ones as « Favoris », the families as folders, opened on the sound playing now;
 * a touch puts the sound on (and plays it). « Au hasard » and « Garder ce son » under it.
 */
@Composable
fun SoundBrowser(ui: SoundBrowserUi) {
    val shelves = remember(ui.categories, ui.sounds, com.pocketstudio.model.i18n.I18n.everyday) { presetShelves(ui) }
    val stars = LocalPresetStars.current
    val starred = remember(ui.sounds, stars) {
        val keys = stars?.favorites.orEmpty().withIndex().associate { it.value to it.index }
        // Last starred first, as the other sounds' « Favoris ».
        ui.sounds.indices.mapNotNull { i -> keys[keyOf(presetMark(ui.sounds[i]))]?.let { it to i } }.sortedBy { it.first }.map { it.second }
    }
    val kept = remember(ui.favorites) { ui.favorites.mapIndexed { i, s -> presetOption(SoundRef.Preset(i, saved = true), s, ui) } }
    // T12-35: one « Favoris »: the sounds kept, then the ready-made ones starred (N-approot-2: not those kept already, unless with effects).
    val mine = remember(kept, ui.favorites, ui.sounds, starred, com.pocketstudio.model.i18n.I18n.everyday) { kept + starred.filter { i -> ui.favorites.none { it.fx == null && sameSound(it, ui.sounds[i]) } }.map { i -> presetOption(SoundRef.Preset(i), ui.sounds[i], ui) } }
    val current = ui.sounds.indexOfFirst { it.name == ui.current }.takeIf { it >= 0 }?.let { SoundRef.Preset(it) }
        ?: ui.favorites.indexOfFirst { it.name == ui.current }.takeIf { it >= 0 }?.let { SoundRef.Preset(it, saved = true) }
    // Opened on the family of the sound playing now, whenever it changes (another track shown, a
    // sound chosen elsewhere): never the folder left open for the previous track.
    // T12-35: a starred sound touched in « Favoris » stays there, to try the next one (a kept one does too).
    var fromFavorites by androidx.compose.runtime.saveable.rememberSaveable(ui.tag) { mutableStateOf<String?>(null) }
    // C18-rythme-380: a result of the search tried leaves the search open: the folder it was opened from ([searchedAt])
    // stays the start while that sound plays, and until it does (the one before still plays: [triedOver]).
    var tried by androidx.compose.runtime.saveable.rememberSaveable(ui.tag) { mutableStateOf<String?>(null) }
    var triedOver by androidx.compose.runtime.saveable.rememberSaveable(ui.tag) { mutableStateOf<String?>(null) }
    var searchedAt by androidx.compose.runtime.saveable.rememberSaveable(ui.tag) { mutableStateOf<String?>(null) }
    // How many times a sound changed elsewhere closed such a search: its family then opens, the folder searched from or not.
    var left by androidx.compose.runtime.saveable.rememberSaveable(ui.tag) { mutableStateOf(0) }
    // Whose search it is ([SoundBrowserUi.owner]): another track shown closes it, the same sound playing there or not.
    var triedFor by androidx.compose.runtime.saveable.rememberSaveable(ui.tag) { mutableStateOf<Int?>(null) }
    val another = triedFor != null && ui.owner != null && ui.owner != triedFor
    // A slider moved: the sound is none of these now, and the page stays under the finger (SYNTH-6).
    val searching = tried != null && !another && (current == null || ui.current == tried || ui.current == triedOver)
    androidx.compose.runtime.LaunchedEffect(ui.current, tried, searching) {
        if (tried != null && !searching) {
            tried = null
            left++
        } else if (ui.current == tried) triedOver = ""
    }
    val start = if (searching) searchedAt else when (current) {
        is SoundRef.Preset -> if (current.saved || (ui.current == fromFavorites && current.index in starred)) SAVED else ui.sounds[current.index].category
        // A sound of its own (not one of these): the track's family (n° 35), else the first one, its sounds one touch away.
        else -> ui.family?.takeIf { it in ui.categories } ?: ui.categories.firstOrNull()
    }
    fun choose(o: com.pocketstudio.app.library.SoundOption) {
        val r = o.ref as? SoundRef.Preset ?: return
        fromFavorites = if (!r.saved && mine.any { it === o }) ui.sounds[r.index].name else null
        if (r.saved) ui.pickFavorite(r.index) else ui.pick(r.index)
    }
    var naming by androidx.compose.runtime.saveable.rememberSaveable(stateSaver = NameAsk.Saver) { mutableStateOf<NameAsk?>(null) }
    // Lot REP-ACCUEIL, T17-47: a name typed, then « Retour »: there again when the same window opens (the same sound and favorites).
    var draft by androidx.compose.runtime.saveable.rememberSaveable(ui.tag, ui.current, ui.favorites.map { it.name }, stateSaver = NameAsk.Saver) { mutableStateOf<NameAsk?>(null) }
    val unstarred = com.pocketstudio.app.library.rememberStarUndo()
    WithUnstarredNotice(unstarred, ui.tag) {
        ShelfBrowser(
            ShelfBrowserUi(
                shelves = shelves, kind = ui.categories.firstOrNull().orEmpty(), chosen = current, tag = ui.tag, pickOnTap = true,
                mine = mine.takeIf { it.isNotEmpty() }, mineTitle = tr("Favoris"),
                search = { q -> shelfSearch(shelves + listOf(SoundShelves.Shelf(SAVED, SAVED, emptyList(), kept)), q) },
                start = start, stateKey = "${ui.tag}:$start:$left",
                kindOf = { o -> (o.ref as? SoundRef.Preset)?.let { r -> (if (r.saved) ui.favorites else ui.sounds).getOrNull(r.index)?.category } },
                tileTag = { o -> (o.ref as? SoundRef.Preset)?.let { r -> if (r.saved) "${ui.tag}_fav_${r.index}" else "${ui.tag}_${r.index}" }.orEmpty() },
                starred = stars?.let { { o -> (o.ref as? SoundRef.Preset)?.takeIf { !it.saved }?.let { it.index in starred } } },
            ),
            ShelfBrowserActions(
                toggleFavorite = { o -> (o.ref as? SoundRef.Preset)?.takeIf { !it.saved }?.let { r ->
                    val mark = presetMark(ui.sounds[r.index])
                    unstarred.toggle(com.pocketstudio.app.library.starName(o), r.index in starred) { stars?.toggle?.invoke(mark) }
                } },
                choose = ::choose,
                chooseResult = { o ->
                    (o.ref as? SoundRef.Preset)?.let { r ->
                        searchedAt = start
                        tried = (if (r.saved) ui.favorites else ui.sounds)[r.index].name
                        triedOver = ui.current
                        triedFor = ui.owner
                    }
                    choose(o)
                },
                remove = { o -> (o.ref as? SoundRef.Preset)?.takeIf { it.saved }?.let { ui.deleteFavorite(it.index) } },
            ),
        )
        // A narrow pane (a tablet's side, a big interface size): the words go on two lines and the
        // buttons grow together, never « Garder ce » cut.
        if (ui.extras) Row(Modifier.fillMaxWidth().height(androidx.compose.foundation.layout.IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            val tight = PaddingValues(horizontal = 10.dp, vertical = 8.dp)
            OutlinedButton(onClick = { draft = null; ui.random() }, contentPadding = tight, modifier = Modifier.weight(1f).fillMaxHeight().testTag("${ui.tag}_random")) {
                Icon(Icons.Filled.Casino, contentDescription = null)
                com.pocketstudio.ui.WholeWordsText(tr("Au hasard"), Modifier.padding(start = 6.dp), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
            }
            // S-89-3: a synth sound kept before its effects were written down with it: the touch writes that it has none.
            val unmarked = ui.favorites.any { it.name == ui.keptAs && it.fx == null && !it.dry && it.sound !is com.pocketstudio.model.AcidSound }
            OutlinedButton(
                // Kept already: said (the save says so), never a second « Mon son 2 » the same.
                onClick = { if (ui.saveNamed != null && ui.keptAs == null) naming = NameAsk(-1, ui.nextName) else ui.save() },
                contentPadding = tight, modifier = Modifier.weight(1f).fillMaxHeight().testTag("${ui.tag}_save"),
            ) {
                Icon(Icons.Filled.Star, contentDescription = null)
                com.pocketstudio.ui.WholeWordsText(
                    when {
                        unmarked -> tr("Le garder sans effets")
                        ui.keptAs != null -> tr("Déjà dans tes favoris")
                        else -> tr("Garder ce son")
                    }, Modifier.padding(start = 6.dp),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                )
            }
        }
        // The kept sound playing now: « Renommer » it, its name in the button.
        val keptIndex = ui.favorites.indexOfFirst { it.name == ui.current }
        if (ui.extras && ui.rename != null && keptIndex >= 0) {
            androidx.compose.material3.TextButton(
                onClick = { naming = NameAsk(keptIndex, ui.favorites[keptIndex].name) },
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("${ui.tag}_rename"),
            ) { Text(tr("Renommer « %s »", ui.favorites[keptIndex].name), textAlign = androidx.compose.ui.text.style.TextAlign.Center) }
        }
        naming?.let { ask ->
            KeptNameDialog(
                title = if (ask.index < 0) tr("Garder ce son") else tr("Renommer le son"),
                start = draft?.takeIf { it.index == ask.index }?.name ?: ask.name, tag = ui.tag,
                done = { name ->
                    naming = null
                    draft = null
                    if (ask.index < 0) ui.saveNamed?.invoke(name) else ui.rename?.invoke(ask.index, name)
                },
                cancel = { naming = null; draft = null },
                // Untouched, it is no draft: the next window suggests its own name.
                dismiss = { typed -> naming = null; draft = NameAsk(ask.index, typed).takeIf { typed != ask.name } },
            )
        }
        if (ui.extras && ui.favorites.isEmpty()) {
            Text(tr("« Garder ce son » le range dans tes favoris, pour tous tes projets."), style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary)
        }
    }
}

/** The name being asked for a kept sound: [index] -1 for a new one, else the one renamed. */
private data class NameAsk(val index: Int, val name: String) {
    companion object {
        val Saver = androidx.compose.runtime.saveable.Saver<NameAsk?, List<Any>>(
            save = { a -> a?.let { listOf(it.index, it.name) } ?: emptyList() },
            restore = { l -> if (l.size == 2) NameAsk(l[0] as Int, l[1] as String) else null },
        )
    }
}

/** « Garder ce son » / « Renommer le son »: its name, typed (n° 35), « Garder » or « Annuler ». */
@Composable
private fun KeptNameDialog(title: String, start: String, tag: String, done: (String) -> Unit, cancel: () -> Unit, dismiss: (String) -> Unit) {
    var text by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf(start) }
    // At the interface's size, as every window (ScaledWindowsTest).
    com.pocketstudio.ui.ScaledAlertDialog(
        onDismissRequest = { dismiss(text) },
        title = { Text(title) },
        text = {
            KeptNameField(text, { text = it }, tag)
        },
        confirmButton = {
            androidx.compose.material3.TextButton(
                onClick = { done(text) }, enabled = com.pocketstudio.model.Favorites.cleanName(text) != null,
                modifier = Modifier.heightIn(min = 48.dp).testTag("${tag}_name_ok"),
            ) { Text(tr("Garder")) }
        },
        dismissButton = {
            androidx.compose.material3.TextButton(onClick = cancel, modifier = Modifier.heightIn(min = 48.dp).testTag("${tag}_name_cancel")) { Text(tr("Annuler")) }
        },
        modifier = Modifier.testTag("${tag}_name_dialog"),
    )
}

/** « Nom du son »: round 2, n° 26 (seat B c): « Mon son 1 » selected at the touch, what is typed replaces it. */
@Composable
internal fun KeptNameField(text: String, onText: (String) -> Unit, tag: String) {
    com.pocketstudio.app.ui.SelectAllTextField(
        value = text, onValueChange = { onText(it.take(com.pocketstudio.model.Favorites.NAME_MAX)) },
        label = { Text(tr("Nom du son")) }, modifier = Modifier.fillMaxWidth().testTag("${tag}_name_field"),
    )
}

/** The kept sounds' folder (« Favoris » here). */
private const val SAVED = MINE

/**
 * The browser [tag], and over it a star just taken off (V1-168): at the bottom of what the page shows of it, for the page
 * around scrolls; it takes no room and moves nothing.
 */
@Composable
private fun WithUnstarredNotice(unstarred: com.pocketstudio.app.library.StarUndo, tag: String, content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit) {
    // How much of the browser's bottom is under the edge of the page.
    var hidden by remember { androidx.compose.runtime.mutableIntStateOf(0) }
    androidx.compose.foundation.layout.Box(Modifier.onGloballyPositioned { at ->
        hidden = (at.positionInWindow().y + at.size.height - at.boundsInWindow().bottom).toInt().coerceIn(0, at.size.height)
    }) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.testTag(tag), content = content)
        androidx.compose.foundation.layout.Box(Modifier.matchParentSize()) {
            com.pocketstudio.app.library.UnstarredNotice(
                unstarred, tag, Modifier.align(Alignment.BottomCenter).offset { androidx.compose.ui.unit.IntOffset(0, -hidden) }.padding(bottom = 8.dp),
            )
        }
    }
}

/** A ready-made sound as a browser option: its name, and its few words in small. */
private fun presetOption(ref: SoundRef, s: NamedSound<*>, ui: SoundBrowserUi): SoundOption {
    // DIALOG-81 (lot F10): the Mode simple says what a sound is like, never how it is made (« FM 6 op. · banque 2 »).
    val simple = com.pocketstudio.model.i18n.I18n.everyday
    val name = if (simple) plainName(s) else s.name
    val words = (if (simple) plainWords(s) else null) ?: ui.describe(s)
    return SoundOption(ref, words?.takeIf { it.isNotBlank() && !com.pocketstudio.ui.repeatsName(tr(s.name), it) }?.let { "$name · $it" } ?: name, SoundLooks.waveOf(s.sound))
}

/** The Mode simple's words under a Plaits sound: its everyday hint, the FM engines' as « Sons numériques des années 80 ». */
internal fun plainWords(s: NamedSound<*>): String? = when (val p = s.sound) {
    is PlaitsPatch -> SoundLooks.PLAITS_HINTS.getOrNull(if (p.model in FM_MODELS) DIGITAL_80S_HINT else p.model)
    is com.pocketstudio.model.SynthPatch -> SoundLooks.describePlain(p)
    else -> null
}

/** Plaits' FM engines (2 to 4: six operators, 10: two), named after the DX7 in their hints. */
private val FM_MODELS = setOf(2, 3, 4, 10)
private const val DIGITAL_80S_HINT = 13
private val FM_WORD = Regex("(?i)(^|[\\s\\-])FM(?=$|[\\s\\-])-?")

/** A sound's name as the Mode simple shows it, in the language: « Piano FM » is « Piano » (its words say the rest). */
internal fun plainName(s: NamedSound<*>): String {
    val name = s.name
    val shown = tr(s.name)
    if (!FM_WORD.containsMatchIn(shown)) return name
    val plain = shown.replace(FM_WORD, " ").replace(Regex("\\s+"), " ").trim()
    return if (plain.isEmpty()) name else plain.replaceFirstChar { it.uppercase() }
}

/** One folder per family, in the browser's order, its sounds in the library's order. */
internal fun presetShelves(ui: SoundBrowserUi): List<SoundShelf> = ui.categories.mapNotNull { c ->
    val items = ui.sounds.withIndex().filter { it.value.category == c }.map { (i, s) -> presetOption(SoundRef.Preset(i), s, ui) }
    if (items.isEmpty()) null else SoundShelves.Shelf(c, c, emptyList(), items)
}
