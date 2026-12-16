package com.pocketstudio.app.tuto

import com.pocketstudio.model.tuto.TutoLevel
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.annotation.Config

/** The case under load (jump_up Facile, the tutorial's threads kept busy) of [TutoJourneyTest], which says why it runs in four classes. */
@RunWith(ParameterizedRobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp")
class TutoJourneyLoadedTest(style: String, level: TutoLevel, langTag: String, load: String) :
    TutoJourneyTest(style, level, langTag, load) {
    companion object {
        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0} {1}{2}{3}")
        fun courses(): List<Array<Any>> = TutoJourneyTest.loadedPart()
    }
}
