package com.example.catsmatch_3meowquest.data

/**
 * ─────────────────────────────────────────────────────────────────────────────
 *  SHELTER STRING TABLE — RU / UA / EN
 * ─────────────────────────────────────────────────────────────────────────────
 *
 *  Index order matches [AppLanguage.ordinal]: 0 = RU, 1 = UA, 2 = EN.
 *
 *  Every lookup goes through `LanguageManager.get(key, fallback)`, so a key that
 *  is missing here degrades to the Russian literal baked into the call site
 *  rather than leaking a raw key like "obj.fridge" into the UI.
 */
internal val SHELTER_STRINGS: Map<String, Array<String>> = mapOf(

    // ── placement zones ────────────────────────────────────────────────────
    "zone.floor_back" to arrayOf("У стены", "Біля стіни", "Against the wall"),
    "zone.floor_free" to arrayOf("По центру", "По центру", "Open floor"),
    "zone.wall" to arrayOf("На стене", "На стіні", "On the wall"),
    "zone.ceiling" to arrayOf("На потолке", "На стелі", "On the ceiling"),
    "zone.surface" to arrayOf("На поверхности", "На поверхні", "On a surface"),

    // ── build categories ───────────────────────────────────────────────────
    "cat.furniture" to arrayOf("Мебель", "Меблі", "Furniture"),
    "cat.care" to arrayOf("Уход", "Догляд", "Care"),
    "cat.toys" to arrayOf("Игрушки", "Іграшки", "Toys"),
    "cat.decor" to arrayOf("Декор", "Декор", "Decor"),

    // ── needs ──────────────────────────────────────────────────────────────
    "need.hunger" to arrayOf("Сытость", "Ситість", "Fullness"),
    "need.thirst" to arrayOf("Жажда", "Спрага", "Thirst"),
    "need.energy" to arrayOf("Энергия", "Енергія", "Energy"),
    "need.fun" to arrayOf("Веселье", "Веселощі", "Fun"),
    "need.social" to arrayOf("Общение", "Спілкування", "Social"),
    "need.hygiene" to arrayOf("Чистота", "Чистота", "Hygiene"),
    "need.bladder" to arrayOf("Туалет", "Туалет", "Bladder"),
    "need.attention" to arrayOf("Внимание", "Увага", "Attention"),

    // ── action labels ──────────────────────────────────────────────────────
    "act.eat_bowl" to arrayOf("кушает", "їсть", "eating"),
    "act.drink" to arrayOf("пьёт", "п'є", "drinking"),
    "act.paw_flip" to arrayOf("переворачивает миску", "перевертає миску", "flipping the bowl"),
    "act.use_litter" to arrayOf("в туалете", "у туалеті", "using the litter box"),
    "act.sleep" to arrayOf("спит", "спить", "sleeping"),
    "act.sit" to arrayOf("отдыхает", "відпочиває", "resting"),
    "act.play_toy" to arrayOf("играет", "грається", "playing"),
    "act.scratch" to arrayOf("точит когти", "точить кігті", "scratching"),
    "act.knock_off" to arrayOf("скидывает", "скидає", "knocking things off"),
    "act.watch_window" to arrayOf("смотрит в окно", "дивиться у вікно", "watching the window"),
    "act.groom" to arrayOf("умывается", "вмивається", "grooming"),
    "act.socialize" to arrayOf("общается", "спілкується", "socialising"),
    "act.eat_treat" to arrayOf("ест вкусняшку", "їсть смаколик", "eating a treat"),
    "act.open_fridge" to arrayOf("у холодильника", "біля холодильника", "at the fridge"),
    "act.cook" to arrayOf("готовит", "готує", "cooking"),
    "act.wander" to arrayOf("гуляет", "гуляє", "wandering"),

    // ── object names ───────────────────────────────────────────────────────
    "obj.fridge" to arrayOf("Холодильник", "Холодильник", "Fridge"),
    "obj.stove" to arrayOf("Плита с духовкой", "Плита з духовкою", "Cooker with oven"),
    "obj.sofa" to arrayOf("Диван", "Диван", "Sofa"),
    "obj.armchair" to arrayOf("Кресло", "Крісло", "Armchair"),
    "obj.table" to arrayOf("Стол", "Стіл", "Table"),
    "obj.cabinet_white" to arrayOf("Шкаф белый", "Шафа біла", "White cabinet"),
    "obj.cabinet_green" to arrayOf("Шкаф зелёный", "Шафа зелена", "Green cabinet"),
    "obj.cabinet_wood" to arrayOf("Шкаф деревянный", "Шафа дерев'яна", "Wooden cabinet"),
    "obj.shelf_books" to arrayOf("Книжный шкаф", "Книжкова шафа", "Bookcase"),
    "obj.bed_wood" to arrayOf("Кровать деревянная", "Ліжко дерев'яне", "Wooden bed"),
    "obj.bed_white" to arrayOf("Кровать белая", "Ліжко біле", "White bed"),
    "obj.catbed_pink" to arrayOf("Лежанка розовая", "Лежанка рожева", "Pink cat bed"),
    "obj.catbed_beige" to arrayOf("Лежанка плетёная", "Лежанка плетена", "Wicker cat bed"),
    "obj.bowl_food" to arrayOf("Миска для корма", "Миска для корму", "Food bowl"),
    "obj.feeder_auto" to arrayOf("Автокормушка", "Автогодівниця", "Auto feeder"),
    "obj.fountain_water" to arrayOf("Поилка-фонтан", "Напувалка-фонтан", "Water fountain"),
    "obj.litter_hooded" to arrayOf("Лоток закрытый", "Лоток закритий", "Hooded litter box"),
    "obj.litter_open" to arrayOf("Лоток открытый", "Лоток відкритий", "Open litter box"),
    "obj.scratcher_post" to arrayOf("Когтеточка", "Кігтеточка", "Scratching post"),
    "obj.scratcher_tower" to arrayOf("Игровой комплекс", "Ігровий комплекс", "Cat tree"),
    "obj.rug_oval" to arrayOf("Коврик овальный", "Килимок овальний", "Oval rug"),
    "obj.rug_cat" to arrayOf("Коврик-котик", "Килимок-котик", "Cat-shaped rug"),
    "obj.toy_yarn_pink" to arrayOf("Клубок розовый", "Клубок рожевий", "Pink yarn ball"),
    "obj.toy_yarn_green" to arrayOf("Клубок зелёный", "Клубок зелений", "Green yarn ball"),
    "obj.toy_mouse" to arrayOf("Мышка", "Мишка", "Toy mouse"),
    "obj.toy_fish" to arrayOf("Рыбка", "Рибка", "Toy fish"),
    "obj.shelf_empty" to arrayOf("Полка", "Полиця", "Shelf"),
    "obj.shelf_perch" to arrayOf("Полка с лежанкой", "Полиця з лежанкою", "Shelf perch"),
    "obj.deco_photo" to arrayOf("Фотография", "Світлина", "Photo frame"),
    "obj.plant_hang_ivy" to arrayOf("Подвесной плющ", "Підвісний плющ", "Hanging ivy"),
    "obj.plant_hang_fern" to arrayOf("Подвесной папоротник", "Підвісна папороть", "Hanging fern"),
    "obj.deco_garland" to arrayOf("Гирлянда", "Гірлянда", "String lights"),
    "obj.plant_pot_leafy" to arrayOf("Цветок в горшке", "Квітка в горщику", "Potted plant"),
    "obj.plant_monstera" to arrayOf("Монстера", "Монстера", "Monstera"),
    "obj.plant_lavender" to arrayOf("Лаванда", "Лаванда", "Lavender"),
    "obj.plant_tulips" to arrayOf("Тюльпаны", "Тюльпани", "Tulips"),
    "obj.lamp_table" to arrayOf("Лампа", "Лампа", "Lamp"),
    "obj.deco_candles" to arrayOf("Свечи", "Свічки", "Candles"),
    "obj.window" to arrayOf("Окно", "Вікно", "Window"),

    // ── floors ─────────────────────────────────────────────────────────────
    "floor.1" to arrayOf("Гостиная", "Вітальня", "Living room"),
    "floor.2" to arrayOf("Кухня", "Кухня", "Kitchen"),
    "floor.3" to arrayOf("Спальня", "Спальня", "Bedroom"),
    "floor.4" to arrayOf("Игровая", "Ігрова", "Playroom"),
    "floor.5" to arrayOf("Санузел", "Санвузол", "Bathroom"),
    "floor.6" to arrayOf("Мансарда", "Мансарда", "Attic"),

    // ── bowl contents ──────────────────────────────────────────────────────
    "bowl.dry_food" to arrayOf("Сухой корм", "Сухий корм", "Dry food"),
    "bowl.water" to arrayOf("Вода", "Вода", "Water"),
    "bowl.milk" to arrayOf("Молоко", "Молоко", "Milk"),

    // ── personalities ──────────────────────────────────────────────────────
    "persona.lazy" to arrayOf("Ленивый", "Лінивий", "Lazy"),
    "persona.lazy.desc" to arrayOf("Любит сладко поспать", "Любить солодко поспати", "Loves a long nap"),
    "persona.curious" to arrayOf("Любопытный", "Допитливий", "Curious"),
    "persona.curious.desc" to arrayOf(
        "Всё исследует и всё скидывает",
        "Все досліджує і все скидає",
        "Investigates everything, pushes it off",
    ),
    "persona.active" to arrayOf("Активный", "Активний", "Active"),
    "persona.active.desc" to arrayOf(
        "Не может усидеть на месте", "Не може всидіти на місці", "Never sits still",
    ),
    "persona.timid" to arrayOf("Пугливый", "Полохливий", "Timid"),
    "persona.timid.desc" to arrayOf(
        "Прячется в уютных уголках", "Ховається в затишних куточках", "Hides in cosy corners",
    ),
    "persona.affectionate" to arrayOf("Ласковый", "Лагідний", "Affectionate"),
    "persona.affectionate.desc" to arrayOf("Ищет внимания", "Шукає уваги", "Craves attention"),
    "persona.social" to arrayOf("Общительный", "Товариський", "Sociable"),
    "persona.social.desc" to arrayOf(
        "Обожает других котиков", "Обожнює інших котиків", "Adores the other cats",
    ),

    // ── cat speech ─────────────────────────────────────────────────────────
    "say.give_up_lift" to arrayOf(
        "Ладно, пойду пешком... 😾", "Гаразд, піду пішки... 😾", "Fine, I'll walk... 😾",
    ),
    "say.hello" to arrayOf("Привет! 🐾", "Привіт! 🐾", "Hi there! 🐾"),
    "say.eat" to arrayOf("Наконец-то покушать! 🥣", "Нарешті поїсти! 🥣", "Finally, food! 🥣"),
    "say.drink" to arrayOf("Хочу водички 💧", "Хочу водички 💧", "I want water 💧"),
    "say.sleep" to arrayOf("Пора на боковую... 😴", "Час на боковеньку... 😴", "Time for a nap... 😴"),
    "say.litter" to arrayOf("Мне нужно в туалет 🚽", "Мені треба в туалет 🚽", "Nature calls 🚽"),
    "say.play" to arrayOf("Игрушка! Моя! 🧶", "Іграшка! Моя! 🧶", "A toy! Mine! 🧶"),
    "say.scratch" to arrayOf("Поточу когти 🐾", "Поточу кігті 🐾", "Time to sharpen my claws 🐾"),
    "say.knock_off" to arrayOf(
        "Что будет, если столкнуть... 😼",
        "Що буде, якщо зіштовхнути... 😼",
        "What if I push this off... 😼",
    ),
    "say.window" to arrayOf("Птички за окном! 🪟", "Пташки за вікном! 🪟", "Birds outside! 🪟"),
    "say.treat_smell" to arrayOf(
        "Пахнет вкусняшками! 🍪", "Пахне смаколиками! 🍪", "Smells like treats! 🍪",
    ),
    "say.bowl_empty" to arrayOf("Миска пустая! 😾", "Миска порожня! 😾", "The bowl is empty! 😾"),
    "say.sit" to arrayOf("Посижу тут 😌", "Посиджу тут 😌", "I'll sit here 😌"),
    "say.nothing_here" to arrayOf("Тут пусто! 😾", "Тут порожньо! 😾", "Nothing here! 😾"),
    "say.yummy" to arrayOf("Мур-р, вкуснятина! 😻", "Мур-р, смакота! 😻", "Purr, delicious! 😻"),
    "say.purr" to arrayOf("Мур-мур-мур ❤️", "Мур-мур-мур ❤️", "Purr purr purr ❤️"),
    "say.chef" to arrayOf(
        "Сегодня я шеф-повар! 👨‍🍳", "Сьогодні я шеф-кухар! 👨‍🍳", "Today I'm the chef! 👨‍🍳",
    ),
    "say.take_dough" to arrayOf("Беру тесто 🧈", "Беру тісто 🧈", "Grabbing the dough 🧈"),
    "say.into_oven" to arrayOf("Ставлю печься! 🍪", "Ставлю пектися! 🍪", "Into the oven! 🍪"),
    "say.almost_ready" to arrayOf(
        "Скоро будет готово! ⏲️", "Скоро буде готово! ⏲️", "Almost ready! ⏲️",
    ),

    // ── shelter UI ─────────────────────────────────────────────────────────
    "shl.floor_locked" to arrayOf("Этаж ещё закрыт 🔒", "Поверх ще закритий 🔒", "Floor still locked 🔒"),
    "shl.no_room" to arrayOf("Тут не поместится 🚫", "Тут не поміститься 🚫", "It won't fit here 🚫"),
    "shl.no_coins" to arrayOf("Не хватает монеток 🪙", "Не вистачає монеток 🪙", "Not enough coins 🪙"),
    "shl.placed" to arrayOf("установлен ✅", "встановлено ✅", "placed ✅"),
    "shl.removed" to arrayOf("убран 🗑", "прибрано 🗑", "removed 🗑"),
    "shl.treats_ready" to arrayOf(
        "🍪 Вкусняшки готовы! Осталось:",
        "🍪 Смаколики готові! Залишилось:",
        "🍪 Treats are ready! Left:",
    ),
    "shl.baking" to arrayOf("⏲️ Печём...", "⏲️ Печемо...", "⏲️ Baking..."),
    "shl.chef_walking" to arrayOf(
        "👨‍🍳 Повар идёт за едой...", "👨‍🍳 Кухар іде по їжу...", "👨‍🍳 The chef is fetching food...",
    ),
    "shl.done" to arrayOf("✖ Готово", "✖ Готово", "✖ Done"),
    "shl.build" to arrayOf("🔨 Строить", "🔨 Будувати", "🔨 Build"),
    "shl.bake" to arrayOf("🍪 Испечь вкусняшки", "🍪 Спекти смаколики", "🍪 Bake treats"),
    "shl.bake_ready" to arrayOf("🍪 Готово!", "🍪 Готово!", "🍪 Ready!"),
    "shl.bake_busy" to arrayOf("⏲️ Готовим...", "⏲️ Готуємо...", "⏲️ Cooking..."),
    "shl.bake_in_progress" to arrayOf(
        "Готовка уже идёт 👨‍🍳", "Готування вже триває 👨‍🍳", "Already cooking 👨‍🍳",
    ),
    "shl.bake_cooldown" to arrayOf("Ещё рано — через", "Ще зарано — через", "Too soon — in"),
    "shl.minutes" to arrayOf("мин ⏳", "хв ⏳", "min ⏳"),
    "shl.need_stove" to arrayOf("Нужна плита 🍳", "Потрібна плита 🍳", "You need a cooker 🍳"),
    "shl.fridge_empty" to arrayOf(
        "В холодильнике пусто 🧊", "У холодильнику порожньо 🧊", "The fridge is empty 🧊",
    ),
    "shl.chef_started" to arrayOf(
        "Повар пошёл готовить! 👨‍🍳", "Кухар пішов готувати! 👨‍🍳", "The chef is off to cook! 👨‍🍳",
    ),
    "shl.cant_now" to arrayOf("Сейчас не получится", "Зараз не вийде", "Not right now"),
    "shl.purrs" to arrayOf("мурчит ❤️", "муркоче ❤️", "is purring ❤️"),
    "shl.pick_item" to arrayOf(
        "Выбери предмет, затем перетащи его в комнату",
        "Обери предмет, потім перетягни його в кімнату",
        "Pick an item, then drag it into the room",
    ),
    "shl.drag_hint" to arrayOf(
        "Перетащи в комнату — зелёная зона показывает, куда можно",
        "Перетягни в кімнату — зелена зона показує, куди можна",
        "Drag into the room — the green zone shows where it fits",
    ),
    "shl.floor_word" to arrayOf("этаж", "поверх", "floor"),
    "shl.pet" to arrayOf("🤚 Погладить", "🤚 Погладити", "🤚 Pet"),
    "shl.food_stock" to arrayOf("Запас еды:", "Запас їжі:", "Food stock:"),
    "shl.buy_food" to arrayOf("🛒 +5 за 120", "🛒 +5 за 120", "🛒 +5 for 120"),
    "shl.fridge_filled" to arrayOf(
        "Холодильник пополнен 🧊", "Холодильник поповнено 🧊", "Fridge restocked 🧊",
    ),
    "shl.buy_failed" to arrayOf(
        "Не вышло — монет мало или полно 🚫",
        "Не вийшло — монет мало або вже повно 🚫",
        "Failed — not enough coins, or already full 🚫",
    ),
    "shl.pour_food" to arrayOf("🥣 Насыпать корм", "🥣 Насипати корм", "🥣 Pour food"),
    "shl.bowl_full" to arrayOf("Миска полна 🥣", "Миска повна 🥣", "Bowl is full 🥣"),
    "shl.milk" to arrayOf("🥛 Молоко", "🥛 Молоко", "🥛 Milk"),
    "shl.milk_poured" to arrayOf("Налито молочко 🥛", "Налито молочка 🥛", "Milk poured 🥛"),
    "shl.refresh_water" to arrayOf("💧 Обновить воду", "💧 Оновити воду", "💧 Refresh water"),
    "shl.fresh_water" to arrayOf("Свежая вода 💧", "Свіжа вода 💧", "Fresh water 💧"),
    "shl.dirtiness" to arrayOf("Загрязнение:", "Забруднення:", "Dirtiness:"),
    "shl.clean" to arrayOf("🧹 Убрать", "🧹 Прибрати", "🧹 Clean"),
    "shl.litter_clean" to arrayOf("Лоток чистый ✨", "Лоток чистий ✨", "Litter box is clean ✨"),
    "shl.treats_left" to arrayOf("Вкусняшек осталось:", "Смаколиків залишилось:", "Treats left:"),
    "shl.baking_pct" to arrayOf("Печётся:", "Печеться:", "Baking:"),
    "shl.oven_free" to arrayOf("Духовка свободна", "Духовка вільна", "Oven is free"),
    "shl.shelter_furniture" to arrayOf("Мебель приюта", "Меблі притулку", "Shelter furniture"),
    "shl.bowl_upright" to arrayOf(
        "↩️ Поставить миску обратно", "↩️ Поставити миску назад", "↩️ Set the bowl upright",
    ),
    "shl.bowl_ok" to arrayOf("Миска на месте ✅", "Миска на місці ✅", "Bowl is back ✅"),
    "shl.remove_item" to arrayOf(
        "🗑 Убрать предмет (вернём 60%)",
        "🗑 Прибрати предмет (повернемо 60%)",
        "🗑 Remove item (60% refund)",
    ),
    "shl.level_locked" to arrayOf("🔒 Уровень", "🔒 Рівень", "🔒 Level"),

    // ── cat names & breeds ─────────────────────────────────────────────────
    "catname.cat_1" to arrayOf("Барсик", "Барсик", "Tiger"),
    "breed.cat_1" to arrayOf("Рыжий Пушистый", "Рудий Пухнастий", "Fluffy Ginger"),
    "catname.cat_2" to arrayOf("Мурка", "Мурка", "Misty"),
    "breed.cat_2" to arrayOf("Белая Ангора", "Біла Ангора", "White Angora"),
    "catname.cat_3" to arrayOf("Снежок", "Сніжок", "Snowball"),
    "breed.cat_3" to arrayOf("Сиамский Красавец", "Сіамський Красень", "Siamese Beauty"),
    "catname.cat_4" to arrayOf("Рыжик", "Рудик", "Rusty"),
    "breed.cat_4" to arrayOf("Мейн-кун Величавый", "Мейн-кун Величний", "Stately Maine Coon"),
    "catname.cat_5" to arrayOf("Феликс", "Фелікс", "Felix"),
    "breed.cat_5" to arrayOf("Чёрный Грациозный", "Чорний Граційний", "Sleek Black"),
    "catname.cat_6" to arrayOf("Луна", "Луна", "Luna"),
    "breed.cat_6" to arrayOf("Шотландская Вислоухая", "Шотландська Висловуха", "Scottish Fold"),
)
