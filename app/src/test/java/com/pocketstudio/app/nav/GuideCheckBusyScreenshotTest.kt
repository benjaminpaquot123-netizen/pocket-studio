package com.pocketstudio.app.nav

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.robolectric.annotation.Config

/**
 * Lot FIX-CV19, C2: nav/land_guide_check came with or without « Le Guide n'a pas pu écouter le morceau ici. » by the
 * order of the classes in the JVM. Robolectric has no engine, so the check's card always asks for a measure that fails
 * and says so; but that measure runs on the coroutine workers, and on a busy JVM (classes run before) its line came
 * after the capture. The same capture here with the workers kept busy a moment as the card shows: the same image.
 */
@Config(qualifiers = "w860dp-h400dp-land-xxhdpi")
class GuideCheckBusyScreenshotTest : GuideScreenshotTest() {
    override val prefix = "nav/land_"
    override val only = setOf("check")

    override fun beforeCheck() {
        val busy = CoroutineScope(Dispatchers.Default)
        repeat(Runtime.getRuntime().availableProcessors() * 2) { busy.launch { Thread.sleep(BUSY_MS) } }
    }

    private companion object {
        const val BUSY_MS = 2_500L
    }
}
