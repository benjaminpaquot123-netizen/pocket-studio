package com.pocketstudio.app

import android.os.Build

object AppInfo {
    /** Benjamin's number, typed here alone: BenStudio Test's title, the news and the settings all say it (V1-268). */
    const val NUMBER = 37
    /** A fix on top of [NUMBER]. */
    const val FIX = 7

    /** « 37.7.1234 »: the number shown everywhere, then the build (« 0.22.1 » in the settings against « v37.7 » in the news). */
    val versionName: String get() = "$NUMBER.$FIX.$versionCode"
    val versionCode: Int get() = BuildConfig.VERSION_CODE
    val channel: String get() = BuildConfig.RELEASE_CHANNEL
    val repo: String get() = BuildConfig.GITHUB_REPO

    val versionLabel: String get() = "v$NUMBER.$FIX ($channel, $versionCode)"

    val device: String
        get() = "${Build.MANUFACTURER} ${Build.MODEL} · Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})"
}
