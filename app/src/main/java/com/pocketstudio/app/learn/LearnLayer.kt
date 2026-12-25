package com.pocketstudio.app.learn

import com.pocketstudio.ui.ScaledDialog

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.testTag
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.learn.SoundGlossary
import com.pocketstudio.ui.LocalHelpListen
import com.pocketstudio.ui.LocalHelpPlaying

/**
 * Opens the glossary from anywhere (Aide, Réglages, a « ? »): [open] with the word to look for ("" for all).
 * G5: [toggle] plays (or stops) the example of the word of key [String] where it is (a Guide's card, before
 * its decision), [playing] what plays.
 */
class LearnHost(
    val open: (String) -> Unit = {},
    val toggle: (String) -> Unit = {},
    val playing: kotlinx.coroutines.flow.StateFlow<GlossaryPlay?> = kotlinx.coroutines.flow.MutableStateFlow(null),
    /** G5 review: the example playing stops (the song starts, a take, the Guide's « Sans / Avec », its panel folded). */
    val stop: () -> Unit = {},
)

/** The glossary's door for the screens; does nothing outside [LearnLayer] (tests, previews). */
val LocalLearn = staticCompositionLocalOf { LearnHost() }

/**
 * Around the whole app: the glossary « Les mots de la musique » as a page of its own over it,
 * opened through [LocalLearn], and « ▶ Écouter un exemple » in every « ? » whose word has one
 * ([LocalHelpListen]). Its examples are rendered on a private engine described by the open
 * project's own sync, as the library's demos are. Kept outside the screens on purpose: the
 * navigation can change (phase 36) without moving it.
 */
@Composable
fun LearnLayer(content: @Composable () -> Unit) {
    val learnVm: LearnViewModel = viewModel()
    val rhythmVm: RhythmViewModel = viewModel()
    DisposableEffect(learnVm, rhythmVm) {
        learnVm.sync = { p -> rhythmVm.syncEngine(p) }
        onDispose { learnVm.sync = null }
    }
    // null: closed; else the search typed.
    var query by rememberSaveable { mutableStateOf<String?>(null) }
    val host = remember {
        LearnHost(
            open = { query = it },
            toggle = { key -> SoundGlossary.ALL.firstOrNull { it.key == key }?.let(learnVm::toggle) },
            playing = learnVm.playing,
            stop = learnVm::stop,
        )
    }
    // DIALOG-09 (lot RESTES-4): a help's « ▶ Écouter un exemple » plays (or stops) its example where it is, the help
    // staying open, instead of closing it for the glossary's page.
    val wordOf: (com.pocketstudio.ui.Help) -> com.pocketstudio.model.learn.SoundWord? = remember {
        { help -> SoundGlossary.forHelp(help.term) ?: SoundGlossary.forHelp(I18n.frenchOf(help.term)) }
    }
    val listen: (com.pocketstudio.ui.Help) -> (() -> Unit)? = remember {
        { help -> wordOf(help)?.let { word -> { learnVm.toggle(word) } } }
    }
    val helpPlaying: @Composable (com.pocketstudio.ui.Help) -> Boolean = remember {
        { help ->
            val now by learnVm.playing.collectAsStateWithLifecycle()
            val key = remember(help) { wordOf(help)?.key }
            key != null && now?.key == key
        }
    }
    // L-C4: read when the help closes, not when it was last drawn (« Compris » right after « ▶ »).
    val helpStop: (com.pocketstudio.ui.Help) -> Unit = remember {
        { help -> learnVm.playing.value?.let { now -> if (now.key == wordOf(help)?.key) learnVm.stop() } }
    }
    // L-C11: « Brique » reads by the mode; its help already open follows a change of mode.
    val helpNow: @Composable (com.pocketstudio.ui.Help) -> com.pocketstudio.ui.Help = remember {
        { help ->
            val brick = com.pocketstudio.app.help.Glossary.brickFor(com.pocketstudio.app.settings.observedSettings().simpleMode)
            if (help.term == brick.term) brick else help
        }
    }
    CompositionLocalProvider(
        LocalLearn provides host, LocalHelpListen provides listen, LocalHelpPlaying provides helpPlaying,
        com.pocketstudio.ui.LocalHelpStop provides helpStop, com.pocketstudio.ui.LocalHelpNow provides helpNow,
    ) {
        content()
        query?.let { q ->
            val playing by learnVm.playing.collectAsStateWithLifecycle()
            val close = { learnVm.stop(); query = null }
            ScaledDialog(onDismissRequest = close, properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)) {
                GlossaryPage(q, playing, GlossaryActions(search = { query = it }, toggle = learnVm::toggle, close = close))
            }
        }
        // DIALOG-09: an example that could not play says so, instead of its ▶ going quiet.
        val failed by learnVm.failed.collectAsStateWithLifecycle()
        if (failed != null) {
            com.pocketstudio.ui.ScaledAlertDialog(
                onDismissRequest = learnVm::dismissFailure,
                confirmButton = {
                    androidx.compose.material3.TextButton(onClick = learnVm::dismissFailure) {
                        androidx.compose.material3.Text(com.pocketstudio.model.i18n.tr("Compris"))
                    }
                },
                text = { androidx.compose.material3.Text(com.pocketstudio.model.i18n.tr("Cette écoute n'a pas pu être préparée : réessaie dans un instant.")) },
                containerColor = com.pocketstudio.ui.Neon.Surface,
                modifier = androidx.compose.ui.Modifier.testTag("learn_play_failed"),
            )
        }
    }
}
