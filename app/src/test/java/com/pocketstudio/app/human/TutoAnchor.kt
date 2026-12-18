package com.pocketstudio.app.human

import com.pocketstudio.model.Project
import com.pocketstudio.model.tuto.TutoChecks
import com.pocketstudio.model.tuto.TutoCourse
import com.pocketstudio.model.tuto.TutoLevel
import com.pocketstudio.model.tuto.TutoNeed
import com.pocketstudio.model.tuto.TutoStep
import com.pocketstudio.model.tuto.TutoTarget

/**
 * Tour 7, banc B1 (METHODE-V4 §4.5, « siège court ancré »): a seat anchored at a tuto chapter starts with the project
 * the chapters before it build, each step done as its « Montre-moi » does (or as its button makes a part), so the
 * anchored chapter finds what a person who played them would have (« Montée » to arrange at house's chapter 12).
 */
internal object TutoAnchor {
    /**
     * [p] with chapters 1 to [chapter] − 1 of [style] at [level] done ([skipped]: each step it could not do; by
     * default the test fails there, tour 10 REV-2: a test on a project missing what its chapter asks is no proof;
     * [fulfil]: how a step's need is built, the app's own way unless a test says otherwise);
     * null when the style has no course.
     */
    fun built(
        p: Project,
        style: String,
        level: TutoLevel,
        chapter: Int,
        fulfil: (TutoNeed, TutoStep, Project, TutoTarget) -> Project? = { n, s, q, t -> TutoChecks.fulfil(n, s, q, t)?.first },
        skipped: (String) -> Unit = { id -> throw AssertionError("$style/$level: the anchor could not do step $id before chapter $chapter") },
    ): Project? {
        val course = TutoCourse.of(style) ?: return null
        val target = TutoTarget.of(style) ?: return null
        var now = p
        for (s in course.chaptersFor(level).take(chapter - 1).flatMap { it.steps }) {
            if (TutoChecks.done(s, now, target)) continue
            // Tour 8, banc9 (point h): a step the anchor could not do is said, not lost. A step with nothing to build in
            // the project (listen, read, shared: « kick_hear », « ready ») is no miss; « changed: » asks the person's own
            // touch. Tour 10 REV-2: a step its « Montre-moi » left undone, or with no way to build it, is a miss too.
            val free = s.check in NOTHING_TO_BUILD || s.check.startsWith("changed")
            TutoChecks.show(s, now, target)?.let { now = it; if (!free && !TutoChecks.done(s, now, target)) skipped(s.id); continue }
            val need = TutoChecks.need(s, now, target) ?: run { if (!free) skipped(s.id); null } ?: continue
            fulfil(need, s, now, target)?.let { now = it } ?: skipped(s.id)
        }
        return now
    }

    private val NOTHING_TO_BUILD = setOf("listen", "manual", "shared")
}
