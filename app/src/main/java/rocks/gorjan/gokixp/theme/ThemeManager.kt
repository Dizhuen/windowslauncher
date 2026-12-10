package rocks.gorjan.gokixp.theme

import android.content.Context
import androidx.core.content.edit
import rocks.gorjan.gokixp.MainActivity
import rocks.gorjan.gokixp.R

/**
 * Windows XP-only theme descriptor.
 * Keeps the sealed hierarchy for source compatibility across UI components while locking the
 * launcher strictly to Windows XP.
 */
sealed class AppTheme {

    abstract val customIconsKey: String

    open val isAero: Boolean = false
    open val isClassic: Boolean = false

    object WindowsXP : AppTheme() {
        override val customIconsKey = "custom_icons_xp"
        override fun toString() = "Windows XP"
    }

    object WindowsClassic : AppTheme() {
        override val customIconsKey = "custom_icons_xp"
        override val isClassic = false
        override fun toString() = "Windows XP"
    }

    object Windows31 : AppTheme() {
        override val customIconsKey = "custom_icons_xp"
        override val isClassic = false
        override fun toString() = "Windows XP"
    }

    object WindowsVista : AppTheme() {
        override val customIconsKey = "custom_icons_xp"
        override val isAero = false
        override fun toString() = "Windows XP"
    }

    object Windows7 : AppTheme() {
        override val customIconsKey = "custom_icons_xp"
        override val isAero = false
        override fun toString() = "Windows XP"
    }

    companion object {
        fun fromString(value: String?): AppTheme = WindowsXP

        fun all(): List<AppTheme> = listOf(WindowsXP)
    }
}

const val WP8_CUSTOM_ICONS_KEY = "custom_icons_wp8"

/**
 * Centralized theme management class locked exclusively to Windows XP.
 */
class ThemeManager(private val context: Context) {
    private val prefs = context.getSharedPreferences(MainActivity.PREFS_NAME, Context.MODE_PRIVATE)

    fun getSelectedTheme(): AppTheme = AppTheme.WindowsXP

    fun setSelectedTheme(theme: AppTheme) {
        prefs.edit {
            putString(KEY_SELECTED_THEME, "Windows XP")
            putString(KEY_PLUS95_THEME, PLUS95_DEFAULT)
        }
    }

    data class Plus95Theme(
        val slug: String,
        val displayName: String,
        val menuColor: Int,
        val busyAsset: String?,
        val soundAsset: String?,
        val startupAsset: String?
    )

    fun getAllPlus95Themes(): List<Plus95Theme> = emptyList()

    fun getPlus95Slug(): String = PLUS95_DEFAULT

    fun setPlus95Slug(slug: String) {
        prefs.edit { putString(KEY_PLUS95_THEME, PLUS95_DEFAULT) }
    }

    fun getActivePlus95(): Plus95Theme? = null

    fun plus95Path(slug: String, filename: String): String = "plus95/$slug/$filename"

    fun isClassicTheme(): Boolean = false
    fun isWin31Theme(): Boolean = false
    fun isXPTheme(): Boolean = true
    fun isVistaTheme(): Boolean = false
    fun isWin7Theme(): Boolean = false
    fun isAeroTheme(): Boolean = false

    fun getTaskbarHeightDp(theme: AppTheme): Int = 40

    fun getTaskbarGlassInsetDp(theme: AppTheme): Int = 0

    // ========== Windows XP Resource Mappings ==========

    fun getThemeStyleRes(theme: AppTheme): Int = R.style.Base_Theme_GokiXP

    fun getTaskbarLayoutRes(theme: AppTheme): Int = R.layout.taskbar_xp

    fun getStartMenuLayoutRes(theme: AppTheme): Int = R.layout.start_menu_xp

    fun getDialogLayoutRes(theme: AppTheme): Int = R.layout.windows_dialog_content_xp

    fun getSpinnerItemLayoutRes(theme: AppTheme): Int = R.layout.spinner_item_xp

    fun getSpinnerDropdownLayoutRes(theme: AppTheme): Int = R.layout.spinner_dropdown_item_xp

    fun getIELayout(): Int = R.layout.program_internet_explorer

    fun getIEIcon(): Int = R.drawable.ie6

    fun getWindowsIcon(): Int = R.drawable.xp_logo

    fun getSolitareIcon(): Int = R.drawable.solitare_icon

    fun getWinampIcon(): Int = R.drawable.winamp_icon_xp

    fun getWmpIcon(): Int = R.drawable.wmp_xp_icon

    fun getPhotosIcon(): Int = R.drawable.photos_xp_icon

    fun getMinesweeperIcon(): Int = R.drawable.minesweeper_icon_xp

    fun getMinesweeperLayout(): Int = R.layout.program_minesweeper

    fun getPaintIcon(): Int = R.drawable.paint_icon_xp

    fun getNotepadIcon(): Int = R.drawable.notepad_icon_xp

    fun getCommandPromptIcon(): Int = R.drawable.command_prompt_icon

    fun getClockIcon(): Int = R.drawable.icon_clock_xp

    fun getMyComputerIcon(): Int = R.drawable.my_computer_xp_icon

    fun getBriefcaseIcon(): Int = R.drawable.briefcase_xp_icon

    fun getFileGenericIcon(): Int = R.drawable.file_generic_xp

    fun getFileImageIcon(): Int = R.drawable.file_image_xp

    fun getPDFImageIcon(): Int = R.drawable.file_pdf_xp

    fun getFileAudioIcon(): Int = R.drawable.file_audio_xp

    fun getFileVideoIcon(): Int = R.drawable.file_video_xp

    fun getDriveFloppyIcon(): Int = R.drawable.drive_floppy_xp

    fun getDriveLocalIcon(): Int = R.drawable.drive_local_xp

    fun getDriveOpticalIcon(): Int = R.drawable.drive_optical_xp

    fun getWmpLayout(): Int = R.layout.program_wmp_xp

    fun getMaximizeIcon(): Int = R.drawable.xp_title_bar_maximize

    fun getRestoreIcon(): Int = R.drawable.xp_title_bar_restore

    fun getTaskbarButtonLayoutRes(theme: AppTheme): Int = R.layout.taskbar_button_xp

    fun getWindowsExplorerLayoutRes(theme: AppTheme): Int = R.layout.windows_explorer_xp

    fun getFolderIconRes(theme: AppTheme): Int = R.drawable.folder_xp

    fun getRecycleBinIconRes(theme: AppTheme, isEmpty: Boolean): Int = R.drawable.recycle

    fun getStartButtonRes(theme: AppTheme): Int = R.drawable.start

    fun getPrimaryFontRes(theme: AppTheme): Int = R.font.tahoma_font_family

    fun getBoldFontRes(theme: AppTheme): Int = R.font.tahoma

    fun applyThemedScrollbars(view: android.view.View, theme: AppTheme = getSelectedTheme()) {
        val trackDrawable = androidx.core.content.ContextCompat.getDrawable(
            context, R.drawable.scrollbar_track_xp
        ) ?: return
        val thumbDrawable = androidx.core.content.ContextCompat.getDrawable(
            context, R.drawable.scrollbar_thumb_xp
        ) ?: return

        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
            val scrollBarSize = (16 * context.resources.displayMetrics.density).toInt()
            view.isVerticalScrollBarEnabled = true
            view.scrollBarStyle = android.view.View.SCROLLBARS_OUTSIDE_OVERLAY
            view.isScrollbarFadingEnabled = false

            when (view) {
                is android.widget.TextView -> view.scrollBarSize = scrollBarSize
                is androidx.recyclerview.widget.RecyclerView -> view.scrollBarSize = scrollBarSize
            }

            view.setVerticalScrollbarThumbDrawable(thumbDrawable)
            view.setVerticalScrollbarTrackDrawable(trackDrawable)
        }
    }

    companion object {
        private const val KEY_SELECTED_THEME = "selected_theme"
        const val KEY_PLUS95_THEME = "plus95_theme"
        const val PLUS95_DEFAULT = "default"

        val PLUS95_THEMES: List<Plus95Theme> = emptyList()

        const val CLASSIC_GRAY: Int = 0xFFD3CEC7.toInt()
    }
}
