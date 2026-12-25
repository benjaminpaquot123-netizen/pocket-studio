package com.pocketstudio.app.library

import androidx.compose.ui.test.junit4.createComposeRule
import com.pocketstudio.ui.LocalFoldStore
import com.pocketstudio.ui.MemoryFoldStore
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.Description
import org.junit.runner.JUnitCore
import org.junit.runner.RunWith
import org.junit.runner.notification.Failure
import org.junit.runner.notification.RunListener
import org.robolectric.RobolectricTestRunner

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
 *
 * Playing `L35WizardFoldsTest` here would leave its fold to the classes after this one, in a fork where it did not
 * run: [DefaultFoldsOpenAgain] runs last and opens every card of the default store again.
 */
class WizardPlainWordsOrderTest {
    @Test
    fun thePlainWordsShowAfterOtherClassesFoldedTheKickCard() {
        // A test that stops on an assumption counts as run: each is named, none is allowed.
        val assumed = ArrayList<String>()
        val finished = ArrayList<String>()
        val core = JUnitCore()
        core.addListener(object : RunListener() {
            override fun testAssumptionFailure(failure: Failure) { assumed += failure.testHeader }
            override fun testFinished(description: Description) { finished += description.className.substringAfterLast('.') }
        })
        val result = core.run(L35WizardFoldsTest::class.java, Restes4WizardPreviewTest::class.java, WizardPlainWordsTest::class.java, DefaultFoldsOpenAgain::class.java)
        assertEquals("a test was skipped", 0, result.ignoreCount)
        assertEquals("a test stopped on an assumption", emptyList<String>(), assumed)
        // The three classes ran, in that order, then the cleaning.
        assertEquals(listOf("L35WizardFoldsTest", "Restes4WizardPreviewTest", "WizardPlainWordsTest", "DefaultFoldsOpenAgain"), finished.distinct())
        assertTrue("nothing ran", result.runCount >= 10)
        assertTrue(
            "red after L35WizardFoldsTest and Restes4WizardPreviewTest, in that order: " + result.failures.joinToString(" | ") { "${it.testHeader}: ${it.message?.lineSequence()?.take(3)?.joinToString(" ")}" },
            result.wasSuccessful(),
        )
    }
}

/**
 * The default fold store (`LocalFoldStore`'s, one for the whole process) with every card open again, as a fresh process
 * has it: what [WizardPlainWordsOrderTest] plays leaves no fold behind. Alone, it changes nothing a test may rely on.
 */
@RunWith(RobolectricTestRunner::class)
class DefaultFoldsOpenAgain {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun everyCardOfTheDefaultStoreIsOpen() {
        var store: MemoryFoldStore? = null
        compose.setContent { store = LocalFoldStore.current as? MemoryFoldStore }
        compose.waitForIdle()
        val default = checkNotNull(store) { "the default fold store is no longer a MemoryFoldStore" }
        default.unfoldAll()
        assertTrue("« Kick (grosse caisse) » is still folded", !default.isFolded("Kick (grosse caisse)"))
    }
}
