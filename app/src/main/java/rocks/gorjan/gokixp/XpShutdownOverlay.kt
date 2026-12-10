package rocks.gorjan.gokixp

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.view.animation.DecelerateInterpolator
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.res.ResourcesCompat

/**
 * Authentic Windows XP "Turn Off Computer" overlay:
 * - Smoothly desaturates [desktopTarget] into grayscale (1f -> 0f).
 * - Displays the classic Windows XP blue dialog in full color centered on screen with:
 *   - "Сон" (standby / lock screen)
 *   - "Перезагрузка" (restart launcher)
 *   - "Отмена" (cancel and restore color)
 */
class XpShutdownOverlay(
    context: Context,
    private val desktopTarget: View,
    private val onStandby: () -> Unit,
    private val onRestart: () -> Unit,
    private val onDismissed: () -> Unit = {}
) : FrameLayout(context) {

    private val density = context.resources.displayMetrics.density
    private val grayscalePaint = Paint()
    private val colorMatrix = ColorMatrix()
    private var fadeAnimator: ValueAnimator? = null
    private var currentSaturation = 1f
    private var isDismissing = false

    private val dialogContainer: LinearLayout

    init {
        isClickable = true
        isFocusable = true
        elevation = 500f * density
        setBackgroundColor(Color.argb(65, 0, 0, 0))

        val tahoma = ResourcesCompat.getFont(context, R.font.tahoma) ?: Typeface.SANS_SERIF

        // Classic XP Shutdown Dialog Card
        dialogContainer = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            isClickable = true
            elevation = 12f * density
            background = GradientDrawable().apply {
                setColor(Color.parseColor("#003399"))
                setStroke(dp(1), Color.parseColor("#002266"))
                cornerRadius = dp(4).toFloat()
            }
            clipToOutline = true
        }

        // ---- 1. Top Header Bar (#003399) ----
        val header = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(14), dp(8), dp(12), dp(8))
            setBackgroundColor(Color.parseColor("#003399"))
        }

        val titleText = TextView(context).apply {
            text = "Выключить компьютер"
            setTextColor(Color.WHITE)
            textSize = 16f
            typeface = Typeface.create(tahoma, Typeface.BOLD)
            layoutParams = LinearLayout.LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f)
        }
        header.addView(titleText)

        val xpFlag = ImageView(context).apply {
            setImageResource(R.drawable.xp_logo)
            scaleType = ImageView.ScaleType.FIT_CENTER
            layoutParams = LinearLayout.LayoutParams(dp(26), dp(26))
        }
        header.addView(xpFlag)
        dialogContainer.addView(
            header,
            LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, dp(44))
        )

        // ---- 2. Classic XP Glowing Divider ----
        val divider = View(context).apply {
            background = GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT,
                intArrayOf(
                    Color.parseColor("#5A7EDC"),
                    Color.parseColor("#DCE8FF"),
                    Color.parseColor("#5A7EDC")
                )
            )
        }
        dialogContainer.addView(
            divider,
            LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, dp(2))
        )

        // ---- 3. Middle Gradient Body with "Сон" and "Перезагрузка" ----
        val body = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(dp(24), dp(22), dp(24), dp(22))
            background = GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                intArrayOf(
                    Color.parseColor("#6A8EE5"),
                    Color.parseColor("#7BA2E7"),
                    Color.parseColor("#5A7EDC")
                )
            )
        }

        val standbyItem = createXpActionButton(
            label = "Сон",
            topColor = Color.parseColor("#F5C142"),
            bottomColor = Color.parseColor("#C77A08"),
            iconType = ActionIconType.STANDBY,
            tahoma = tahoma
        ) {
            executeAction(onStandby)
        }

        val spacer = View(context).apply {
            layoutParams = LinearLayout.LayoutParams(dp(44), 1)
        }

        val restartItem = createXpActionButton(
            label = "Перезагрузка",
            topColor = Color.parseColor("#63C94F"),
            bottomColor = Color.parseColor("#2A831C"),
            iconType = ActionIconType.RESTART,
            tahoma = tahoma
        ) {
            executeAction(onRestart)
        }

        body.addView(standbyItem)
        body.addView(spacer)
        body.addView(restartItem)

        dialogContainer.addView(
            body,
            LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT)
        )

        // ---- 4. Bottom Footer Bar (#003399) with "Отмена" ----
        val footer = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.END or Gravity.CENTER_VERTICAL
            setPadding(dp(12), dp(8), dp(12), dp(8))
            setBackgroundColor(Color.parseColor("#003399"))
        }

        val cancelButton = TextView(context).apply {
            text = "Отмена"
            setTextColor(Color.BLACK)
            textSize = 12f
            typeface = tahoma
            gravity = Gravity.CENTER
            setPadding(dp(16), dp(5), dp(16), dp(5))
            background = GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                intArrayOf(Color.parseColor("#FFFFFF"), Color.parseColor("#DFDBD2"))
            ).apply {
                setStroke(dp(1), Color.parseColor("#003C74"))
                cornerRadius = dp(3).toFloat()
            }
            setOnClickListener { dismiss() }
        }
        footer.addView(cancelButton)

        dialogContainer.addView(
            footer,
            LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, dp(44))
        )

        val dialogParams = LayoutParams(dp(316), LayoutParams.WRAP_CONTENT).apply {
            gravity = Gravity.CENTER
        }
        addView(dialogContainer, dialogParams)

        // Tapping outside dialog dismisses and restores color
        setOnClickListener { dismiss() }
    }

    private enum class ActionIconType { STANDBY, RESTART }

    private fun createXpActionButton(
        label: String,
        topColor: Int,
        bottomColor: Int,
        iconType: ActionIconType,
        tahoma: Typeface,
        onClick: () -> Unit
    ): LinearLayout {
        val container = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            isClickable = true
            isFocusable = true
        }

        val iconView = object : View(context) {
            private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG)
            private val glyphPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.WHITE
                style = Paint.Style.STROKE
                strokeCap = Paint.Cap.ROUND
                strokeJoin = Paint.Join.ROUND
            }
            private val solidWhite = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.WHITE
                style = Paint.Style.FILL
            }
            private val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.argb(220, 255, 255, 255)
                style = Paint.Style.STROKE
                strokeWidth = 1.5f * density
            }
            private val rect = RectF()
            private val arcRect = RectF()

            override fun onDraw(canvas: Canvas) {
                super.onDraw(canvas)
                val w = width.toFloat()
                val h = height.toFloat()
                val pad = 2f * density
                rect.set(pad, pad, w - pad, h - pad)

                // Glossy top-to-bottom button fill
                fillPaint.shader = android.graphics.LinearGradient(
                    0f, rect.top, 0f, rect.bottom,
                    topColor, bottomColor,
                    android.graphics.Shader.TileMode.CLAMP
                )
                val r = 6f * density
                canvas.drawRoundRect(rect, r, r, fillPaint)
                canvas.drawRoundRect(rect, r, r, borderPaint)

                val cx = w / 2f
                val cy = h / 2f

                when (iconType) {
                    ActionIconType.STANDBY -> {
                        // Classic XP Standby moon crescent / power ring
                        glyphPaint.strokeWidth = 3f * density
                        val rad = w * 0.24f
                        arcRect.set(cx - rad, cy - rad, cx + rad, cy + rad)
                        canvas.drawArc(arcRect, -55f, 290f, false, glyphPaint)
                        canvas.drawLine(cx, cy - rad - 2f * density, cx, cy - 1f * density, glyphPaint)
                    }
                    ActionIconType.RESTART -> {
                        // Classic XP circular restart arrow
                        glyphPaint.strokeWidth = 3f * density
                        val rad = w * 0.24f
                        arcRect.set(cx - rad, cy - rad, cx + rad, cy + rad)
                        canvas.drawArc(arcRect, 35f, 275f, false, glyphPaint)
                        // Arrowhead at top-right of arc
                        val arrowPath = Path().apply {
                            val ax = cx + rad * 0.78f
                            val ay = cy - rad * 0.62f
                            moveTo(ax + 4f * density, ay - 3f * density)
                            lineTo(ax + 4f * density, ay + 5f * density)
                            lineTo(ax - 4f * density, ay + 3f * density)
                            close()
                        }
                        canvas.drawPath(arrowPath, solidWhite)
                    }
                }
            }
        }.apply {
            layoutParams = LinearLayout.LayoutParams(dp(44), dp(44))
        }

        val labelView = TextView(context).apply {
            text = label
            setTextColor(Color.WHITE)
            textSize = 12f
            typeface = Typeface.create(tahoma, Typeface.BOLD)
            gravity = Gravity.CENTER
            setShadowLayer(2f, 1f, 1f, Color.argb(180, 0, 0, 0))
            layoutParams = LinearLayout.LayoutParams(
                LayoutParams.WRAP_CONTENT,
                LayoutParams.WRAP_CONTENT
            ).apply {
                topMargin = dp(6)
            }
        }

        container.addView(iconView)
        container.addView(labelView)

        container.setOnTouchListener { v, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> v.alpha = 0.78f
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> v.alpha = 1f
            }
            false
        }
        container.setOnClickListener { onClick() }
        return container
    }

    /** Attaches overlay to [parent] and starts the smooth Windows XP grayscale desaturation. */
    fun showIn(parent: ViewGroup) {
        if (this.parent != null) return
        alpha = 0f
        parent.addView(
            this,
            ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        )
        animate().alpha(1f).setDuration(220L).start()
        animateSaturation(from = 1f, to = 0f, durationMs = 950L, clearLayerOnEnd = false)
    }

    private fun executeAction(action: () -> Unit) {
        if (isDismissing) return
        isDismissing = true
        fadeAnimator?.cancel()
        // Keep desktop desaturated briefly while action executes, then clean up layer
        restoreDesktopLayerImmediate()
        (parent as? ViewGroup)?.removeView(this)
        onDismissed()
        action()
    }

    /** Dismisses dialog and smoothly restores full desktop color. */
    fun dismiss() {
        if (isDismissing) return
        isDismissing = true
        fadeAnimator?.cancel()
        animate().alpha(0f).setDuration(200L).start()
        animateSaturation(
            from = currentSaturation,
            to = 1f,
            durationMs = 240L,
            clearLayerOnEnd = true
        ) {
            (parent as? ViewGroup)?.removeView(this)
            onDismissed()
        }
    }

    fun restoreDesktopLayerImmediate() {
        fadeAnimator?.cancel()
        currentSaturation = 1f
        desktopTarget.setLayerType(View.LAYER_TYPE_NONE, null)
    }

    private fun animateSaturation(
        from: Float,
        to: Float,
        durationMs: Long,
        clearLayerOnEnd: Boolean,
        onEnd: (() -> Unit)? = null
    ) {
        fadeAnimator?.cancel()
        fadeAnimator = ValueAnimator.ofFloat(from, to).apply {
            duration = durationMs
            interpolator = DecelerateInterpolator()
            addUpdateListener { anim ->
                val sat = anim.animatedValue as Float
                currentSaturation = sat
                colorMatrix.setSaturation(sat)
                grayscalePaint.colorFilter = ColorMatrixColorFilter(colorMatrix)
                desktopTarget.setLayerType(View.LAYER_TYPE_HARDWARE, grayscalePaint)
            }
            addListener(object : AnimatorListenerAdapter() {
                override fun onAnimationEnd(animation: Animator) {
                    if (clearLayerOnEnd) {
                        desktopTarget.setLayerType(View.LAYER_TYPE_NONE, null)
                    }
                    onEnd?.invoke()
                }
            })
            start()
        }
    }

    private fun dp(value: Int): Int = (value * density).toInt()
}
