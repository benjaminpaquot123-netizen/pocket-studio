package com.pocketstudio.app.tuto

import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.model.tuto.TutoLevel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** N-5-53-1: « À la fin du tuto, je lis une seule fois combien d'étapes il me reste. » */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp")
internal class P65EndCountTest : P65Screen() {
    @Test
    fun theStepsLeftAreCountedOnce() {
        val wrong = ArrayList<String>()
        for (level in TutoLevel.entries) for (open in listOf(true, false)) for (f in listOf(1f, 1.3f)) {
            val u = ui("techno", level) { true }.copy(atEnd = true, open = open)
            show(f = f) { TutoPanel(u, canShow = true, actions = TutoActions(), reducedMotion = true) }
            val said = texts().map { it.words() }.filter { "Il te reste ${u.left.size} étapes" in it }
            if (said.size != 1) wrong += "$level open=$open at $f: $said"
            if (texts().none { (if (level == TutoLevel.Pro) "Pro" else "Facile") in it.words() }) wrong += "$level open=$open at $f: the level is no longer read"
        }
        assertTrue(wrong.joinToString("\n"), wrong.isEmpty())
    }
}
