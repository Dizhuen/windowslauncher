package rocks.gorjan.gokixp.theme

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorFilter
import android.graphics.Paint
import android.graphics.PixelFormat
import android.graphics.drawable.ColorDrawable
import android.graphics.drawable.Drawable
import androidx.core.content.ContextCompat
import rocks.gorjan.gokixp.R

/**
 * Manages drawable resources for Windows XP theme.
 */
class DrawableManager(private val context: Context) {

    fun getContextMenuBackground(theme: AppTheme): Drawable {
        return ContextCompat.getDrawable(context, R.drawable.context_menu_background)
            ?: ColorDrawable(Color.WHITE)
    }

    fun createWindows98Border(
        backgroundColor: Int,
        topLeftColor: Int,
        bottomRightColor: Int
    ): Drawable {
        return object : Drawable() {
            private val paint = Paint(Paint.ANTI_ALIAS_FLAG)

            override fun draw(canvas: Canvas) {
                val bounds = bounds
                val borderSize = (1 * context.resources.displayMetrics.density).toInt()
                paint.color = backgroundColor
                canvas.drawRect(bounds, paint)
                paint.color = topLeftColor
                canvas.drawRect(bounds.left.toFloat(), bounds.top.toFloat(), bounds.right.toFloat(), (bounds.top + borderSize).toFloat(), paint)
                canvas.drawRect(bounds.left.toFloat(), bounds.top.toFloat(), (bounds.left + borderSize).toFloat(), bounds.bottom.toFloat(), paint)
                paint.color = bottomRightColor
                canvas.drawRect(bounds.left.toFloat(), (bounds.bottom - borderSize).toFloat(), bounds.right.toFloat(), bounds.bottom.toFloat(), paint)
                canvas.drawRect((bounds.right - borderSize).toFloat(), bounds.top.toFloat(), bounds.right.toFloat(), bounds.bottom.toFloat(), paint)
            }

            override fun setAlpha(alpha: Int) { paint.alpha = alpha }
            override fun setColorFilter(colorFilter: ColorFilter?) { paint.colorFilter = colorFilter }

            @Deprecated("Deprecated in Java", ReplaceWith("PixelFormat.OPAQUE", "android.graphics.PixelFormat"))
            override fun getOpacity(): Int = PixelFormat.OPAQUE
        }
    }

    fun createWindows98SunkenBorder(
        backgroundColor: Int,
        topLeftColor: Int,
        bottomRightColor: Int
    ): Drawable = createWindows98Border(backgroundColor, topLeftColor, bottomRightColor)

    fun getScrollbarTrackRes(theme: AppTheme): Int = R.drawable.scrollbar_track_xp

    fun getScrollbarThumbRes(theme: AppTheme): Int = R.drawable.scrollbar_thumb_xp
}
