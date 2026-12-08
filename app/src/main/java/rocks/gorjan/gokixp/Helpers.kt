package rocks.gorjan.gokixp

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

object Helpers {

    enum class HapticStyle {
        CLICK,
        TICK,
        HEAVY_CLICK,
        DOUBLE_CLICK
    }

    fun performHapticFeedback(context: Context, durationMs: Long = 50) {
        val style = when {
            durationMs <= 20L -> HapticStyle.TICK
            durationMs >= 75L -> HapticStyle.HEAVY_CLICK
            else -> HapticStyle.CLICK
        }
        performHapticFeedback(context, style)
    }

    fun performHapticFeedback(context: Context, style: HapticStyle) {
        try {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vibratorManager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                vibratorManager?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }

            if (vibrator?.hasVibrator() != true) return

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val effectId = when (style) {
                    HapticStyle.CLICK -> VibrationEffect.EFFECT_CLICK
                    HapticStyle.TICK -> VibrationEffect.EFFECT_TICK
                    HapticStyle.HEAVY_CLICK -> VibrationEffect.EFFECT_HEAVY_CLICK
                    HapticStyle.DOUBLE_CLICK -> VibrationEffect.EFFECT_DOUBLE_CLICK
                }
                vibrator.vibrate(VibrationEffect.createPredefined(effectId))
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(25L)
            }
        } catch (e: Exception) {
            // Ignore vibration errors - not critical functionality
        }
    }
}
