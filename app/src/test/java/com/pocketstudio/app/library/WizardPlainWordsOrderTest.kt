package com.pocketstudio.app.library

import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.JUnitCore

/**
 * REP-BANC-INSTABLES, I2: [WizardPlainWordsTest]'s kick step was red in `--tests '*Wizard*'`, green alone. It takes
 * two classes before it, in this order, in the same JVM:
 *  1. `L35WizardFoldsTest#aFoldedLineCardStillShowsItsSwitch` folds the « Kick (grosse caisse) » card by its title;
 *     the fold is kept by `LocalFoldStore`'s default, one in-memory store for the whole process;
 *  2. [Restes4WizardPreviewTest] shows the same card at another density (xxhdpi) and leaves its header's height, in
 *     pixels, in the cards' static cache (192 there, 64 here).
 * The next wizard shown without a fold store of its own then opens with the kick's card folded as soon as its
 * header is measured again: the plain words exist, cut away (« wizard_plain_words is not displayed »).
 *
 * This plays the three classes in that order, in this JVM (the tests of one Gradle fork share Robolectric's
 * sandbox and so the statics of the app; classes run from here share them the same way).
 */
class WizardPlainWordsOrderTest {
    @Test
    fun thePlainWordsShowAfterOtherClassesFoldedTheKickCard() {
        val result = JUnitCore.runClasses(L35WizardFoldsTest::class.java, Restes4WizardPreviewTest::class.java, WizardPlainWordsTest::class.java)
        assertTrue("nothing ran", result.runCount >= 9)
        assertTrue(
            "red after L35WizardFoldsTest and Restes4WizardPreviewTest, in that order: " + result.failures.joinToString(" | ") { "${it.testHeader}: ${it.message?.lineSequence()?.firstOrNull()}" },
            result.wasSuccessful(),
        )
    }
}
