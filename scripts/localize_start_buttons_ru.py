#!/usr/bin/env python3
"""Localize remaining English XML layouts to Russian before APK build (images untouched)."""
import os

XML_TRANSLATIONS = {
    "app/src/main/res/layout/start_menu_win7.xml": [
        ('android:text="Getting Started"', 'android:text="Начало работы"'),
        ('android:text="Windows Update"', 'android:text="Обновление Windows"'),
        ('android:text="All Programs"', 'android:text="Все программы"'),
        ('android:hint="Search programs and files"', 'android:hint="Найти программы и файлы"'),
        ('android:text="Search programs and files"', 'android:text="Найти программы и файлы"'),
        ('android:text="User"', 'android:text="Пользователь"'),
        ('android:text="Documents"', 'android:text="Документы"'),
        ('android:text="Pictures"', 'android:text="Изображения"'),
        ('android:text="Music"', 'android:text="Музыка"'),
        ('android:text="Games"', 'android:text="Игры"'),
        ('android:text="Computer"', 'android:text="Компьютер"'),
        ('android:text="Control Panel"', 'android:text="Панель управления"'),
        ('android:text="Devices and Printers"', 'android:text="Устройства и принтеры"'),
        ('android:text="Default Programs"', 'android:text="Программы по умолчанию"'),
        ('android:text="Help and Support"', 'android:text="Справка и поддержка"'),
        ('android:text="Shut down"', 'android:text="Завершение работы"'),
    ],
    "app/src/main/res/layout/wallpaper_selection_content.xml": [
        ('app:winText="&amp;Select a background picture as Wallpaper:"', 'app:winText="Выберите фоновый рисунок рабочего стола:"'),
        ('app:winText="&amp;Browse..."', 'app:winText="Обзор..."'),
        ('app:winText="Picture &amp;Display:"', 'app:winText="Расположение:"'),
        ('app:winText="Center"', 'app:winText="По центру"'),
        ('app:winText="&amp;Screen Saver"', 'app:winText="Заставка"'),
        ('app:winText="Se&amp;ttings..."', 'app:winText="Параметры..."'),
        ('app:winText="Pre&amp;view"', 'app:winText="Просмотр"'),
        ('app:winText="&amp;Wait:"', 'app:winText="Интервал:"'),
        ('app:winText="seconds"', 'app:winText="сек."'),
        ('app:winText="&amp;Energy saving features of monitor"', 'app:winText="Энергосбережение монитора"'),
        ('app:winText="To adjust the power settings for your monitor,"', 'app:winText="Для настройки электропитания монитора"'),
        ('app:winText="click Settings."', 'app:winText="нажмите «Питание...»."'),
        ('app:winText="&amp;Settings..."', 'app:winText="Питание..."'),
        ('android:text="Theme"', 'android:text="Тема"'),
        ('android:text="Flavour"', 'android:text="Стиль"'),
        ('android:text="Plus! theme"', 'android:text="Тема Plus!"'),
        ('android:text="Desktop Icons"', 'android:text="Значки рабочего стола"'),
        ('android:text="Show \'My Computer\'"', 'android:text="Показывать «Мой компьютер»"'),
        ('android:text="Show \'Recycle Bin\'"', 'android:text="Показывать «Корзину»"'),
        ('android:text="Show \'My Briefcase\'"', 'android:text="Показывать «Портфель»"'),
        ('android:text="Show shortcut arrow on icons"', 'android:text="Показывать стрелку ярлыка на значках"'),
        ('android:text="Desktop"', 'android:text="Рабочий стол"'),
        ('android:text="Show mouse cursor"', 'android:text="Показывать курсор мыши"'),
        ('android:text="Show air quality"', 'android:text="Показывать качество воздуха"'),
        ('android:text="(provided by AirCare)"', 'android:text="(данные AirCare)"'),
        ('android:text="Show \'Christmas Lights\'"', 'android:text="Новогодняя гирлянда"'),
        ('android:text="Top Margin:"', 'android:text="Отступ сверху:"'),
        ('android:text="Show \'Midtown Madness\' cars"', 'android:text="Машинки Midtown Madness на панели"'),
        ('android:text="Desktop Agent"', 'android:text="Помощник рабочего стола"'),
        ('android:text="Show agent above widgets"', 'android:text="Помощник поверх виджетов"'),
        ('android:text="(kept on this device, one key per service)"', 'android:text="(хранится локально на устройстве)"'),
        ('android:text="Send queries to AI"', 'android:text="Отправлять запросы в ИИ"'),
        ('android:text="Read response out loud"', 'android:text="Озвучивать ответы вслух"'),
        ('android:text="Quick Glance"', 'android:text="Быстрый обзор"'),
        ('android:text="Show \'Quick Glance\'"', 'android:text="Показывать «Быстрый обзор»"'),
        ('android:text="Align right"', 'android:text="Выровнять по правому краю"'),
        ('android:text="Widgets"', 'android:text="Виджеты"'),
        ('android:text="Widget Size:"', 'android:text="Размер виджетов:"'),
        ('android:text="Taskbar"', 'android:text="Панель задач"'),
        ('android:text="Show black under taskbar"', 'android:text="Чёрная полоса под панелью задач"'),
        ('android:text="Taskbar Height:"', 'android:text="Высота панели:"'),
        ('android:text="Wallpaper"', 'android:text="Обои"'),
        ('android:text="Slide desktop wallpaper"', 'android:text="Плавное движение обоев"'),
        ('android:text="Duration:"', 'android:text="Длительность:"'),
        ('android:text="Behavior"', 'android:text="Поведение"'),
        ('android:text="Tap desktop to hide icons"', 'android:text="Скрывать значки по нажатию на фон"'),
        ('android:text="Open desktop URLs in Internet Explorer"', 'android:text="Открывать ссылки в Internet Explorer"'),
        ('android:text="Default Apps"', 'android:text="Приложения по умолчанию"'),
        ('android:text="The apps opened by the weather, the clock, the date, and a swipe right on the desktop."', 'android:text="Приложения для погоды, часов, календаря и свайпа вправо на рабочем столе."'),
        ('android:text="Weather:"', 'android:text="Погода:"'),
        ('android:text="Clock:"', 'android:text="Часы:"'),
        ('android:text="Calendar:"', 'android:text="Календарь:"'),
        ('android:text="Swipe right:"', 'android:text="Свайп вправо:"'),
        ('android:text="Notifications"', 'android:text="Уведомления"'),
        ('android:text="Play \'You\'ve got mail\' when receiving email"', 'android:text="Звук «Вам письмо» при получении почты"'),
        ('android:text="Tap to grant permission"', 'android:text="Нажмите, чтобы выдать разрешение"'),
        ('android:text="Show notification dots on app icons"', 'android:text="Показывать точки уведомлений на значках"'),
        ('android:text="Backup &amp; Restore"', 'android:text="Резерное копирование"'),
        ('android:text="Save every setting on this page to a file or to your Google Drive, and put it all back on another phone."', 'android:text="Сохраните все настройки в файл или Google Диск для переноса на другое устройство."'),
        ('android:text="Export..."', 'android:text="Экспорт..."'),
        ('android:text="Import..."', 'android:text="Импорт..."'),
        ('android:text="Sync to Google Drive every hour"', 'android:text="Синхронизация с Google Диском каждый час"'),
        ('android:text="Never synced"', 'android:text="Не синхронизировалось"'),
        ('app:winText="OK"', 'app:winText="ОК"'),
        ('app:winText="Cancel"', 'app:winText="Отмена"'),
        ('app:winText="&amp;Apply"', 'app:winText="Применить"'),
    ],
    "app/src/main/res/layout/default_apps_gate.xml": [
        ('android:text="Calls and messages have nowhere to go"', 'android:text="Не выбраны приложения для звонков и SMS"'),
        ('android:text="Choose a phone app"', 'android:text="Выберите приложение для звонков"'),
        ('android:text="Choose a messaging app"', 'android:text="Выберите приложение для сообщений"'),
        ('android:text="Open Android default apps settings"', 'android:text="Открыть настройки приложений по умолчанию"'),
    ],
    "app/src/main/res/layout/icon_selection_content.xml": [
        ('android:text="Show icons from:"', 'android:text="Показать значки из:"'),
        ('android:text="Browse..."', 'android:text="Обзор..."'),
    ],
    "app/src/main/res/layout/icon_selection_content_vista.xml": [
        ('android:text="Show icons from:"', 'android:text="Показать значки из:"'),
        ('android:text="Browse..."', 'android:text="Обзор..."'),
    ],
    "app/src/main/res/layout/program_minesweeper.xml": [
        ('android:text="New Game"', 'android:text="Новая игра"'),
    ],
    "app/src/main/res/layout/program_minesweeper_vista.xml": [
        ('android:text="New Game"', 'android:text="Новая игра"'),
    ],
    "app/src/main/res/layout/program_notepad.xml": [
        ('android:text="Format"', 'android:text="Формат"'),
        ('android:text="Add Image"', 'android:text="Добавить фото"'),
        ('android:text="Archived Notes"', 'android:text="Архив заметок"'),
    ],
    "app/src/main/res/layout/program_solitare.xml": [
        ('android:text="New Game"', 'android:text="Новая игра"'),
        ('android:text="Change Deck"', 'android:text="Колода"'),
        ('android:text="Deal Type"', 'android:text="Раздача"'),
        ('android:text="Game over, no valid moves left"', 'android:text="Игра окончена, ходов больше нет"'),
    ],
    "app/src/main/res/layout/speech_bubble.xml": [
        ('android:text="Hi, I\'m Rover, welcome to Windows XP!"', 'android:text="Привет! Я Ровер, добро пожаловать в Windows XP!"'),
        ('android:hint="What should I say?"', 'android:hint="Что мне сказать?"'),
    ],
    "app/src/main/res/layout/start_menu_31.xml": [
        ('android:text="Program Manager"', 'android:text="Диспетчер программ"'),
        ('android:text="Accessories"', 'android:text="Стандартные"'),
        ('android:text="Games"', 'android:text="Игры"'),
        ('android:text="StartUp"', 'android:text="Автозагрузка"'),
        ('android:text="Applications"', 'android:text="Приложения"'),
        ('android:text="Command Line:"', 'android:text="Командная строка:"'),
    ],
    "app/src/main/res/layout/windows_explorer_98.xml": [
        ('android:text="Favourites"', 'android:text="Избранное"'),
        ('android:text="Tools"', 'android:text="Сервис"'),
        ('android:text="12 items"', 'android:text="Объектов: 12"'),
    ],
    "app/src/main/res/layout/windows_explorer_vista.xml": [
        ('android:text="12 items"', 'android:text="Объектов: 12"'),
    ],
    "app/src/main/res/layout/windows_explorer_win7.xml": [
        ('android:text="12 items"', 'android:text="Объектов: 12"'),
    ],
    "app/src/main/res/layout/program_welcome_vista.xml": [
        ('android:text="Welcome"', 'android:text="Добро пожаловать"'),
        ('android:text="Change Log"', 'android:text="Список изменений"'),
    ],
}


def localize_xmls() -> None:
    total = 0
    for path, pairs in XML_TRANSLATIONS.items():
        if not os.path.exists(path):
            continue
        with open(path, "r", encoding="utf-8") as f:
            content = f.read()
        updated = content
        for old, new in pairs:
            if old in updated:
                updated = updated.replace(old, new)
                total += 1
        if updated != content:
            with open(path, "w", encoding="utf-8") as f:
                f.write(updated)
            print(f"Localized XML: {path}")
    print(f"Total XML string replacements applied: {total}")

def install_original_xp_pusk_button() -> None:
    path = "app/src/main/res/drawable/start.png"
    if not os.path.exists(path):
        return
    try:
        from PIL import Image, ImageDraw, ImageFont, ImageFilter

        orig = Image.open(path).convert("RGBA")
        w0, h0 = orig.size
        px0 = orig.load()

        x0, x1 = 65, 196
        for y in range(14, h0 - 14):
            c0 = px0[x0, y]
            c1 = px0[x1, y]
            for x in range(x0 + 1, x1):
                t = (x - x0) / float(x1 - x0)
                px0[x, y] = tuple(int(round(c0[i] * (1.0 - t) + c1[i] * t)) for i in range(4))

        im = orig.resize((w0 * 2, h0 * 2), Image.Resampling.LANCZOS)
        w, h = im.size

        font_path = "/usr/share/fonts/truetype/liberation2/LiberationSans-BoldItalic.ttf"
        if not os.path.exists(font_path):
            font_path = "/usr/share/fonts/truetype/liberation/LiberationSans-BoldItalic.ttf"
        if not os.path.exists(font_path):
            font_path = "/usr/share/fonts/truetype/dejavu/DejaVuSans-BoldOblique.ttf"

       font = ImageFont.truetype(font_path, 72)
       text = "пуск"
      tmp = Image.new("RGBA", (w, h), (0, 0, 0, 0))
      draw_tmp = ImageDraw.Draw(tmp)
      body_bbox = draw_tmp.textbbox((0, 0), "пск", font=font)
      body_mid = (body_bbox[1] + body_bbox[3]) / 2.0
      full_bbox = draw_tmp.textbbox((0, 0), text, font=font)
      tw = full_bbox[2] - full_bbox[0]
      tx = int(round(246 - tw / 2.0 - full_bbox[0]))
      ty = int(round(79.0 - body_mid))

        shadow = Image.new("RGBA", (w, h), (0, 0, 0, 0))
        ImageDraw.Draw(shadow).text((tx + 3, ty + 3), text, font=font, fill=(18, 62, 12, 195))
        shadow = shadow.filter(ImageFilter.GaussianBlur(radius=1.8))
        im = Image.alpha_composite(im, shadow)

        fg = Image.new("RGBA", (w, h), (0, 0, 0, 0))
        ImageDraw.Draw(fg).text((tx, ty), text, font=font, fill=(255, 255, 255, 255))
        im = Image.alpha_composite(im, fg)
        im.save(path, "PNG", optimize=True)
        print("Rendered crisp 2x glossy Russian XP 'пуск' button matching taskbar highlight")
    except Exception as e:
        print(f"Warning: could not localize XP Start button: {e}")
        
if __name__ == "__main__":
    install_original_xp_pusk_button()
    localize_xmls()
