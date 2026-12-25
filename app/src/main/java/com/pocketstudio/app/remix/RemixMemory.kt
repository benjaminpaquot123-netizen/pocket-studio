package com.pocketstudio.app.remix

import com.pocketstudio.model.i18n.tr
import com.pocketstudio.separation.Demucs

/**
 * What the separation needs in memory, checked before the model is offered (174 MB for nothing on
 * a device that can never run it) and again by the service once the song's length is known.
 */
object RemixMemory {
    /** The model while it runs (measured about 2.6 GB), with a margin. */
    const val MODEL_BYTES = 2_800_000_000L

    /** The shortest song worth separating, for the check made before any song is chosen. */
    const val SHORTEST_SECONDS = 60.0

    /** The song and its stems in memory, per second of music. */
    private const val BYTES_PER_SECOND = Demucs.SAMPLE_RATE * 2L * 4 * 7

    /**
     * Total memory under which the separation never fits: Android itself and the apps that always
     * run keep 2 GB or more, so a 4 GB device (about 3.7 GB reported) never has 3 GB free.
     */
    const val SMALLEST_DEVICE_BYTES = 5_000_000_000L

    /** True when [problem] can never go away on this device (no use checking again). */
    fun never(totalBytes: Long): Boolean = totalBytes < SMALLEST_DEVICE_BYTES

    /** Memory the separation of [seconds] of music needs free. */
    fun needed(seconds: Double): Long = MODEL_BYTES + (seconds * BYTES_PER_SECOND).toLong()

    /**
     * Why this device cannot separate a song now, in plain words (null: it can): [totalBytes] and
     * [availableBytes] as ActivityManager.MemoryInfo gives them.
     */
    fun problem(totalBytes: Long, availableBytes: Long): String? {
        val least = needed(SHORTEST_SECONDS)
        return when {
            // Said at once, plainly: closing apps would never be enough (no « check again » loop).
            never(totalBytes) -> tr(
                "Cet appareil n'a pas assez de mémoire vive (RAM) pour le Remix : il a %.1f Go en tout, il en faut au moins 6. Fermer des applis n'y changera rien. Le reste de l'appli marche normalement.",
                down(totalBytes),
            )
            availableBytes < least -> tr(
                "Pas assez de mémoire vive (RAM) libre pour le Remix en ce moment (%.1f Go, il en faut au moins %.1f). Ferme les autres applis, puis touche « Vérifier à nouveau ».",
                down(availableBytes), up(least),
            )
            else -> null
        }
    }

    /** The service's check once the song's length is known: [availableBytes] free, [neededBytes] needed. */
    fun notEnough(availableBytes: Long, neededBytes: Long): String = tr(
        "Pas assez de mémoire vive (RAM) libre (%.1f Go, il en faut %.1f). Ferme des applis ou prends une chanson plus courte.",
        down(availableBytes), up(neededBytes),
    )

    /** The model ran out of memory mid-way. */
    fun outOfMemory(): String = tr("Mémoire insuffisante pendant la séparation : la mémoire vive (RAM) est pleine. Ferme des applis ou prends une chanson plus courte.")

    // Lot remix-1214, B2: what is free rounds down and what is needed rounds up (to the tenth of a GB shown), so the
    // warning never says « 2.0 GB free, 2.0 needed » when a few MB are missing.
    private fun down(bytes: Long): Double = Math.floor(bytes / 1e8) / 10.0
    private fun up(bytes: Long): Double = Math.ceil(bytes / 1e8) / 10.0
}
