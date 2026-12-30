package com.pocketstudio.app.export

import com.pocketstudio.app.rhythm.ExportFormat
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** S-55-1: « Je partage un WAV pour le mastering : la case « Sans limiteur » se coche aussi dans la feuille de partage. » */
class P38ShareNoLimiterTest {
    @Test
    fun aWavIsSharedWithoutTheLimiterWhenAsked() =
        assertTrue(ShareSong.settings(hasSong = true, sceneBars = 4, format = ExportFormat.Wav, noLimiter = true).noLimiter)

    /** Green controls: never unasked, and only in a WAV, whose 32 bits keep what goes over. */
    @Test
    fun control_theLimiterStaysOtherwise() {
        assertFalse(ShareSong.settings(hasSong = true, sceneBars = 4, format = ExportFormat.Wav).noLimiter)
        assertFalse(ShareSong.settings(hasSong = true, sceneBars = 4, format = ExportFormat.M4a, noLimiter = true).noLimiter)
    }
}
