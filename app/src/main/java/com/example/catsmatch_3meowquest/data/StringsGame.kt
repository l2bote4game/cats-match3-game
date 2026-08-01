package com.example.catsmatch_3meowquest.data

/**
 * ─────────────────────────────────────────────────────────────────────────────
 *  GAME STRING TABLE — RU / UA / EN
 * ─────────────────────────────────────────────────────────────────────────────
 *
 *  Covers every screen outside the shelter plus the shared data models
 *  (cat moods, personalities, quirks, furniture slots, town buildings).
 *  Index order matches [AppLanguage.ordinal]: 0 = RU, 1 = UA, 2 = EN.
 */
internal val GAME_STRINGS: Map<String, Array<String>> = mapOf(

    // ── missing key from the original table ────────────────────────────────
    "reach_score" to arrayOf("Набери очков", "Набери очок", "Reach score"),

    // ── bottom navigation ──────────────────────────────────────────────────
    "nav.shop" to arrayOf("Магазин", "Магазин", "Shop"),
    "nav.cats" to arrayOf("Котики", "Котики", "Cats"),
    "nav.shelter" to arrayOf("Приют", "Притулок", "Shelter"),
    "nav.shelter_soon" to arrayOf("Приют (скоро)", "Притулок (скоро)", "Shelter (soon)"),
    "nav.map" to arrayOf("Карта", "Карта", "Map"),
    "nav.settings" to arrayOf("Настройки", "Налаштування", "Settings"),

    // ── main menu ──────────────────────────────────────────────────────────
    "menu.cheats" to arrayOf("🛠️ ЧИТЫ", "🛠️ ЧИТИ", "🛠️ CHEATS"),
    "menu.quests" to arrayOf("Квесты", "Квести", "Quests"),
    "menu.town" to arrayOf("Город", "Місто", "Town"),
    "menu.top" to arrayOf("Топ", "Топ", "Top"),
    "menu.gallery" to arrayOf("Галерея", "Галерея", "Gallery"),
    "menu.rules" to arrayOf("Правила", "Правила", "Rules"),
    "menu.options" to arrayOf("Опции", "Опції", "Options"),
    "menu.play_map" to arrayOf("🎮 ИГРАТЬ НА КАРТЕ 🗺️", "🎮 ГРАТИ НА КАРТІ 🗺️", "🎮 PLAY ON THE MAP 🗺️"),
    "menu.breed" to arrayOf("Порода:", "Порода:", "Breed:"),
    "menu.fav_spot" to arrayOf("Любимое место:", "Улюблене місце:", "Favourite spot:"),
    "menu.mood" to arrayOf("Настроение:", "Настрій:", "Mood:"),
    "menu.thought_walk" to arrayOf(
        "💭 Обожаю гулять по приюту! ✨",
        "💭 Обожнюю гуляти притулком! ✨",
        "💭 I love wandering the shelter! ✨",
    ),
    "menu.stat_hunger" to arrayOf("Сытость 🥣", "Ситість 🥣", "Fullness 🥣"),
    "menu.stat_attention" to arrayOf("Внимание 🐾", "Увага 🐾", "Attention 🐾"),
    "menu.stat_energy" to arrayOf("Энергия ⚡", "Енергія ⚡", "Energy ⚡"),
    "menu.stat_happiness" to arrayOf("Настроение 😊", "Настрій 😊", "Mood 😊"),
    "menu.friends" to arrayOf("Друзья ❤️:", "Друзі ❤️:", "Friends ❤️:"),
    "menu.enemies" to arrayOf("Враги 😾:", "Вороги 😾:", "Rivals 😾:"),
    "menu.none_yet" to arrayOf("Пока нет", "Поки немає", "None yet"),
    "menu.pet" to arrayOf("🐾 Погладить", "🐾 Погладити", "🐾 Pet"),
    "menu.feed" to arrayOf("🥣 Покормить (30 🪙)", "🥣 Погодувати (30 🪙)", "🥣 Feed (30 🪙)"),

    // ── shop ───────────────────────────────────────────────────────────────
    "shop.title" to arrayOf("Уютный Магазин ", "Затишний Магазин ", "Cosy Shop "),
    "shop.subtitle" to arrayOf(
        "Обменивайте ресурсы, пополняйте энергию и получайте награды!",
        "Обмінюйте ресурси, поповнюйте енергію та отримуйте нагороди!",
        "Trade resources, top up energy and claim rewards!",
    ),
    "shop.to_shelter" to arrayOf("В приют", "До притулку", "To shelter"),
    "shop.coins" to arrayOf("МОНЕТКИ", "МОНЕТКИ", "COINS"),
    "shop.meta_stars" to arrayOf("МЕТА-ЗВЕЗДЫ", "МЕТА-ЗІРКИ", "META STARS"),
    "shop.energy" to arrayOf("ЭНЕРГИЯ", "ЕНЕРГІЯ", "ENERGY"),
    "shop.refill" to arrayOf("Пополнение", "Поповнення", "Refill"),
    "shop.energy_item" to arrayOf("+1 Энергия (+1 ⚡)", "+1 Енергія (+1 ⚡)", "+1 Energy (+1 ⚡)"),
    "shop.energy_desc" to arrayOf(
        "Пополняет 1 очко энергии за 10 монеток для игры на Match-3 уровнях.",
        "Поповнює 1 очко енергії за 10 монеток для гри на Match-3 рівнях.",
        "Restores 1 energy point for 10 coins so you can play Match-3 levels.",
    ),
    "shop.energy_full" to arrayOf("Полный запас ⚡", "Повний запас ⚡", "Energy is full ⚡"),
    "shop.buy_energy" to arrayOf(
        "🪙 Купить +1 ⚡ за 10 🪙", "🪙 Купити +1 ⚡ за 10 🪙", "🪙 Buy +1 ⚡ for 10 🪙",
    ),
    "shop.resources" to arrayOf("Ресурсы", "Ресурси", "Resources"),
    "shop.coin_pack" to arrayOf("Пакет Монеток (+50 🪙)", "Пакет Монеток (+50 🪙)", "Coin Pack (+50 🪙)"),
    "shop.coin_pack_desc" to arrayOf(
        "Обменяйте 1 Мета-Звезду с пройденных уровней на 50 золотых монеток для мебели.",
        "Обміняйте 1 Мета-Зірку з пройдених рівнів на 50 золотих монеток для меблів.",
        "Trade 1 Meta Star from cleared levels for 50 gold coins to spend on furniture.",
    ),
    "shop.trade_star" to arrayOf("⭐ Обменять за 1 ⭐", "⭐ Обміняти за 1 ⭐", "⭐ Trade for 1 ⭐"),
    "shop.cat_goods" to arrayOf(
        "Товары для котиков (Игрушки и Лакомства)",
        "Товари для котиків (Іграшки та Ласощі)",
        "Cat goods (toys & treats)",
    ),
    "shop.fish" to arrayOf("Свежая Рыбка", "Свіжа Рибка", "Fresh Fish"),
    "shop.fish_desc" to arrayOf(
        "Вкуснейшее лакомство! Поднимает настроение до HAPPY.",
        "Найсмачніші ласощі! Піднімає настрій до HAPPY.",
        "The tastiest treat! Lifts the mood straight to HAPPY.",
    ),
    "shop.yarn" to arrayOf("Клубок ниток", "Клубок ниток", "Ball of Yarn"),
    "shop.yarn_desc" to arrayOf(
        "Мягкий яркий клубок для весёлых игр в комнате.",
        "М'який яскравий клубок для веселих ігор у кімнаті.",
        "A soft, bright ball for playful romps around the room.",
    ),
    "shop.laser" to arrayOf("Лазерная указка", "Лазерна вказівка", "Laser Pointer"),
    "shop.laser_desc" to arrayOf(
        "Красный луччик! Заставляет котиков сбегаться и играть!",
        "Червоний промінчик! Змушує котиків збігатися та гратися!",
        "A red dot! Sends every cat running and pouncing!",
    ),
    "shop.milk" to arrayOf("Миска молока", "Миска молока", "Bowl of Milk"),
    "shop.milk_desc" to arrayOf(
        "Парное кошачье молоко для полного счастья.",
        "Свіже котяче молоко для повного щастя.",
        "Fresh cat milk for pure bliss.",
    ),
    "shop.owned" to arrayOf("У вас:", "У вас:", "Owned:"),
    "shop.per_unit" to arrayOf("/ 1 шт.", "/ 1 шт.", "/ each"),

    // ── town ───────────────────────────────────────────────────────────────
    "town.match3" to arrayOf("🎮 3-в-Ряд (⭐)", "🎮 3-в-Ряд (⭐)", "🎮 Match-3 (⭐)"),
    "town.orders" to arrayOf("🚂 Экспресс-Заказы", "🚂 Експрес-Замовлення", "🚂 Express Orders"),
    "town.map" to arrayOf("🗺️ Карта", "🗺️ Карта", "🗺️ Map"),
    "town.title" to arrayOf("🏰 КОТО-ИМПЕРИЯ", "🏰 КОТО-ІМПЕРІЯ", "🏰 CAT EMPIRE"),
    "town.tap_hint" to arrayOf(
        "Нажмите на здание для сбора!",
        "Натисніть на будівлю для збору!",
        "Tap a building to collect!",
    ),
    "town.castle" to arrayOf("🏰 Замок Ур.", "🏰 Замок Рів.", "🏰 Castle Lv."),
    "town.income_mult" to arrayOf("Множитель дохода: x", "Множник доходу: x", "Income multiplier: x"),
    "town.collect_all" to arrayOf("💰 Собрать всё", "💰 Зібрати все", "💰 Collect all"),
    "town.catnip" to arrayOf("🌿 Мята:", "🌿 М'ята:", "🌿 Catnip:"),
    "town.tuna" to arrayOf("🥫 Тунец:", "🥫 Тунець:", "🥫 Tuna:"),
    "town.milk" to arrayOf("🥛 Молоко:", "🥛 Молоко:", "🥛 Milk:"),
    "town.level_short" to arrayOf("Ур.", "Рів.", "Lv."),
    "town.harvest" to arrayOf("✨ Собрать урожай!", "✨ Зібрати врожай!", "✨ Harvest!"),
    "town.upgrade" to arrayOf("⬆ Улучшить", "⬆ Покращити", "⬆ Upgrade"),
    "town.orders_title" to arrayOf(
        "🚂 КОТО-ЭКСПРЕСС: ЗАКАЗЫ", "🚂 КОТО-ЕКСПРЕС: ЗАМОВЛЕННЯ", "🚂 CAT EXPRESS: ORDERS",
    ),
    "town.need" to arrayOf("Нужно:", "Потрібно:", "Need:"),
    "town.reward" to arrayOf("Награда:", "Нагорода:", "Reward:"),
    "town.send" to arrayOf("Отправить 🚂", "Відправити 🚂", "Send 🚂"),
    "town.not_enough" to arrayOf("Мало ресурсов", "Мало ресурсів", "Not enough resources"),

    // ── gallery ────────────────────────────────────────────────────────────
    "gal.ginger" to arrayOf("Рыжий", "Рудий", "Ginger"),
    "gal.ginger_trait" to arrayOf(
        "Позитивный и энергичный!", "Позитивний та енергійний!", "Upbeat and full of energy!",
    ),
    "gal.ginger_fact" to arrayOf(
        "Рыжие коты приносят радость и богатство.",
        "Руді коти приносять радість і багатство.",
        "Ginger cats bring joy and fortune.",
    ),
    "gal.white" to arrayOf("Белый", "Білий", "White"),
    "gal.white_trait" to arrayOf("Игривый и хитрый!", "Грайливий та хитрий!", "Playful and sly!"),
    "gal.white_fact" to arrayOf(
        "Белые коты обожают подмигивать.", "Білі коти обожнюють підморгувати.", "White cats love to wink.",
    ),
    "gal.black" to arrayOf("Чёрный", "Чорний", "Black"),
    "gal.black_trait" to arrayOf(
        "Хитрый и загадочный!", "Хитрий та загадковий!", "Cunning and mysterious!",
    ),
    "gal.black_fact" to arrayOf(
        "Чёрные коты — символ удачи!", "Чорні коти — символ удачі!", "Black cats are a symbol of luck!",
    ),
    "gal.grey" to arrayOf("Серый", "Сірий", "Grey"),
    "gal.grey_trait" to arrayOf(
        "Любопытный и удивлённый!", "Допитливий та здивований!", "Curious and always surprised!",
    ),
    "gal.grey_fact" to arrayOf(
        "Любит исследовать коробки.", "Любить досліджувати коробки.", "Loves investigating boxes.",
    ),
    "gal.tabby" to arrayOf("Полосатый", "Смугастий", "Tabby"),
    "gal.tabby_trait" to arrayOf("Весёлый и озорной!", "Веселий та пустотливий!", "Merry and mischievous!"),
    "gal.tabby_fact" to arrayOf(
        "Маленький домашний тигрёнок.", "Маленьке домашнє тигреня.", "A tiny house tiger.",
    ),

    // ── mini game ──────────────────────────────────────────────────────────
    "mini.back_town" to arrayOf("← Городок", "← Містечко", "← Town"),
    "mini.title" to arrayOf(
        "📌 МИНИ-ИГРА: СПАСИ КОТИКА", "📌 МІНІ-ГРА: ВРЯТУЙ КОТИКА", "📌 MINI-GAME: SAVE THE CAT",
    ),
    "mini.match3" to arrayOf("🎮 3-в-Ряд", "🎮 3-в-Ряд", "🎮 Match-3"),
    "mini.hint" to arrayOf(
        "Нажмите на штифты 📌, чтобы накормить котика!",
        "Натисніть на штифти 📌, щоб нагодувати котика!",
        "Tap the pins 📌 to feed the cat!",
    ),
    "mini.water" to arrayOf("🌊 Вода", "🌊 Вода", "🌊 Water"),
    "mini.fish" to arrayOf("🐟 Рыбка", "🐟 Рибка", "🐟 Fish"),
    "mini.pin1" to arrayOf(
        "📌 Штифт 1 (Нажмите для извлечения)",
        "📌 Штифт 1 (Натисніть, щоб витягти)",
        "📌 Pin 1 (tap to pull out)",
    ),
    "mini.pin1_done" to arrayOf("✅ Штифт 1 извлечен!", "✅ Штифт 1 витягнуто!", "✅ Pin 1 pulled out!"),
    "mini.pin2" to arrayOf(
        "📌 Штифт 2 (Нажмите для извлечения)",
        "📌 Штифт 2 (Натисніть, щоб витягти)",
        "📌 Pin 2 (tap to pull out)",
    ),
    "mini.pin2_done" to arrayOf("✅ Штифт 2 извлечен!", "✅ Штифт 2 витягнуто!", "✅ Pin 2 pulled out!"),
    "mini.win" to arrayOf(
        "🎉 ПОБЕДА! Котик сыт и счастлив!",
        "🎉 ПЕРЕМОГА! Котик ситий і щасливий!",
        "🎉 VICTORY! The cat is fed and happy!",
    ),
    "mini.reward" to arrayOf(
        "Награда: +500 🪙 Монет, +10 💎 Рубинов, +1 🌿 Мята!",
        "Нагорода: +500 🪙 Монет, +10 💎 Рубінів, +1 🌿 М'ята!",
        "Reward: +500 🪙 coins, +10 💎 gems, +1 🌿 catnip!",
    ),
    "mini.to_town" to arrayOf("🏰 Перейти в Городок", "🏰 Перейти в Містечко", "🏰 Go to Town"),

    // ── level preview ──────────────────────────────────────────────────────
    "lvl.boss" to arrayOf("🔥 БОСС-УРОВЕНЬ", "🔥 БОС-РІВЕНЬ", "🔥 BOSS LEVEL"),
    "lvl.next" to arrayOf("⚡ СЛЕДУЮЩИЙ УРОВЕНЬ", "⚡ НАСТУПНИЙ РІВЕНЬ", "⚡ NEXT LEVEL"),
    "lvl.medium" to arrayOf("🎯 СРЕДНИЙ", "🎯 СЕРЕДНІЙ", "🎯 MEDIUM"),
    "lvl.normal" to arrayOf("⭐ ОБЫЧНЫЙ", "⭐ ЗВИЧАЙНИЙ", "⭐ NORMAL"),
    "lvl.stars" to arrayOf("Звёзды", "Зірки", "Stars"),
    "lvl.best" to arrayOf("Лучший счёт", "Найкращий рахунок", "Best score"),
    "lvl.goal" to arrayOf("🎯 ЦЕЛЬ УРОВНЯ", "🎯 МЕТА РІВНЯ", "🎯 LEVEL GOAL"),
    "lvl.moves" to arrayOf("⏳ Лимит ходов: ", "⏳ Ліміт ходів: ", "⏳ Move limit: "),
    "lvl.play" to arrayOf("ИГРАТЬ (❤️ 1)", "ГРАТИ (❤️ 1)", "PLAY (❤️ 1)"),
    "lvl.no_lives" to arrayOf("💔 Закончились жизни!", "💔 Закінчились життя!", "💔 Out of lives!"),
    "lvl.refill_lives" to arrayOf(
        "ПОПОЛНИТЬ ЖИЗНИ 🪙 200", "ПОПОВНИТИ ЖИТТЯ 🪙 200", "REFILL LIVES 🪙 200",
    ),

    // ── misc screens ───────────────────────────────────────────────────────
    "rescue.title" to arrayOf(
        "🎉 ВЫ СПАСЛИ НОВОГО КОТИКА!", "🎉 ВИ ВРЯТУВАЛИ НОВОГО КОТИКА!", "🎉 YOU RESCUED A NEW CAT!",
    ),
    "rescue.send" to arrayOf("ОТПРАВИТЬ В ПРИЮТ 🏠", "ВІДПРАВИТИ В ПРИТУЛОК 🏠", "SEND TO SHELTER 🏠"),
    "game.tap_cat" to arrayOf(
        "✨ Нажмите на котика на поле!",
        "✨ Натисніть на котика на полі!",
        "✨ Tap a cat on the board!",
    ),
    "game.cancel" to arrayOf("✕ Отмена", "✕ Скасувати", "✕ Cancel"),
    "game.back" to arrayOf("⬅ Назад", "⬅ Назад", "⬅ Back"),
    "common.ok" to arrayOf("ОК", "ОК", "OK"),
    "settings.dev_mode" to arrayOf(
        "РЕЖИМ РАЗРАБОТЧИКА (ЧИТЫ И ТЕСТЫ)",
        "РЕЖИМ РОЗРОБНИКА (ЧИТИ ТА ТЕСТИ)",
        "DEVELOPER MODE (CHEATS & TESTS)",
    ),

    // ── map / level packs ──────────────────────────────────────────────────
    "pack.cozy_home" to arrayOf("🏡 Уютный Дом", "🏡 Затишний Дім", "🏡 Cosy Home"),
    "pack.cat_garden" to arrayOf("🌸 Сад Котиков", "🌸 Сад Котиків", "🌸 Cat Garden"),
    "pack.sunny_beach" to arrayOf("🏖️ Солнечный Пляж", "🏖️ Сонячний Пляж", "🏖️ Sunny Beach"),
    "pack.halloween" to arrayOf("🎃 Хэллоуин", "🎃 Гелловін", "🎃 Halloween"),
    "pack.cat_space" to arrayOf("🚀 Кошачий Космос", "🚀 Котячий Космос", "🚀 Cat Space"),

    // ── cat moods (shared model) ───────────────────────────────────────────
    "mood.happy" to arrayOf("Счастливый", "Щасливий", "Happy"),
    "mood.calm" to arrayOf("Спокойный", "Спокійний", "Calm"),
    "mood.playful" to arrayOf("Игривый", "Грайливий", "Playful"),
    "mood.hungry" to arrayOf("Голодный", "Голодний", "Hungry"),
    "mood.sleepy" to arrayOf("Сонный", "Сонний", "Sleepy"),
    "mood.lonely" to arrayOf("Одинокий", "Самотній", "Lonely"),

    // ── developer menu ─────────────────────────────────────────────────────
    "dev.title" to arrayOf(
        "⚙️ РЕЖИМ РАЗРАБОТЧИКА", "⚙️ РЕЖИМ РОЗРОБНИКА", "⚙️ DEVELOPER MODE",
    ),
    "dev.rescue_header" to arrayOf(
        "🐾 СПАСЕНИЕ КОТОВ ПО ОДНОМУ:", "🐾 ПОРЯТУНОК КОТІВ ПО ОДНОМУ:", "🐾 RESCUE CATS ONE BY ONE:",
    ),
    "dev.already_in" to arrayOf("(Уже в приюте)", "(Вже в притулку)", "(Already in the shelter)"),
    "dev.rescue_one" to arrayOf("🐈 Спасти 1 кота:", "🐈 Врятувати 1 кота:", "🐈 Rescue 1 cat:"),
    "dev.match3_header" to arrayOf(
        "🎮 3-В-РЯД И СУПЕР-КОТЫ:", "🎮 3-В-РЯД ТА СУПЕР-КОТИ:", "🎮 MATCH-3 & SUPER CATS:",
    ),
    "dev.instant_win" to arrayOf(
        "🏆 Мгновенная Победа в 3-в-Ряд", "🏆 Миттєва Перемога в 3-в-Ряд", "🏆 Instant Match-3 win",
    ),
    "dev.spawn_bombs" to arrayOf(
        "💣 Спавн 3 Бомб на Поле 3-в-Ряд", "💣 Спавн 3 Бомб на Полі 3-в-Ряд", "💣 Spawn 3 bombs on the board",
    ),
    "dev.spawn_line" to arrayOf(
        "⚡ Спавн 3 Линейных Котов на Поле", "⚡ Спавн 3 Лінійних Котів на Полі", "⚡ Spawn 3 line cats",
    ),
    "dev.spawn_rainbow" to arrayOf(
        "🌈 Спавн 3 Радужных Котов на Поле", "🌈 Спавн 3 Райдужних Котів на Полі", "🌈 Spawn 3 rainbow cats",
    ),
    "dev.ai_header" to arrayOf(
        "🥣 ИИ КОТИКОВ И ТЕСТЫ НУЖД:", "🥣 ШІ КОТИКІВ ТА ТЕСТИ ПОТРЕБ:", "🥣 CAT AI & NEED TESTS:",
    ),
    "dev.hunger_10" to arrayOf(
        "🥣 Сбросить сытость до 10% (Тест голода и мыслей)",
        "🥣 Скинути ситість до 10% (Тест голоду та думок)",
        "🥣 Drop fullness to 10% (hunger & thoughts test)",
    ),
    "dev.needs_100" to arrayOf(
        "😊 Восстановить все нужды на 100%",
        "😊 Відновити всі потреби на 100%",
        "😊 Restore all needs to 100%",
    ),
    "dev.res_header" to arrayOf("❤️ РЕСУРСЫ И ЭНЕРГИЯ:", "❤️ РЕСУРСИ ТА ЕНЕРГІЯ:", "❤️ RESOURCES & ENERGY:"),
    "dev.hearts" to arrayOf(
        "❤️ Восстановить Сердца (5/5)", "❤️ Відновити Серця (5/5)", "❤️ Restore hearts (5/5)",
    ),
    "dev.coins" to arrayOf(
        "🪙 +5,000 Монет & 💎 +500 Кристаллов",
        "🪙 +5,000 Монет & 💎 +500 Кристалів",
        "🪙 +5,000 coins & 💎 +500 gems",
    ),
    "dev.stars" to arrayOf("⭐ +100 Звёзд Приюта", "⭐ +100 Зірок Притулку", "⭐ +100 shelter stars"),
    "dev.boosters" to arrayOf("🎒 +10 Всех Бустеров", "🎒 +10 Усіх Бустерів", "🎒 +10 of every booster"),
    "dev.unlock_header" to arrayOf(
        "🔑 РАЗБЛОКИРОВКА И ПРОГРЕСС:", "🔑 РОЗБЛОКУВАННЯ ТА ПРОГРЕС:", "🔑 UNLOCKS & PROGRESS:",
    ),
    "dev.next_level" to arrayOf(
        "▶️ Пройти +1 Уровень (Карта)", "▶️ Пройти +1 Рівень (Карта)", "▶️ Clear +1 level (map)",
    ),
    "dev.open_rooms" to arrayOf(
        "🔑 Открыть Все 6 Комнат Приюта",
        "🔑 Відкрити Всі 6 Кімнат Притулку",
        "🔑 Unlock all 6 shelter rooms",
    ),
    "dev.open_levels" to arrayOf(
        "⏩ Открыть 40 Уровней на Карте",
        "⏩ Відкрити 40 Рівнів на Карті",
        "⏩ Unlock 40 levels on the map",
    ),
    "dev.close" to arrayOf(
        "ЗАКРЫТЬ МЕНЮ РАЗРАБОТЧИКА ✕", "ЗАКРИТИ МЕНЮ РОЗРОБНИКА ✕", "CLOSE DEVELOPER MENU ✕",
    ),

    // ── rules: super cats, barriers and goals ──────────────────────────────
    "rules.super_title" to arrayOf("✨ СУПЕР-КОТИКИ", "✨ СУПЕР-КОТИКИ", "✨ SUPER CATS"),
    "rules.super_hint" to arrayOf(
        "⚠️ Супер-котик НИКОГДА не срабатывает сам! Он спокойно сидит на поле и ждёт тебя — даже если сверху на него упадут три одинаковых котика, он останется. Сработает только если ТЫ его сдвинешь, сдвинешь другого котика в него, или нажмёшь по нему дважды. Два супер-котика рядом → супер-комбо.",
        "⚠️ Супер-котик НІКОЛИ не спрацьовує сам! Він спокійно сидить на полі й чекає тебе — навіть якщо згори на нього впадуть три однакові котики, він залишиться. Спрацює лише коли ТИ його зрушиш, зрушиш іншого котика в нього, або натиснеш по ньому двічі. Два супер-котики поруч → супер-комбо.",
        "⚠️ A super cat NEVER goes off on its own! It sits and waits for you — even if a cascade drops three matching cats on top of it, it stays. It only fires when YOU move it, move another cat into it, or double-tap it. Two super cats together → a super combo.",
    ),
    "rules.combo_title" to arrayOf("💥 КОМБО ИЗ ДВУХ СУПЕР-КОТИКОВ", "💥 КОМБО З ДВОХ СУПЕР-КОТИКІВ", "💥 TWO-SUPER-CAT COMBOS"),
    "rules.combo_body" to arrayOf(
        "• ⚡ + ⚡ — разряд накрывает ВСЁ поле целиком.\n" +
        "• ⚡ + линия — 6 молний, в местах попадания рождаются котики-линии и тут же взрываются.\n" +
        "• ⚡ + 💣 — 6 молний превращают котиков в бомбы и подрывают их 3×3.\n" +
        "• ⚡ + 🎯 — 9 котиков самого частого цвета становятся охотниками и охотятся разом.\n" +
        "• 🎯 + линия — охотник прыгает на главную преграду и заодно чистит ряд и столбец.\n" +
        "• 🎯 + 💣 — прыжок с взрывом 3×3 точно по преграде.\n" +
        "• 🎯 + 🎯 — тройная охота.\n" +
        "• 💣 + 💣 — мега-взрыв 5×5.\n" +
        "• линия + линия — крест на всё поле.",
        "• ⚡ + ⚡ — розряд накриває ВСЕ поле.\n" +
        "• ⚡ + лінія — 6 блискавок, у місцях влучання народжуються котики-лінії та вибухають.\n" +
        "• ⚡ + 💣 — 6 блискавок перетворюють котиків на бомби й підривають їх 3×3.\n" +
        "• ⚡ + 🎯 — 9 котиків найчастішого кольору стають мисливцями.\n" +
        "• 🎯 + лінія — мисливець стрибає на головну перешкоду й чистить ряд і стовпець.\n" +
        "• 🎯 + 💣 — стрибок із вибухом 3×3 точно по перешкоді.\n" +
        "• 🎯 + 🎯 — потрійне полювання.\n" +
        "• 💣 + 💣 — мега-вибух 5×5.\n" +
        "• лінія + лінія — хрест на все поле.",
        "• ⚡ + ⚡ — the discharge covers the ENTIRE board.\n" +
        "• ⚡ + line — 6 bolts spawn line cats where they land and detonate them.\n" +
        "• ⚡ + 💣 — 6 bolts turn cats into bombs and set off 3×3 blasts.\n" +
        "• ⚡ + 🎯 — 9 cats of the most common colour become hunters and pounce at once.\n" +
        "• 🎯 + line — the hunter leaps onto the worst obstacle and clears its row and column.\n" +
        "• 🎯 + 💣 — a leap with a 3×3 blast right on the obstacle.\n" +
        "• 🎯 + 🎯 — a triple hunt.\n" +
        "• 💣 + 💣 — a 5×5 mega blast.\n" +
        "• line + line — a full-board cross.",
    ),
    "rules.super_line" to arrayOf("Котик-линия", "Котик-лінія", "Line cat"),
    "rules.super_line_d" to arrayOf(
        "4 в ряд → сметает весь ряд или столбец",
        "4 в ряд → змітає весь ряд або стовпець",
        "Match 4 → clears the whole row or column",
    ),
    "rules.super_bomb" to arrayOf("Котик-бомба 💣", "Котик-бомба 💣", "Bomb cat 💣"),
    "rules.super_bomb_d" to arrayOf(
        "Фигура L или T → взрыв 3×3 вокруг",
        "Фігура L або T → вибух 3×3 навколо",
        "An L or T shape → a 3×3 blast",
    ),
    "rules.super_electro" to arrayOf("Электро-Кот ⚡", "Електро-Кіт ⚡", "Electro Cat ⚡"),
    "rules.super_electro_d" to arrayOf(
        "5 в ряд → молниеносный разряд по 9 приоритетным преградам и котикам!",
        "5 в ряд → розряд по 9 осередках",
        "Match 5 → 9 lightning strikes across priority obstacles and cats!",
    ),
    "rules.super_hunter" to arrayOf("Кот-Охотник 🎯", "Кіт-Мисливець 🎯", "Hunter Cat 🎯"),
    "rules.super_hunter_d" to arrayOf(
        "Квадрат 2x2 → прицельный прыжок на самое стойкое препятствие!",
        "Квадрат 2x2 → прицільний стрибок на перешкоду",
        "2x2 Square → precision leap onto top obstacle!",
    ),

    "rules.barrier_box" to arrayOf("Картонная Коробка 📦", "Картонна Коробка 📦", "Cardboard Box 📦"),
    "rules.barrier_box_d" to arrayOf(
        "3 этапа прочности (лента, закрыта, открыта). Ломается от матча рядом!",
        "3 рівні міцності",
        "3 HP stages. Breaks from adjacent matches!",
    ),
    "rules.barrier_ice" to arrayOf("Замороженный Лёд 🧊", "Заморожений Лід 🧊", "Frozen Ice 🧊"),
    "rules.barrier_ice_d" to arrayOf(
        "Котика видно, но двигать его нельзя. Собери 3 в ряд ЕГО цвета вместе с ним — 2 удара, и котик свободен.",
        "Котика видно, але рухати його не можна. Збери 3 в ряд ЙОГО кольору разом із ним — 2 удари, і котик вільний.",
        "The cat inside stays visible but cannot be dragged. Match 3 of ITS colour including it — 2 hits and the cat is free.",
    ),
    "rules.barrier_cucumber" to arrayOf("Страшный Огурец 🥒", "Страшний Огірок 🥒", "Scary Cucumber 🥒"),
    "rules.barrier_cucumber_d" to arrayOf(
        "Пугает 4 соседних котиков на 2 хода! Исчезает при матче рядом.",
        "Лякає 4 сусідніх котиків",
        "Spooks 4 adjacent cats for 2 turns!",
    ),
    "rules.barrier_roomba" to arrayOf("Робот-Пылесос 🧹", "Робот-Пилосос 🧹", "Roomba Vacuum 🧹"),
    "rules.barrier_roomba_d" to arrayOf(
        "Автоматически передвигается по полю на 1 клетку каждый ход!",
        "Автоматично рухається",
        "Moves 1 cell every turn!",
    ),
    "rules.barrier_parrot" to arrayOf("Болтливый Попугай 🦜", "Болотливий Папуга 🦜", "Chatty Parrot 🦜"),
    "rules.barrier_parrot_d" to arrayOf(
        "2 HP. Перемешивает 4 соседние фишки каждые 3 хода!",
        "Перемішує сусідні фішки",
        "2 HP. Shuffles 4 adjacent cells every 3 turns!",
    ),
    "rules.barrier_dog" to arrayOf("Озорной Пёс 🐕", "Бешкетний Песик 🐕", "Sneaky Dog 🐕"),
    "rules.barrier_dog_d" to arrayOf(
        "Над ним горит цифра — столько ходов до кражи. На единице она краснеет и мигает: пёс хватает ближайшего супер-котика и удирает. Успей взорвать его матчем рядом!",
        "Над ним горить цифра — стільки ходів до крадіжки. На одиниці вона червоніє й блимає: пес хапає найближчого супер-котика й тікає. Встигни підірвати його матчем поруч!",
        "The number above it is the turns left. At 1 it flashes red — then the dog grabs the nearest super cat and bolts. Blow it up with a match first!",
    ),
    "rules.barrier_hint" to arrayOf(
        "Барьеры не двигаются и их нельзя менять местами. Котики падают вокруг них. Чтобы сломать барьер, собери 3 в ряд вплотную к нему — супер-котики ломают сразу несколько.",
        "Бар'єри не рухаються і їх не можна міняти місцями. Котики падають навколо них. Щоб зламати бар'єр, збери 3 в ряд впритул до нього — супер-котики ламають одразу декілька.",
        "Barriers never move and cannot be swapped. Cats fall around them. To break one, match three right next to it — super cats take out several at once.",
    ),

    // ── in-play feedback for things that happen *to* the player ────────────
    "fx.super_ready" to arrayOf(
        "✨ Супер-котик готов! Сдвинь его",
        "✨ Супер-котик готовий! Зрушь його",
        "✨ Super cat ready! Move it",
    ),
    "fx.dog_stole" to arrayOf(
        "🐕 Пёс украл супер-котика!",
        "🐕 Пес украв супер-котика!",
        "🐕 The dog stole your super cat!",
    ),
    "fx.parrot" to arrayOf(
        "🦜 Попугай всё перемешал!",
        "🦜 Папуга все перемішав!",
        "🦜 The parrot shuffled everything!",
    ),

    "rules.goals_title" to arrayOf("🎯 ЦЕЛИ УРОВНЯ", "🎯 ЦІЛІ РІВНЯ", "🎯 LEVEL GOALS"),
    "rules.goals_body" to arrayOf(
        "• Набрать очки — просто набери нужное число за отведённые ходы.\n• Собрать котиков — нужен один определённый котик, остальные не считаются.\n• Сломать барьеры — на поле их больше, чем требует цель, так что пара застрявших не мешает.\n• Ходы кончились и цель не выполнена — уровень проигран, но можно добавить ходов.",
        "• Набрати очки — просто набери потрібне число за відведені ходи.\n• Зібрати котиків — потрібен один певний котик, інші не рахуються.\n• Зламати бар'єри — на полі їх більше, ніж вимагає ціль, тож пара застряглих не заважає.\n• Ходи скінчилися і ціль не виконана — рівень програно, але можна додати ходів.",
        "• Reach score — simply hit the number within your moves.\n• Collect cats — only one breed counts towards the goal.\n• Break barriers — the board holds more than the goal asks for, so a stranded one won't stop you.\n• Run out of moves without the goal and the level is lost, but you can add moves.",
    ),
)
