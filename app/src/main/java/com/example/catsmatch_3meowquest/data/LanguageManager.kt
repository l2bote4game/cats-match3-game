package com.example.catsmatch_3meowquest.data

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class AppLanguage(val displayName: String, val flag: String) {
    RU("Русский", "🇷🇺"),
    UA("Українська", "🇺🇦"),
    EN("English", "🇬🇧")
}

object LanguageManager {

    private val _currentLanguage = MutableStateFlow(AppLanguage.RU)
    val currentLanguage = _currentLanguage.asStateFlow()

    fun setLanguage(lang: AppLanguage) {
        _currentLanguage.value = lang
        UserPreferences.saveLanguage(lang.name)
    }

    /** Called once at startup from [UserPreferences.init]; no-op when nothing was saved. */
    fun restore(code: String?) {
        val lang = AppLanguage.entries.firstOrNull { it.name == code } ?: return
        _currentLanguage.value = lang
    }

    /** Every table-backed string, merged. New keys go into the table files, not the `when`. */
    private val table: Map<String, Array<String>> by lazy { SHELTER_STRINGS + GAME_STRINGS + DATA_STRINGS + ROSTER_STRINGS }

    /**
     * Table lookup with an explicit fallback — the call site passes its original Russian
     * literal, so a missing key degrades to readable text instead of leaking the raw key.
     */
    fun get(key: String, fallback: String): String =
        table[key]?.getOrNull(_currentLanguage.value.ordinal)?.takeIf { it.isNotEmpty() } ?: fallback

    fun get(key: String): String {
        val lang = _currentLanguage.value
        table[key]?.getOrNull(lang.ordinal)?.let { if (it.isNotEmpty()) return it }
        return when (key) {
            // Main Menu
            "play" -> when (lang) {
                AppLanguage.RU -> "ИГРАТЬ"
                AppLanguage.UA -> "ГРАТИ"
                AppLanguage.EN -> "PLAY"
            }
            "subtitle" -> when (lang) {
                AppLanguage.RU -> "3 В РЯД — МУР-МУР ПОБЕДА!"
                AppLanguage.UA -> "3 В РЯД — МУР-МУР ПЕРЕМОГА!"
                AppLanguage.EN -> "MATCH 3 — PURR-FECT VICTORY!"
            }
            "rules_btn" -> when (lang) {
                AppLanguage.RU -> "Правила"
                AppLanguage.UA -> "Правила"
                AppLanguage.EN -> "Rules"
            }
            "rules_title" -> when (lang) {
                AppLanguage.RU -> "📜 ПРАВИЛА ИГРЫ"
                AppLanguage.UA -> "📜 ПРАВИЛА ГРИ"
                AppLanguage.EN -> "📜 GAME RULES"
            }
            "rules_how_to_play_title" -> when (lang) {
                AppLanguage.RU -> "🎮 КАК ИГРАТЬ"
                AppLanguage.UA -> "🎮 ЯК ГРАТИ"
                AppLanguage.EN -> "🎮 HOW TO PLAY"
            }
            "rules_how_to_play_body" -> when (lang) {
                AppLanguage.RU -> "• Нажимай на котиков или перетаскивай пальцем (слайд), чтобы поменять 2 соседние фишки местами.\n• Собирай 3 или более одинаковых котиков в ряд по горизонтали или вертикали!"
                AppLanguage.UA -> "• Натискай на котиків або перетягуй пальцем (слайд), щоб поміняти 2 сусідні фішки місцями.\n• Збирай 3 або більше однакових котиків у ряд по горизонталі чи вертикалі!"
                AppLanguage.EN -> "• Tap cats or drag with your finger (slide) to swap 2 adjacent tiles.\n• Match 3 or more identical cats horizontally or vertically!"
            }
            "rules_cats_title" -> when (lang) {
                AppLanguage.RU -> "🐱 5 КОТИКОВ"
                AppLanguage.UA -> "🐱 5 КОТИКІВ"
                AppLanguage.EN -> "🐱 5 CAT BREEDS"
            }
            "rules_boosters_title" -> when (lang) {
                AppLanguage.RU -> "⚡ БУСТЕРЫ"
                AppLanguage.UA -> "⚡ БУСТЕРИ"
                AppLanguage.EN -> "⚡ BOOSTERS"
            }
            "rules_boosters_body" -> when (lang) {
                AppLanguage.RU -> "🐾 Лапка — свап 2 любых котиков\n✂️ Ножницы — убрать 1 выбранного котика\n🐟 Тунец — супер-комбо взрыв\n🌿 Мята — перемешать всё игровое поле"
                AppLanguage.UA -> "🐾 Лапка — свап 2 будь-яких котиків\n✂️ Ножиці — прибрати 1 вибраного котика\n🐟 Тунець — супер-комбо вибух\n🌿 М'ята — перемішати все ігрове поле"
                AppLanguage.EN -> "🐾 Paw — swap any 2 cats\n✂️ Scissors — remove 1 target cat\n🐟 Tuna — super combo explosion\n🌿 Catnip — shuffle the entire board"
            }
            "rules_obstacles_title" -> when (lang) {
                AppLanguage.RU -> "📦 ПРЕГРАДЫ"
                AppLanguage.UA -> "📦 ПЕРЕШКОДИ"
                AppLanguage.EN -> "📦 OBSTACLES"
            }
            "rules_obstacles_body" -> when (lang) {
                AppLanguage.RU -> "• Коробки 📦 и Лёд 🧊 стоят на месте и НЕ ДВИГАЮТСЯ.\n• Котики и супер-коты огибают их при падении.\n• Разбивай преграды сбором котиков рядом с ними!"
                AppLanguage.UA -> "• Коробки 📦 та Лід 🧊 стоять на місці та НЕ РУХАЮТЬСЯ.\n• Котики та супер-коти огинають їх при падінні.\n• Розбивай перешкоди збором котиків поруч з ними!"
                AppLanguage.EN -> "• Boxes 📦 and Ice 🧊 stay anchored and DO NOT MOVE.\n• Cats fall around obstacles.\n• Destroy obstacles by making matches adjacent to them!"
            }
            "cat_ginger_name" -> when (lang) {
                AppLanguage.RU -> "Рыжий"
                AppLanguage.UA -> "Рудий"
                AppLanguage.EN -> "Ginger"
            }
            "cat_white_name" -> when (lang) {
                AppLanguage.RU -> "Белый"
                AppLanguage.UA -> "Білий"
                AppLanguage.EN -> "White"
            }
            "cat_black_name" -> when (lang) {
                AppLanguage.RU -> "Чёрный"
                AppLanguage.UA -> "Чорний"
                AppLanguage.EN -> "Black"
            }
            "cat_gray_name" -> when (lang) {
                AppLanguage.RU -> "Серый"
                AppLanguage.UA -> "Сірий"
                AppLanguage.EN -> "Gray"
            }
            "cat_tabby_name" -> when (lang) {
                AppLanguage.RU -> "Полосатый"
                AppLanguage.UA -> "Смугастий"
                AppLanguage.EN -> "Tabby"
            }
            "gallery" -> when (lang) {
                AppLanguage.RU -> "Галерея"
                AppLanguage.UA -> "Галерея"
                AppLanguage.EN -> "Gallery"
            }
            "scores" -> when (lang) {
                AppLanguage.RU -> "Рекорды"
                AppLanguage.UA -> "Рекорди"
                AppLanguage.EN -> "Scores"
            }
            "settings" -> when (lang) {
                AppLanguage.RU -> "⚙️ НАСТРОЙКИ"
                AppLanguage.UA -> "⚙️ НАЛАШТУВАННЯ"
                AppLanguage.EN -> "⚙️ SETTINGS"
            }
            "settings_btn" -> when (lang) {
                AppLanguage.RU -> "Настройки"
                AppLanguage.UA -> "Налаштування"
                AppLanguage.EN -> "Settings"
            }
            "menu" -> when (lang) {
                AppLanguage.RU -> "МЕНЮ"
                AppLanguage.UA -> "МЕНЮ"
                AppLanguage.EN -> "MENU"
            }

            // Map Screen
            "map_title" -> when (lang) {
                AppLanguage.RU -> "🗺️ 50 УРОВНЕЙ"
                AppLanguage.UA -> "🗺️ 50 РІВНІВ"
                AppLanguage.EN -> "🗺️ 50 LEVELS"
            }
            "level" -> when (lang) {
                AppLanguage.RU -> "Уровень"
                AppLanguage.UA -> "Рівень"
                AppLanguage.EN -> "Level"
            }
            "world_1" -> when (lang) {
                AppLanguage.RU -> "🏡 Уютный Дом"
                AppLanguage.UA -> "🏡 Затишний Дім"
                AppLanguage.EN -> "🏡 Cozy Home"
            }
            "world_2" -> when (lang) {
                AppLanguage.RU -> "🌸 Сад Котиков"
                AppLanguage.UA -> "🌸 Сад Котиків"
                AppLanguage.EN -> "🌸 Kitty Garden"
            }
            "world_3" -> when (lang) {
                AppLanguage.RU -> "🏖️ Солнечный Пляж"
                AppLanguage.UA -> "🏖️ Сонячний Пляж"
                AppLanguage.EN -> "🏖️ Sunny Beach"
            }
            "world_4" -> when (lang) {
                AppLanguage.RU -> "🎃 Хэллоуин"
                AppLanguage.UA -> "🎃 Хелловін"
                AppLanguage.EN -> "🎃 Halloween"
            }
            "world_5" -> when (lang) {
                AppLanguage.RU -> "🚀 Кошачий Космос"
                AppLanguage.UA -> "🚀 Котячий Космос"
                AppLanguage.EN -> "🚀 Cat Space"
            }
            "pts" -> when (lang) {
                AppLanguage.RU -> "очков"
                AppLanguage.UA -> "очків"
                AppLanguage.EN -> "pts"
            }
            "cats_goal" -> when (lang) {
                AppLanguage.RU -> "котиков"
                AppLanguage.UA -> "котиків"
                AppLanguage.EN -> "cats"
            }
            "clear_boxes" -> when (lang) {
                AppLanguage.RU -> "Убрать блоки"
                AppLanguage.UA -> "Прибрати блоки"
                AppLanguage.EN -> "Clear blocks"
            }

            // Game HUD
            "moves" -> when (lang) {
                AppLanguage.RU -> "ХОДЫ"
                AppLanguage.UA -> "ХОДИ"
                AppLanguage.EN -> "MOVES"
            }
            "target" -> when (lang) {
                AppLanguage.RU -> "ЦЕЛЬ"
                AppLanguage.UA -> "ЦІЛЬ"
                AppLanguage.EN -> "GOAL"
            }
            "score" -> when (lang) {
                AppLanguage.RU -> "ОЧКИ"
                AppLanguage.UA -> "ОЧКИ"
                AppLanguage.EN -> "SCORE"
            }
            "boosters_title" -> when (lang) {
                AppLanguage.RU -> "⚡ БУСТЕРЫ"
                AppLanguage.UA -> "⚡ БУСТЕРИ"
                AppLanguage.EN -> "⚡ BOOSTERS"
            }
            "booster_paw" -> when (lang) {
                AppLanguage.RU -> "Лапка"
                AppLanguage.UA -> "Лапка"
                AppLanguage.EN -> "Paw"
            }
            "booster_paw_sub" -> when (lang) {
                AppLanguage.RU -> "Свап 2"
                AppLanguage.UA -> "Обмін 2"
                AppLanguage.EN -> "Swap 2"
            }
            "booster_scissors" -> when (lang) {
                AppLanguage.RU -> "Ножницы"
                AppLanguage.UA -> "Ножиці"
                AppLanguage.EN -> "Scissors"
            }
            "booster_scissors_sub" -> when (lang) {
                AppLanguage.RU -> "Убрать 1"
                AppLanguage.UA -> "Прибрати 1"
                AppLanguage.EN -> "Remove 1"
            }
            "booster_tuna" -> when (lang) {
                AppLanguage.RU -> "Тунец"
                AppLanguage.UA -> "Тунець"
                AppLanguage.EN -> "Tuna"
            }
            "booster_tuna_sub" -> when (lang) {
                AppLanguage.RU -> "Комбо"
                AppLanguage.UA -> "Комбо"
                AppLanguage.EN -> "Combo"
            }
            "booster_catnip" -> when (lang) {
                AppLanguage.RU -> "Мята"
                AppLanguage.UA -> "М'ята"
                AppLanguage.EN -> "Catnip"
            }
            "booster_catnip_sub" -> when (lang) {
                AppLanguage.RU -> "Микс"
                AppLanguage.UA -> "Мікс"
                AppLanguage.EN -> "Shuffle"
            }

            // Dialogs
            "pause" -> when (lang) {
                AppLanguage.RU -> "⏸ ПАУЗА"
                AppLanguage.UA -> "⏸ ПАУЗА"
                AppLanguage.EN -> "⏸ PAUSE"
            }
            "resume" -> when (lang) {
                AppLanguage.RU -> "▶ Продолжить"
                AppLanguage.UA -> "▶ Продовжити"
                AppLanguage.EN -> "▶ Resume"
            }
            "restart" -> when (lang) {
                AppLanguage.RU -> "↺ Заново"
                AppLanguage.UA -> "↺ Заново"
                AppLanguage.EN -> "↺ Restart"
            }
            "map_btn" -> when (lang) {
                AppLanguage.RU -> "🗺️ Карта Уровней"
                AppLanguage.UA -> "🗺️ Карта Рівнів"
                AppLanguage.EN -> "🗺️ Level Map"
            }
            "main_menu" -> when (lang) {
                AppLanguage.RU -> "🏠 Главное Меню"
                AppLanguage.UA -> "🏠 Головне Меню"
                AppLanguage.EN -> "🏠 Main Menu"
            }

            // Win / Lose Dialogs
            "win_title" -> when (lang) {
                AppLanguage.RU -> "🎉 УРОВЕНЬ ПРОЙДЕН!"
                AppLanguage.UA -> "🎉 РІВЕНЬ ПРОЙДЕНО!"
                AppLanguage.EN -> "🎉 LEVEL COMPLETE!"
            }
            "next_level" -> when (lang) {
                AppLanguage.RU -> "▶ Следующий Уровень"
                AppLanguage.UA -> "▶ Наступний Рівень"
                AppLanguage.EN -> "▶ Next Level"
            }
            "replay" -> when (lang) {
                AppLanguage.RU -> "↺ Повторить"
                AppLanguage.UA -> "↺ Повторити"
                AppLanguage.EN -> "↺ Replay"
            }
            "lose_title" -> when (lang) {
                AppLanguage.RU -> "😿 ХОДЫ ЗАКАНЧИВАЮТСЯ!"
                AppLanguage.UA -> "😿 ХОДИ ЗАКІНЧИЛИСЯ!"
                AppLanguage.EN -> "😿 OUT OF MOVES!"
            }
            "no_moves_shuffle" -> when (lang) {
                AppLanguage.RU -> "🔀 Нет ходов! Перемешивание..."
                AppLanguage.UA -> "🔀 Немає ходів! Перемішування..."
                AppLanguage.EN -> "🔀 No moves! Shuffling..."
            }
            "add_moves" -> when (lang) {
                AppLanguage.RU -> "➕ 5 Ходов"
                AppLanguage.UA -> "➕ 5 Ходів"
                AppLanguage.EN -> "+5 Moves"
            }

            // Settings
            "sound_effects" -> when (lang) {
                AppLanguage.RU -> "🔊 Звуковые эффекты"
                AppLanguage.UA -> "🔊 Звукові ефекти"
                AppLanguage.EN -> "🔊 Sound Effects"
            }
            "vibration" -> when (lang) {
                AppLanguage.RU -> "📳 Вибрация"
                AppLanguage.UA -> "📳 Вібрація"
                AppLanguage.EN -> "📳 Vibration"
            }
            "music_setting" -> when (lang) {
                AppLanguage.RU -> "🎵 Музыка"
                AppLanguage.UA -> "🎵 Музика"
                AppLanguage.EN -> "🎵 Music"
            }
            "language" -> when (lang) {
                AppLanguage.RU -> "🌐 Язык интерфейса"
                AppLanguage.UA -> "🌐 Мова інтерфейсу"
                AppLanguage.EN -> "🌐 App Language"
            }
            "app_version" -> when (lang) {
                AppLanguage.RU -> "Версия игры: 1.0"
                AppLanguage.UA -> "Версія гри: 1.0"
                AppLanguage.EN -> "Game Version: 1.0"
            }
            "made_with_love" -> when (lang) {
                AppLanguage.RU -> "Сделано с 🐾 любовью к котикам"
                AppLanguage.UA -> "Зроблено з 🐾 любов'ю до котиків"
                AppLanguage.EN -> "Made with 🐾 love for cats"
            }

            else -> key
        }
    }
}
