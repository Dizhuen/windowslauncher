package rocks.gorjan.gokixp

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import android.view.View
import rocks.gorjan.gokixp.theme.AppTheme

class DesktopMarqueeView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val rect = RectF()
    private var isActive = false
    private var isClassicDotted = false

    private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = Color.parseColor("#44316AC5")
    }

    private val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = context.resources.displayMetrics.density.coerceAtLeast(1f)
        color = Color.parseColor("#CC316AC5")
    }

    private val dottedEffect = DashPathEffect(
        floatArrayOf(
            2f * context.resources.displayMetrics.density,
            2f * context.resources.displayMetrics.density
        ),
        0f
    )

    init {
        isClickable = false
        isFocusable = false
        visibility = GONE
    }

    fun applyTheme(theme: AppTheme) {
        when (theme) {
            AppTheme.Windows31, AppTheme.WindowsClassic -> {
                isClassicDotted = true
                fillPaint.color = Color.TRANSPARENT
                strokePaint.color = Color.parseColor("#E6FFFFFF")
                strokePaint.pathEffect = dottedEffect
            }
            AppTheme.WindowsVista, AppTheme.Windows7 -> {
                isClassicDotted = false
                fillPaint.color = Color.parseColor("#443399FF")
                strokePaint.color = Color.parseColor("#D93399FF")
                strokePaint.pathEffect = null
            }
            else -> {
                isClassicDotted = false
                fillPaint.color = Color.parseColor("#44316AC5")
                strokePaint.color = Color.parseColor("#CC316AC5")
                strokePaint.pathEffect = null
            }
        }
        invalidate()
    }

    fun updateSelection(startX: Float, startY: Float, currentX: Float, currentY: Float) {
        animate().cancel()
        alpha = 1f
        rect.set(
            minOf(startX, currentX),
            minOf(startY, currentY),
            maxOf(startX, currentX),
            maxOf(startY, currentY)
        )
        isActive = true
        if (visibility != VISIBLE) visibility = VISIBLE
        invalidate()
    }

    fun getSelectionRect(): RectF = RectF(rect)

    fun finishSelection() {
        if (!isActive) return
        isActive = false
        animate().alpha(0f).setDuration(120L).withEndAction {
            visibility = GONE
            alpha = 1f
            rect.setEmpty()
        }.start()
    }

    fun cancelImmediately() {
        animate().cancel()
        isActive = false
        visibility = GONE
        alpha = 1f
        rect.setEmpty()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (rect.isEmpty) return
        if (!isClassicDotted) canvas.drawRect(rect, fillPaint)
        canvas.drawRect(rect, strokePaint)
    }
}
