package com.pocketstudio.model.tuto

import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Tour 10, F031: en Facile, une frappe douce ou un accent demandé se vérifie comme en Pro, ou la consigne ne le demande
 * pas. A Facile drum step whose words ask for softer hits has its soft cells checked as it shows.
 */
class Tour10L6FacileNuanceTest {
    private val nuance = Regex("""vélocité|\bdoux\b|\bdouces?\b|fantômes?|plus forts?\b|accent|nuance""", RegexOption.IGNORE_CASE)

    @Test
    fun aNuanceAskedInFacileIsChecked() {
        val unchecked = TutoCourse.STYLES.flatMap { style ->
            val target = TutoTarget.of(style)!!
            TutoCourse.of(style)!!.chaptersFor(TutoLevel.Facile).flatMap { it.steps }
                .filter { it.check.startsWith("lane:") && nuance.containsMatchIn(it.textFor(TutoLevel.Facile)) }
                .filterNot { TutoChecks.softChecked(it, target) }
                .map { "$style/${it.id}" }
        }
        assertEquals(emptyList<String>(), unchecked)
    }
}
