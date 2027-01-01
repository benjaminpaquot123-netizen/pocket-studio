package com.pocketstudio.model.i18n

import org.junit.Assert.assertEquals
import org.junit.Test

/** REP-GEL-2: a text the app no longer says leaves the 14 languages with it (S-55-3: a Live pad is « pad A1 », never « pad live 1 »). */
class RepGel2DeadTextsTest {
    private fun stillThere(vararg dead: String): List<String> =
        Lang.entries.flatMap { l -> dead.filter { it in I18n.table(l) }.map { "${l.code}: $it" } }

    /** What the board, its badge and its refusal said before REP-GEL. */
    @Test
    fun theTextsTheBoardNoLongerSaysAreGone() = assertEquals(
        emptyList<String>(),
        stillThere(
            "Mis à jour : pad live %d.",
            "Le pad live %1\$d : il tient maintenant « %2\$s », il n'est pas remplacé.",
            "Pad %d du Live",
        ),
    )
}
