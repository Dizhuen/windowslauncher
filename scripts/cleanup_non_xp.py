#!/usr/bin/env python3
"""Remove all non-Windows-XP theme assets, audio, wallpapers, and layouts."""
import glob
import os
import shutil

NON_XP_ASSET_DIRS = [
    "app/src/main/assets/custom_icons_vista",
    "app/src/main/assets/custom_icons_98",
    "app/src/main/assets/custom_icons_7",
    "app/src/main/assets/custom_icons_31",
    "app/src/main/assets/plus95",
    "app/src/main/assets/start_banners",
    "app/src/main/assets/clippy",
]

XP_WALLPAPERS = {
    "Bliss (m).jpg",
    "Ascent (m).jpg",
    "Autumn (m).jpg",
    "Azul (m).jpg",
    "Clouds (m).jpg",
    "Friend.jpg",
    "Nature (m).jpg",
    "Radiance (m).jpg",
}

NON_XP_RAW_FILES = [
    "welcome_win7.mp3",
    "welcome_vista.mp3",
    "welcome_win31.mp3",
    "welcome_98.mp3",
    "startup_win7.mp3",
    "startup_98.mp3",
    "startup_95.mp3",
    "startup_2000.mp3",
    "startup_vista.mp3",
    "shutdown_2000.mp3",
    "shutdown_vista.mp3",
    "shutdown_98.mp3",
    "shutdown_win7.mp3",
    "ding_vista.mp3",
    "warning_win7.mp3",
    "information_win7.mp3",
    "error_win7.mp3",
    "ding_win7.mp3",
    "bubble_win7.mp3",
    "recycle_win7.mp3",
    "chimes_31.wav",
    "ding_31.wav",
    "charge_on_win7.mp3",
    "charge_off_win7.mp3",
    "charge_on_vista.mp3",
    "charge_off_vista.mp3",
    "click_vista.mp3",
]

NON_XP_LAYOUT_FILES = [
    "start_menu_31.xml",
    "start_menu_98.xml",
    "start_menu_vista.xml",
    "start_menu_win7.xml",
    "taskbar_31.xml",
    "taskbar_98.xml",
    "taskbar_vista.xml",
    "taskbar_win7.xml",
    "taskbar_button_31.xml",
    "taskbar_button_98.xml",
    "taskbar_button_vista.xml",
    "taskbar_button_win7.xml",
    "windows_dialog_content_31.xml",
    "windows_dialog_content_98.xml",
    "windows_dialog_content_vista.xml",
    "windows_dialog_content_win7.xml",
    "windows_explorer_31.xml",
    "windows_explorer_98.xml",
    "windows_explorer_vista.xml",
    "windows_explorer_win7.xml",
    "program_welcome_2000.xml",
    "program_welcome_31.xml",
    "program_welcome_95.xml",
    "program_welcome_98.xml",
    "program_welcome_me.xml",
    "program_welcome_vista.xml",
    "program_wmp_98.xml",
    "program_wmp_vista.xml",
    "program_internet_explorer_7.xml",
    "program_minesweeper_vista.xml",
    "icon_selection_content.xml",
    "icon_selection_content_vista.xml",
    "spinner_item_classic.xml",
    "spinner_item_vista.xml",
    "spinner_dropdown_item_classic.xml",
    "spinner_dropdown_item_vista.xml",
    "app_grid_item_31.xml",
    "file_list_item_31.xml",
]


def main() -> None:
    removed_dirs = 0
    for d in NON_XP_ASSET_DIRS:
        if os.path.isdir(d):
            shutil.rmtree(d)
            removed_dirs += 1

    removed_wp = 0
    for p in glob.glob("app/src/main/assets/wallpapers/*"):
        if os.path.basename(p) not in XP_WALLPAPERS:
            os.remove(p)
            removed_wp += 1

    removed_raw = 0
    for name in NON_XP_RAW_FILES:
        p = os.path.join("app/src/main/res/raw", name)
        if os.path.exists(p):
            os.remove(p)
            removed_raw += 1

    removed_layouts = 0
    for name in NON_XP_LAYOUT_FILES:
        p = os.path.join("app/src/main/res/layout", name)
        if os.path.exists(p):
            os.remove(p)
            removed_layouts += 1

    print(
        f"Cleanup complete: {removed_dirs} asset dirs, {removed_wp} wallpapers, "
        f"{removed_raw} raw audio files, {removed_layouts} layouts removed."
    )


if __name__ == "__main__":
    main()
