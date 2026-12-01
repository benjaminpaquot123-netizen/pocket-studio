package com.pocketstudio.app.synth

import com.pocketstudio.app.human.SeatOptions
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/** Tour 10, T35: the Mix in Advanced at 200 %, its title whole (closed by this capture, looked at). */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp-port-hdpi", fontScale = 2.0f)
class Tour10EditionMixShotTest : Tour10EditionShots("t10-t35") {
    @Test
    fun theAdvancedMixAt200() {
        assumeTrue(System.getProperty("ps.human.dir").isNullOrBlank())
        val (o, _) = SeatOptions.parse(mapOf("lang" to "fr", "device" to "phone360", "font" to "200", "mode" to "pro"))
        begin(o)
        if (reachTag("tab_Mix") == null) tap("launch_continue")
        act("attends 1")
        tap("tab_Mix")
        act("attends 1")
        noFeedbackBubble()
        shot(File("screenshots/tour10/mix_pro_360_200_fr.png"))
        assertTrue("the Mix is not on screen:\n" + screenLines().joinToString("\n"), screenLines().any { "Volumes" in it })
    }
}
