package com.example.catsmatch_3meowquest.data

/**
 * ─────────────────────────────────────────────────────────────────────────────
 *  SHARED DATA-MODEL STRINGS — RU / UA / EN
 * ─────────────────────────────────────────────────────────────────────────────
 *
 *  Content that lives in the data layer but is shown to the player: cat roster
 *  names and breeds, furniture slot labels, personalities and quirks.
 *  Index order matches [AppLanguage.ordinal]: 0 = RU, 1 = UA, 2 = EN.
 */
internal val DATA_STRINGS: Map<String, Array<String>> = mapOf(

    // ── furniture slots (shown as "favourite spot" on the menu card) ───────
    "slot.sofa_spot" to arrayOf("Уютный Диван", "Затишний Диван", "Cosy Sofa"),
    "slot.carpet_spot" to arrayOf("Пушистый Ковёр", "Пухнастий Килим", "Fluffy Rug"),
    "slot.bookshelf_spot" to arrayOf("Книжный Шкаф", "Книжкова Шафа", "Bookcase"),
    "slot.play_complex_spot" to arrayOf("Игровой Комплекс", "Ігровий Комплекс", "Play Tower"),
    "slot.bowls_spot" to arrayOf("Миски", "Миски", "Bowls"),
    "slot.fridge_spot" to arrayOf("Холодильник", "Холодильник", "Fridge"),
    "slot.stove_spot" to arrayOf("Плита", "Плита", "Cooker"),
    "slot.kitchen_shelf_spot" to arrayOf("Полки на Кухне", "Полиці на Кухні", "Kitchen Shelves"),
    "slot.food_bowl_spot" to arrayOf("Кормушки для Котиков", "Годівниці для Котиків", "Cat Feeders"),
    "slot.litter_box_spot" to arrayOf("Лоток для Котиков", "Лоток для Котиків", "Litter Box"),
    "slot.washer_spot" to arrayOf("Стиральная Машина", "Пральна Машина", "Washing Machine"),
    "slot.hygiene_shelf_spot" to arrayOf("Полки с Уходом", "Полиці з Доглядом", "Grooming Shelves"),
    "slot.vet_table_spot" to arrayOf("Ветеринарный Стол", "Ветеринарний Стіл", "Vet Table"),
    "slot.medicine_shelf_spot" to arrayOf("Полки с Лекарствами", "Полиці з Ліками", "Medicine Shelves"),
    "slot.recovery_bed_spot" to arrayOf("Кроватка для Лечения", "Ліжечко для Лікування", "Recovery Bed"),
    "slot.adoption_cage_spot" to arrayOf("Клетки для Знакомства", "Клітки для Знайомства", "Meet-and-Greet Pens"),
    "slot.adoption_table_spot" to arrayOf("Стол Советника", "Стіл Радника", "Adviser's Desk"),
    "slot.adoption_poster_spot" to arrayOf("Плакаты с Котиками", "Плакати з Котиками", "Cat Posters"),
    "slot.castle_spot" to arrayOf("Домик-Замок", "Будиночок-Замок", "Castle Playhouse"),
    "slot.wheel_spot" to arrayOf("Беговое Колесо", "Бігове Колесо", "Running Wheel"),
    "slot.hammock_spot" to arrayOf("Гамак", "Гамак", "Hammock"),
    "slot.tunnel_spot" to arrayOf("Туннель", "Тунель", "Tunnel"),
    "slot.toy_box_spot" to arrayOf("Ящик с Игрушками", "Скриня з Іграшками", "Toy Box"),
    "slot.pillows_spot" to arrayOf("Мягкие Подушки", "М'які Подушки", "Soft Pillows"),
    "slot.night_lights_spot" to arrayOf("Ночники", "Нічники", "Night Lights"),
    "slot.toy_cabinet_spot" to arrayOf("Шкафчик с Игрушками", "Шафка з Іграшками", "Toy Cabinet"),
    "slot.cat_bed_spot" to arrayOf("Кошачья Лежанка", "Котяча Лежанка", "Cat Bed"),
    "slot.flower_pots_spot" to arrayOf("Цветочные Горшки", "Квіткові Горщики", "Flower Pots"),
    "slot.fountain_spot" to arrayOf("Фонтанчик", "Фонтанчик", "Fountain"),
    "slot.sunbeds_spot" to arrayOf("Лежаки", "Лежаки", "Sun Loungers"),
    "slot.fireplace_spot" to arrayOf("Камин", "Камін", "Fireplace"),
    "slot.armchair_spot" to arrayOf("Кресло", "Крісло", "Armchair"),
    "slot.dining_table_spot" to arrayOf("Обеденный Стол", "Обідній Стіл", "Dining Table"),
    "slot.dining_chair_spot" to arrayOf("Стулья для Обеда", "Стільці для Обіду", "Dining Chairs"),
    "slot.telescope_spot" to arrayOf("Телескоп", "Телескоп", "Telescope"),
    "slot.star_bed_spot" to arrayOf("Звёздная Подушка", "Зоряна Подушка", "Stargazing Cushion"),
    "slot.plant_pot_spot" to arrayOf("Горшечные Растения", "Горщикові Рослини", "Potted Plants"),

    // ── furniture styles ───────────────────────────────────────────────────
    "style.rustic" to arrayOf("Эко Деревянный", "Еко Дерев'яний", "Eco Wood"),
    "style.pastel" to arrayOf("Нежно-Розовый Пастельный", "Ніжно-Рожевий Пастельний", "Soft Pink Pastel"),
    "style.royal" to arrayOf("Королевский Бархатный", "Королівський Оксамитовий", "Royal Velvet"),
    "style.modern" to arrayOf("Современный Минимализм", "Сучасний Мінімалізм", "Modern Minimal"),

    // ── personalities (shared model) ───────────────────────────────────────
    "cp.lazy" to arrayOf("Ленивый", "Лінивий", "Lazy"),
    "cp.lazy.desc" to arrayOf(
        "Любит сладко поспать и потягиваться",
        "Любить солодко поспати та потягнутися",
        "Loves long naps and a good stretch",
    ),
    "cp.curious" to arrayOf("Любопытный", "Допитливий", "Curious"),
    "cp.curious.desc" to arrayOf(
        "Часто смотрит в окна и исследует комнаты",
        "Часто дивиться у вікна та досліджує кімнати",
        "Watches the windows and explores every room",
    ),
    "cp.active" to arrayOf("Активный", "Активний", "Active"),
    "cp.active.desc" to arrayOf(
        "Обожает беговое колесо и активные игры",
        "Обожнює бігове колесо та активні ігри",
        "Adores the running wheel and lively games",
    ),
    "cp.timid" to arrayOf("Пугливый", "Полохливий", "Timid"),
    "cp.timid.desc" to arrayOf(
        "Прячется в мягких уютных уголках",
        "Ховається в м'яких затишних куточках",
        "Hides away in soft, cosy corners",
    ),
    "cp.affectionate" to arrayOf("Ласковый", "Лагідний", "Affectionate"),
    "cp.affectionate.desc" to arrayOf(
        "Мурчит и ищет внимания игрока",
        "Муркоче та шукає уваги гравця",
        "Purrs and seeks your attention",
    ),
    "cp.social" to arrayOf("Общительный", "Товариський", "Sociable"),
    "cp.social.desc" to arrayOf(
        "Обожает играть с другими котиками",
        "Обожнює гратися з іншими котиками",
        "Loves playing with the other cats",
    ),

    // ── quirks ─────────────────────────────────────────────────────────────
    "quirk.window_watching" to arrayOf(
        "Смотрит на птичек у окна", "Дивиться на пташок біля вікна", "Watching birds by the window",
    ),
    "quirk.tail_chasing" to arrayOf(
        "Догоняет свой хвостик", "Наздоганяє свій хвостик", "Chasing its own tail",
    ),
    "quirk.stretching" to arrayOf("Сладко потягивается", "Солодко потягується", "Having a big stretch"),
    "quirk.grooming" to arrayOf("Умывает лапки", "Вмиває лапки", "Washing its paws"),
    "quirk.ear_scratching" to arrayOf("Чешет за ушком", "Чухає за вушком", "Scratching behind an ear"),
    "quirk.rolling_on_back" to arrayOf("Катается на спинке", "Катається на спинці", "Rolling on its back"),
    "quirk.sleeping_curl" to arrayOf("Свернулся клубочком", "Згорнувся клубочком", "Curled up asleep"),
    "quirk.using_toilet" to arrayOf("Пошёл в туалет...", "Пішов у туалет...", "Off to the litter box..."),
)
