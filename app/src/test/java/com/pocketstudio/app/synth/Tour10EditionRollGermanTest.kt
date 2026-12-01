package com.pocketstudio.app.synth

import com.pocketstudio.model.Note
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Tour 10, F115: the piano roll at 200 % in German (the longest key and bar names), the whole screen looked at. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp-port-hdpi", fontScale = 2.0f)
class Tour10EditionRollGermanTest : Tour10EditionShots("t10-f115") {
    @Test
    fun theDottedBassNotesShowAboveThePanelOnASmallPhoneAt200InGerman() = dottedBassAt200("de")
}
