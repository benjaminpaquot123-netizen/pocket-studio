package com.pocketstudio.model.tuto

import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * L29-TUTO-3, TUTOB-28 (tour 6 seats, « sans-aide » on the Rythme and Sons steps: « sur le pad « Clap », les cases en
 * pointillé : le 2e et le 4e temps », what to do with them never said): « Quand je lis une étape, je vois une action à
 * la fois et le geste à faire. » Every « À toi » step of every course in Facile (Mode simple) names the gesture it
 * asks (touche, monte, choisis, mets…); Pro keeps its short words (« le clap sur 2 et 4 »).
 */
class L29TutoGestureSaidTest {
    private val gesture = Regex(
        """(?<!\p{L})(touche|touches|appui|appuie|glisse|monte|baisse|choisis|mets|écris|nomme|règle|crée|ouvre|pose|ajoute|tourne|""" +
            """copie|efface|lance|écoute|tape|garde|enlève|change|donne|passe|joue|coupe|remplace|recopie|déplace|allonge|""" +
            """raccourcis|place|fais|active|coche|range|enregistre|exporte|partage|télécharge|charge|prends|remets|vide|""" +
            """étire|dessine|laisse|descends|ramène|retire|supprime|renomme)(?!\p{L})""",
        RegexOption.IGNORE_CASE,
    )

    @Test
    fun everyStepToDoNamesItsGesture() {
        val bad = ArrayList<String>()
        var met = 0
        for (style in TutoCourse.STYLES) for (step in TutoCourse.of(style)!!.chapters.flatMap { it.steps }) {
            val text = step.textFor(TutoLevel.Facile)
            if (!text.startsWith("À toi")) continue
            met++
            if (!gesture.containsMatchIn(text)) bad += "$style/${step.id}: no gesture in « ${text.take(100)} »"
        }
        assertTrue("only $met steps met", met > 1000)
        assertTrue("${bad.size}:\n" + bad.distinct().take(40).joinToString("\n"), bad.isEmpty())
    }

    /** Guard (TUTO-3): a Facile « À toi » step chains at most two actions (« … puis … »), never a third. */
    @Test
    fun oneActionAtATimeInFacile() {
        val link = Regex("""(?<!\p{L})(puis|Fais pareil)(?!\p{L})""")
        val bad = ArrayList<String>()
        var met = 0
        for (style in TutoCourse.STYLES) for (step in TutoCourse.of(style)!!.chaptersFor(TutoLevel.Facile).flatMap { it.steps }) {
            val text = step.textFor(TutoLevel.Facile)
            if (!text.startsWith("À toi")) continue
            met++
            val acts = link.findAll(text.replace(Regex("""\([^)]*\)"""), "")).count()
            if (acts > 1) bad += "$style/${step.id}: ${acts + 1} actions in « ${text.take(100)} »"
        }
        assertTrue("only $met steps met", met > 800)
        assertTrue("${bad.size}:\n" + bad.distinct().take(40).joinToString("\n"), bad.isEmpty())
    }
}
