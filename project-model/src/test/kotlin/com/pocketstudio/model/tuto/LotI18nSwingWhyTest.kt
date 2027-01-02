package com.pocketstudio.model.tuto

import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Lot I18N, F086 (nl): uk_garage's swing step had no « why » of its own, so « Pourquoi ? » showed the chapter's
 * (the kick skipping beat 3). The step explains the swing itself, in every language.
 */
class LotI18nSwingWhyTest {
    @Test
    fun ukGarageSwingStepExplainsTheSwing() {
        val step = TutoCourse.of("uk_garage")!!.chapters.flatMap { it.steps }.first { it.id == "swing" }
        val why = step.why
        assertTrue("uk_garage/swing has no why of its own", !why.isNullOrBlank())
        assertTrue("« $why » does not speak of the swing", why!!.contains("swing", ignoreCase = true))
        val missing = Lang.entries.filter { it != Lang.FR }.filter { l -> I18n.AREAS.none { a -> I18n.area(l, a).containsKey(why) } }
        assertTrue("no text for « $why » in ${missing.map { it.code }}", missing.isEmpty())
    }
}
