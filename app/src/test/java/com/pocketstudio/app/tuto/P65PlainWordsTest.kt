package com.pocketstudio.app.tuto

import com.pocketstudio.app.export.Loudness
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.model.tuto.TutoCourse
import com.pocketstudio.model.tuto.TutoKit
import com.pocketstudio.model.tuto.TutoLevel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** S-56-8: « Je lis la liste « 909, 808… » une seule fois dans la consigne, et les mots sur le volume d'export sont clairs (« assez doux », « comme en streaming »). » */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w411dp-h1600dp")
internal class P65PlainWordsTest : P65Screen() {
    @Test
    fun theMachinesAreExplainedOnceInACourse() {
        var courses = 0
        val wrong = ArrayList<String>()
        for (style in TutoCourse.STYLES) for (level in TutoLevel.entries) {
            val naming = TutoCourse.of(style)!!.chaptersFor(level).flatMap { it.steps }.filter { TutoKit.PLAIN_MACHINES in TutoKit.plainNotes(it.textFor(level), level) }
            if (naming.isEmpty()) continue
            courses++
            val said = naming.filter { s ->
                show { TutoPanel(ui(style, level) { it.id == s.id }, canShow = true, actions = TutoActions(), reducedMotion = true) }
                texts().any { TutoKit.PLAIN_MACHINES in it.words() }
            }.map { it.id }
            if (said != listOf(naming.first().id)) wrong += "$style $level: explained at $said"
        }
        assertTrue("courses read: $courses", courses > 5)
        assertTrue(wrong.joinToString("\n"), wrong.isEmpty())
    }

    /** -18 LUFS is under the platforms' level (-14): said against it, never as « assez doux » beside « comme en streaming ». */
    @Test
    fun theLevelUnderStreamingIsSaidAgainstIt() {
        assertEquals("comme la musique en streaming (−14)", Loudness.describe(-14.0))
        assertEquals("plus doux que la musique en streaming", Loudness.describe(-18.0))
    }
}
