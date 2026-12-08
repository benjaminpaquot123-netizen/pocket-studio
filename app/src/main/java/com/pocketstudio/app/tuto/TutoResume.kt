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
    data class UnderWay(
        val projectId: String,
        val projectName: String,
        val progress: TutoProgress,
        /** The other courses under way, carried by the first one so a toast built from it alone names them all. */
        val more: List<UnderWay> = emptyList(),
    )

    /**
     * TUTOA-61 (« techno 132 bpm » held a House course, lost from sight): every course under way in [projects]
     * (most recent first), so « J'apprends » and « Mes projets » can say which project holds one.
     */
    fun underWay(projects: List<ProjectInfo>, load: (String) -> TutoProgress?): List<UnderWay> {
        val all = projects.filter { !it.unreadable }.mapNotNull { p ->
            load(p.id)?.takeIf { !finished(it) }?.let { UnderWay(p.id, com.pocketstudio.model.DefaultNames.shown(p.name), it) }
        }
        val rest = all.drop(1)
        return all.take(1).map { it.copy(more = rest) } + rest
    }

    /**
     * [u] and the courses it carries ([UnderWay.more]) in one short sentence: what the toast at a tuto start says
     * (a toast shows two lines at most, so several courses go one after the other, not one line each).
     */
    fun line(u: UnderWay): String = if (u.more.isEmpty()) one(u) else tr(
        "Tutos en cours : %s.",
        (listOf(u) + u.more).joinToString(", ") {
            tr("%1\$s (%2\$s) dans « %3\$s »", styleOf(it), levelOf(it), it.projectName)
        },
    )

    private fun styleOf(u: UnderWay): String =
        com.pocketstudio.model.StarterWizard.style(u.progress.style)?.name?.let { tr(it) } ?: u.progress.style

    private fun levelOf(u: UnderWay): String = if (u.progress.level == TutoLevel.Facile) tr("Facile") else tr("Pro")

    /** [u] alone in one line: its style, its level, its song. */
    fun one(u: UnderWay): String = tr(
        "Tuto %1\$s (%2\$s) en cours dans le morceau « %3\$s ».",
        styleOf(u),
        levelOf(u),
        u.projectName,
    )
}
