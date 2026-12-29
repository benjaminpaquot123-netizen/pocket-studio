package com.pocketstudio.app.ui

import com.pocketstudio.model.Scene
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Test

/** Lot C18T-N12, defect 8: a scene's name validated unchanged is saved as it was, in every language. */
class C18tN12SceneNameTest {
    @After
    fun end() {
        I18n.lang = Lang.FR
    }

    private fun check(vararg names: String) {
        val lost = Lang.entries.flatMap { lang ->
            I18n.lang = lang
            names.filter { storedSceneLabel(Scene.shownLabel(it)) != it }.map { "${lang.code}: « $it » saved « ${storedSceneLabel(Scene.shownLabel(it))} »" }
        }
        assertEquals(emptyList<String>(), lost)
    }

    @Test
    fun a808SceneKeepsItsName() = check("Crash 808", "Drop 808", "Drop 2 808", "Refrain 2 808", "Fin 808", "Fill 808", "Drop + 808")

    @Test
    fun aSceneWithALetterKeepsItsName() = check("Drop B", "Drop B 808", "Refrain A")

    @Test
    fun controlTheOtherNamesAreKept() = check("Refrain", "Refrain 2", "Drop +", "Drop 2 +", "Crash", "Ma partie", "Ma 808", "808", "Fin")
}
