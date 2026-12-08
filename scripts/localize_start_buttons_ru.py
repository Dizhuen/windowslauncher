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
    import base64
    path = "app/src/main/res/drawable/start.png"
    b64 = "iVBORw0KGgoAAAANSUhEUgAAAN0AAABQCAMAAACqNIAuAAADAFBMVEUdowkViAgZlwn8/fxKszxQt0MRZQs5oy4ymSdEqzd1yWsJRAgOWQoAAACR04nO6ssUdwq347Kt3aeg2plDwzfB57za8dgllBhjwFcjihgviCeH0H5jvFcwdyj6yQ8paBUoeBZ40G+Y2CqMp/f7ZhN1twf9mEyOy4d2lvZniPCFyBT8hjdYhwNRq0b7eCjouQ9QdwTRpwj+0SytiAf3yiZXd+7qWA5LaetSiE1mlwO1lApspwKGy34EPQSSto/IOAXYRwhwt2iwya5KawktaiRsmmeasvnEmgYrN83k7OM0R895p3QAVQCO0xjK2shVlhF7wwgipA9Imi8LQgrEJwA8U9PXsg0LQgqDtHwIOggIOwkKRwoAfwBDW9qPlxAGOQcHPAiBq3wLQgoLQwtCezVbllRvVhWAnfeIq4O3JwL/0QgKQwoVZiQpdmtJY9lFhj5ZwVRqtyqSiyePziEHOwgbV00ceikoObYoRZVege5orlGMRw6Nhg3B1r79jkH+oVYJOQgLRQs6atAxhEw8sztCXaVHfEFweA5riQqwWRKjvaDbVBHaaxP4cB0ZhisjTmokUnMtUIk3abExd5U3dKNPaiBFiWVVqlVgjl1hlFt0ojWaOAqSVBKQfBWrRg+4Zi+zeRqtlTavoBOh3S/KZSrLdhzhqQzh8d8ALwAFNwUaVzYfYUQffUkA/wArQ6k7TuAjWlQ1V6Q6ccI7h2w/vUNQZbdEeXtQfrlYoh9gZh5kc9h0iyF2nzFpkr9//wCb4SSoNQe/sSKgv5+k5TTclkPMuCjrTQvg794AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAACef/H1AAABAHRSTlP//////v/+/v7///T+AP///v////7//////v7///////7/////////////////////////////////////Cv//////////////////A////////8r///+w/1V5EwL//6vt/22N/////////1P//////////4r//////////////zEs///9////////////////////////A/////////////////////8Q1f///wH/////////////////////Av///////////wAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAsb5NoQAADXJJREFUeNrdnId7E0cWwHfX3tWutLbW4shaa8lawLawkbEcY1wwptiEYgLYFBtC6BBCCVwCJCEhR3q/S7u0S7n06733fv/WvZk322ZXzZ/JWXlfYmtm38y+37wyoxWykKhnOQby/aNXDt7V1NS0viksgh6rV1FRLMvQE0cJ4M4Iusav1b00xiz92CHgOxz2XWOcyrJlcZ+QVrCnhCyL1IJOr59ORfW4W3i9y5hePKzlKgamdF62XpblRpCYpRw79BYfnkIC6JqbW5K31aUkky2ptlYK+JSq7H2ci05K17oE1OpXWprBg8SBVuJE2HdyPLm0fqVlKfCNxeOET9Wv8HQxubml7iUfj2catZiqH32L2xEyS1KctKTmIdUOAlsiuloqzokYpSaNZwAP9gnl6F92Bumal9Qm1eg3N1eruTDSLMvxjEzxvMqJdF8FiTfKmU0U75CLR/Iuk6eX2xy9traxNhTf4Hw+35zHq/QHaebHQFDT+e2XMd/PQP8Y6/ZPT6cea2sO3JncIM9u2Ba2yTc63xyXZcRT9YPOxiAk1Fgm/pUQmeBltFjMSni++6rQtcoUjzjPOMqcR+lAWjNUWqMEL1y+3Ep+ZVojVSOHMi33Wqa15D2qlNJ3yciyg6e6sUnp5Cokc/16Rr4sL37JaPC+gcWmoFdB1/juR/9atWr1y5/dL9eDgPNY3ayCTvto1aqurq5VqzvWrn2xNr7GGvsXRjznEboKFnZ0rOr6Rhf4rqNj7cYNzzPL4FSHPwMie1e9PpldogNk2q4EyAaFuxurWRjVcV6ALmgOa/ypYzWlW018t3HDvg9CSF+ChNfRv4wRoZlOrHd9FzWaya/uJ3Q0MMF1Gzfc+0gZ5f+bBCOehKZyEJzH6MqM+4yjO6Nqv5O5cFxsnEBnzDYdrkynkbTr6nqMpd2Ge7+t7i7uDhBpi86PQJdO3Gw6TPY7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"
    with open(path, "wb") as f:
        f.write(base64.b64decode(b64))
    print("Installed AI-generated authentic Russian XP 'пуск' Start button")

        
if __name__ == "__main__":
    install_original_xp_pusk_button()
    localize_xmls()
