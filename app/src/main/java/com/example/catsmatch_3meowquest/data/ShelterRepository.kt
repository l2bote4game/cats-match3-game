package com.example.catsmatch_3meowquest.data

import com.example.catsmatch_3meowquest.data.model.AnchorSlotType
import com.example.catsmatch_3meowquest.data.model.CatEntity
import com.example.catsmatch_3meowquest.data.model.CatMood
import com.example.catsmatch_3meowquest.data.model.CatPersonality
import com.example.catsmatch_3meowquest.data.model.CatQuirk
import com.example.catsmatch_3meowquest.data.model.FurnitureItem
import com.example.catsmatch_3meowquest.data.model.FurnitureStyle
import com.example.catsmatch_3meowquest.data.model.RoomBlueprint
import com.example.catsmatch_3meowquest.data.model.RoomType
import com.example.catsmatch_3meowquest.data.model.ShelterQuest
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

object ShelterRepository {

    private val scope = CoroutineScope(Dispatchers.Default)

    // ─── ROOMS: 3 floors × 3 rooms + hallway corridor ─────────────────────────
    // Starter rooms (isStarterRoom = true) are always unlocked.
    // Others unlock by level + star cost.
    val ROOMS = listOf(

        // ══════════════════ FLOOR 1 ══════════════════

        RoomBlueprint(
            id = "room_living",
            floor = 1,
            name = "Гостиная",
            icon = "🛋️",
            roomType = RoomType.LIVING,
            wallColorHex = 0xFFFFF0E0L,   // warm cream
            floorColorHex = 0xFFD4A66AL,
            themeGradient = listOf(0xFFFFF8E7L, 0xFFFFECB3L),
            description = "Уютный холл с диваном, ковром и мисками — самое тёплое место",
            slotTypes = listOf(
                AnchorSlotType.SOFA_SPOT,
                AnchorSlotType.CARPET_SPOT,
                AnchorSlotType.BOWLS_SPOT,
            ),
            costStars = 0,
            requiredLevel = 1,
            isStarterRoom = true,
        ),

        RoomBlueprint(
            id = "room_kitchen",
            floor = 1,
            name = "Кухня",
            icon = "🍳",
            roomType = RoomType.KITCHEN,
            wallColorHex = 0xFFE8F5E9L,   // mint green
            floorColorHex = 0xFFBCAAA4L,
            themeGradient = listOf(0xFFE8F5E9L, 0xFFC8E6C9L),
            description = "Кухня для котиков с холодильником, плитой и мисками — голодные спешат сюда!",
            slotTypes = listOf(
                AnchorSlotType.FRIDGE_SPOT,
                AnchorSlotType.STOVE_SPOT,
                AnchorSlotType.FOOD_BOWL_SPOT,
            ),
            costStars = 0,
            requiredLevel = 1,
            isStarterRoom = true,
        ),

        RoomBlueprint(
            id = "room_toilet",
            floor = 1,
            name = "Прачечная",
            icon = "🚽",
            roomType = RoomType.LAUNDRY,
            wallColorHex = 0xFFE3F2FDL,   // pale blue
            floorColorHex = 0xFFB0BEC5L,
            themeGradient = listOf(0xFFE3F2FDL, 0xFFBBDEFBL),
            description = "Туалет и прачечная — котики приходят сюда по нужде",
            slotTypes = listOf(
                AnchorSlotType.LITTER_BOX_SPOT,
                AnchorSlotType.WASHER_SPOT,
                AnchorSlotType.HYGIENE_SHELF_SPOT,
            ),
            costStars = 0,
            requiredLevel = 1,
            isStarterRoom = true,
        ),

        // ══════════════════ FLOOR 1 (locked rooms) ══════════════════

        RoomBlueprint(
            id = "room_infirmary",
            floor = 1,
            name = "Медпункт",
            icon = "🏥",
            roomType = RoomType.INFIRMARY,
            wallColorHex = 0xFFF1F8E9L,   // light lime
            floorColorHex = 0xFFA5D6A7L,
            themeGradient = listOf(0xFFF1F8E9L, 0xFFDCEDC8L),
            description = "Ветеринарный кабинет для лечения и заботы о здоровье котиков",
            slotTypes = listOf(
                AnchorSlotType.VET_TABLE_SPOT,
                AnchorSlotType.MEDICINE_SHELF_SPOT,
                AnchorSlotType.RECOVERY_BED_SPOT,
            ),
            costStars = 2,
            requiredLevel = 5,
            isStarterRoom = false,
        ),

        RoomBlueprint(
            id = "room_adoption",
            floor = 1,
            name = "Комната Усыновления",
            icon = "🐱",
            roomType = RoomType.ADOPTION,
            wallColorHex = 0xFFFCE4ECL,   // rose pink
            floorColorHex = 0xFFF48FB1L,
            themeGradient = listOf(0xFFFCE4ECL, 0xFFF8BBD0L),
            description = "Здесь вы знакомитесь с котиками и берёте их в приют",
            slotTypes = listOf(
                AnchorSlotType.ADOPTION_CAGE_SPOT,
                AnchorSlotType.ADOPTION_TABLE_SPOT,
                AnchorSlotType.ADOPTION_POSTER_SPOT,
            ),
            costStars = 0,
            requiredLevel = 1,
            isStarterRoom = true,
        ),

        // ══════════════════ FLOOR 2 ══════════════════

        RoomBlueprint(
            id = "room_bedroom",
            floor = 2,
            name = "Спальня",
            icon = "🛏️",
            roomType = RoomType.BEDROOM,
            wallColorHex = 0xFFF3E5F5L,   // lavender
            floorColorHex = 0xFFCE93D8L,
            themeGradient = listOf(0xFFF3E5F5L, 0xFFE1BEE7L),
            description = "Тихая спальня с мягкими подушками — усталые котики идут сюда",
            slotTypes = listOf(
                AnchorSlotType.PILLOWS_SPOT,
                AnchorSlotType.CAT_BED_SPOT,
                AnchorSlotType.NIGHT_LIGHTS_SPOT,
            ),
            costStars = 3,
            requiredLevel = 10,
            isStarterRoom = false,
        ),

        RoomBlueprint(
            id = "room_play",
            floor = 2,
            name = "Игровая",
            icon = "🎾",
            roomType = RoomType.PLAYROOM,
            wallColorHex = 0xFFFFF9C4L,   // soft yellow
            floorColorHex = 0xFFFFCC80L,
            themeGradient = listOf(0xFFFFF9C4L, 0xFFFFF59DL),
            description = "Игровая комната с когтеточками, туннелями и домиком-замком",
            slotTypes = listOf(
                AnchorSlotType.CASTLE_SPOT,
                AnchorSlotType.WHEEL_SPOT,
                AnchorSlotType.HAMMOCK_SPOT,
            ),
            costStars = 4,
            requiredLevel = 15,
            isStarterRoom = false,
        ),

        RoomBlueprint(
            id = "room_garden",
            floor = 2,
            name = "Зимний Сад",
            icon = "🪴",
            roomType = RoomType.LIVING,
            wallColorHex = 0xFFE8F5E9L,
            floorColorHex = 0xFFA5D6A7L,
            themeGradient = listOf(0xFFE8F5E9L, 0xFFC8E6C9L),
            description = "Зелёный уголок с цветами, фонтанчиком и лежаками",
            slotTypes = listOf(
                AnchorSlotType.FLOWER_POTS_SPOT,
                AnchorSlotType.FOUNTAIN_SPOT,
                AnchorSlotType.SUNBEDS_SPOT,
            ),
            costStars = 5,
            requiredLevel = 20,
            isStarterRoom = false,
        ),

        // ══════════════════ FLOOR 3 ══════════════════

        RoomBlueprint(
            id = "room_lounge",
            floor = 3,
            name = "Зал Отдыха",
            icon = "🔥",
            roomType = RoomType.LOUNGE,
            wallColorHex = 0xFFFFF3E0L,   // warm orange cream
            floorColorHex = 0xFFFFCC80L,
            themeGradient = listOf(0xFFFFF3E0L, 0xFFFFE0B2L),
            description = "Тёплый каминный зал для расслабления и уюта",
            slotTypes = listOf(
                AnchorSlotType.FIREPLACE_SPOT,
                AnchorSlotType.ARMCHAIR_SPOT,
                AnchorSlotType.DINING_TABLE_SPOT,
            ),
            costStars = 8,
            requiredLevel = 25,
            isStarterRoom = false,
        ),

        RoomBlueprint(
            id = "room_dining",
            floor = 3,
            name = "Столовая",
            icon = "🍽️",
            roomType = RoomType.DINING,
            wallColorHex = 0xFFFBE9E7L,   // peach
            floorColorHex = 0xFFFFAB91L,
            themeGradient = listOf(0xFFFBE9E7L, 0xFFFFCCBCL),
            description = "Уютная столовая с обеденным столом и стульями",
            slotTypes = listOf(
                AnchorSlotType.DINING_TABLE_SPOT,
                AnchorSlotType.DINING_CHAIR_SPOT,
                AnchorSlotType.PLANT_POT_SPOT,
            ),
            costStars = 6,
            requiredLevel = 30,
            isStarterRoom = false,
        ),

        RoomBlueprint(
            id = "room_terrace",
            floor = 3,
            name = "Звёздная Терраса",
            icon = "🌌",
            roomType = RoomType.LOUNGE,
            wallColorHex = 0xFFECEFF1L,
            floorColorHex = 0xFFB0BEC5L,
            themeGradient = listOf(0xFFECEFF1L, 0xFFCFD8DCL),
            description = "Крыша с телескопом для наблюдения за звёздами",
            slotTypes = listOf(
                AnchorSlotType.TELESCOPE_SPOT,
                AnchorSlotType.STAR_BED_SPOT,
                AnchorSlotType.PLANT_POT_SPOT,
            ),
            costStars = 12,
            requiredLevel = 40,
            isStarterRoom = false,
        ),
    )

    // ─── EXPANDED FURNITURE CATALOG ───────────────────────────────────────────
    val FURNITURE_CATALOG = listOf(
        // ── Гостиная: Sofa ──
        FurnitureItem("sofa_1", AnchorSlotType.SOFA_SPOT, FurnitureStyle.RUSTIC, "Деревянная Скамейка", "🪵", "Простая эко-скамейка", 1, 40, "Счастье: +4"),
        FurnitureItem("sofa_2", AnchorSlotType.SOFA_SPOT, FurnitureStyle.PASTEL, "Уютный Тканевый Диванчик", "🛋️", "Мягкий бежевый диван", 2, 120, "Счастье: +10"),
        FurnitureItem("sofa_3", AnchorSlotType.SOFA_SPOT, FurnitureStyle.ROYAL, "Королевский Бархатный Диван", "👑", "Бархат с золотой бахромой", 4, 250, "Счастье: +25"),
        FurnitureItem("sofa_4", AnchorSlotType.SOFA_SPOT, FurnitureStyle.MODERN, "Модульный Угловой Диван", "⚡", "Серый минимализм", 3, 180, "Счастье: +18"),

        // ── Гостиная: Carpet ──
        FurnitureItem("carpet_1", AnchorSlotType.CARPET_SPOT, FurnitureStyle.RUSTIC, "Плетёный Коврик", "🧶", "Хлопок ручной вязки", 1, 30, "Счастье: +3"),
        FurnitureItem("carpet_2", AnchorSlotType.CARPET_SPOT, FurnitureStyle.PASTEL, "Пушистый Розовый Ковёр", "🌸", "Длинный ворс цвета сакуры", 2, 90, "Счастье: +8"),
        FurnitureItem("carpet_3", AnchorSlotType.CARPET_SPOT, FurnitureStyle.ROYAL, "Королевский Ковёр с Лапками", "👑", "Золотые узоры и бархат", 3, 180, "Счастье: +18"),

        // ── Гостиная: Bowls ──
        FurnitureItem("bowls_1", AnchorSlotType.BOWLS_SPOT, FurnitureStyle.RUSTIC, "Пластиковые Миски", "🥣", "Обычные миски для еды и воды", 1, 25, "Сытость: +5"),
        FurnitureItem("bowls_2", AnchorSlotType.BOWLS_SPOT, FurnitureStyle.PASTEL, "Керамические Мисочки с Ушками", "🍲", "Белая керамика с кошачьим принтом", 2, 85, "Сытость: +15"),
        FurnitureItem("bowls_3", AnchorSlotType.BOWLS_SPOT, FurnitureStyle.ROYAL, "Автокормушка с Фонтанчиком", "✨", "Нержавеющая сталь и фильтр", 3, 210, "Сытость: +30"),

        // ── Кухня: Fridge ──
        FurnitureItem("fridge_1", AnchorSlotType.FRIDGE_SPOT, FurnitureStyle.RUSTIC, "Мини-Холодильник", "🧊", "Простой небольшой холодильник", 1, 60, "Сытость: +8"),
        FurnitureItem("fridge_2", AnchorSlotType.FRIDGE_SPOT, FurnitureStyle.PASTEL, "Пастельный Ретро-Холодильник", "🍦", "Мятный ретро-стиль", 2, 140, "Сытость: +16"),
        FurnitureItem("fridge_3", AnchorSlotType.FRIDGE_SPOT, FurnitureStyle.MODERN, "Smart-Холодильник", "⚡", "Умный с экраном и камерой", 4, 300, "Сытость: +30"),

        // ── Кухня: Stove ──
        FurnitureItem("stove_1", AnchorSlotType.STOVE_SPOT, FurnitureStyle.RUSTIC, "Простая Плита", "🍳", "Базовая газовая плита", 1, 50, "Сытость: +6"),
        FurnitureItem("stove_2", AnchorSlotType.STOVE_SPOT, FurnitureStyle.MODERN, "Индукционная Плита", "⚡", "Современная безопасная плита", 3, 180, "Сытость: +20"),

        // ── Кухня: Food Bowl ──
        FurnitureItem("food_bowl_1", AnchorSlotType.FOOD_BOWL_SPOT, FurnitureStyle.RUSTIC, "Обычные Миски", "🥣", "Пластиковые миски", 1, 20, "Сытость: +5"),
        FurnitureItem("food_bowl_2", AnchorSlotType.FOOD_BOWL_SPOT, FurnitureStyle.PASTEL, "Тройная Кормушка", "🍽️", "Три миски на одной подставке", 2, 80, "Сытость: +15"),

        // ── Туалет: Litter Box ──
        FurnitureItem("litter_1", AnchorSlotType.LITTER_BOX_SPOT, FurnitureStyle.RUSTIC, "Открытый Лоток", "🚽", "Обычный пластиковый лоток", 1, 30, "Чистота: +10"),
        FurnitureItem("litter_2", AnchorSlotType.LITTER_BOX_SPOT, FurnitureStyle.PASTEL, "Лоток-Домик с Дверцей", "🏠", "Закрытый домик-туалет", 2, 100, "Чистота: +20"),
        FurnitureItem("litter_3", AnchorSlotType.LITTER_BOX_SPOT, FurnitureStyle.MODERN, "Самоочищающийся Лоток", "⚡", "Автоматическая уборка", 4, 280, "Чистота: +35"),

        // ── Туалет: Washer ──
        FurnitureItem("washer_1", AnchorSlotType.WASHER_SPOT, FurnitureStyle.RUSTIC, "Стиральная Машина", "🫧", "Стандартная машинка", 1, 70, "Чистота: +8"),
        FurnitureItem("washer_2", AnchorSlotType.WASHER_SPOT, FurnitureStyle.MODERN, "Smart-Машина", "⚡", "С управлением со смартфона", 3, 200, "Чистота: +20"),

        // ── Медпункт: Vet Table ──
        FurnitureItem("vet_1", AnchorSlotType.VET_TABLE_SPOT, FurnitureStyle.RUSTIC, "Ветеринарный Стол", "🏥", "Базовый смотровой стол", 1, 80, "Здоровье: +15"),
        FurnitureItem("vet_2", AnchorSlotType.VET_TABLE_SPOT, FurnitureStyle.MODERN, "Профессиональный Стол", "⚡", "Регулируемая высота и весы", 3, 220, "Здоровье: +30"),

        // ── Медпункт: Medicine Shelf ──
        FurnitureItem("med_shelf_1", AnchorSlotType.MEDICINE_SHELF_SPOT, FurnitureStyle.RUSTIC, "Аптечка", "💊", "Базовая аптечка", 1, 40, "Здоровье: +10"),
        FurnitureItem("med_shelf_2", AnchorSlotType.MEDICINE_SHELF_SPOT, FurnitureStyle.PASTEL, "Полки с Лекарствами", "🏥", "Стеклянный шкафчик", 2, 110, "Здоровье: +18"),

        // ── Медпункт: Recovery Bed ──
        FurnitureItem("rec_bed_1", AnchorSlotType.RECOVERY_BED_SPOT, FurnitureStyle.PASTEL, "Мягкая Кроватка для Лечения", "🛌", "Уютная кроватка для выздоровления", 2, 90, "Здоровье: +20"),
        FurnitureItem("rec_bed_2", AnchorSlotType.RECOVERY_BED_SPOT, FurnitureStyle.ROYAL, "Королевская Кровать-Люлька", "👑", "Шёлк и пуховые подушки", 4, 250, "Здоровье: +40"),

        // ── Комната Усыновления ──
        FurnitureItem("adopt_cage_1", AnchorSlotType.ADOPTION_CAGE_SPOT, FurnitureStyle.RUSTIC, "Клетки для Знакомства", "🐾", "Просторные клетки с полочками", 1, 60, "Счастье: +5"),
        FurnitureItem("adopt_table_1", AnchorSlotType.ADOPTION_TABLE_SPOT, FurnitureStyle.PASTEL, "Стол Советника", "📋", "Деревянный стол с картотекой", 1, 50, "Счастье: +5"),
        FurnitureItem("adopt_poster_1", AnchorSlotType.ADOPTION_POSTER_SPOT, FurnitureStyle.PASTEL, "Плакаты с Котиками", "🖼️", "Милые плакаты-призывы взять котика", 1, 35, "Счастье: +8"),

        // ── Спальня: Pillows ──
        FurnitureItem("pillows_1", AnchorSlotType.PILLOWS_SPOT, FurnitureStyle.RUSTIC, "Хлопковые Подушки", "🛏️", "Тёплый мягкий наполнитель", 1, 35, "Сон: +5"),
        FurnitureItem("pillows_2", AnchorSlotType.PILLOWS_SPOT, FurnitureStyle.ROYAL, "Королевская Лежанка", "👑", "Золотые кисточки и шёлк", 3, 170, "Сон: +22"),

        // ── Спальня: Cat Bed ──
        FurnitureItem("cat_bed_1", AnchorSlotType.CAT_BED_SPOT, FurnitureStyle.PASTEL, "Мягкая Кроватка-Домик", "🏠", "Уютный домик для сна", 1, 55, "Сон: +12"),
        FurnitureItem("cat_bed_2", AnchorSlotType.CAT_BED_SPOT, FurnitureStyle.ROYAL, "Кроватка-Карета", "👑", "Позолоченные ножки и балдахин", 4, 280, "Сон: +30"),

        // ── Игровая: Castle ──
        FurnitureItem("castle_1", AnchorSlotType.CASTLE_SPOT, FurnitureStyle.RUSTIC, "Картонная Коробка", "📦", "Простая уютная коробка", 1, 40, "Веселье: +4"),
        FurnitureItem("castle_2", AnchorSlotType.CASTLE_SPOT, FurnitureStyle.PASTEL, "Кошачий Форт", "🎨", "Яркий форт-домик", 2, 100, "Веселье: +10"),
        FurnitureItem("castle_3", AnchorSlotType.CASTLE_SPOT, FurnitureStyle.ROYAL, "Многоуровневый Дворец", "🏰", "Башни, канаты и полочки", 4, 320, "Веселье: +35"),

        // ── Игровая: Wheel ──
        FurnitureItem("wheel_1", AnchorSlotType.WHEEL_SPOT, FurnitureStyle.RUSTIC, "Деревянное Колесо", "⚙️", "Тихий деревянный ролик", 1, 60, "Энергия: +8"),
        FurnitureItem("wheel_2", AnchorSlotType.WHEEL_SPOT, FurnitureStyle.MODERN, "Неоновое Колесо", "⚡", "Светодиодная подсветка", 3, 190, "Энергия: +20"),

        // ── Игровая: Hammock ──
        FurnitureItem("hammock_1", AnchorSlotType.HAMMOCK_SPOT, FurnitureStyle.RUSTIC, "Тканевый Гамак", "🏕️", "Прочный гамак для отдыха", 1, 50, "Энергия: +6"),
        FurnitureItem("hammock_2", AnchorSlotType.HAMMOCK_SPOT, FurnitureStyle.PASTEL, "Гамак на Окно", "☀️", "Крепление на присосках", 2, 130, "Энергия: +16"),

        // ── Зал Отдыха ──
        FurnitureItem("fireplace_1", AnchorSlotType.FIREPLACE_SPOT, FurnitureStyle.ROYAL, "Мраморный Камин", "🔥", "Тепло и уют вечером", 5, 350, "Счастье: +40"),
        FurnitureItem("armchair_1", AnchorSlotType.ARMCHAIR_SPOT, FurnitureStyle.ROYAL, "Кресло-Трон", "🪑", "Бархатное кресло с подлокотниками", 3, 200, "Счастье: +25"),

        // ── Терраса ──
        FurnitureItem("telescope_1", AnchorSlotType.TELESCOPE_SPOT, FurnitureStyle.MODERN, "Телескоп", "🔭", "Смотрят на звёзды вместе", 4, 250, "Счастье: +30"),
        FurnitureItem("star_bed_1", AnchorSlotType.STAR_BED_SPOT, FurnitureStyle.PASTEL, "Звёздная Подушка", "⭐", "Мягкая подушка под звёздами", 2, 120, "Счастье: +20"),
    )

    // ─── CATS LIST ────────────────────────────────────────────────────────────
    val ALL_CATS = listOf(
        CatEntity(
            id = "cat_1", name = "Барсик", avatar = "🐈", colorHex = 0xFFFF9800L,
            breed = "Рыжий Пушистый", mood = CatMood.HAPPY,
            hunger = 85, attention = 90, energy = 80, happiness = 88,
            personality = CatPersonality.AFFECTIONATE,
            currentRoomId = "room_living", currentFloor = 1, posX = 0.25f,
            speechBubble = LanguageManager.get("cat1.say", "Мур-мур! Я дома! 🐾"),
            currentThought = LanguageManager.get("cat1.think", "💭 Обожаю этот диван! 🛋️"),
            favoriteFurniture = AnchorSlotType.SOFA_SPOT,
            requiredLevel = 3, isUnlocked = false,
            rescueStory = LanguageManager.get("cat1.story", "Спасен из заброшенного парка на 3 уровне!"),
            friendsList = listOf("cat_2"), enemiesList = listOf("cat_4"),
        ),
        CatEntity(
            id = "cat_2", name = "Мурка", avatar = "🐱", colorHex = 0xFFE0E0E0L,
            breed = "Белая Ангора", mood = CatMood.PLAYFUL,
            hunger = 75, attention = 85, energy = 90, happiness = 95,
            personality = CatPersonality.ACTIVE,
            currentRoomId = "room_play", currentFloor = 2, posX = 0.65f,
            speechBubble = LanguageManager.get("cat2.say", "Поиграй со мной! 🎾"),
            currentThought = LanguageManager.get("cat2.think", "💭 Барсик — мой лучший друг! ❤️"),
            favoriteFurniture = AnchorSlotType.CASTLE_SPOT,
            requiredLevel = 6, isUnlocked = false,
            rescueStory = LanguageManager.get("cat2.story", "Спасена у цветочного магазина на 6 уровне!"),
            friendsList = listOf("cat_1"), enemiesList = listOf("cat_3"),
        ),
        CatEntity(
            id = "cat_3", name = "Снежок", avatar = "⚪", colorHex = 0xFFB39DDBL,
            breed = "Сиамский Красавец", mood = CatMood.CALM,
            hunger = 90, attention = 70, energy = 60, happiness = 82,
            personality = CatPersonality.CURIOUS,
            currentRoomId = "room_kitchen", currentFloor = 1, posX = 0.40f,
            speechBubble = LanguageManager.get("cat3.say", "Замок — моё царство 🏰"),
            currentThought = LanguageManager.get("cat3.think", "💭 Хочу немного внимания... 🐾"),
            favoriteFurniture = AnchorSlotType.HAMMOCK_SPOT,
            requiredLevel = 9, isUnlocked = false,
            rescueStory = LanguageManager.get("cat3.story", "Спасен из снежного сугроба на 9 уровне!"),
            friendsList = listOf("cat_5"), enemiesList = listOf("cat_2"),
        ),
        CatEntity(
            id = "cat_4", name = "Рыжик", avatar = "🟧", colorHex = 0xFFFF6D00L,
            breed = "Мейн-кун Величавый", mood = CatMood.HUNGRY,
            hunger = 40, attention = 60, energy = 70, happiness = 55,
            personality = CatPersonality.SOCIAL,
            currentRoomId = "room_living", currentFloor = 1, posX = 0.75f,
            speechBubble = LanguageManager.get("cat4.say", "Хочу вкусно поесть 🥣"),
            currentThought = LanguageManager.get("cat4.think", "💭 Мечтаю о тунце... 🥫"),
            favoriteFurniture = AnchorSlotType.FOOD_BOWL_SPOT,
            requiredLevel = 15, isUnlocked = false,
            rescueStory = LanguageManager.get("cat4.story", "Найден у городской пекарни на 15 уровне!"),
            friendsList = listOf("cat_6"), enemiesList = listOf("cat_1"),
        ),
        CatEntity(
            id = "cat_5", name = "Феликс", avatar = "⬛", colorHex = 0xFF37474FL,
            breed = "Чёрный Грациозный", mood = CatMood.SLEEPY,
            hunger = 85, attention = 80, energy = 30, happiness = 75,
            personality = CatPersonality.LAZY,
            currentRoomId = "room_bedroom", currentFloor = 2, posX = 0.30f,
            speechBubble = LanguageManager.get("cat5.say", "Хррр-пссс... 💤"),
            currentThought = LanguageManager.get("cat5.think", "💭 Сонный... Подушка ждёт! 🛏️"),
            favoriteFurniture = AnchorSlotType.PILLOWS_SPOT,
            requiredLevel = 21, isUnlocked = false,
            rescueStory = LanguageManager.get("cat5.story", "Спасен с крыши старого замка на 21 уровне!"),
            friendsList = listOf("cat_3"), enemiesList = listOf("cat_6"),
        ),
        CatEntity(
            id = "cat_6", name = "Луна", avatar = "🌙", colorHex = 0xFF00B0FFL,
            breed = "Шотландская Вислоухая", mood = CatMood.HAPPY,
            hunger = 95, attention = 95, energy = 85, happiness = 98,
            personality = CatPersonality.TIMID,
            currentRoomId = "room_garden", currentFloor = 2, posX = 0.50f,
            speechBubble = LanguageManager.get("cat6.say", "Сад пахнет мятой! 🪴"),
            currentThought = LanguageManager.get("cat6.think", "💭 Звёзды сегодня такие яркие! ✨"),
            favoriteFurniture = AnchorSlotType.FLOWER_POTS_SPOT,
            requiredLevel = 27, isUnlocked = false,
            rescueStory = LanguageManager.get("cat6.story", "Найдена под звёздным небом на 27 уровне!"),
            friendsList = listOf("cat_4"), enemiesList = listOf("cat_5"),
        ),
    )

    // ─── STATE STORES ─────────────────────────────────────────────────────────
    private val _stars = MutableStateFlow(5)
    val stars = _stars.asStateFlow()

    private val _coins = MutableStateFlow(1200)
    val coins = _coins.asStateFlow()

    private val _gems = MutableStateFlow(30)
    val gems = _gems.asStateFlow()

    // Starter rooms are always unlocked. Others by level + stars.
    private val starterRoomIds = ROOMS.filter { it.isStarterRoom }.map { it.id }.toSet()

    private val _unlockedRoomIds = MutableStateFlow<Set<String>>(starterRoomIds)
    val unlockedRoomIds = _unlockedRoomIds.asStateFlow()

    private val _installedFurniture = MutableStateFlow<Map<String, String>>(emptyMap())
    val installedFurniture = _installedFurniture.asStateFlow()

    private val _cats = MutableStateFlow<List<CatEntity>>(
        listOf(
            ALL_CATS[0].copy(isUnlocked = true, currentFloor = 1, currentRoomId = "room_living", posX = 0.25f),
            ALL_CATS[1].copy(isUnlocked = true, currentFloor = 2, currentRoomId = "room_play", posX = 0.65f),
        )
    )
    val cats = _cats.asStateFlow()

    private val _quests = MutableStateFlow(
        listOf(
            ShelterQuest("q1", LanguageManager.get("q1.title", "Обустрой Гостиную"), LanguageManager.get("q1.desc", "Установи Диван за Монеты 🪙 или Звёзды ⭐"), 1, 1, 200, 5, 1, true, "🛋️"),
            ShelterQuest("q2", LanguageManager.get("q2.title", "Покорми котика"), LanguageManager.get("q2.desc", "Накорми котика в приюте"), 0, 1, 250, 5, 1, false, "🥣"),
            ShelterQuest("q3", LanguageManager.get("q3.title", "Погладь котика"), LanguageManager.get("q3.desc", "Погладь котика, чтобы пошла волна мурчания"), 1, 3, 300, 10, 2, false, "🐾"),
            ShelterQuest("q4", LanguageManager.get("q4.title", "Пройди Уровень 3"), LanguageManager.get("q4.desc", "Спаси Барсика на 3 уровне 3-в-ряд"), 0, 1, 400, 10, 2, false, "🐈"),
        )
    )
    val quests = _quests.asStateFlow()

    init {
        scope.launch {
            while (true) {
                delay(12000L)
                updateCatSimsCycle()
            }
        }
    }

    // ─── RESCUE CATS ON LEVEL COMPLETE ───────────────────────────────────────
    fun checkRescuedCats(completedLevel: Int): CatEntity? {
        var newlyRescued: CatEntity? = null
        val currentCats = _cats.value.toMutableList()

        ALL_CATS.forEach { catTemplate ->
            if (completedLevel >= catTemplate.requiredLevel && currentCats.none { it.id == catTemplate.id }) {
                val rescuedCat = catTemplate.copy(isUnlocked = true)
                currentCats.add(rescuedCat)
                newlyRescued = rescuedCat
            }
        }

        if (newlyRescued != null) _cats.value = currentCats
        return newlyRescued
    }

    private fun updateCatSimsCycle() {
        val currentCats = _cats.value
        if (currentCats.isEmpty()) return
        val unlockedRooms = _unlockedRoomIds.value

        _cats.value = currentCats.map { cat ->
            val newHunger = (cat.hunger - (2..4).random()).coerceAtLeast(10)
            val newAttention = (cat.attention - (2..4).random()).coerceAtLeast(10)
            val newEnergy = (cat.energy - (1..3).random()).coerceAtLeast(10)
            val newSocial = (cat.social - (1..3).random()).coerceAtLeast(10)
            val newFun = (cat.funNeed - (2..4).random()).coerceAtLeast(10)
            val newHygiene = (cat.hygiene - (1..2).random()).coerceAtLeast(10)

            val hungerWeight = (100 - newHunger) * 1.5f
            val energyWeight = (100 - newEnergy) * if (cat.personality == CatPersonality.LAZY) 2.0f else 1.2f
            val funWeight = (100 - newFun) * if (cat.personality == CatPersonality.ACTIVE) 2.0f else 1.1f
            val socialWeight = (100 - newSocial) * if (cat.personality == CatPersonality.SOCIAL) 2.0f else 1.1f
            val hygieneWeight = (100 - newHygiene) * 1.8f // Higher priority for toilet
            val curiousWeight = if (cat.personality == CatPersonality.CURIOUS) 80f else 30f

            var newQuirk: CatQuirk? = null
            var speech: String? = cat.speechBubble
            var targetRoomId = cat.currentRoomId
            var targetFloor = cat.currentFloor
            var targetX = cat.posX

            if ((1..4).random() == 1) {
                newQuirk = CatQuirk.values().filter { it != CatQuirk.USING_TOILET }.random()
                speech = when (newQuirk) {
                    CatQuirk.WINDOW_WATCHING -> LanguageManager.get("qs.window", "Птичка за окном! 🪟")
                    CatQuirk.TAIL_CHASING -> LanguageManager.get("qs.tail", "Ловлю свой хвост! 🌀")
                    CatQuirk.STRETCHING -> LanguageManager.get("qs.stretch", "Потянулся-сладко! 🥱")
                    CatQuirk.GROOMING -> LanguageManager.get("qs.groom", "Умываю мордочку 🧼")
                    CatQuirk.EAR_SCRATCHING -> LanguageManager.get("qs.ear", "Чешу за ушком 🐾")
                    CatQuirk.ROLLING_ON_BACK -> LanguageManager.get("qs.roll", "Катаюсь на спинке! ✨")
                    CatQuirk.SLEEPING_CURL -> LanguageManager.get("qs.curl", "Свернулся клубочком 😴")
                    CatQuirk.USING_TOILET -> LanguageManager.get("qs.toilet_need", "Надо в туалет... 🚽")
                }
            } else {
                val maxWeight = maxOf(hungerWeight, energyWeight, funWeight, socialWeight, hygieneWeight, curiousWeight)
                when {
                    maxWeight == hygieneWeight && newHygiene < 40 -> {
                        // Go to toilet
                        targetRoomId = "room_toilet"
                        targetFloor = 1
                        targetX = (30..70).random() / 100f
                        speech = LanguageManager.get("qs.toilet_go", "Иду в туалет... 🚽")
                        newQuirk = CatQuirk.USING_TOILET
                    }
                    maxWeight == hungerWeight -> {
                        // Go to kitchen or living (bowls)
                        val kitchenUnlocked = unlockedRooms.contains("room_kitchen")
                        targetRoomId = if (kitchenUnlocked) "room_kitchen" else "room_living"
                        targetFloor = 1
                        targetX = (60..85).random() / 100f
                        speech = LanguageManager.get("qs.to_bowl", "Иду кушать к миске! 🥣")
                    }
                    maxWeight == energyWeight -> {
                        val bedroomUnlocked = unlockedRooms.contains("room_bedroom")
                        targetRoomId = if (bedroomUnlocked) "room_bedroom" else "room_living"
                        targetFloor = if (bedroomUnlocked) 2 else 1
                        targetX = (20..50).random() / 100f
                        speech = LanguageManager.get("qs.to_sleep", "Надо поспать... 😴")
                    }
                    maxWeight == funWeight -> {
                        val playUnlocked = unlockedRooms.contains("room_play")
                        targetRoomId = if (playUnlocked) "room_play" else "room_living"
                        targetFloor = if (playUnlocked) 2 else 1
                        targetX = (55..85).random() / 100f
                        speech = LanguageManager.get("qs.want_play", "Хочу играться! 🎾")
                    }
                    maxWeight == socialWeight -> {
                        val otherCat = currentCats.filter { it.id != cat.id }.randomOrNull()
                        if (otherCat != null) {
                            targetRoomId = otherCat.currentRoomId
                            targetFloor = otherCat.currentFloor
                            targetX = (otherCat.posX + 0.05f).coerceIn(0.1f, 0.9f)
                            speech = LanguageManager.get("qs.visit", "Иду проведать") + " ${otherCat.name}! ❤️"
                        }
                    }
                    else -> {
                        // Curious wandering - pick a random unlocked room
                        val randomRoom = ROOMS.filter { unlockedRooms.contains(it.id) }.randomOrNull()
                        if (randomRoom != null) {
                            targetRoomId = randomRoom.id
                            targetFloor = randomRoom.floor
                        }
                        targetX = (15..85).random() / 100f
                        speech = LanguageManager.get("qs.explore", "Исследую приют! 🔍")
                    }
                }
            }

            val speed = 0.08f
            val nextX = if (cat.posX < targetX) (cat.posX + speed).coerceAtMost(targetX)
                        else (cat.posX - speed).coerceAtLeast(targetX)

            val avgNeeds = (newHunger + newAttention + newEnergy + newSocial + newFun) / 5
            val newMood = when {
                newHunger < 30 -> CatMood.HUNGRY
                newEnergy < 35 -> CatMood.SLEEPY
                newSocial < 35 -> CatMood.LONELY
                avgNeeds > 75 -> CatMood.HAPPY
                else -> CatMood.CALM
            }

            val newThought = when {
                newQuirk == CatQuirk.USING_TOILET -> LanguageManager.get("qt.relief", "💭 Уфф, полегчало! 😌")
                newQuirk != null -> "💭 ${newQuirk.displayName} ${newQuirk.emoji}"
                newHunger < 35 -> LanguageManager.get("qt.hungry", "💭 Хочу кушать! 🥣")
                newEnergy < 35 -> LanguageManager.get("qt.sleepy", "💭 Сонный... Пойду спать! 🛏️")
                newHygiene < 35 -> LanguageManager.get("qt.toilet", "💭 Надо бы в туалет... 🚽")
                else -> LanguageManager.get("qt.mood", "💭 Настроение:") + " ${cat.personality.displayName} ${cat.personality.badge} ✨"
            }

            cat.copy(
                hunger = newHunger, attention = newAttention, energy = newEnergy,
                social = newSocial, funNeed = newFun, hygiene = newHygiene,
                happiness = avgNeeds, mood = newMood, currentQuirk = newQuirk,
                currentRoomId = targetRoomId, currentFloor = targetFloor,
                targetFloor = targetFloor, posX = nextX, targetX = targetX,
                speechBubble = speech, currentThought = newThought,
            )
        }
    }

    // ─── ACTIONS ─────────────────────────────────────────────────────────────
    fun addStars(amount: Int) { _stars.value += amount }
    fun addCoins(amount: Int) { _coins.value += amount }

    /** Spend coins if the player can afford it. Used by the 2.5D shelter build mode. */
    fun spendCoins(amount: Int): Boolean {
        if (amount <= 0) return true
        if (_coins.value < amount) return false
        _coins.value -= amount
        return true
    }

    fun exchangeStarForCoins(starCost: Int = 1, coinReward: Int = 50): Boolean {
        if (_stars.value < starCost) return false
        _stars.value -= starCost
        _coins.value += coinReward
        return true
    }

    fun giveToyToCat(catId: String, toyId: String): Boolean {
        if (!UserPreferences.useToy(toyId)) return false
        _cats.value = _cats.value.map { cat ->
            if (cat.id == catId) {
                when (toyId) {
                    "fresh_fish" -> cat.copy(hunger = 100, happiness = 100, mood = CatMood.HAPPY, speechBubble = LanguageManager.get("toy.fish.say", "Ммм, вкуснейшая рыбка! 🐟"), currentThought = LanguageManager.get("toy.fish.think", "💭 Вкуснейшее лакомство на свете! ✨"))
                    "yarn_ball" -> cat.copy(attention = 100, happiness = (cat.happiness + 30).coerceAtMost(100), mood = CatMood.PLAYFUL, speechBubble = LanguageManager.get("toy.yarn.say", "Ура! Весёлый клубочек! 🧶"), currentThought = LanguageManager.get("toy.yarn.think", "💭 Катаюсь с ярким клубочком! 🧶"))
                    "laser_pointer" -> cat.copy(attention = 100, energy = (cat.energy + 20).coerceAtMost(100), happiness = (cat.happiness + 40).coerceAtMost(100), mood = CatMood.PLAYFUL, speechBubble = LanguageManager.get("toy.laser.say", "Вижу красный лучик! Ловлю! 🔦"), currentThought = LanguageManager.get("toy.laser.think", "💭 Охочусь за лазером! ⚡"))
                    "milk_bowl" -> cat.copy(hunger = 100, energy = 100, happiness = 100, mood = CatMood.HAPPY, speechBubble = LanguageManager.get("toy.milk.say", "Парное молочко! Спасибо! 🥛"), currentThought = LanguageManager.get("toy.milk.think", "💭 Блаженство и полный животик! 😋"))
                    else -> cat
                }
            } else cat
        }
        addCoins(15)
        return true
    }

    fun petCat(catId: String) {
        _cats.value = _cats.value.map { cat ->
            if (cat.id == catId) cat.copy(
                attention = (cat.attention + 30).coerceAtMost(100),
                happiness = (cat.happiness + 20).coerceAtMost(100),
                mood = CatMood.HAPPY,
                speechBubble = LanguageManager.get("pet.say", "Муррр! Очень приятно! ❤️"),
                currentThought = LanguageManager.get("pet.think", "💭 Спасибо за любовь! 🐾"),
            ) else cat
        }
        addCoins(10)
        updateQuestProgress("q3", 1)
    }

    fun feedCat(catId: String): Boolean {
        if (_coins.value < 30) return false
        _coins.value -= 30
        _cats.value = _cats.value.map { cat ->
            if (cat.id == catId) cat.copy(
                hunger = (cat.hunger + 40).coerceAtMost(100),
                happiness = (cat.happiness + 20).coerceAtMost(100),
                mood = CatMood.HAPPY,
                speechBubble = LanguageManager.get("feed.say", "Ням-ням! Очень вкусно! 😋"),
                currentThought = LanguageManager.get("feed.think", "💭 Вкуснятина! Полный животик! 🥣"),
            ) else cat
        }
        updateQuestProgress("q2", 1)
        return true
    }

    fun playWithCat(catId: String) {
        _cats.value = _cats.value.map { cat ->
            if (cat.id == catId) cat.copy(
                energy = (cat.energy - 10).coerceAtLeast(10),
                attention = (cat.attention + 20).coerceAtMost(100),
                happiness = (cat.happiness + 25).coerceAtMost(100),
                mood = CatMood.PLAYFUL,
                speechBubble = LanguageManager.get("play.say", "Еее! Крутая игра! 🎾"),
            ) else cat
        }
        addCoins(15)
    }

    fun restoreFurniture(roomId: String, slotType: AnchorSlotType, item: FurnitureItem, payWithCoins: Boolean = true): Boolean {
        if (payWithCoins) {
            if (_coins.value < item.costCoins) return false
            _coins.value -= item.costCoins
        } else {
            if (_stars.value < item.costStars) return false
            _stars.value -= item.costStars
        }
        val key = "${roomId}_${slotType.name}"
        val newMap = _installedFurniture.value.toMutableMap()
        newMap[key] = item.id
        _installedFurniture.value = newMap
        updateQuestProgress("q1", 1)
        return true
    }

    fun unlockRoom(roomId: String): Boolean {
        val room = ROOMS.find { it.id == roomId } ?: return false
        if (room.isStarterRoom) return true // Already unlocked
        val unlockedLvl = UserPreferences.getUnlockedLevel()
        if (unlockedLvl < room.requiredLevel) return false
        if (_stars.value < room.costStars) return false
        _stars.value -= room.costStars
        val newSet = _unlockedRoomIds.value.toMutableSet()
        newSet.add(roomId)
        _unlockedRoomIds.value = newSet
        return true
    }

    fun claimQuest(questId: String) {
        _quests.value = _quests.value.map { q ->
            if (q.id == questId && !q.isCompleted && q.currentProgress >= q.target) {
                addCoins(q.rewardCoins)
                _gems.value += q.rewardGems
                addStars(q.rewardStars)
                q.copy(isCompleted = true)
            } else q
        }
    }

    private fun updateQuestProgress(questId: String, delta: Int) {
        _quests.value = _quests.value.map { q ->
            if (q.id == questId && !q.isCompleted) {
                q.copy(currentProgress = (q.currentProgress + delta).coerceAtMost(q.target))
            } else q
        }
    }
}
