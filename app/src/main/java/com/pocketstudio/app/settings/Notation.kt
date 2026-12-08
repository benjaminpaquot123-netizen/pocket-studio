package com.pocketstudio.app.settings

import android.content.Context
import com.pocketstudio.model.i18n.Lang
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState

/** True when notes are named C D E (Réglages › Notation): a screen that reads it follows a change at once. */
@Composable
fun englishNotes(): Boolean = SettingsStore.state.collectAsState().value.englishNotes

/**
 * F57, LP-76: the note names after a change of language from [old] to [new]. Names that were [old]'s own default follow
 * [new]'s default (Do Ré Mi for a solfège language, C D E otherwise); names the user chose against it (도레미 in Korean)
 * stay theirs, and stay theirs for good once [chosen] (a round trip through a language whose own names they are must
 * not lose them).
 */
fun notesAfterLanguage(old: Lang, new: Lang, english: Boolean, chosen: Boolean = false): Boolean =
    if (!chosen && english == !old.solfege) !new.solfege else english

/**
 * F57, LP-76: remembers that the note names were chosen against the language's own (Settings.kt stays as it is: a small
 * file of its own). Latched at the first change of language that keeps them; cleared by « Remettre les réglages par défaut ».
 */
object NotesChoice {
    private const val FILE = "notation"
    private const val KEY = "chosen"

    fun chosen(context: Context): Boolean = context.getSharedPreferences(FILE, Context.MODE_PRIVATE).getBoolean(KEY, false)

    fun set(context: Context, chosen: Boolean) {
        context.getSharedPreferences(FILE, Context.MODE_PRIVATE).edit().putBoolean(KEY, chosen).apply()
    }

    /** The names after [old] → [new], latching the choice when they stay against [old]'s own. */
    fun afterLanguage(context: Context, old: Lang, new: Lang, english: Boolean): Boolean {
        val chosen = chosen(context) || english != !old.solfege
        if (chosen) set(context, true)
        return notesAfterLanguage(old, new, english, chosen)
    }
}
