package com.pocketstudio.ui

import android.content.Context
import android.content.ContextWrapper
import android.content.res.Configuration
import android.content.res.Resources
import androidx.compose.foundation.background
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AlertDialogDefaults
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.Placeable
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.lifecycle.findViewTreeLifecycleOwner
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.lifecycle.findViewTreeViewModelStoreOwner
import androidx.lifecycle.setViewTreeViewModelStoreOwner
import androidx.savedstate.findViewTreeSavedStateRegistryOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties

/**
 * Réglages › Taille de l'interface (1 = 100 %), as chosen: read again inside each window of its
 * own (dialog, sheet, menu, popup), which starts over from the device's density.
 */
val LocalUiScale = staticCompositionLocalOf { 1f }

/** The density [UiScaled] gave its tree: a window that still has it needs nothing more. */
private val LocalScaledDensity = staticCompositionLocalOf { 0f }

/**
 * Réglages › Taille de l'interface: everything is drawn [scale] times bigger. The screen then holds
 * fewer dp, so the configuration seen by the screens (width, height, smallest width, density) is
 * scaled too: every « narrow phone / tablet » choice reads the room the app really has.
 */
@Composable
fun UiScaled(scale: Float, content: @Composable () -> Unit) = Scaled(scale, scale, content)

/**
 * The content of a window of its own (a Dialog, a ModalBottomSheet, a menu, a popup): Compose
 * gives it the device's density and configuration again, so the interface size is put back
 * here. Nothing changes where the size already holds (the main window, 100 %).
 */
@Composable
fun RescaledWindow(content: @Composable () -> Unit) {
    val scale = LocalUiScale.current
    val already = LocalDensity.current.density == LocalScaledDensity.current
    Scaled(if (already) 1f else scale, scale, content)
}

@Composable
private fun Scaled(apply: Float, keep: Float, content: @Composable () -> Unit) {
    // Always the same tree, at 100 % too (the locals then unchanged): moving between 100 % and
    // another size must not compose the app again from scratch (its tab, open page and dialogs).
    val density = LocalDensity.current
    val base = LocalConfiguration.current
    val scaled = remember(base, apply) { if (apply == 1f) base else scaledConfiguration(base, apply) }
    val scaledDensity = remember(density, apply) { if (apply == 1f) density else Density(density.density * apply, density.fontScale) }
    CompositionLocalProvider(
        LocalDensity provides scaledDensity,
        LocalConfiguration provides scaled,
        LocalUiScale provides keep,
        LocalScaledDensity provides scaledDensity.density,
        content = content,
    )
}

/** [base] as it looks once each dp is [scale] times bigger. */
fun scaledConfiguration(base: Configuration, scale: Float): Configuration = Configuration(base).apply {
    fun shrink(dp: Int) = if (dp == Configuration.SCREEN_WIDTH_DP_UNDEFINED) dp else (dp / scale).toInt()
    screenWidthDp = shrink(base.screenWidthDp)
    screenHeightDp = shrink(base.screenHeightDp)
    smallestScreenWidthDp = shrink(base.smallestScreenWidthDp)
    densityDpi = (base.densityDpi * scale).toInt()
}

/**
 * Material's ModalBottomSheet at the interface size (its handle and its content).
 *
 * [scrolls]: the content scrolls when the sheet is taller than the screen (a phone lying down, the interface at
 * 130 %; hands-on audit G10, rule 22 of docs/DESIGN.md), under [header], which stays (title, value, « Fermer »).
 * Off for a content that scrolls itself (a LazyColumn cannot sit in a vertical scroll).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScaledBottomSheet(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    sheetState: SheetState = rememberModalBottomSheetState(),
    containerColor: Color = BottomSheetDefaults.ContainerColor,
    scrolls: Boolean = false,
    header: (@Composable ColumnScope.() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    // REP-V1-GRAVES (V1-002): Material keeps, for a swipe down, the onDismissRequest of the sheet's opening. An owner whose
    // answer changes meanwhile was asked with the old one: the sheet hidden, never closed, over a screen gone mute.
    val ownerCloses by rememberUpdatedState(onDismissRequest)
    val dismiss = remember { { ownerCloses() } }
    // BenStudio Test v18 (F131, RV-BACK): a Retour sent to the activity (predictive back, the robot) went to the
    // screen under the sheet (the timeline's handler: the tab changed, the sheet stayed). Registered after the screen's
    // own handlers, this one takes Retour first, on every sheet that rises from the bottom: the sheet closes, nothing else.
    androidx.activity.compose.BackHandler { dismiss() }
    // Lot RESTES-PADLIVE (LP-50): TalkBack names the scrim that closes the sheet with Material's own words, in the
    // phone's language. Material builds the sheet's window on LocalView's context, so the sheet gets a stand-in view
    // whose context answers that one text in the app's language (« Fechar painel »). Inside, the content keeps the
    // sheet window's own view (menus and keyboard insets follow the sheet).
    val appView = LocalView.current
    // The name is read when TalkBack's text is built, so a language change does not rebuild the sheet's window.
    val sheetView = remember(appView) { CloseNameView(appView) { com.pocketstudio.model.i18n.tr("Fermer le panneau") } }
    CompositionLocalProvider(LocalView provides sheetView) {
        ModalBottomSheet(
            onDismissRequest = dismiss,
            modifier = modifier,
            sheetState = sheetState,
            containerColor = containerColor,
            // Round 3, n° 37: Material's handle sits in a tooltip and a clickable that TalkBack reads as two nameless
            // controls; ours is drawn at the top of the sheet, named, and the whole sheet still drags.
            dragHandle = null,
        ) {
            RescaledWindow {
                Column(Modifier.fillMaxWidth()) {
                    SheetHandle(Modifier.align(Alignment.CenterHorizontally))
                    header?.invoke(this)
                    if (scrolls) {
                        Column(Modifier.fillMaxWidth().weight(1f, fill = false).verticalScroll(rememberScrollState()), content = content)
                    } else {
                        content()
                    }
                }
            }
        }
    }
}

/**
 * A detached view standing for [host] when Material opens a sheet's window: same root (secure flag, window
 * parameters) and same lifecycle, view-model and saved-state owners, but its context is a [CloseNameContext].
 */
private class CloseNameView(host: android.view.View, closeName: () -> String) :
    android.view.View(CloseNameContext(host.context, closeName)) {
    private val hostRoot = host.rootView

    init {
        setViewTreeLifecycleOwner(host.findViewTreeLifecycleOwner())
        setViewTreeViewModelStoreOwner(host.findViewTreeViewModelStoreOwner())
        setViewTreeSavedStateRegistryOwner(host.findViewTreeSavedStateRegistryOwner())
    }

    override fun getRootView(): android.view.View = hostRoot
}

/**
 * [base], except for the texts Material reads to name a sheet's scrim (« Close sheet »): [closeName]. Every other
 * resource is [base]'s own.
 */
private class CloseNameContext(base: Context, private val closeName: () -> String) : ContextWrapper(base) {
    @Suppress("DEPRECATION")
    private val res = object : Resources(base.resources.assets, base.resources.displayMetrics, base.resources.configuration) {
        override fun getString(id: Int): String = if (id in CLOSE_IDS) closeName() else base.resources.getString(id)
        // Live, not the copy taken at creation: rotation, dark mode and font size follow while the sheet is open.
        override fun getConfiguration(): Configuration = base.resources.configuration
        override fun getDisplayMetrics(): android.util.DisplayMetrics = base.resources.displayMetrics
    }

    override fun getResources(): Resources = res

    private companion object {
        /** Material 1.4's scrim reads Compose's « Close sheet »; its own « Dismiss bottom sheet » names it elsewhere. */
        val CLOSE_IDS = setOf(androidx.compose.ui.R.string.close_sheet, androidx.compose.material3.R.string.m3c_bottom_sheet_dismiss_description)
    }
}

/**
 * The sheet's handle, drawn as Material's (a 32 × 4 dp bar), read by TalkBack as one named text. Audit ultra
 * round 3, n° 37: Material 1.4 wraps its own handle in a tooltip and a clickable without a name (« bouton sans
 * nom » above every sheet); the sheet still closes by a swipe down, by Back and by its scrim (« Fermer la feuille »).
 */
@Composable
internal fun SheetHandle(modifier: Modifier = Modifier) {
    Box(
        modifier.padding(vertical = 22.dp).semantics(mergeDescendants = true) {
            contentDescription = com.pocketstudio.model.i18n.tr("Poignée : glisse vers le bas pour fermer")
        },
    ) {
        Box(Modifier.size(width = 32.dp, height = 4.dp).clip(RoundedCornerShape(2.dp)).background(MaterialTheme.colorScheme.onSurfaceVariant))
    }
}

/** Material's AlertDialog at the interface size (each of its parts). */
@Composable
fun ScaledAlertDialog(
    onDismissRequest: () -> Unit,
    confirmButton: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    dismissButton: (@Composable () -> Unit)? = null,
    title: (@Composable () -> Unit)? = null,
    text: (@Composable () -> Unit)? = null,
    containerColor: Color = AlertDialogDefaults.containerColor,
    properties: DialogProperties = DialogProperties(),
) {
    AlertDialog(
        onDismissRequest = onDismissRequest,
        // V1-082: both in Material's one place, in a row of ours (see [WindowButtons]).
        confirmButton = {
            RescaledWindow {
                WindowButtons {
                    dismissButton?.invoke()
                    confirmButton()
                }
            }
        },
        modifier = modifier,
        title = title?.let { t -> { RescaledWindow(t) } },
        text = text?.let { t -> { RescaledWindow(t) } },
        containerColor = containerColor,
        properties = properties,
    )
}

/**
 * A window's buttons as Material lays them out: at the end of one line, or one under the other when they do not fit, the
 * confirming one first. V1-082: Material's own row (material3 1.4.0, AlertDialogFlowRow) puts the lines the other way up but
 * not their heights: under an orange button of two lines, « Plus tard » lay over its foot, unseen, and took the finger.
 */
@Composable
private fun WindowButtons(content: @Composable () -> Unit) = Layout(content) { measurables, constraints ->
    val gap = 8.dp.roundToPx()
    val lineGap = 12.dp.roundToPx()
    val lines = mutableListOf<MutableList<Placeable>>()
    fun List<Placeable>.wide() = sumOf { it.width } + gap * (size - 1)
    measurables.forEach { m ->
        val button = m.measure(constraints.copy(minWidth = 0, minHeight = 0))
        val line = lines.lastOrNull()
        if (line != null && line.wide() + gap + button.width <= constraints.maxWidth) line += button else lines += mutableListOf(button)
    }
    lines.reverse()  // the confirming button comes last: its line goes on top
    val width = (lines.maxOfOrNull { it.wide() } ?: 0).coerceIn(constraints.minWidth, constraints.maxWidth)
    val height = lines.sumOf { l -> l.maxOf { it.height } } + lineGap * (lines.size - 1).coerceAtLeast(0)
    layout(width, height.coerceAtLeast(constraints.minHeight)) {
        var y = 0
        lines.forEach { line ->
            var x = width - line.wide()
            line.forEach { it.placeRelative(x, y); x += it.width + gap }
            y += line.maxOf { it.height } + lineGap
        }
    }
}

/** A Dialog at the interface size. */
@Composable
fun ScaledDialog(onDismissRequest: () -> Unit, properties: DialogProperties = DialogProperties(), content: @Composable () -> Unit) {
    Dialog(onDismissRequest = onDismissRequest, properties = properties) { RescaledWindow(content) }
}

/** Material's DropdownMenu at the interface size. */
@Composable
fun ScaledDropdownMenu(expanded: Boolean, onDismissRequest: () -> Unit, modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    // Lot C10 (SONS-87): Back closes the open menu first, never the screen under it (the step sheet's « Coup %d »).
    androidx.activity.compose.BackHandler(enabled = expanded) { onDismissRequest() }
    DropdownMenu(expanded = expanded, onDismissRequest = onDismissRequest, modifier = modifier) {
        RescaledWindow { Column(Modifier.width(IntrinsicSize.Max), content = content) }
    }
}

/** A Popup at the interface size. */
@Composable
fun ScaledPopup(
    alignment: Alignment = Alignment.TopStart,
    offset: IntOffset = IntOffset(0, 0),
    onDismissRequest: (() -> Unit)? = null,
    properties: PopupProperties = PopupProperties(),
    content: @Composable () -> Unit,
) {
    Popup(alignment = alignment, offset = offset, onDismissRequest = onDismissRequest, properties = properties) { RescaledWindow(content) }
}

/** A Popup at the interface size, placed by [popupPositionProvider] (e.g. across the top of its window). */
@Composable
fun ScaledPopup(
    popupPositionProvider: androidx.compose.ui.window.PopupPositionProvider,
    onDismissRequest: (() -> Unit)? = null,
    properties: PopupProperties = PopupProperties(),
    content: @Composable () -> Unit,
) {
    Popup(popupPositionProvider = popupPositionProvider, onDismissRequest = onDismissRequest, properties = properties) { RescaledWindow(content) }
}
