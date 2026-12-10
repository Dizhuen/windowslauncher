package rocks.gorjan.gokixp.theme

import android.content.Context
import android.graphics.Typeface
import android.widget.TextView
import androidx.core.content.res.ResourcesCompat
import rocks.gorjan.gokixp.R

enum class FontStyle {
    Normal,
    Bold
}

/**
 * Manages font resources strictly for Windows XP (Tahoma).
 */
class FontManager(private val context: Context) {

    fun getFontForTheme(theme: AppTheme, style: FontStyle = FontStyle.Normal): Typeface? {
        return ResourcesCompat.getFont(context, R.font.tahoma)
    }

    fun getFontFamilyRes(theme: AppTheme): Int = R.font.tahoma_font_family

    fun applyThemeFont(textView: TextView, theme: AppTheme, style: FontStyle = FontStyle.Normal) {
        textView.typeface = getFontForTheme(theme, style)
    }

    fun applyThemeFontToViews(textViews: List<TextView>, theme: AppTheme, style: FontStyle = FontStyle.Normal) {
        val typeface = getFontForTheme(theme, style)
        textViews.forEach { it.typeface = typeface }
    }
}
