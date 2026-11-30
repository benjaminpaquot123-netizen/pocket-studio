package com.pocketstudio.app.human

import android.content.Context
import android.view.ViewConfiguration
import org.robolectric.shadow.api.Shadow
import kotlin.math.roundToInt

/**
 * The phone's touch slop on the bench (lot « banc-tuto 0.22.1 », T11). Robolectric's ViewConfiguration gives a touch
 * slop of 16 dp, twice a phone's (Android's config_viewConfigurationTouchSlop: 8 dp). Compose waits for that slop before
 * a drag starts: on the bench a 16 to 23 px slide of a fader (phone411, hdpi) did nothing, where a phone moves it.
 * Called once the seat's screen is set (the configuration is kept per density) and before the app's views exist.
 */
internal object BenchPhoneTouch {
    const val PHONE_TOUCH_SLOP_DP = 8

    fun apply(context: Context) {
        val vc = ViewConfiguration.get(context)
        val shadow: Any = Shadow.extract(vc)
        val slop = (PHONE_TOUCH_SLOP_DP * context.resources.displayMetrics.density).roundToInt()
        shadow.javaClass.getDeclaredField("touchSlop").apply { isAccessible = true }.setInt(shadow, slop)
    }
}
