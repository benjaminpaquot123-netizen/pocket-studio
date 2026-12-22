package com.pocketstudio.app.library

import com.pocketstudio.app.settings.GuidePage
import com.pocketstudio.model.StarterWizard
import com.pocketstudio.model.guide.GuidePageText
import com.pocketstudio.model.guide.SongGuideRecipe
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.tr

/**
 * G5: the song's guide kept with the song ([com.pocketstudio.model.guide.GuideState.songGuide]), read from the Guide's
 * first card; with what writes it again in another language ([SongGuideRecipe]).
 */
fun List<GuidePage>.toSongGuide(): List<GuidePageText> = map { GuidePageText(it.title, it.lines.toList(), (it.lines as? RecipeLines)?.recipe) }

/**
 * The pages as the guide's dialog shows them, in the language of the moment (REV-L1032): written again from the
 * song's recipe when they were written in another one; an older app's guide has none and stays as written.
 */
fun List<GuidePageText>.toGuidePages(): List<GuidePage> =
    firstNotNullOfOrNull { it.recipe }?.takeIf { it.lang != I18n.lang.code }?.pages() ?: map { GuidePage(it.title, it.lines) }

/** A page's lines that carry the guide's recipe to [toSongGuide] ([GuidePage] has only texts). */
private class RecipeLines(private val lines: List<String>, val recipe: SongGuideRecipe) : AbstractList<String>() {
    override val size: Int get() = lines.size
    override fun get(index: Int): String = lines[index]
}

/** This recipe's guide in the language of the moment; null when it names something this app does not know. */
private fun SongGuideRecipe.pages(): List<GuidePage>? {
    val made = StarterWizard.STYLES.firstOrNull { it.id == style } ?: return null
    val plan = StarterWizard.ScenePlan(
        lines = lines.entries.associate { (k, v) -> (StarterWizard.Role.entries.firstOrNull { it.name == k } ?: return null) to v.toSet() },
        parts = parts.entries.associate { (k, v) -> (StarterWizard.Part.entries.firstOrNull { it.name == k } ?: return null) to v.toSet() },
        acid = acid.toSet(),
        form = StarterWizard.SongForm.entries.firstOrNull { it.name == form } ?: return null,
        hasBreak = hasBreak,
        rollLine = StarterWizard.Role.entries.firstOrNull { it.name == roll },
        riser = riser,
        counter = counter,
    )
    return pagesOf(made.name, plan, inKey, if (summary) songSummary(made, plan) else "", acidLine, acidMoves, sweeps, drops)
}

/**
 * "Intro → Couplet → Pré-refrain → Refrain → … → Fin : environ 3 min 10." (a variant of a section counts
 * as it; the Intro played again at the end is said « Fin », not « Intro »).
 */
fun songSummary(style: StarterWizard.Style, plan: StarterWizard.ScenePlan): String {
    val seconds = StarterWizard.songSeconds(style, plan)
    val titles = StarterWizard.songSectionTitles(style, plan).toMutableList()
    if (titles.size > 1 && titles.last() == titles.first()) titles[titles.lastIndex] = com.pocketstudio.model.Scene.sectionName("Fin")
    return tr("%1\$s : environ %2\$s.", titles.joinToString(" ${com.pocketstudio.model.i18n.sequenceArrow()} "), duration(seconds))
}

/** "2 min 40", "1 min", "45 s": rounded to ten seconds. */
fun duration(seconds: Double): String {
    val total = (Math.round(seconds / 10) * 10).toInt()
    val (m, s) = total / 60 to total % 60
    // Round 3, n° 38: the units in the app's language (« 1 min » stayed in Indonesian, « menit »).
    return when {
        m == 0 -> tr("%d s", s)
        s == 0 -> tr("%d min", m)
        else -> tr("%1\$d min %2\$d", m, s)
    }
}

/**
 * The guide that opens once the assistant has made the song, short pages: its sections
 * (Intro, Couplet, Refrain; or Intro, Groove, Drop and Break) and what each adds; then how to hear
 * it (the whole song, or one section in a loop) and what to try next, the voice on top included.
 * It ends on "▶ Écouter mon morceau". [song]: the song's summary ([songSummary]). [inKey]: a mood
 * was chosen, so the song's key is locked and the keyboard plays no wrong note. [acid]: the song
 * has the style's 303 line; [acidMoves]: its cutoff follows a song curve (acid styles), so the
 * guide says it moves on its own and how to take it over. [sweeps]: some sounds' filters open and
 * shut along the song (techno stabs, the pad of a Montée). The riser track ([StarterWizard.ScenePlan.riser])
 * gets a line too: it is only heard when the whole song plays.
 */
fun songGuide(
    styleName: String, plan: StarterWizard.ScenePlan, inKey: Boolean, song: String = "", acid: Boolean = false, acidMoves: Boolean = false,
    sweeps: Boolean = false,
): List<GuidePage> {
    val drops = plan.variants.isNotEmpty()
    val pages = pagesOf(styleName, plan, inKey, song, acid, acidMoves, sweeps, drops)
    val style = StarterWizard.STYLES.firstOrNull { it.name == styleName } ?: return pages
    val recipe = SongGuideRecipe(
        lang = I18n.lang.code, style = style.id, form = plan.form.name,
        lines = plan.lines.entries.associate { (k, v) -> k.name to v.sorted() }, parts = plan.parts.entries.associate { (k, v) -> k.name to v.sorted() },
        acid = plan.acid.sorted(), roll = plan.rollLine?.name.orEmpty(), hasBreak = plan.hasBreak, riser = plan.riser, counter = plan.counter,
        drops = drops, inKey = inKey, summary = song.isNotBlank(), acidLine = acid, acidMoves = acidMoves, sweeps = sweeps,
    )
    return pages.mapIndexed { i, page -> if (i == 0) GuidePage(page.title, RecipeLines(page.lines, recipe)) else page }
}

/** [songGuide]'s texts; [drops]: the plan has variants, so a silence comes before each Drop. */
private fun pagesOf(
    styleName: String, plan: StarterWizard.ScenePlan, inKey: Boolean, song: String, acid: Boolean, acidMoves: Boolean, sweeps: Boolean, drops: Boolean,
): List<GuidePage> {
    fun scene(index: Int): String {
        val what = plan.contents(index).joinToString(com.pocketstudio.model.i18n.listComma()) { it.substringBefore(" (").substringBefore(" / ") }
        return tr("%s · %s, %s : %s.", StarterWizard.ScenePlan.NAMES[index], plan.title(index), plan.role(index), what.ifEmpty { tr("rien pour l'instant") })
    }
    val scenes = (0 until plan.count).map(::scene)
    val intro = when {
        plan.form == StarterWizard.SongForm.Build && plan.hasBreak ->
            tr("Il est fait de quatre briques, comme un vrai morceau de club : la Montée fait monter la tension sans kick, tout tombe au Drop, puis le Break fait une pause avant la dernière Montée :")
        plan.form == StarterWizard.SongForm.Build ->
            tr("Il est fait de trois briques, comme un vrai morceau de club : la Montée fait monter la tension sans kick, puis tout tombe au Drop :")
        plan.form.sung && plan.hasBreak ->
            tr("Il est fait de quatre briques, comme une vraie chanson : chacune ajoute des sons à celle d'avant, puis le Pont fait une pause sans kick ni basse avant le dernier Refrain :")
        plan.hasBreak -> tr("Il est fait de quatre briques, comme un vrai morceau de club : les sons s'empilent, puis le Break fait une pause avant le dernier Drop :")
        else -> tr("Il est fait de trois briques, comme une vraie chanson. Chacune ajoute des sons à celle d'avant :")
    }
    return listOf(
        GuidePage(
            tr("Ton morceau %s est prêt", tr(styleName)),
            listOf(intro) + scenes +
                tr("Pas besoin de sauvegarder : tout est gardé tout seul."),
        ),
        // Never more than three or four short lines a page, so that none of them scrolls on a small phone.
        GuidePage(
            tr("Écouter et changer"),
            listOfNotNull(
                tr("▶ joue tout le morceau, de l'Intro à la fin, sur tous les écrans. Pour écouter en boucle la partie affichée, touche « ⟳ Boucler », juste sous ▶."),
                song.takeIf { it.isNotBlank() },
                tr("Le morceau : touche une partie (Intro, Couplet ou Refrain) pour l'afficher, la renommer ou la dupliquer pour en faire un Pont ou une Fin."),
            ),
        ),
        GuidePage(
            tr("Changer les sons"),
            listOfNotNull(
                tr("La batterie : touche les cases pour ajouter ou enlever des coups."),
                if (inKey) tr("Le clavier : joue, il reste dans la gamme du morceau : aucune fausse note possible.")
                else tr("Le clavier : joue pour essayer des notes par-dessus le rythme."),
                // The 303 line made on its step: where it plays, and where to change it.
                if (!acid || plan.acid.isEmpty()) null
                else if (acidMoves) tr("Acide : ta ligne 303 joue dans %s. Sur sa piste, touche un pas pour la changer. La coupure s'ouvre toute seule le long du morceau : pour la tourner toi-même, garde le doigt sur « Coupure ».", plan.sections(plan.acid))
                else tr("Acide : ta ligne 303 joue dans %s. Sur sa piste, touche un pas pour la changer et tourne « Coupure » pour la faire crier.", plan.sections(plan.acid)),
            ),
        ),
        GuidePage(
            tr("Les petits plus"),
            listOfNotNull(
                tr("La batterie : chaque partie finit ses 4 mesures par un petit roulement, qui annonce la suite.").takeIf { plan.parts.isNotEmpty() },
                if (!plan.riser) null
                else if (plan.form.sung) tr("Souffle montant : il monte juste avant chaque Refrain et claque sur son premier temps. On ne l'entend qu'en jouant tout le morceau ; baisse le volume de sa piste s'il te gêne.")
                else tr("Souffle montant : il monte avant chaque Drop et claque sur son premier temps. On ne l'entend qu'en jouant tout le morceau ; baisse le volume de sa piste s'il te gêne."),
                tr("Contre-chant : une petite réponse aux accords arrive au milieu du premier %s, puis joue dans tout le suivant : le deuxième sonne plus plein.", plan.title(2)).takeIf { plan.counter },
                // The arrangement's drop (S2): the kick and the bass stop before it, a beat of silence, then everything lands.
                (if (plan.form.sung) tr("Avant chaque Refrain, le kick et la basse se coupent un instant, puis un temps de silence : le Refrain tombe d'un coup.")
                else tr("Montée : avant chaque Drop, le kick et la basse se coupent 2 mesures, la caisse claire roule, puis un temps de silence : tout tombe d'un coup.")).takeIf { drops },
            ),
        ),
        GuidePage(
            tr("Pour aller plus loin"),
            listOfNotNull(
                tr("Filtres : certains sons s'ouvrent et se ferment tout seuls le long du morceau, en suivant des courbes.").takeIf { sweeps },
                tr("Ta voix : enregistre-la par-dessus le morceau (mets des écouteurs, sinon le micro entend la musique)."),
            ),
        ),
    // A page left empty by this song (no roll, riser or counter-melody) is dropped.
    ).filter { it.lines.isNotEmpty() }
}

/**
 * Lot 2: how long the song a style makes in one touch lasts (its recipe's lines and parts, the
 * advised choices), said on « Nouveau projet » instead of « environ 3 minutes » (a Techno lasts 5
 * to 6). Computed once per style.
 */
object StyleLengths {
    private val cache = java.util.concurrent.ConcurrentHashMap<String, Double>()

    fun seconds(style: StarterWizard.Style): Double = cache.getOrPut(style.id) {
        val plan = StarterWizard.planFor(style, style.lines.map { it.role }.toSet(), StarterWizard.defaultParts(style), style.melody.acid != null)
        StarterWizard.songSeconds(style, plan)
    }

    /** « 5 min 20 ». */
    fun label(style: StarterWizard.Style): String = duration(seconds(style))

    /** The shortest and the longest song of all the styles, in whole minutes (« 2 », « 6 »). */
    fun range(): Pair<Int, Int> {
        val all = StarterWizard.STYLES.map(::seconds)
        return Math.floor(all.min() / 60.0).toInt().coerceAtLeast(1) to Math.ceil(all.max() / 60.0).toInt()
    }
}
