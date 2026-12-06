package com.pocketstudio.app.tuto

import com.pocketstudio.model.ProjectInfo
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.model.tuto.TutoCourse
import com.pocketstudio.model.tuto.TutoLevel
import com.pocketstudio.model.tuto.TutoProgress

/**
 * Audit ultra round 3, n° 19 (seat E b, « Ik leer » › Eenvoudig › House a second time): the tutorial already under way
 * for that style and level, in a project still there, is taken up where it was left (never a new project at chapter 1
 * without a word). A course finished starts afresh in a new project, as before.
 */
object TutoResume {
    /** The project of [projects] (most recent first) holding [style]'s course at [level], not finished; null: none. */
    fun pick(projects: List<ProjectInfo>, load: (String) -> TutoProgress?, style: String, level: TutoLevel): Pair<String, TutoProgress>? =
        projects.asSequence().filter { !it.unreadable }
            .mapNotNull { p -> load(p.id)?.let { p.id to it } }
            .firstOrNull { (_, pr) -> pr.style == style && pr.level == level && !finished(pr) }

    /** Every step of its chapters done (Pro's listening steps aside, as [TutoUi.left] counts them). */
    fun finished(pr: TutoProgress): Boolean {
        val steps = TutoCourse.of(pr.style)?.chaptersFor(pr.level)?.flatMap { it.steps }
            ?.filter { !(pr.level == TutoLevel.Pro && it.listening) } ?: return true
        return steps.all { it.id in pr.done }
    }

    /** A course not finished ([finished]), in the project [projectId] named [projectName] (as « Mes projets » shows it). */
    data class UnderWay(val projectId: String, val projectName: String, val progress: TutoProgress)

    /**
     * TUTOA-61 (« techno 132 bpm » held a House course, lost from sight): every course under way in [projects]
     * (most recent first), so « J'apprends » and « Mes projets » can say which project holds one.
     */
    fun underWay(projects: List<ProjectInfo>, load: (String) -> TutoProgress?): List<UnderWay> =
        projects.filter { !it.unreadable }.mapNotNull { p ->
            load(p.id)?.takeIf { !finished(it) }?.let { UnderWay(p.id, com.pocketstudio.model.DefaultNames.shown(p.name), it) }
        }

    /** [u] in one line: its style, its level, its project. */
    fun line(u: UnderWay): String = tr(
        UNDER_WAY,
        com.pocketstudio.model.StarterWizard.style(u.progress.style)?.name?.let { tr(it) } ?: u.progress.style,
        tr(if (u.progress.level == TutoLevel.Facile) "Facile" else "Pro"),
        u.projectName,
    )

    internal const val UNDER_WAY = "Tuto %1\$s (%2\$s) en cours dans le projet « %3\$s »."
    internal const val UNDER_WAY_NOTE = "Un autre style ou un autre niveau part dans un nouveau projet : celui-là t'attend dans « Mes projets »."
    internal const val UNDER_WAY_TAG = "tuto en cours"
}
