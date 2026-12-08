package com.pocketstudio.app.settings

import com.pocketstudio.model.i18n.Lang
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState

/** True when notes are named C D E (Réglages › Notation): a screen that reads it follows a change at once. */
@Composable
fun englishNotes(): Boolean = SettingsStore.state.collectAsState().value.englishNotes

/**
 * F57, LP-76: the note names after a change of language from [old] to [new]. Names that were [old]'s own default follow
 * [new]'s default (Do Ré Mi for a solfège language, C D E otherwise); names the user chose against it (도레미 in Korean)
 * stay theirs.
 */
fun notesAfterLanguage(old: Lang, new: Lang, english: Boolean): Boolean = if (english == !old.solfege) !new.solfege else english
