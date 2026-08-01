package com.example.catsmatch_3meowquest.data

/**
 * ─────────────────────────────────────────────────────────────────────────────
 *  CAT ROSTER, QUESTS AND TOWN — RU / UA / EN
 * ─────────────────────────────────────────────────────────────────────────────
 *
 *  The roster keys (`catname.*`, `breed.*`) are shared by the legacy CatEntity
 *  records and the 2.5D shelter agents, so both systems now name the same cat
 *  the same way. Index order matches [AppLanguage.ordinal]: 0 = RU, 1 = UA, 2 = EN.
 */
internal val ROSTER_STRINGS: Map<String, Array<String>> = mapOf(

    // ── cat speech bubbles & thoughts ──────────────────────────────────────
    "cat1.say" to arrayOf("Мур-мур! Я дома! 🐾", "Мур-мур! Я вдома! 🐾", "Purr-purr! I'm home! 🐾"),
    "cat1.think" to arrayOf(
        "💭 Обожаю этот диван! 🛋️", "💭 Обожнюю цей диван! 🛋️", "💭 I adore this sofa! 🛋️",
    ),
    "cat1.story" to arrayOf(
        "Спасен из заброшенного парка на 3 уровне!",
        "Врятований із занедбаного парку на 3 рівні!",
        "Rescued from an abandoned park on level 3!",
    ),
    "cat2.say" to arrayOf("Поиграй со мной! 🎾", "Пограйся зі мною! 🎾", "Play with me! 🎾"),
    "cat2.think" to arrayOf(
        "💭 Барсик — мой лучший друг! ❤️",
        "💭 Барсик — мій найкращий друг! ❤️",
        "💭 Tiger is my best friend! ❤️",
    ),
    "cat2.story" to arrayOf(
        "Спасена у цветочного магазина на 6 уровне!",
        "Врятована біля квіткового магазину на 6 рівні!",
        "Rescued outside a flower shop on level 6!",
    ),
    "cat3.say" to arrayOf("Замок — моё царство 🏰", "Замок — моє царство 🏰", "The castle is my realm 🏰"),
    "cat3.think" to arrayOf(
        "💭 Хочу немного внимания... 🐾",
        "💭 Хочу трохи уваги... 🐾",
        "💭 I could use some attention... 🐾",
    ),
    "cat3.story" to arrayOf(
        "Спасен из снежного сугроба на 9 уровне!",
        "Врятований зі снігового замету на 9 рівні!",
        "Rescued from a snowdrift on level 9!",
    ),
    "cat4.say" to arrayOf("Хочу вкусно поесть 🥣", "Хочу смачно поїсти 🥣", "I want a tasty meal 🥣"),
    "cat4.think" to arrayOf("💭 Мечтаю о тунце... 🥫", "💭 Мрію про тунця... 🥫", "💭 Dreaming of tuna... 🥫"),
    "cat4.story" to arrayOf(
        "Найден у городской пекарни на 15 уровне!",
        "Знайдений біля міської пекарні на 15 рівні!",
        "Found by the town bakery on level 15!",
    ),
    "cat5.say" to arrayOf("Хррр-пссс... 💤", "Хррр-пссс... 💤", "Zzz-purr... 💤"),
    "cat5.think" to arrayOf(
        "💭 Сонный... Подушка ждёт! 🛏️",
        "💭 Сонний... Подушка чекає! 🛏️",
        "💭 So sleepy... the pillow awaits! 🛏️",
    ),
    "cat5.story" to arrayOf(
        "Спасен с крыши старого замка на 21 уровне!",
        "Врятований з даху старого замку на 21 рівні!",
        "Rescued from an old castle roof on level 21!",
    ),
    "cat6.say" to arrayOf("Сад пахнет мятой! 🪴", "Сад пахне м'ятою! 🪴", "The garden smells of mint! 🪴"),
    "cat6.think" to arrayOf(
        "💭 Звёзды сегодня такие яркие! ✨",
        "💭 Зорі сьогодні такі яскраві! ✨",
        "💭 The stars are so bright tonight! ✨",
    ),
    "cat6.story" to arrayOf(
        "Найдена под звёздным небом на 27 уровне!",
        "Знайдена під зоряним небом на 27 рівні!",
        "Found under a starry sky on level 27!",
    ),

    // ── quests ─────────────────────────────────────────────────────────────
    "q1.title" to arrayOf("Обустрой Гостиную", "Облаштуй Вітальню", "Furnish the Living Room"),
    "q1.desc" to arrayOf(
        "Установи Диван за Монеты 🪙 или Звёзды ⭐",
        "Встанови Диван за Монети 🪙 або Зірки ⭐",
        "Place a sofa using coins 🪙 or stars ⭐",
    ),
    "q2.title" to arrayOf("Покорми котика", "Погодуй котика", "Feed a cat"),
    "q2.desc" to arrayOf(
        "Накорми котика в приюте", "Погодуй котика в притулку", "Feed a cat in the shelter",
    ),
    "q3.title" to arrayOf("Погладь котика", "Погладь котика", "Pet a cat"),
    "q3.desc" to arrayOf(
        "Погладь котика, чтобы пошла волна мурчания",
        "Погладь котика, щоб пішла хвиля муркотіння",
        "Pet a cat to start a wave of purring",
    ),
    "q4.title" to arrayOf("Пройди Уровень 3", "Пройди Рівень 3", "Clear Level 3"),
    "q4.desc" to arrayOf(
        "Спаси Барсика на 3 уровне 3-в-ряд",
        "Врятуй Барсика на 3 рівні 3-в-ряд",
        "Rescue Tiger on match-3 level 3",
    ),

    // ── idle quirk speech ──────────────────────────────────────────────────
    "qs.window" to arrayOf("Птичка за окном! 🪟", "Пташка за вікном! 🪟", "A bird outside! 🪟"),
    "qs.tail" to arrayOf("Ловлю свой хвост! 🌀", "Ловлю свій хвіст! 🌀", "Chasing my tail! 🌀"),
    "qs.stretch" to arrayOf("Потянулся-сладко! 🥱", "Солодко потягнувся! 🥱", "What a good stretch! 🥱"),
    "qs.groom" to arrayOf("Умываю мордочку 🧼", "Вмиваю мордочку 🧼", "Washing my face 🧼"),
    "qs.ear" to arrayOf("Чешу за ушком 🐾", "Чухаю за вушком 🐾", "Scratching my ear 🐾"),
    "qs.roll" to arrayOf("Катаюсь на спинке! ✨", "Катаюся на спинці! ✨", "Rolling on my back! ✨"),
    "qs.curl" to arrayOf("Свернулся клубочком 😴", "Згорнувся клубочком 😴", "Curled up tight 😴"),
    "qs.toilet_need" to arrayOf("Надо в туалет... 🚽", "Треба в туалет... 🚽", "I need the litter box... 🚽"),
    "qs.toilet_go" to arrayOf("Иду в туалет... 🚽", "Іду в туалет... 🚽", "Off to the litter box... 🚽"),
    "qs.to_bowl" to arrayOf("Иду кушать к миске! 🥣", "Іду їсти до миски! 🥣", "Heading to my bowl! 🥣"),
    "qs.to_sleep" to arrayOf("Надо поспать... 😴", "Треба поспати... 😴", "Time to sleep... 😴"),
    "qs.want_play" to arrayOf("Хочу играться! 🎾", "Хочу гратися! 🎾", "I want to play! 🎾"),
    "qs.visit" to arrayOf("Иду проведать", "Іду провідати", "Going to visit"),
    "qs.explore" to arrayOf("Исследую приют! 🔍", "Досліджую притулок! 🔍", "Exploring the shelter! 🔍"),
    "qt.relief" to arrayOf("💭 Уфф, полегчало! 😌", "💭 Уфф, полегшало! 😌", "💭 Phew, much better! 😌"),
    "qt.hungry" to arrayOf("💭 Хочу кушать! 🥣", "💭 Хочу їсти! 🥣", "💭 I'm hungry! 🥣"),
    "qt.sleepy" to arrayOf(
        "💭 Сонный... Пойду спать! 🛏️", "💭 Сонний... Піду спати! 🛏️", "💭 Sleepy... off to bed! 🛏️",
    ),
    "qt.toilet" to arrayOf(
        "💭 Надо бы в туалет... 🚽", "💭 Треба б у туалет... 🚽", "💭 I should visit the litter box... 🚽",
    ),
    "qt.mood" to arrayOf("💭 Настроение:", "💭 Настрій:", "💭 Mood:"),

    // ── toy reactions ──────────────────────────────────────────────────────
    "toy.fish.say" to arrayOf(
        "Ммм, вкуснейшая рыбка! 🐟", "Ммм, найсмачніша рибка! 🐟", "Mmm, the tastiest fish! 🐟",
    ),
    "toy.fish.think" to arrayOf(
        "💭 Вкуснейшее лакомство на свете! ✨",
        "💭 Найсмачніші ласощі на світі! ✨",
        "💭 The best treat in the world! ✨",
    ),
    "toy.yarn.say" to arrayOf(
        "Ура! Весёлый клубочек! 🧶", "Ура! Веселий клубочок! 🧶", "Yay! A fun ball of yarn! 🧶",
    ),
    "toy.yarn.think" to arrayOf(
        "💭 Катаюсь с ярким клубочком! 🧶",
        "💭 Катаюся з яскравим клубочком! 🧶",
        "💭 Rolling around with the bright yarn! 🧶",
    ),
    "toy.laser.say" to arrayOf(
        "Вижу красный лучик! Ловлю! 🔦",
        "Бачу червоний промінчик! Ловлю! 🔦",
        "I see the red dot! Got it! 🔦",
    ),
    "toy.laser.think" to arrayOf(
        "💭 Охочусь за лазером! ⚡", "💭 Полюю за лазером! ⚡", "💭 Hunting the laser! ⚡",
    ),
    "toy.milk.say" to arrayOf(
        "Парное молочко! Спасибо! 🥛", "Свіже молочко! Дякую! 🥛", "Fresh milk! Thank you! 🥛",
    ),
    "toy.milk.think" to arrayOf(
        "💭 Блаженство и полный животик! 😋",
        "💭 Блаженство і повне пузце! 😋",
        "💭 Bliss and a full tummy! 😋",
    ),
    "pet.say" to arrayOf(
        "Муррр! Очень приятно! ❤️", "Муррр! Дуже приємно! ❤️", "Purrr! That feels lovely! ❤️",
    ),
    "pet.think" to arrayOf(
        "💭 Спасибо за любовь! 🐾", "💭 Дякую за любов! 🐾", "💭 Thank you for the love! 🐾",
    ),
    "feed.say" to arrayOf("Ням-ням! Очень вкусно! 😋", "Ням-ням! Дуже смачно! 😋", "Nom nom! Delicious! 😋"),
    "feed.think" to arrayOf(
        "💭 Вкуснятина! Полный животик! 🥣",
        "💭 Смакота! Повне пузце! 🥣",
        "💭 Yummy! A full tummy! 🥣",
    ),
    "play.say" to arrayOf("Еее! Крутая игра! 🎾", "Еее! Крута гра! 🎾", "Yeah! What a great game! 🎾"),

    // ── town buildings ─────────────────────────────────────────────────────
    "bld.castle" to arrayOf("🏰 Кошачий Замок", "🏰 Котячий Замок", "🏰 Cat Castle"),
    "bld.castle.desc" to arrayOf(
        "Главный центр империи. Каждый уровень даёт +25% к доходу ВСЕХ зданий!",
        "Головний центр імперії. Кожен рівень дає +25% до доходу ВСІХ будівель!",
        "The heart of the empire. Each level adds +25% income to EVERY building!",
    ),
    "bld.house" to arrayOf("🏠 Домик Котят", "🏠 Будиночок Кошенят", "🏠 Kitten Cottage"),
    "bld.house.desc" to arrayOf(
        "Жилище уютных котиков. Приносит золотые монеты.",
        "Житло затишних котиків. Приносить золоті монети.",
        "A cosy home for cats. Produces gold coins.",
    ),
    "bld.mint" to arrayOf("🌿 Ферма Мяты", "🌿 Ферма М'яти", "🌿 Catnip Farm"),
    "bld.mint.desc" to arrayOf(
        "Выращивает сочную кошачью мяту для заказов экспресса.",
        "Вирощує соковиту котячу м'яту для замовлень експреса.",
        "Grows lush catnip for the express orders.",
    ),
    "bld.tuna" to arrayOf("🥫 Завод Тунца", "🥫 Завод Тунця", "🥫 Tuna Cannery"),
    "bld.tuna.desc" to arrayOf(
        "Производит деликатесные рыбные консервы.",
        "Виробляє делікатесні рибні консерви.",
        "Produces gourmet canned fish.",
    ),
    "bld.milk" to arrayOf("🥛 Кото-Ферма", "🥛 Кото-Ферма", "🥛 Cat Dairy"),
    "bld.milk.desc" to arrayOf(
        "Поставляет парное отборное молоко для котят.",
        "Постачає свіже добірне молоко для кошенят.",
        "Supplies fresh premium milk for the kittens.",
    ),
    "bld.bank" to arrayOf("💎 Алмазный Банк", "💎 Алмазний Банк", "💎 Diamond Bank"),
    "bld.bank.desc" to arrayOf(
        "Казна империи. Добывает ценные сияющие кристаллы.",
        "Скарбниця імперії. Видобуває цінні сяючі кристали.",
        "The empire's treasury. Mines precious glittering gems.",
    ),
    "bld.income" to arrayOf("Доход:", "Дохід:", "Income:"),
    "bld.harvest" to arrayOf("Урожай:", "Врожай:", "Harvest:"),
    "bld.production" to arrayOf("Производство:", "Виробництво:", "Production:"),
    "bld.supply" to arrayOf("Поставка:", "Постачання:", "Supply:"),
    "bld.mining" to arrayOf("Добыча:", "Видобуток:", "Mining:"),
    "bld.will_be" to arrayOf("Будет:", "Буде:", "Next:"),
    "bld.per_collect" to arrayOf("🪙/сбор", "🪙/збір", "🪙/collect"),
    "bld.unit_mint" to arrayOf("🌿 Мяты", "🌿 М'яти", "🌿 catnip"),
    "bld.unit_tuna" to arrayOf("🥫 Тунца", "🥫 Тунця", "🥫 tuna"),
    "bld.unit_milk" to arrayOf("🥛 Молока", "🥛 Молока", "🥛 milk"),
    "bld.unit_gem" to arrayOf("💎 Кристалла", "💎 Кристала", "💎 gems"),
    "bld.output" to arrayOf("Выход:", "Вихід:", "Output:"),
    "bld.to_all_income" to arrayOf(
        "% ко всем доходам!)", "% до всіх доходів!)", "% to all income!)",
    ),
    "order.cafe" to arrayOf("Заказ в Кафе 'Мурр'", "Замовлення в Кафе 'Мурр'", "Order for Café 'Purr'"),
    "order.park" to arrayOf("Доставка в Кото-Парк", "Доставка в Кото-Парк", "Delivery to Cat Park"),
    "order.school" to arrayOf(
        "Заказ для Кошачьей Школы", "Замовлення для Котячої Школи", "Order for the Cat School",
    ),
    "order.new" to arrayOf("Новый экспресс-заказ", "Нове експрес-замовлення", "New express order"),
    "booster.paw" to arrayOf("Лапка", "Лапка", "Paw"),
    "booster.tuna" to arrayOf("Тунец", "Тунець", "Tuna"),
    "booster.scissors" to arrayOf("Ножницы", "Ножиці", "Scissors"),
    "booster.mint" to arrayOf("Мята", "М'ята", "Catnip"),
)
