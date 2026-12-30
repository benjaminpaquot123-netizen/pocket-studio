package com.pocketstudio.app.ui

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Tab
import androidx.compose.runtime.Composable
import androidx.compose.runtime.NonRestartableComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle

// Le Guide's line above the bars, and its panel on the side. Out of AppRoot.kt (lot decoupe-approot).

@Composable
internal fun ColumnScope.GuideLine(shell: Shell): Boolean {
    val simple = shell.simple
    val tab by shell.tabState
    val guideOpen by shell.guideOpenState
    val landscape = shell.landscape
    val guideVm = shell.guideVm
    val guideSelected by shell.guideSelectedState
    val guideNotice by shell.guideNoticeState
    val guideListen = shell.guideListen
    val guideReference by shell.guideReferenceState
    val guideShown = shell.guideShown
    val guideSide = shell.guideSide
    val thumbBarUp = shell.thumbBarUp
    val guideActions = shell.guideActions
    val aloneCard = shell.aloneCard
    // --- as it was in AppRoot()
    // Tour 5, chantier 4 (G6): a wide but short screen (the Tab A11 upright at 130 %) folds the Guide's line into a
    // pill at the thumb's bar's end: its 48 dp go to the page (the second row of steps above the fold).
    val guideConfig = LocalConfiguration.current
    // Tour 12, T12-18 (fr, it, nl, 130 %: the pads' last row cut by the Guide's bar, the notes' grid under it): on a
    // phone the pads' page and the notes' grid take the screen's height, so the folded Guide is the pill there too.
    // GUIDE-4 garde: at 200 % (de: « Rückgängig », « Wiederholen ») the thumb's bar has no room for the pill.
    val pageTakesGuideLine = guideConfig.smallestScreenWidthDp < 600 &&
        guideConfig.screenWidthDp / guideConfig.fontScale >= PILL_ROOM_DP &&
        ((simple && tab == AppTab.Rythme) || (tab == AppTab.Synthe && com.pocketstudio.app.synth.NotesView.shown) || com.pocketstudio.app.remix.cutOnScreen.value)
    val guideInThumb = thumbBarUp && (pageTakesGuideLine ||
        (guideConfig.screenHeightDp < GUIDE_PILL_BELOW_DP && guideConfig.screenWidthDp >= GUIDE_PILL_FROM_WIDTH_DP))
    val guidePill = guideShown && !guideSide && !guideOpen && guideInThumb
    if (guideShown && !guideSide && !guidePill) {
        val guideUi by guideVm.ui.collectAsStateWithLifecycle()
        if (guideOpen) {
            val listening by guideListen.state.collectAsStateWithLifecycle()
            val config = LocalConfiguration.current
            com.pocketstudio.app.guide.GuidePanel(
                guideUi, guideSelected, listening, guideNotice, guideActions,
                height = guidePanelHeightDp(config.screenHeightDp, config.smallestScreenWidthDp, thumbBarUp, guideUi.loading).dp,
                modifier = if (landscape) Modifier.navigationBarsPadding() else Modifier,
                reference = guideReference?.name,
                aloneCard = aloneCard,
            )
        } else {
            com.pocketstudio.app.guide.GuideBar(
                guideUi, open = false, toggle = guideActions.toggle,
                modifier = if (landscape) Modifier.navigationBarsPadding() else Modifier,
            )
        }
    }
    return guidePill
}

@Composable
@NonRestartableComposable
internal fun GuideAside(shell: Shell) {
    val guideVm = shell.guideVm
    val guideSelected by shell.guideSelectedState
    val guideNotice by shell.guideNoticeState
    val guideListen = shell.guideListen
    val guideReference by shell.guideReferenceState
    val guideActions = shell.guideActions
    val aloneCard = shell.aloneCard
    // --- as it was in AppRoot()
    val sideUi by guideVm.ui.collectAsStateWithLifecycle()
    val sideListening by guideListen.state.collectAsStateWithLifecycle()
    com.pocketstudio.app.guide.GuidePanel(
        sideUi, guideSelected, sideListening, guideNotice, guideActions, height = null,
        modifier = Modifier.width((LocalConfiguration.current.screenWidthDp * GUIDE_SIDE_SHARE).dp.coerceIn(280.dp, 440.dp)).fillMaxHeight().navigationBarsPadding(),
        reference = guideReference?.name,
        aloneCard = aloneCard,
    )
}
