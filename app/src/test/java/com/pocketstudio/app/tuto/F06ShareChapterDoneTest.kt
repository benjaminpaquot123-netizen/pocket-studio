package com.pocketstudio.app.tuto

import com.pocketstudio.model.tuto.TutoCourse
import com.pocketstudio.model.tuto.TutoLevel
import com.pocketstudio.model.tuto.TutoProgress
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Lot F06, DIALOG-65 (tuto part): « quand je partage mon morceau, le chapitre du tuto ne se dit pas fini à tort ».
 * In Pro the share chapter opens on a reading step (« formats ») whose words the share step says again; sharing the
 * song from the share button left it undone, and the « Bravo » said « il reste l'étape 1 » (and the course was not over).
 */
class F06ShareChapterDoneTest {
    @Test
    fun sharingTheSongEndsTheShareChapter() {
        val wrong = mutableListOf<String>()
        var seen = 0
        for (style in TutoCourse.STYLES) {
            for (level in TutoLevel.values()) {
                val chapters = TutoCourse.of(style)!!.chaptersFor(level)
                val c = chapters.indexOfLast { ch -> ch.steps.any { it.check == "shared" } }
                if (c < 0) continue
                val ch = chapters[c]
                val share = ch.steps.indexOfFirst { it.check == "shared" }
                // Everything before the share chapter done; in it, only the share step.
                val done = chapters.take(c).flatMap { it.steps }.map { it.id }.toSet() + ch.steps[share].id
                val ui = TutoUi(TutoProgress(style, level, done, ch.steps[share].id), chapters, c, share)
                seen++
                ui.chapterLeft()?.let { wrong += "$style $level: il reste l'étape $it" }
                if (c == chapters.lastIndex && !ui.finished) wrong += "$style $level: course not over (${ui.left.map { it.id }})"
            }
        }
        assertTrue("share chapters found", seen >= 40)
        assertEquals("", wrong.joinToString("\n"))
    }
}
