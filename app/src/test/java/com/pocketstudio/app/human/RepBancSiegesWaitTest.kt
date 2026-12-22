package com.pocketstudio.app.human

import com.pocketstudio.app.rhythm.ExportWhat
import com.pocketstudio.engine.NativeEngine
import org.junit.After
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * T12-49 (tour 16, eight seats): « attends 10 » moved the app's clock by 10 s while the song's render, which takes real
 * time, had hardly begun: a seat counted « 150 s on 100 % » over a few real seconds. Seconds waited are seconds the export
 * gets, as on a phone; no more than those asked for.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = HumanTester.PHONE)
class RepBancSiegesWaitTest : HumanTester("attente-export") {
    @Before
    fun notInASeatRun() = assumeTrue("not while the bench runs seats", System.getProperty("ps.human.dir").isNullOrBlank())

    @After
    fun noRenderLeft() {
        benchEngine.cancelAllRenders()
        NativeEngine.sink = null
    }

    private fun exporting(renderMs: Long): com.pocketstudio.app.rhythm.RhythmViewModel {
        begin(SeatOptions(simple = false))
        amenee(AMENEE_SONG, java.io.File.createTempFile("attente", ".txt").apply { deleteOnExit() })
        benchEngine.renderMs = renderMs
        NativeEngine.sink = benchEngine
        val vm = rhythm()!!
        vm.setExportWhat(ExportWhat.Loop)
        vm.exportWav()
        return vm
    }

    @Test
    fun theSecondsWaitedAreGivenToTheExport() {
        val vm = exporting(6_000)
        act("attends 12")
        assertFalse("12 s waited, the export of 6 s still runs: ${vm.export.value}", vm.export.value.running)
        assertTrue("its file is there: ${vm.export.value}", vm.export.value.files.isNotEmpty())
    }

    @Test
    fun aShortWaitGivesTheHandBackWhileALongExportGoesOn() {
        val vm = exporting(60_000)
        val from = System.currentTimeMillis()
        act("attends 2")
        val took = System.currentTimeMillis() - from
        assertTrue("the export goes on", vm.export.value.running)
        assertTrue("« attends 2 » held the seat for $took ms", took < 12_000)
        vm.cancelExport()
    }
}
