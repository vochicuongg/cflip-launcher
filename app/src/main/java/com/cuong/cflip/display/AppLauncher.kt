package com.cuong.cflip.display

import android.app.ActivityOptions
import android.content.Context
import android.content.Intent
import android.util.Log
import com.cuong.cflip.data.LaunchHistoryStore

/** Launches an app, optionally routed to a specific display (the cover screen). */
object AppLauncher {
    private const val TAG = "AppLauncher"

    fun launch(context: Context, packageName: String, displayId: Int? = null) {
        val intent = context.packageManager.getLaunchIntentForPackage(packageName) ?: run {
            Log.w(TAG, "No launch intent for $packageName"); return
        }
        LaunchHistoryStore(context).record(packageName)
        // Match MultiStar's cover launch flags (0x34010000): reuse the
        // existing activity instance (SINGLE_TOP | CLEAR_TOP) instead of
        // stacking a new one, and no launch animation. MultiStar opens
        // Gallery this way and the cover-continue prompt does not appear
        // there; whether these flags are the reason is UNPROVEN — the
        // on-device test (same photo, same gated tool, CFlip vs MultiStar)
        // will tell. The flags apply to the display launch and to the
        // fallback plain launch alike, since both use this intent.
        intent.addFlags(
            Intent.FLAG_ACTIVITY_NEW_TASK or
            Intent.FLAG_ACTIVITY_SINGLE_TOP or
            Intent.FLAG_ACTIVITY_CLEAR_TOP or
            Intent.FLAG_ACTIVITY_NO_ANIMATION
        )
        if (displayId == null) { context.startActivity(intent); return }
        val options = ActivityOptions.makeBasic().setLaunchDisplayId(displayId)
        // Match MultiStar's cover launch: reflective
        // setCustomizedCoverDensity(-1) on the options. Samsung-only hidden
        // API; guarded so a missing method is a log line, not a crash.
        // Whether it suppresses Gallery's cover-continue prompt is
        // UNPROVEN — on-device test will tell. (The launch flags alone,
        // 8a68283, did not suppress it.)
        runCatching {
            val method = ActivityOptions::class.java.getDeclaredMethod(
                "setCustomizedCoverDensity", Int::class.javaPrimitiveType
            )
            method.isAccessible = true
            method.invoke(options, -1)
        }.onFailure { Log.w(TAG, "setCustomizedCoverDensity unavailable", it) }
        runCatching { context.startActivity(intent, options.toBundle()) }
            .onFailure { Log.w(TAG, "Launch on display $displayId failed, falling back", it)
                // Fallback must not crash either (e.g. SecurityException for a
                // protected app): a failed launch is a log line, not a crash.
                runCatching { context.startActivity(intent) }
                    .onFailure { e -> Log.w(TAG, "Fallback launch also failed", e) } }
    }
}
