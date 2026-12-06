package com.owncut.app

import android.view.MotionEvent
import android.view.View
import android.view.animation.PathInterpolator

/** One motion language for the whole app: a single ease-out curve, short durations, no bounce on
 * utility controls. Press feedback is a light scale; entrances fade and rise a few dp.
 * Animations never change layout or touch targets, and they respect the system "remove animations" setting.
 */
internal object Motion {
    val ease = PathInterpolator(0.2f, 0.8f, 0.2f, 1f)
    private const val PRESS_MS = 110L
    private const val RELEASE_MS = 240L
    private const val ENTER_MS = 360L
    private const val STAGGER_MS = 40L

    private fun animationsEnabled(view: View): Boolean =
        android.provider.Settings.Global.getFloat(view.context.contentResolver,
            android.provider.Settings.Global.ANIMATOR_DURATION_SCALE, 1f) > 0f

    /** Scales the view slightly while pressed. Returns false so clicks still reach the view. */
    fun press(view: View) {
        view.setOnTouchListener { target, event ->
            if (animationsEnabled(target)) when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> target.animate().scaleX(0.96f).scaleY(0.96f)
                    .setDuration(PRESS_MS).setInterpolator(ease).start()
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL, MotionEvent.ACTION_OUTSIDE ->
                    target.animate().scaleX(1f).scaleY(1f).setDuration(RELEASE_MS).setInterpolator(ease).start()
            }
            false
        }
    }

    /** Fades in and rises a little, staggered by index (capped so long lists do not wait). */
    fun enter(view: View, index: Int) {
        if (!animationsEnabled(view)) return
        val density = view.resources.displayMetrics.density
        view.alpha = 0f
        view.translationY = 14f * density
        view.animate().alpha(1f).translationY(0f)
            .setStartDelay(index.coerceAtMost(8) * STAGGER_MS)
            .setDuration(ENTER_MS).setInterpolator(ease).start()
    }
}
