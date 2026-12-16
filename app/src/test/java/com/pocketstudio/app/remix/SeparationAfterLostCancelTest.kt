package com.pocketstudio.app.remix

import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Lot REMIX-BANC-V36, DIALOG-57: « Quand je télécharge le modèle de séparation, je vois la progression. » After a
 * cancel whose end never came back (the service had no job left to stop), the job kept ignoring every busy state:
 * the next download ran with « Téléchargement annulé. » on screen and no progress at all.
 */
class SeparationAfterLostCancelTest {
    @After
    fun reset() {
        SeparationJob.begin()
        SeparationJob.set(SeparationState.Idle)
    }

    @Test
    fun aNewJobShowsItsProgressAfterACancelThatNeverEnded() {
        SeparationJob.set(SeparationState.DownloadingModel(0.2f, "Ma chanson"))
        SeparationJob.cancelled()
        // No end came back: the service starts the next download.
        SeparationJob.begin()
        SeparationJob.set(SeparationState.DownloadingModel(0f, "Ma chanson"))
        assertTrue("the new download is hidden: ${SeparationJob.state.value}", SeparationJob.state.value is SeparationState.DownloadingModel)
    }
}
